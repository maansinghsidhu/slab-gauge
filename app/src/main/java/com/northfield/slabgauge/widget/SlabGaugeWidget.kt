package com.northfield.slabgauge.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.slabgauge.MainActivity
import com.northfield.slabgauge.R
import com.northfield.slabgauge.data.local.SlabGaugeDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WidgetSummarySnapshot(
    val totalCards: Int,
    val queuedCards: Int,
    val gemMintCandidates: Int,
    val totalDeclaredUsd: Double,
)

class SlabGaugeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val summary = withContext(Dispatchers.IO) {
            val cards = SlabGaugeDatabase.getInstance(context).slabGaugeDao().getAllCardsOnce()
            WidgetSummarySnapshot(
                totalCards = cards.size,
                queuedCards = cards.count { it.queuedForSubmission },
                gemMintCandidates = cards.count { it.projectedGrade >= 9.5 },
                totalDeclaredUsd = cards.sumOf { it.declaredValueUsd },
            )
        }
        provideContent {
            GlanceTheme {
                SlabGaugeWidgetContent(context = context, summary = summary)
            }
        }
    }
}

@Composable
private fun SlabGaugeWidgetContent(
    context: Context,
    summary: WidgetSummarySnapshot,
) {
    val openCaliperIntent = Intent(context, MainActivity::class.java).apply {
        action = "com.northfield.slabgauge.ACTION_OPEN_CALIPER"
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val openBinderIntent = Intent(context, MainActivity::class.java).apply {
        action = "com.northfield.slabgauge.ACTION_OPEN_BINDER"
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .padding(12.dp)
            .clickable(actionStartActivity(openBinderIntent)),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = context.getString(R.string.widget_title),
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        if (summary.totalCards == 0) {
            Text(
                text = context.getString(R.string.widget_empty_hint),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
            )
        } else {
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = context.getString(R.string.widget_queued_count, summary.queuedCards),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = context.getString(R.string.widget_gem_count, summary.gemMintCandidates),
                    style = TextStyle(
                        color = GlanceTheme.colors.tertiary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = context.getString(
                    R.string.widget_declared_total,
                    "$${"%.0f".format(summary.totalDeclaredUsd)}",
                ),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(8.dp))
        Text(
            text = context.getString(R.string.widget_open_caliper),
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            modifier = GlanceModifier.clickable(actionStartActivity(openCaliperIntent)),
        )
    }
}

class SlabGaugeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SlabGaugeWidget()
}

object SlabGaugeWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        runCatching {
            val manager = GlanceAppWidgetManager(context.applicationContext)
            val ids = manager.getGlanceIds(SlabGaugeWidget::class.java)
            ids.forEach { glanceId ->
                SlabGaugeWidget().update(context.applicationContext, glanceId)
            }
        }
    }
}
