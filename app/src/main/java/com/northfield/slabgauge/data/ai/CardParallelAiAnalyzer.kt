package com.northfield.slabgauge.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.slabgauge.domain.model.ProjectedGradeResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ParallelTriageResult(
    val detectedEdition: String,
    val defectPreScreen: String,
    val recommendation: String,
    val isLiveAi: Boolean,
)

class CardParallelAiAnalyzer(context: Context) {
    private val appContext = context.applicationContext

    suspend fun analyzeCard(
        photoUriString: String?,
        userNotes: String,
        gradeResult: ProjectedGradeResult,
    ): ParallelTriageResult = withContext(Dispatchers.IO) {
        val firebaseAvailable = runCatching {
            FirebaseApp.getApps(appContext).isNotEmpty()
        }.getOrDefault(false)

        if (firebaseAvailable) {
            val liveOutcome = runCatching {
                val model = Firebase.ai.generativeModel("gemini-2.5-flash")
                val bitmap = loadScaledBitmap(photoUriString)
                val promptText = buildPrompt(userNotes, gradeResult)
                val response = model.generateContent(
                    content {
                        if (bitmap != null) {
                            image(bitmap)
                        }
                        text(promptText)
                    },
                )
                parseModelResponse(response.text.orEmpty(), gradeResult)
            }
            if (liveOutcome.isSuccess) {
                return@withContext liveOutcome.getOrThrow()
            }
        }

        buildDeterministicOfflineFallback(userNotes, gradeResult)
    }

    private fun buildPrompt(
        userNotes: String,
        gradeResult: ProjectedGradeResult,
    ): String {
        val m = gradeResult.centeringMetrics
        return """
            You are a senior TCG & sports card pre-grading specialist.
            Measured caliper centering: Left ${m.leftPct}% / Right ${m.rightPct}%, Top ${m.topPct}% / Bottom ${m.bottomPct}%.
            Rubric subgrades: Corners ${gradeResult.cornersSubgrade}, Surface ${gradeResult.surfaceSubgrade}, Edges ${gradeResult.edgesSubgrade}.
            Collector notes: ${userNotes.ifBlank { "No notes provided." }}
            Respond in exactly 3 concise labeled lines:
            EDITION: <set/parallel/foil identification or what photo detail is needed>
            RISKS: <corner whitening, edge silvering, or print line risks>
            RECOMMENDATION: <submit tier or hold raw advice>
        """.trimIndent()
    }

    private fun parseModelResponse(
        rawText: String,
        gradeResult: ProjectedGradeResult,
    ): ParallelTriageResult {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val edition = lines.firstOrNull { it.startsWith("EDITION:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()
            ?: lines.firstOrNull()
            ?: "Standard Base / Unverified Parallel"
        val risks = lines.firstOrNull { it.startsWith("RISKS:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()
            ?: "Inspect corners under oblique light for micro-whitening."
        val rec = lines.firstOrNull { it.startsWith("RECOMMENDATION:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()
            ?: defaultRecommendation(gradeResult)
        return ParallelTriageResult(
            detectedEdition = edition,
            defectPreScreen = risks,
            recommendation = rec,
            isLiveAi = true,
        )
    }

    private fun buildDeterministicOfflineFallback(
        userNotes: String,
        gradeResult: ProjectedGradeResult,
    ): ParallelTriageResult {
        val cleanNotes = userNotes.trim()
        val edition = when {
            cleanNotes.contains("silver", ignoreCase = true) ||
                cleanNotes.contains("prizm", ignoreCase = true) ->
                "Refractor / Silver Prizm Parallel (check back card # & prism pattern)"
            cleanNotes.contains("holo", ignoreCase = true) ||
                cleanNotes.contains("foil", ignoreCase = true) ->
                "Holo Foil Edition (verify set symbol & copyright year)"
            cleanNotes.isNotBlank() ->
                "Collector Tag: $cleanNotes (verify parallel numbering)"
            else ->
                "Base / Parallel Pending Live Photo Verification"
        }

        val m = gradeResult.centeringMetrics
        val risks = buildString {
            append("Worst axis ${m.worstAxisPct}%. ")
            if (gradeResult.cornersSubgrade < 10.0) {
                append("Corner subgrade ${gradeResult.cornersSubgrade} shows whitening/nick risk. ")
            }
            if (gradeResult.surfaceSubgrade < 10.0 || gradeResult.edgesSubgrade < 10.0) {
                append("Surface/edge wear caps ceiling before slab fees.")
            } else {
                append("No major edge silvering flagged on manual rubric.")
            }
        }

        return ParallelTriageResult(
            detectedEdition = edition,
            defectPreScreen = risks.trim(),
            recommendation = defaultRecommendation(gradeResult),
            isLiveAi = false,
        )
    }

    private fun defaultRecommendation(gradeResult: ProjectedGradeResult): String {
        return if (gradeResult.projectedOverallGrade >= 9.5) {
            "Projected ${gradeResult.projectedOverallGrade}: Strong candidate for Value/Regular submission."
        } else {
            "Projected ${gradeResult.projectedOverallGrade}: Verify slab-vs-raw ROI spread before paying fees."
        }
    }

    private fun loadScaledBitmap(uriString: String?): Bitmap? {
        if (uriString.isNullOrBlank()) return null
        return runCatching {
            val uri = Uri.parse(uriString)
            val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
            val maxDim = maxOf(opts.outWidth, opts.outHeight)
            val sample = if (maxDim > 1024) maxDim / 1024 else 1
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
        }.getOrNull()
    }
}
