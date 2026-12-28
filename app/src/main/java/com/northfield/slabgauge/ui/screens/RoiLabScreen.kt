package com.northfield.slabgauge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.slabgauge.R
import com.northfield.slabgauge.domain.model.RoiVerdict
import com.northfield.slabgauge.ui.RoiFormState
import com.northfield.slabgauge.ui.SlabGaugeUiState
import kotlin.math.roundToInt

@Composable
fun RoiLabScreen(
    state: SlabGaugeUiState,
    onUpdateForm: ((RoiFormState) -> RoiFormState) -> Unit,
    onSyncProbabilityFromCaliper: () -> Unit,
    onSaveScenario: () -> Unit,
    onDeleteLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    val roi = state.roiResult

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Text(
                text = stringResource(R.string.roi_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.roi_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Live Verdict & Tabular Metrics Card
        val verdictColor = when (roi.verdict) {
            RoiVerdict.SUBMIT -> MaterialTheme.colorScheme.tertiaryContainer
            RoiVerdict.BORDERLINE -> MaterialTheme.colorScheme.primaryContainer
            RoiVerdict.HOLD_RAW -> MaterialTheme.colorScheme.secondaryContainer
        }
        val verdictTextColor = when (roi.verdict) {
            RoiVerdict.SUBMIT -> MaterialTheme.colorScheme.onTertiaryContainer
            RoiVerdict.BORDERLINE -> MaterialTheme.colorScheme.onPrimaryContainer
            RoiVerdict.HOLD_RAW -> MaterialTheme.colorScheme.onSecondaryContainer
        }
        val verdictRes = when (roi.verdict) {
            RoiVerdict.SUBMIT -> R.string.roi_verdict_submit
            RoiVerdict.BORDERLINE -> R.string.roi_verdict_borderline
            RoiVerdict.HOLD_RAW -> R.string.roi_verdict_hold
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = verdictColor,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("roi_verdict_banner"),
                ) {
                    Text(
                        text = stringResource(verdictRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = verdictTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RoiMetricTile(
                        label = stringResource(R.string.roi_total_basis),
                        value = "$${"%.2f".format(roi.totalBasis)}",
                        tag = "roi_total_basis",
                        modifier = Modifier.weight(1f),
                    )
                    RoiMetricTile(
                        label = stringResource(R.string.roi_expected_value),
                        value = "$${"%.2f".format(roi.expectedSlabValue)}",
                        tag = "roi_expected_value",
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val profitPrefix = if (roi.expectedNetProfit >= 0) "+" else ""
                    val profitVal = "$profitPrefix$${"%.2f".format(roi.expectedNetProfit)}"
                    val roiVal = "(${"%.1f".format(roi.roiPct)}%)"
                    RoiMetricTile(
                        label = stringResource(R.string.roi_net_profit),
                        value = "$profitVal $roiVal",
                        tag = "roi_net_profit",
                        modifier = Modifier.weight(1f),
                    )
                    RoiMetricTile(
                        label = stringResource(R.string.roi_breakeven_target),
                        value = "$${"%.2f".format(roi.breakevenTargetValue)}",
                        tag = "roi_breakeven",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Inputs
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(
                        value = state.roiForm.rawCost,
                        label = stringResource(R.string.roi_raw_cost),
                        tag = "input_raw_cost",
                        onValueChange = { v -> onUpdateForm { it.copy(rawCost = v) } },
                        modifier = Modifier.weight(1f),
                    )
                    NumericField(
                        value = state.roiForm.gradingFee,
                        label = stringResource(R.string.roi_grading_fee),
                        tag = "input_grading_fee",
                        onValueChange = { v -> onUpdateForm { it.copy(gradingFee = v) } },
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(
                        value = state.roiForm.shippingFee,
                        label = stringResource(R.string.roi_shipping_fee),
                        tag = "input_shipping_fee",
                        onValueChange = { v -> onUpdateForm { it.copy(shippingFee = v) } },
                        modifier = Modifier.weight(1f),
                    )
                    NumericField(
                        value = state.roiForm.rawMarketValue,
                        label = stringResource(R.string.roi_raw_market),
                        tag = "input_raw_market",
                        onValueChange = { v -> onUpdateForm { it.copy(rawMarketValue = v) } },
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(
                        value = state.roiForm.targetSlabValue,
                        label = stringResource(R.string.roi_target_slab),
                        tag = "input_target_slab",
                        onValueChange = { v -> onUpdateForm { it.copy(targetSlabValue = v) } },
                        modifier = Modifier.weight(1f),
                    )
                    NumericField(
                        value = state.roiForm.fallthroughValue,
                        label = stringResource(R.string.roi_fallthrough_slab),
                        tag = "input_fallthrough_slab",
                        onValueChange = { v -> onUpdateForm { it.copy(fallthroughValue = v) } },
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.roi_success_prob, state.roiForm.hitProbabilityPct),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f),
                    )
                    FilledTonalButton(
                        onClick = onSyncProbabilityFromCaliper,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_caliper_prob"),
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(
                            stringResource(
                                R.string.roi_sync_from_caliper,
                                state.gradeResult.projectedOverallGrade,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                Slider(
                    value = state.roiForm.hitProbabilityPct.toFloat(),
                    onValueChange = { v -> onUpdateForm { it.copy(hitProbabilityPct = v.roundToInt()) } },
                    valueRange = 5f..95f,
                    modifier = Modifier.testTag("slider_hit_prob"),
                )

                Button(
                    onClick = onSaveScenario,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_save_roi_log"),
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.roi_btn_save_log))
                }
            }
        }

        // Saved ROI Scenarios
        Text(
            text = stringResource(R.string.roi_recent_logs),
            style = MaterialTheme.typography.titleMedium,
        )
        if (state.roiLogs.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.roi_empty_logs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        } else {
            state.roiLogs.forEach { log ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("roi_log_item_${log.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${log.verdict} · ${log.hitProbabilityPct}% Hit",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            val profitStr = "$${"%.2f".format(log.expectedNetProfit)}"
                            val pctStr = "${"%.1f".format(log.roiPct)}%"
                            val targetStr = "$${"%.0f".format(log.targetSlabValue)}"
                            Text(
                                text = "Profit $profitStr ($pctStr) · Target $targetStr",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onDeleteLog(log.id) }) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoiMetricTile(
    label: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.testTag(tag),
            )
        }
    }
}

@Composable
private fun NumericField(
    value: String,
    label: String,
    tag: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            onValueChange(filtered)
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.labelLarge,
        modifier = modifier.testTag(tag),
    )
}
