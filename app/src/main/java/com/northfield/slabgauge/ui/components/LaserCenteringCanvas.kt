package com.northfield.slabgauge.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.slabgauge.R
import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.CaliperGuide
import com.northfield.slabgauge.domain.model.CenteringMetrics
import java.io.ByteArrayInputStream
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LaserCenteringCanvas(
    bounds: CaliperBounds,
    selectedGuide: CaliperGuide,
    metrics: CenteringMetrics,
    photoUriString: String?,
    onSelectGuide: (CaliperGuide) -> Unit,
    onDragGuide: (CaliperGuide, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val labelTextColor = MaterialTheme.colorScheme.onSurface

    var loadedBitmap by remember(photoUriString) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(photoUriString) {
        loadedBitmap = if (photoUriString.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                loadImageBitmap(context.contentResolver, photoUriString)
            }
        }
    }

    var activeDragGuide by remember { mutableStateOf<CaliperGuide?>(null) }
    var lastHapticStep by remember { mutableStateOf(-1) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(surfaceColor)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
        ) {
            val canvasDesc = stringResource(
                R.string.caliper_ratio_lr,
                metrics.leftPct,
                metrics.rightPct,
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("caliper_canvas")
                    .semantics { contentDescription = canvasDesc }
                    .pointerInput(bounds) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val nx = startOffset.x / w
                                val ny = startOffset.y / h
                                val picked = findClosestGuide(bounds, nx, ny)
                                activeDragGuide = picked
                                onSelectGuide(picked)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onDragEnd = { activeDragGuide = null },
                            onDragCancel = { activeDragGuide = null },
                            onDrag = { change, _ ->
                                change.consume()
                                val guide = activeDragGuide ?: selectedGuide
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val targetPos = if (guide.isHorizontalEdge) {
                                    (change.position.x / w).coerceIn(0.02f, 0.98f)
                                } else {
                                    (change.position.y / h).coerceIn(0.02f, 0.98f)
                                }
                                onDragGuide(guide, targetPos)
                                val step = (targetPos * 200f).roundToInt()
                                if (step != lastHapticStep) {
                                    lastHapticStep = step
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                        )
                    },
            ) {
                val w = size.width
                val h = size.height

                // Precision millimeter-style calibration grid
                val cols = 16
                val rows = 16
                for (i in 1 until cols) {
                    val x = (w / cols) * i
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                }
                for (j in 1 until rows) {
                    val y = (h / rows) * j
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }

                // Card photo or Swiss calibration slab silhouette rotated by tiltDegrees
                rotate(degrees = bounds.tiltDegrees, pivot = Offset(w / 2f, h / 2f)) {
                    val cardL = bounds.outerLeft * w
                    val cardR = bounds.outerRight * w
                    val cardT = bounds.outerTop * h
                    val cardB = bounds.outerBottom * h
                    val cardW = (cardR - cardL).coerceAtLeast(10f)
                    val cardH = (cardB - cardT).coerceAtLeast(10f)

                    if (loadedBitmap != null) {
                        drawImage(
                            image = loadedBitmap!!,
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(w.roundToInt(), h.roundToInt()),
                        )
                    } else {
                        drawRoundRect(
                            color = labelTextColor.copy(alpha = 0.06f),
                            topLeft = Offset(cardL, cardT),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                        // Subtle inner artwork placeholder grid inside card silhouette
                        drawRect(
                            color = labelTextColor.copy(alpha = 0.10f),
                            topLeft = Offset(bounds.innerLeft * w, bounds.innerTop * h),
                            size = Size(
                                (bounds.innerRight - bounds.innerLeft) * w,
                                (bounds.innerBottom - bounds.innerTop) * h,
                            ),
                        )
                    }
                }

                // Outer edge guide lines (Electric Cobalt)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                drawGuideLine(
                    isVertical = true,
                    pos = bounds.outerLeft * w,
                    span = h,
                    color = primaryColor,
                    isSelected = selectedGuide == CaliperGuide.OUTER_LEFT,
                    dashEffect = null,
                )
                drawGuideLine(
                    isVertical = true,
                    pos = bounds.outerRight * w,
                    span = h,
                    color = primaryColor,
                    isSelected = selectedGuide == CaliperGuide.OUTER_RIGHT,
                    dashEffect = null,
                )
                drawGuideLine(
                    isVertical = false,
                    pos = bounds.outerTop * h,
                    span = w,
                    color = primaryColor,
                    isSelected = selectedGuide == CaliperGuide.OUTER_TOP,
                    dashEffect = null,
                )
                drawGuideLine(
                    isVertical = false,
                    pos = bounds.outerBottom * h,
                    span = w,
                    color = primaryColor,
                    isSelected = selectedGuide == CaliperGuide.OUTER_BOTTOM,
                    dashEffect = null,
                )

                // Inner print-frame guide lines (Crimson Laser)
                drawGuideLine(
                    isVertical = true,
                    pos = bounds.innerLeft * w,
                    span = h,
                    color = secondaryColor,
                    isSelected = selectedGuide == CaliperGuide.INNER_LEFT,
                    dashEffect = dashEffect,
                )
                drawGuideLine(
                    isVertical = true,
                    pos = bounds.innerRight * w,
                    span = h,
                    color = secondaryColor,
                    isSelected = selectedGuide == CaliperGuide.INNER_RIGHT,
                    dashEffect = dashEffect,
                )
                drawGuideLine(
                    isVertical = false,
                    pos = bounds.innerTop * h,
                    span = w,
                    color = secondaryColor,
                    isSelected = selectedGuide == CaliperGuide.INNER_TOP,
                    dashEffect = dashEffect,
                )
                drawGuideLine(
                    isVertical = false,
                    pos = bounds.innerBottom * h,
                    span = w,
                    color = secondaryColor,
                    isSelected = selectedGuide == CaliperGuide.INNER_BOTTOM,
                    dashEffect = dashEffect,
                )

                // Center alignment target dot
                val cx = ((bounds.innerLeft + bounds.innerRight) / 2f) * w
                val cy = ((bounds.innerTop + bounds.innerBottom) / 2f) * h
                drawCircle(
                    color = tertiaryColor,
                    radius = 5.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            // Live floating L:R / T:B tabular readout pill
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(6.dp),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.caliper_ratio_lr, metrics.leftPct, metrics.rightPct),
                        style = MaterialTheme.typography.labelLarge,
                        color = primaryColor,
                        modifier = Modifier.testTag("badge_lr_ratio"),
                    )
                    Text(
                        text = stringResource(R.string.caliper_ratio_tb, metrics.topPct, metrics.bottomPct),
                        style = MaterialTheme.typography.labelLarge,
                        color = secondaryColor,
                        modifier = Modifier.testTag("badge_tb_ratio"),
                    )
                }
            }
        }

        // 4-Corner Macro Zoom Loupe Strip
        CornerMacroLoupeStrip(
            bitmap = loadedBitmap,
            bounds = bounds,
        )
    }
}

@Composable
private fun CornerMacroLoupeStrip(
    bitmap: ImageBitmap?,
    bounds: CaliperBounds,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.caliper_loupe_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val corners = listOf(
                Triple("TL", bounds.outerLeft, bounds.outerTop),
                Triple("TR", bounds.outerRight, bounds.outerTop),
                Triple("BL", bounds.outerLeft, bounds.outerBottom),
                Triple("BR", bounds.outerRight, bounds.outerBottom),
            )
            val outlineColor = MaterialTheme.colorScheme.outline
            val primaryColor = MaterialTheme.colorScheme.primary
            val bgColor = MaterialTheme.colorScheme.surfaceContainer

            corners.forEach { (label, cx, cy) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.45f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(bgColor)
                        .border(1.dp, outlineColor, RoundedCornerShape(6.dp)),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (bitmap != null) {
                            val srcW = (bitmap.width * 0.16f).roundToInt().coerceAtLeast(16)
                            val srcH = (bitmap.height * 0.16f).roundToInt().coerceAtLeast(16)
                            val srcX = ((cx * bitmap.width) - srcW / 2f).roundToInt()
                                .coerceIn(0, (bitmap.width - srcW).coerceAtLeast(0))
                            val srcY = ((cy * bitmap.height) - srcH / 2f).roundToInt()
                                .coerceIn(0, (bitmap.height - srcH).coerceAtLeast(0))
                            drawImage(
                                image = bitmap,
                                srcOffset = IntOffset(srcX, srcY),
                                srcSize = IntSize(srcW, srcH),
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                            )
                        } else {
                            // Vector macro corner calibration reticle
                            drawLine(
                                color = primaryColor.copy(alpha = 0.7f),
                                start = Offset(size.width * 0.2f, size.height * 0.5f),
                                end = Offset(size.width * 0.8f, size.height * 0.5f),
                                strokeWidth = 1.5.dp.toPx(),
                            )
                            drawLine(
                                color = primaryColor.copy(alpha = 0.7f),
                                start = Offset(size.width * 0.5f, size.height * 0.2f),
                                end = Offset(size.width * 0.5f, size.height * 0.8f),
                                strokeWidth = 1.5.dp.toPx(),
                            )
                        }
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                                RoundedCornerShape(3.dp),
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGuideLine(
    isVertical: Boolean,
    pos: Float,
    span: Float,
    color: Color,
    isSelected: Boolean,
    dashEffect: PathEffect?,
) {
    val strokePx = if (isSelected) 3.dp.toPx() else 1.8.dp.toPx()
    val start = if (isVertical) Offset(pos, 0f) else Offset(0f, pos)
    val end = if (isVertical) Offset(pos, span) else Offset(span, pos)
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokePx,
        pathEffect = dashEffect,
    )
    // Tactile grip pip on midpoint
    val handleCenter = if (isVertical) Offset(pos, size.height * 0.5f) else Offset(size.width * 0.5f, pos)
    drawCircle(
        color = color,
        radius = if (isSelected) 7.dp.toPx() else 4.5.dp.toPx(),
        center = handleCenter,
    )
    if (isSelected) {
        drawCircle(
            color = Color.White,
            radius = 2.5.dp.toPx(),
            center = handleCenter,
        )
    }
}

private fun findClosestGuide(
    bounds: CaliperBounds,
    nx: Float,
    ny: Float,
): CaliperGuide {
    val candidates = listOf(
        CaliperGuide.OUTER_LEFT to abs(nx - bounds.outerLeft),
        CaliperGuide.OUTER_RIGHT to abs(nx - bounds.outerRight),
        CaliperGuide.INNER_LEFT to abs(nx - bounds.innerLeft),
        CaliperGuide.INNER_RIGHT to abs(nx - bounds.innerRight),
        CaliperGuide.OUTER_TOP to abs(ny - bounds.outerTop),
        CaliperGuide.OUTER_BOTTOM to abs(ny - bounds.outerBottom),
        CaliperGuide.INNER_TOP to abs(ny - bounds.innerTop),
        CaliperGuide.INNER_BOTTOM to abs(ny - bounds.innerBottom),
    )
    return candidates.minBy { it.second }.first
}

private fun loadImageBitmap(
    contentResolver: android.content.ContentResolver,
    uriString: String,
): ImageBitmap? {
    return runCatching {
        val uri = Uri.parse(uriString)
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        val maxDim = maxOf(opts.outWidth, opts.outHeight)
        val sample = if (maxDim > 1280) maxDim / 1280 else 1
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) }
        val bmp: Bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
        val orientation = runCatching {
            ExifInterface(ByteArrayInputStream(bytes)).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val rotationDegrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val finalBitmap = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
        } else {
            bmp
        }
        finalBitmap.asImageBitmap()
    }.getOrNull()
}
