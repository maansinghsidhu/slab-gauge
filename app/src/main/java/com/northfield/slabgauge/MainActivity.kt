package com.northfield.slabgauge

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.slabgauge.ui.SlabGaugeTab
import com.northfield.slabgauge.ui.SlabGaugeUiState
import com.northfield.slabgauge.ui.SlabGaugeViewModel
import com.northfield.slabgauge.ui.UiOneShotEvent
import com.northfield.slabgauge.ui.components.AiParallelTriageSheet
import com.northfield.slabgauge.ui.components.CameraCaptureOverlay
import com.northfield.slabgauge.ui.components.DeleteCardConfirmDialog
import com.northfield.slabgauge.ui.components.ProPaywallSheet
import com.northfield.slabgauge.ui.components.SaveCardBottomSheet
import com.northfield.slabgauge.ui.screens.BinderScreen
import com.northfield.slabgauge.ui.screens.CaliperScreen
import com.northfield.slabgauge.ui.screens.RoiLabScreen
import com.northfield.slabgauge.ui.screens.SettingsScreen
import com.northfield.slabgauge.ui.theme.SlabGaugeTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SlabGaugeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SlabGaugeTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
                SlabGaugeRootApp(
                    state = state,
                    viewModel = viewModel,
                    activity = this,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            "com.northfield.slabgauge.ACTION_OPEN_CALIPER" -> viewModel.selectTab(SlabGaugeTab.CALIPER)
            "com.northfield.slabgauge.ACTION_OPEN_ROI" -> viewModel.selectTab(SlabGaugeTab.ROI)
            "com.northfield.slabgauge.ACTION_OPEN_BINDER" -> viewModel.selectTab(SlabGaugeTab.BINDER)
            Intent.ACTION_SEND -> {
                if (intent.type?.startsWith("image/") == true) {
                    val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_STREAM)
                    }
                    uri?.let { viewModel.setSelectedPhotoUri(it.toString()) }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SlabGaugeRootApp(
    state: SlabGaugeUiState,
    viewModel: SlabGaugeViewModel,
    activity: ComponentActivity,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val isTabletWidth = LocalConfiguration.current.screenWidthDp >= 640

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let { viewModel.setSelectedPhotoUri(it.toString()) }
    }

    val csvImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let { viewModel.importCsvFromUri(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiOneShotEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                is UiOneShotEvent.ShareFile -> {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        event.file,
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = event.mimeType
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, event.subject)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, event.subject))
                    }
                    snackbarHostState.showSnackbar("Prepared ${event.file.name}")
                }
            }
        }
    }

    val navItems = listOf(
        Triple(SlabGaugeTab.CALIPER, R.string.nav_caliper, Icons.Default.CropFree),
        Triple(SlabGaugeTab.ROI, R.string.nav_roi, Icons.Default.Calculate),
        Triple(SlabGaugeTab.BINDER, R.string.nav_binder, Icons.Default.FolderCopy),
        Triple(SlabGaugeTab.SETTINGS, R.string.nav_settings, Icons.Default.Settings),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isTabletWidth) {
                    NavigationBar {
                        navItems.forEach { (tab, labelRes, icon) ->
                            NavigationBarItem(
                                selected = state.activeTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = stringResource(labelRes)) },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isTabletWidth) {
                    NavigationRail {
                        navItems.forEach { (tab, labelRes, icon) ->
                            NavigationRailItem(
                                selected = state.activeTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = stringResource(labelRes)) },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (state.activeTab) {
                        SlabGaugeTab.CALIPER -> CaliperScreen(
                            state = state,
                            onSelectGuide = viewModel::selectGuide,
                            onDragGuide = viewModel::updateGuidePosition,
                            onNudgeGuide = viewModel::nudgeSelectedGuide,
                            onTiltChange = viewModel::updateTilt,
                            onApplyPreset = viewModel::applyPreset,
                            onCycleRubric = viewModel::cycleCornerSeverity,
                            onPickPhoto = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            onOpenCamera = { viewModel.openCameraOverlay(true) },
                            onOpenSaveSheet = { viewModel.openSaveSheet(true) },
                            onOpenAiTriage = viewModel::openAiTriageOrPaywall,
                        )

                        SlabGaugeTab.ROI -> RoiLabScreen(
                            state = state,
                            onUpdateForm = viewModel::updateRoiForm,
                            onSyncProbabilityFromCaliper = viewModel::syncRoiProbabilityFromCaliper,
                            onSaveScenario = viewModel::saveRoiScenario,
                            onDeleteLog = viewModel::deleteRoiLog,
                        )

                        SlabGaugeTab.BINDER -> BinderScreen(
                            state = state,
                            onFilterChange = viewModel::updateBinderFilter,
                            onSearchChange = viewModel::updateSearchQuery,
                            onToggleQueued = viewModel::toggleCardQueued,
                            onRequestDelete = viewModel::requestDeleteCard,
                            onExportCsv = viewModel::exportCsv,
                            onImportCsv = {
                                csvImportLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "*/*"))
                            },
                            onExportPdf = viewModel::exportSubmissionPdfOrPaywall,
                            onCloudSync = viewModel::cloudSyncOrPaywall,
                            onOpenCaliper = { viewModel.selectTab(SlabGaugeTab.CALIPER) },
                        )

                        SlabGaugeTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onSignInGoogle = { viewModel.signInWithGoogle(activity) },
                            onSignOutGoogle = viewModel::signOutGoogle,
                            onCloudSyncNow = viewModel::cloudSyncOrPaywall,
                            onDynamicColorChange = viewModel::setDynamicColor,
                            onDefaultCompanyChange = viewModel::setDefaultCompany,
                            onOpenPaywall = { viewModel.openPaywallSheet(true) },
                            onRestorePurchases = viewModel::restorePurchases,
                            onDebugProPreviewChange = viewModel::setDebugProPreview,
                        )
                    }
                }
            }
        }

        if (state.showCameraOverlay) {
            CameraCaptureOverlay(
                onImageCaptured = viewModel::setSelectedPhotoUri,
                onClose = { viewModel.openCameraOverlay(false) },
            )
        }

        if (state.showSaveSheet) {
            SaveCardBottomSheet(
                defaultCompany = state.preferences.defaultCompany,
                onDismiss = { viewModel.openSaveSheet(false) },
                onSave = viewModel::saveCardToBinder,
            )
        }

        if (state.showAiSheet) {
            AiParallelTriageSheet(
                aiState = state.aiTriage,
                onRunAnalysis = viewModel::runAiParallelTriage,
                onDismiss = viewModel::closeAiSheet,
            )
        }

        if (state.showPaywallSheet) {
            ProPaywallSheet(
                entitlement = state.entitlement,
                onSelectPlan = { plan -> viewModel.launchBillingPurchase(activity, plan) },
                onRestorePurchases = viewModel::restorePurchases,
                onDismiss = { viewModel.openPaywallSheet(false) },
            )
        }

        state.pendingDeleteCard?.let { target ->
            DeleteCardConfirmDialog(
                card = target,
                onConfirm = viewModel::confirmDeleteCard,
                onDismiss = { viewModel.requestDeleteCard(null) },
            )
        }
    }
}
