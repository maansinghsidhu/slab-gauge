package com.northfield.slabgauge.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.slabgauge.R
import com.northfield.slabgauge.billing.EntitlementState
import com.northfield.slabgauge.billing.ProPlanProduct
import com.northfield.slabgauge.data.local.CardEntryEntity
import com.northfield.slabgauge.domain.model.GradingCompany
import com.northfield.slabgauge.ui.AiTriageState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun SaveCardBottomSheet(
    defaultCompany: GradingCompany,
    onDismiss: () -> Unit,
    onSave: (String, String, String, GradingCompany, Double, Boolean) -> Unit,
) {
    var cardName by rememberSaveable { mutableStateOf("") }
    var setAndParallel by rememberSaveable { mutableStateOf("") }
    var binderName by rememberSaveable { mutableStateOf("Main Binder") }
    var targetCompany by rememberSaveable { mutableStateOf(defaultCompany) }
    var declaredValue by rememberSaveable { mutableStateOf("150") }
    var queued by rememberSaveable { mutableStateOf(true) }
    var showNameError by rememberSaveable { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.save_sheet_title),
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = cardName,
                onValueChange = {
                    cardName = it
                    showNameError = false
                },
                label = { Text(stringResource(R.string.field_card_name)) },
                isError = showNameError,
                supportingText = if (showNameError) {
                    { Text(stringResource(R.string.error_card_name_required)) }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_save_card_name"),
            )

            OutlinedTextField(
                value = setAndParallel,
                onValueChange = { setAndParallel = it },
                label = { Text(stringResource(R.string.field_set_parallel)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_save_set_parallel"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = binderName,
                    onValueChange = { binderName = it },
                    label = { Text(stringResource(R.string.field_binder_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_save_binder_name"),
                )
                OutlinedTextField(
                    value = declaredValue,
                    onValueChange = { raw -> declaredValue = raw.filter { it.isDigit() || it == '.' } },
                    label = { Text(stringResource(R.string.field_declared_value)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_save_declared_value"),
                )
            }

            Text(
                text = stringResource(R.string.field_target_company),
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GradingCompany.entries.forEach { company ->
                    FilterChip(
                        selected = targetCompany == company,
                        onClick = { targetCompany = company },
                        label = { Text(company.displayName) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.field_queue_for_submission),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Switch(
                    checked = queued,
                    onCheckedChange = { queued = it },
                    modifier = Modifier.testTag("switch_save_queued"),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_cancel"),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        if (cardName.isBlank()) {
                            showNameError = true
                        } else {
                            onSave(
                                cardName,
                                setAndParallel,
                                binderName,
                                targetCompany,
                                declaredValue.toDoubleOrNull() ?: 0.0,
                                queued,
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_confirm"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiParallelTriageSheet(
    aiState: AiTriageState,
    onRunAnalysis: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var notes by rememberSaveable { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_sheet_title),
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text(stringResource(R.string.ai_notes_hint)) },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_notes"),
            )

            Button(
                onClick = { onRunAnalysis(notes) },
                enabled = !aiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_run_ai_analysis"),
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.ai_btn_run))
            }

            if (aiState.isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(stringResource(R.string.ai_loading))
                }
            }

            aiState.errorMessage?.takeIf { it.isNotBlank() }?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            aiState.result?.let { result ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_result_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (result.isLiveAi) R.string.ai_live_badge else R.string.ai_offline_badge,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.ai_result_edition),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(result.detectedEdition, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = stringResource(R.string.ai_result_risks),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(result.defectPreScreen, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = stringResource(R.string.ai_result_recommendation),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(result.recommendation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(Modifier.size(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    entitlement: EntitlementState,
    onSelectPlan: (ProPlanProduct) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedPlan by rememberSaveable { mutableStateOf(ProPlanProduct.YEARLY) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val features = listOf(
                R.string.paywall_feat_ai,
                R.string.paywall_feat_pdf,
                R.string.paywall_feat_sync,
                R.string.paywall_feat_analytics,
            )
            features.forEach { featRes ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(stringResource(featRes), style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (entitlement.isPendingPurchase) {
                Text(
                    text = stringResource(R.string.paywall_pending),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (entitlement.isPro) {
                Text(
                    text = stringResource(R.string.paywall_unlocked),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            entitlement.statusMessage?.takeIf { it.isNotBlank() }?.let { status ->
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            entitlement.offers.forEach { offer ->
                val isSelected = selectedPlan == offer.plan
                val titleRes = when (offer.plan) {
                    ProPlanProduct.YEARLY -> R.string.plan_yearly_title
                    ProPlanProduct.MONTHLY -> R.string.plan_monthly_title
                    ProPlanProduct.LIFETIME -> R.string.plan_lifetime_title
                }
                val cadenceRes = when (offer.plan) {
                    ProPlanProduct.YEARLY -> R.string.plan_yearly_price
                    ProPlanProduct.MONTHLY -> R.string.plan_monthly_price
                    ProPlanProduct.LIFETIME -> R.string.plan_lifetime_price
                }
                Card(
                    onClick = { selectedPlan = offer.plan },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_card_${offer.plan.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = stringResource(titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                            Text(
                                text = stringResource(cadenceRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            if (offer.plan == ProPlanProduct.YEARLY) {
                                Text(
                                    text = stringResource(R.string.plan_yearly_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                )
                            }
                        }
                        Text(
                            text = offer.formattedPrice,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }
            }

            val selectedPrice = entitlement.offers.firstOrNull { it.plan == selectedPlan }
                ?.formattedPrice ?: selectedPlan.fallbackPrice
            Button(
                onClick = { onSelectPlan(selectedPlan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("btn_paywall_subscribe"),
            ) {
                Text(stringResource(R.string.paywall_cta_subscribe, selectedPrice))
            }

            TextButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_paywall_restore"),
            ) {
                Text(stringResource(R.string.paywall_restore))
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeleteCardConfirmDialog(
    card: CardEntryEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.binder_delete_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Text(
                text = stringResource(R.string.binder_delete_body, card.cardName),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_delete_card"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_cancel_delete_card"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
