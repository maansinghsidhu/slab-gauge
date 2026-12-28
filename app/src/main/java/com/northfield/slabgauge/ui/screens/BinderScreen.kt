package com.northfield.slabgauge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.slabgauge.R
import com.northfield.slabgauge.data.local.CardEntryEntity
import com.northfield.slabgauge.ui.BinderFilter
import com.northfield.slabgauge.ui.SlabGaugeUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BinderScreen(
    state: SlabGaugeUiState,
    onFilterChange: (BinderFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleQueued: (Long, Boolean) -> Unit,
    onRequestDelete: (CardEntryEntity) -> Unit,
    onExportCsv: () -> Unit,
    onImportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onCloudSync: () -> Unit,
    onOpenCaliper: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredCards = state.cards.filter { card ->
        val matchesFilter = when (state.binderFilter) {
            BinderFilter.ALL -> true
            BinderFilter.QUEUED -> card.queuedForSubmission
            BinderFilter.GEM_TEN -> card.projectedGrade >= 9.5
        }
        val q = state.searchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            card.cardName.contains(q, ignoreCase = true) ||
            card.setAndParallel.contains(q, ignoreCase = true) ||
            card.binderName.contains(q, ignoreCase = true)
        matchesFilter && matchesQuery
    }

    val totalQueued = state.cards.count { it.queuedForSubmission }
    val totalValue = state.cards.sumOf { it.declaredValueUsd }
    val gemCount = state.cards.count { it.projectedGrade >= 9.5 }
    val hitRatePct = if (state.cards.isEmpty()) 0 else (gemCount * 100) / state.cards.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(modifier = Modifier.statusBarsPadding()) {
                Text(
                    text = stringResource(R.string.binder_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.binder_summary_cards, state.cards.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.binder_summary_queued, totalQueued),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.binder_summary_value, "$${"%.0f".format(totalValue)}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.binder_search_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_binder_search"),
            )
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = state.binderFilter == BinderFilter.ALL,
                    onClick = { onFilterChange(BinderFilter.ALL) },
                    label = { Text(stringResource(R.string.binder_filter_all)) },
                    modifier = Modifier.testTag("filter_binder_all"),
                )
                FilterChip(
                    selected = state.binderFilter == BinderFilter.QUEUED,
                    onClick = { onFilterChange(BinderFilter.QUEUED) },
                    label = { Text(stringResource(R.string.binder_filter_queued)) },
                    modifier = Modifier.testTag("filter_binder_queued"),
                )
                FilterChip(
                    selected = state.binderFilter == BinderFilter.GEM_TEN,
                    onClick = { onFilterChange(BinderFilter.GEM_TEN) },
                    label = { Text(stringResource(R.string.binder_filter_gem)) },
                    modifier = Modifier.testTag("filter_binder_gem"),
                )
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_csv"),
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.binder_export_csv))
                }
                OutlinedButton(
                    onClick = onImportCsv,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_import_csv"),
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.binder_import_csv))
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_pdf"),
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.binder_export_pdf))
                }
                OutlinedButton(
                    onClick = onCloudSync,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_cloud_sync"),
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.binder_cloud_sync))
                }
            }
        }

        if (state.entitlement.isPro && state.cards.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(R.string.binder_analytics_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        val binderCount = state.cards.map { it.binderName }.distinct().size
                        Text(
                            text = "Gem-10 Hit Rate: $hitRatePct% ($gemCount/${state.cards.size}) · " +
                                "Binders: $binderCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        if (filteredCards.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("binder_empty_state"),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.binder_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.binder_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onOpenCaliper,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_empty_open_caliper"),
                        ) {
                            Text(stringResource(R.string.binder_empty_cta))
                        }
                    }
                }
            }
        } else {
            items(filteredCards, key = { it.id }) { card ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("binder_card_${card.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.cardName,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "${card.setAndParallel.ifBlank { card.binderName }} · ${card.targetCompany}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                color = if (card.projectedGrade >= 9.5) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "${card.targetCompany} ${"%.1f".format(card.projectedGrade)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val lrStr = "${"%.1f".format(card.leftPct)}:${"%.1f".format(card.rightPct)}"
                            val tbStr = "${"%.1f".format(card.topPct)}:${"%.1f".format(card.bottomPct)}"
                            val valStr = "$${"%.0f".format(card.declaredValueUsd)}"
                            Text(
                                text = "L/R $lrStr · T/B $tbStr · $valStr",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.binder_toggle_queue),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(end = 4.dp),
                                )
                                Switch(
                                    checked = card.queuedForSubmission,
                                    onCheckedChange = { onToggleQueued(card.id, it) },
                                    modifier = Modifier.testTag("switch_queue_${card.id}"),
                                )
                                IconButton(
                                    onClick = { onRequestDelete(card) },
                                    modifier = Modifier.testTag("btn_delete_card_${card.id}"),
                                ) {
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
    }
}
