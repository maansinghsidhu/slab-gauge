package com.northfield.slabgauge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.slabgauge.R
import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.CaliperGuide
import com.northfield.slabgauge.domain.model.CornerSeverity
import com.northfield.slabgauge.domain.model.RubricFlagType
import com.northfield.slabgauge.ui.SlabGaugeUiState
import com.northfield.slabgauge.ui.components.LaserCenteringCanvas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaliperScreen(
    state: SlabGaugeUiState,
    onSelectGuide: (CaliperGuide) -> Unit,
    onDragGuide: (CaliperGuide, Float) -> Unit,
    onNudgeGuide: (Float) -> Unit,
    onTiltChange: (Float) -> Unit,
    onApplyPreset: (CaliperBounds) -> Unit,
    onCycleRubric: (Int) -> Unit,
    onPickPhoto: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSaveSheet: () -> Unit,
    onOpenAiTriage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Custom Swiss top bar with statusBarsPadding()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.caliper_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.caliper_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                color = if (state.entitlement.isPro) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = stringResource(
                        if (state.entitlement.isPro) R.string.pro_badge else R.string.free_badge,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.entitlement.isPro) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Photo / Camera / Reset bar
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onPickPhoto,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_pick_photo"),
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.caliper_btn_photo))
            }
            OutlinedButton(
                onClick = onOpenCamera,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_open_camera"),
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.caliper_btn_camera))
            }
            OutlinedButton(
                onClick = { onApplyPreset(CaliperBounds.CENTERED_PRESET) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_reset_caliper"),
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.caliper_btn_reset))
            }
        }

        // Interactive 4-Axis Laser Alignment Canvas + 4-Corner Loupe
        LaserCenteringCanvas(
            bounds = state.bounds,
            selectedGuide = state.selectedGuide,
            metrics = state.gradeResult.centeringMetrics,
            photoUriString = state.selectedPhotoUri,
            onSelectGuide = onSelectGuide,
            onDragGuide = onDragGuide,
        )

        // Sub-pixel Nudge D-Pad + Guide Selector + Calibration Presets
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.caliper_guide_selector),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(
                            R.string.caliper_worst_axis,
                            state.gradeResult.centeringMetrics.worstAxisPct,
                            100.0 - state.gradeResult.centeringMetrics.worstAxisPct,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("badge_worst_axis"),
                    )
                }

                // Horizontally scrollable guide chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CaliperGuide.entries.forEach { guide ->
                        FilterChip(
                            selected = state.selectedGuide == guide,
                            onClick = { onSelectGuide(guide) },
                            label = { Text(stringResource(guideLabelRes(guide))) },
                            modifier = Modifier.testTag("chip_guide_${guide.name.lowercase()}"),
                        )
                    }
                }

                // Sub-pixel Nudge D-Pad + Presets
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val leftDesc = stringResource(R.string.nudge_left)
                        val rightDesc = stringResource(R.string.nudge_right)
                        val upDesc = stringResource(R.string.nudge_up)
                        val downDesc = stringResource(R.string.nudge_down)
                        NudgeIconButton(
                            icon = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = leftDesc) },
                            tag = "btn_nudge_left",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNudgeGuide(-0.002f)
                            },
                        )
                        NudgeIconButton(
                            icon = {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = rightDesc,
                                )
                            },
                            tag = "btn_nudge_right",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNudgeGuide(0.002f)
                            },
                        )
                        NudgeIconButton(
                            icon = { Icon(Icons.Default.KeyboardArrowUp, contentDescription = upDesc) },
                            tag = "btn_nudge_up",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNudgeGuide(-0.002f)
                            },
                        )
                        NudgeIconButton(
                            icon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = downDesc) },
                            tag = "btn_nudge_down",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNudgeGuide(0.002f)
                            },
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = { onApplyPreset(CaliperBounds.BORDERLINE_PRESET) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_preset_borderline"),
                        ) {
                            Text(
                                text = stringResource(R.string.preset_borderline),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        FilledTonalButton(
                            onClick = { onApplyPreset(CaliperBounds.OFFCENTER_PRESET) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_preset_offcenter"),
                        ) {
                            Text(
                                text = stringResource(R.string.preset_offcenter),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                // Tilt correction slider
                Column {
                    Text(
                        text = stringResource(R.string.caliper_tilt_label, state.bounds.tiltDegrees),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = state.bounds.tiltDegrees,
                        onValueChange = onTiltChange,
                        valueRange = -5.0f..5.0f,
                        modifier = Modifier.testTag("slider_tilt"),
                    )
                }
            }
        }

        // Deterministic PSA / BGS / CGC / SGC Tolerance Strip
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.grade_ceiling_header),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = if (state.gradeResult.projectedOverallGrade >= 9.5) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        val gradeLabel = stringResource(R.string.projected_grade_label)
                        Text(
                            text = "$gradeLabel: ${"%.1f".format(state.gradeResult.projectedOverallGrade)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.gradeResult.projectedOverallGrade >= 9.5) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("projected_grade_badge"),
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.gradeResult.centeringMetrics.verdicts.forEach { verdict ->
                        Surface(
                            color = if (verdict.passesGemTen) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("verdict_${verdict.company.name.lowercase()}"),
                        ) {
                            Text(
                                text = verdict.tierLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (verdict.passesGemTen) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(
                        when (state.gradeResult.flagType) {
                            RubricFlagType.CLEAN_GEM_CONTENDER -> R.string.rubric_flag_ok
                            RubricFlagType.CENTERING_CAPPED -> R.string.rubric_flag_centering
                            RubricFlagType.DEFECT_CAPPED -> R.string.rubric_flag_defect
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 4-Corner & Surface Defect Rubric
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.corner_rubric_header),
                    style = MaterialTheme.typography.titleSmall,
                )
                val rubricItems = listOf(
                    Triple(0, R.string.corner_tl, state.rubric.topLeft),
                    Triple(1, R.string.corner_tr, state.rubric.topRight),
                    Triple(2, R.string.corner_bl, state.rubric.bottomLeft),
                    Triple(3, R.string.corner_br, state.rubric.bottomRight),
                    Triple(4, R.string.surface_wear_label, state.rubric.surfaceWear),
                    Triple(5, R.string.edge_wear_label, state.rubric.edgeWear),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rubricItems.forEach { (idx, labelRes, severity) ->
                        FilterChip(
                            selected = severity != CornerSeverity.SHARP,
                            onClick = { onCycleRubric(idx) },
                            label = {
                                Text("${stringResource(labelRes)}: ${stringResource(severityLabelRes(severity))}")
                            },
                            modifier = Modifier.testTag("chip_rubric_$idx"),
                        )
                    }
                }
            }
        }

        // Primary Actions: AI Triage (Pro) + Save to Binder (Free)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onOpenAiTriage,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("btn_ai_triage"),
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.caliper_btn_ai_triage))
            }
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenSaveSheet()
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("btn_open_save_sheet"),
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.caliper_btn_save))
            }
        }
    }
}

@Composable
private fun NudgeIconButton(
    icon: @Composable () -> Unit,
    tag: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(),
        modifier = Modifier
            .size(48.dp)
            .testTag(tag),
        content = icon,
    )
}

private fun guideLabelRes(guide: CaliperGuide): Int = when (guide) {
    CaliperGuide.OUTER_LEFT -> R.string.guide_outer_left
    CaliperGuide.OUTER_RIGHT -> R.string.guide_outer_right
    CaliperGuide.OUTER_TOP -> R.string.guide_outer_top
    CaliperGuide.OUTER_BOTTOM -> R.string.guide_outer_bottom
    CaliperGuide.INNER_LEFT -> R.string.guide_inner_left
    CaliperGuide.INNER_RIGHT -> R.string.guide_inner_right
    CaliperGuide.INNER_TOP -> R.string.guide_inner_top
    CaliperGuide.INNER_BOTTOM -> R.string.guide_inner_bottom
}

private fun severityLabelRes(severity: CornerSeverity): Int = when (severity) {
    CornerSeverity.SHARP -> R.string.severity_sharp
    CornerSeverity.MICRO -> R.string.severity_micro
    CornerSeverity.NICK -> R.string.severity_nick
    CornerSeverity.DING -> R.string.severity_ding
}
