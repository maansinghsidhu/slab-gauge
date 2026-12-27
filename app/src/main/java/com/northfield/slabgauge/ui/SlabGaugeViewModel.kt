package com.northfield.slabgauge.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.slabgauge.SlabGaugeApplication
import com.northfield.slabgauge.billing.EntitlementState
import com.northfield.slabgauge.billing.ProPlanProduct
import com.northfield.slabgauge.data.ai.ParallelTriageResult
import com.northfield.slabgauge.data.cloud.CloudAccountState
import com.northfield.slabgauge.data.export.SubmissionPdfGenerator
import com.northfield.slabgauge.data.local.CardEntryEntity
import com.northfield.slabgauge.data.local.RoiLogEntity
import com.northfield.slabgauge.data.prefs.AppPreferencesState
import com.northfield.slabgauge.domain.engine.CenteringCaliperEngine
import com.northfield.slabgauge.domain.engine.DefectRubricEngine
import com.northfield.slabgauge.domain.engine.GradingRoiEngine
import com.northfield.slabgauge.domain.export.BinderExportRow
import com.northfield.slabgauge.domain.export.CsvAndImportSanitizer
import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.CaliperGuide
import com.northfield.slabgauge.domain.model.CornerSeverity
import com.northfield.slabgauge.domain.model.DefectRubric
import com.northfield.slabgauge.domain.model.GradingCompany
import com.northfield.slabgauge.domain.model.ProjectedGradeResult
import com.northfield.slabgauge.domain.model.RoiInput
import com.northfield.slabgauge.domain.model.RoiResult
import com.northfield.slabgauge.widget.SlabGaugeWidgetUpdater
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SlabGaugeTab {
    CALIPER,
    ROI,
    BINDER,
    SETTINGS,
}

enum class BinderFilter {
    ALL,
    QUEUED,
    GEM_TEN,
}

data class RoiFormState(
    val label: String = "PSA Regular Submission",
    val rawCost: String = "45",
    val gradingFee: String = "25",
    val shippingFee: String = "14",
    val rawMarketValue: String = "55",
    val targetSlabValue: String = "185",
    val fallthroughValue: String = "70",
    val hitProbabilityPct: Int = 75,
)

data class AiTriageState(
    val isLoading: Boolean = false,
    val result: ParallelTriageResult? = null,
    val errorMessage: String? = null,
)

data class SlabGaugeUiState(
    val activeTab: SlabGaugeTab = SlabGaugeTab.CALIPER,
    val bounds: CaliperBounds = CaliperBounds(),
    val selectedGuide: CaliperGuide = CaliperGuide.INNER_LEFT,
    val rubric: DefectRubric = DefectRubric(),
    val selectedPhotoUri: String? = null,
    val gradeResult: ProjectedGradeResult = DefectRubricEngine.evaluate(CaliperBounds(), DefectRubric()),
    val roiForm: RoiFormState = RoiFormState(),
    val roiResult: RoiResult = GradingRoiEngine.calculate(
        RoiInput(45.0, 25.0, 14.0, 55.0, 185.0, 70.0, 75),
    ),
    val cards: List<CardEntryEntity> = emptyList(),
    val roiLogs: List<RoiLogEntity> = emptyList(),
    val binderFilter: BinderFilter = BinderFilter.ALL,
    val searchQuery: String = "",
    val preferences: AppPreferencesState = AppPreferencesState(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val aiTriage: AiTriageState = AiTriageState(),
    val showSaveSheet: Boolean = false,
    val showAiSheet: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showCameraOverlay: Boolean = false,
    val pendingDeleteCard: CardEntryEntity? = null,
)

sealed interface UiOneShotEvent {
    data class ShowMessage(val text: String) : UiOneShotEvent
    data class ShareFile(val file: File, val mimeType: String, val subject: String) : UiOneShotEvent
}

private data class LocalWorkspaceState(
    val activeTab: SlabGaugeTab = SlabGaugeTab.CALIPER,
    val bounds: CaliperBounds = CaliperBounds(),
    val selectedGuide: CaliperGuide = CaliperGuide.INNER_LEFT,
    val rubric: DefectRubric = DefectRubric(),
    val selectedPhotoUri: String? = null,
    val roiForm: RoiFormState = RoiFormState(),
    val binderFilter: BinderFilter = BinderFilter.ALL,
    val searchQuery: String = "",
    val aiTriage: AiTriageState = AiTriageState(),
    val showSaveSheet: Boolean = false,
    val showAiSheet: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showCameraOverlay: Boolean = false,
    val pendingDeleteCard: CardEntryEntity? = null,
)

class SlabGaugeViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val app = application as SlabGaugeApplication
    private val dao = app.database.slabGaugeDao()
    private val preferences = app.preferences
    private val billing = app.billingRepository
    private val cloudSync = app.cloudSyncManager
    private val aiAnalyzer = app.aiAnalyzer

    private val workspaceFlow = MutableStateFlow(LocalWorkspaceState())
    private val eventsMutable = MutableSharedFlow<UiOneShotEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiOneShotEvent> = eventsMutable.asSharedFlow()

    val uiState: StateFlow<SlabGaugeUiState> = combine(
        workspaceFlow,
        dao.observeCards().onStart { emit(emptyList()) },
        dao.observeRoiLogs().onStart { emit(emptyList()) },
        preferences.stateFlow.onStart { emit(AppPreferencesState()) },
        billing.entitlementState,
        cloudSync.accountState,
    ) { arr ->
        val ws = arr[0] as LocalWorkspaceState

        @Suppress("UNCHECKED_CAST")
        val cards = arr[1] as List<CardEntryEntity>

        @Suppress("UNCHECKED_CAST")
        val roiLogs = arr[2] as List<RoiLogEntity>
        val prefs = arr[3] as AppPreferencesState
        val entitlement = arr[4] as EntitlementState
        val cloud = arr[5] as CloudAccountState

        val grade = DefectRubricEngine.evaluate(
            bounds = ws.bounds,
            rubric = ws.rubric,
            targetCompany = prefs.defaultCompany,
        )
        val roiInput = parseRoiForm(ws.roiForm)
        val roi = GradingRoiEngine.calculate(roiInput)

        SlabGaugeUiState(
            activeTab = ws.activeTab,
            bounds = ws.bounds,
            selectedGuide = ws.selectedGuide,
            rubric = ws.rubric,
            selectedPhotoUri = ws.selectedPhotoUri,
            gradeResult = grade,
            roiForm = ws.roiForm,
            roiResult = roi,
            cards = cards,
            roiLogs = roiLogs,
            binderFilter = ws.binderFilter,
            searchQuery = ws.searchQuery,
            preferences = prefs,
            entitlement = entitlement,
            cloudAccount = cloud,
            aiTriage = ws.aiTriage,
            showSaveSheet = ws.showSaveSheet,
            showAiSheet = ws.showAiSheet,
            showPaywallSheet = ws.showPaywallSheet,
            showCameraOverlay = ws.showCameraOverlay,
            pendingDeleteCard = ws.pendingDeleteCard,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SlabGaugeUiState(),
    )

    fun selectTab(tab: SlabGaugeTab) {
        workspaceFlow.update { it.copy(activeTab = tab) }
    }

    fun selectGuide(guide: CaliperGuide) {
        workspaceFlow.update { it.copy(selectedGuide = guide) }
    }

    fun updateGuidePosition(
        guide: CaliperGuide,
        position: Float,
    ) {
        workspaceFlow.update { state ->
            state.copy(
                selectedGuide = guide,
                bounds = CenteringCaliperEngine.updateGuide(state.bounds, guide, position),
            )
        }
    }

    fun nudgeSelectedGuide(delta: Float) {
        workspaceFlow.update { state ->
            state.copy(
                bounds = CenteringCaliperEngine.nudgeGuide(state.bounds, state.selectedGuide, delta),
            )
        }
    }

    fun updateTilt(degrees: Float) {
        workspaceFlow.update { state ->
            state.copy(
                bounds = CenteringCaliperEngine.sanitizeBounds(
                    state.bounds.copy(tiltDegrees = degrees),
                ),
            )
        }
    }

    fun applyPreset(preset: CaliperBounds) {
        workspaceFlow.update { it.copy(bounds = preset) }
    }

    fun cycleCornerSeverity(cornerIndex: Int) {
        workspaceFlow.update { state ->
            val r = state.rubric
            val next = { current: CornerSeverity ->
                val entries = CornerSeverity.entries
                entries[(current.ordinal + 1) % entries.size]
            }
            val updated = when (cornerIndex) {
                0 -> r.copy(topLeft = next(r.topLeft))
                1 -> r.copy(topRight = next(r.topRight))
                2 -> r.copy(bottomLeft = next(r.bottomLeft))
                3 -> r.copy(bottomRight = next(r.bottomRight))
                4 -> r.copy(surfaceWear = next(r.surfaceWear))
                else -> r.copy(edgeWear = next(r.edgeWear))
            }
            state.copy(rubric = updated)
        }
    }

    fun setSelectedPhotoUri(uriString: String?) {
        workspaceFlow.update {
            it.copy(
                selectedPhotoUri = uriString,
                showCameraOverlay = false,
                activeTab = SlabGaugeTab.CALIPER,
            )
        }
    }

    fun openCameraOverlay(open: Boolean) {
        workspaceFlow.update { it.copy(showCameraOverlay = open) }
    }

    fun openSaveSheet(open: Boolean) {
        workspaceFlow.update { it.copy(showSaveSheet = open) }
    }

    fun openPaywallSheet(open: Boolean) {
        workspaceFlow.update { it.copy(showPaywallSheet = open) }
    }

    fun openAiTriageOrPaywall() {
        val isPro = uiState.value.entitlement.isPro
        if (isPro) {
            workspaceFlow.update { it.copy(showAiSheet = true) }
        } else {
            workspaceFlow.update { it.copy(showPaywallSheet = true) }
        }
    }

    fun closeAiSheet() {
        workspaceFlow.update { it.copy(showAiSheet = false) }
    }

    fun runAiParallelTriage(notes: String) {
        val current = uiState.value
        workspaceFlow.update {
            it.copy(aiTriage = AiTriageState(isLoading = true, result = null, errorMessage = null))
        }
        viewModelScope.launch {
            val res = runCatching {
                aiAnalyzer.analyzeCard(
                    photoUriString = current.selectedPhotoUri,
                    userNotes = notes,
                    gradeResult = current.gradeResult,
                )
            }
            workspaceFlow.update { ws ->
                res.fold(
                    onSuccess = { result ->
                        ws.copy(aiTriage = AiTriageState(isLoading = false, result = result))
                    },
                    onFailure = { err ->
                        ws.copy(
                            aiTriage = AiTriageState(
                                isLoading = false,
                                errorMessage = err.localizedMessage ?: "Analysis failed",
                            ),
                        )
                    },
                )
            }
        }
    }

    fun saveCardToBinder(
        cardName: String,
        setAndParallel: String,
        binderName: String,
        targetCompany: GradingCompany,
        declaredValueUsd: Double,
        queuedForSubmission: Boolean,
    ) {
        val current = uiState.value
        val m = current.gradeResult.centeringMetrics
        val aiSummary = current.aiTriage.result?.let {
            "${it.detectedEdition} | ${it.defectPreScreen}"
        }.orEmpty()
        workspaceFlow.update { it.copy(showSaveSheet = false) }
        viewModelScope.launch(Dispatchers.IO) {
            val entity = CardEntryEntity(
                cardName = cardName.trim(),
                setAndParallel = setAndParallel.trim(),
                binderName = binderName.trim().ifBlank { "Main Binder" },
                targetCompany = targetCompany.name,
                leftPct = m.leftPct,
                rightPct = m.rightPct,
                topPct = m.topPct,
                bottomPct = m.bottomPct,
                projectedGrade = current.gradeResult.projectedOverallGrade,
                cornersSubgrade = current.gradeResult.cornersSubgrade,
                surfaceSubgrade = current.gradeResult.surfaceSubgrade,
                edgesSubgrade = current.gradeResult.edgesSubgrade,
                declaredValueUsd = declaredValueUsd.coerceAtLeast(0.0),
                queuedForSubmission = queuedForSubmission,
                notes = "",
                aiTriageSummary = aiSummary,
                photoUri = current.selectedPhotoUri,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertCard(entity)
            eventsMutable.tryEmit(UiOneShotEvent.ShowMessage("Saved $cardName"))
            launch(Dispatchers.IO) {
                SlabGaugeWidgetUpdater.refreshAll(app)
            }
        }
    }

    fun toggleCardQueued(
        cardId: Long,
        queued: Boolean,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateCardQueued(cardId, queued, System.currentTimeMillis())
            SlabGaugeWidgetUpdater.refreshAll(app)
        }
    }

    fun requestDeleteCard(card: CardEntryEntity?) {
        workspaceFlow.update { it.copy(pendingDeleteCard = card) }
    }

    fun confirmDeleteCard() {
        val target = workspaceFlow.value.pendingDeleteCard ?: return
        workspaceFlow.update { it.copy(pendingDeleteCard = null) }
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteCardById(target.id)
            SlabGaugeWidgetUpdater.refreshAll(app)
        }
    }

    fun updateRoiForm(transform: (RoiFormState) -> RoiFormState) {
        workspaceFlow.update { it.copy(roiForm = transform(it.roiForm)) }
    }

    fun syncRoiProbabilityFromCaliper() {
        val prob = uiState.value.gradeResult.gemTenProbabilityPct
        workspaceFlow.update { it.copy(roiForm = it.roiForm.copy(hitProbabilityPct = prob)) }
    }

    fun saveRoiScenario() {
        val current = uiState.value
        val input = parseRoiForm(current.roiForm)
        val result = current.roiResult
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertRoiLog(
                RoiLogEntity(
                    label = current.roiForm.label.trim().ifBlank { "Grading Scenario" },
                    rawCost = input.rawCost,
                    gradingFee = input.gradingFee,
                    shippingFee = input.shippingAndInsurance,
                    rawMarketValue = input.rawMarketValue,
                    targetSlabValue = input.targetSlabValue,
                    fallthroughValue = input.fallthroughValue,
                    hitProbabilityPct = input.hitProbabilityPct,
                    expectedNetProfit = result.expectedNetProfit,
                    roiPct = result.roiPct,
                    verdict = result.verdict.name,
                    updatedAtEpochMs = System.currentTimeMillis(),
                ),
            )
            eventsMutable.tryEmit(UiOneShotEvent.ShowMessage("ROI scenario logged"))
        }
    }

    fun deleteRoiLog(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteRoiLogById(id)
        }
    }

    fun updateBinderFilter(filter: BinderFilter) {
        workspaceFlow.update { it.copy(binderFilter = filter) }
    }

    fun updateSearchQuery(query: String) {
        workspaceFlow.update { it.copy(searchQuery = query) }
    }

    fun exportCsv() {
        val cards = uiState.value.cards
        viewModelScope.launch(Dispatchers.IO) {
            val rows = cards.map { c ->
                val company = runCatching { GradingCompany.valueOf(c.targetCompany) }
                    .getOrDefault(GradingCompany.PSA)
                BinderExportRow(
                    id = c.id,
                    cardName = c.cardName,
                    setAndParallel = c.setAndParallel,
                    binderName = c.binderName,
                    targetCompany = company,
                    leftPct = c.leftPct,
                    rightPct = c.rightPct,
                    topPct = c.topPct,
                    bottomPct = c.bottomPct,
                    projectedGrade = c.projectedGrade,
                    declaredValue = c.declaredValueUsd,
                    queuedForSubmission = c.queuedForSubmission,
                    notes = c.aiTriageSummary.ifBlank { c.notes },
                )
            }
            val csv = CsvAndImportSanitizer.exportRowsToCsv(rows)
            val exportsDir = File(app.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportsDir, "slabgauge-binder-export.csv")
            outFile.writeText(csv)
            eventsMutable.tryEmit(
                UiOneShotEvent.ShareFile(
                    file = outFile,
                    mimeType = "text/csv",
                    subject = "SlabGauge Binder Export",
                ),
            )
        }
    }

    fun importCsvFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                val bytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Unable to read selected file.")
                val imported = CsvAndImportSanitizer.parseImportedCsv(bytes)
                val now = System.currentTimeMillis()
                val entities = imported.map { row ->
                    CardEntryEntity(
                        cardName = row.cardName,
                        setAndParallel = row.setAndParallel,
                        binderName = row.binderName,
                        targetCompany = row.targetCompany.name,
                        leftPct = row.leftPct,
                        rightPct = row.rightPct,
                        topPct = row.topPct,
                        bottomPct = row.bottomPct,
                        projectedGrade = row.projectedGrade,
                        cornersSubgrade = row.projectedGrade,
                        surfaceSubgrade = row.projectedGrade,
                        edgesSubgrade = row.projectedGrade,
                        declaredValueUsd = row.declaredValue,
                        queuedForSubmission = row.queuedForSubmission,
                        notes = row.notes,
                        aiTriageSummary = "",
                        photoUri = null,
                        updatedAtEpochMs = now,
                    )
                }
                if (entities.isNotEmpty()) {
                    dao.upsertCards(entities)
                    SlabGaugeWidgetUpdater.refreshAll(app)
                }
                entities.size
            }
            result.fold(
                onSuccess = { count ->
                    eventsMutable.tryEmit(UiOneShotEvent.ShowMessage("Imported $count cards"))
                },
                onFailure = { err ->
                    eventsMutable.tryEmit(
                        UiOneShotEvent.ShowMessage(err.localizedMessage ?: "CSV import failed"),
                    )
                },
            )
        }
    }

    fun exportSubmissionPdfOrPaywall() {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            openPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val file = SubmissionPdfGenerator.generateManifestPdf(app, state.cards)
            eventsMutable.tryEmit(
                UiOneShotEvent.ShareFile(
                    file = file,
                    mimeType = "application/pdf",
                    subject = "SlabGauge Pre-Submission Manifest",
                ),
            )
        }
    }

    fun cloudSyncOrPaywall() {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            openPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val res = cloudSync.syncBindersNow()
            withContext(Dispatchers.IO) {
                SlabGaugeWidgetUpdater.refreshAll(app)
            }
            res.fold(
                onSuccess = { count ->
                    eventsMutable.tryEmit(UiOneShotEvent.ShowMessage("Synced $count cards to cloud"))
                },
                onFailure = { err ->
                    eventsMutable.tryEmit(
                        UiOneShotEvent.ShowMessage(err.localizedMessage ?: "Sign in to sync binders"),
                    )
                },
            )
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferences.setDynamicColor(enabled) }
    }

    fun setDefaultCompany(company: GradingCompany) {
        viewModelScope.launch { preferences.setDefaultCompany(company) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        billing.setDebugProPreview(enabled)
    }

    fun launchBillingPurchase(
        activity: Activity,
        plan: ProPlanProduct,
    ) {
        billing.launchPurchaseFlow(activity, plan)
    }

    fun restorePurchases() {
        billing.restorePurchases()
        eventsMutable.tryEmit(UiOneShotEvent.ShowMessage("Checking Google Play purchases…"))
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val res = cloudSync.signInWithGoogle(activity)
            res.onFailure { err ->
                eventsMutable.tryEmit(
                    UiOneShotEvent.ShowMessage(err.localizedMessage ?: "Google Sign-In unavailable"),
                )
            }
        }
    }

    fun signOutGoogle() {
        cloudSync.signOut()
    }

    private fun parseRoiForm(form: RoiFormState): RoiInput = RoiInput(
        rawCost = form.rawCost.toDoubleOrNull() ?: 0.0,
        gradingFee = form.gradingFee.toDoubleOrNull() ?: 0.0,
        shippingAndInsurance = form.shippingFee.toDoubleOrNull() ?: 0.0,
        rawMarketValue = form.rawMarketValue.toDoubleOrNull() ?: 0.0,
        targetSlabValue = form.targetSlabValue.toDoubleOrNull() ?: 0.0,
        fallthroughValue = form.fallthroughValue.toDoubleOrNull() ?: 0.0,
        hitProbabilityPct = form.hitProbabilityPct,
    )
}
