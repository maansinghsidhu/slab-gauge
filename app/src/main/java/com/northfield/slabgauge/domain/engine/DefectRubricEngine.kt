package com.northfield.slabgauge.domain.engine

import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.DefectRubric
import com.northfield.slabgauge.domain.model.GradingCompany
import com.northfield.slabgauge.domain.model.ProjectedGradeResult
import com.northfield.slabgauge.domain.model.RubricFlagType
import kotlin.math.min
import kotlin.math.roundToInt

object DefectRubricEngine {
    fun evaluate(
        bounds: CaliperBounds,
        rubric: DefectRubric,
        targetCompany: GradingCompany = GradingCompany.PSA,
    ): ProjectedGradeResult {
        val metrics = CenteringCaliperEngine.measure(bounds)
        val cornerScores = listOf(
            rubric.topLeft.subgrade,
            rubric.topRight.subgrade,
            rubric.bottomLeft.subgrade,
            rubric.bottomRight.subgrade,
        )
        val worstCorner = cornerScores.min()
        val avgCorners = cornerScores.average()
        val cornersSubgrade = when {
            worstCorner <= 8.0 -> 8.0
            worstCorner <= 9.0 && avgCorners < 9.5 -> 8.5
            worstCorner <= 9.0 -> 9.0
            cornerScores.count { it < 10.0 } >= 2 -> 9.5
            else -> worstCorner
        }

        val surfaceSubgrade = rubric.surfaceWear.subgrade
        val edgesSubgrade = rubric.edgeWear.subgrade

        val companyCenteringCap = metrics.verdicts
            .firstOrNull { it.company == targetCompany }
            ?.maxGradeAllowed ?: 10.0

        val defectCap = min(cornersSubgrade, min(surfaceSubgrade, edgesSubgrade))
        val rawCombined = min(companyCenteringCap, defectCap)
        val projected = if (targetCompany == GradingCompany.PSA && rawCombined == 9.5) {
            // PSA rarely awards 9.5 on standard cards; conservatively cap at 9.0 when micro-flaw exists
            if (worstCorner < 10.0 || surfaceSubgrade < 10.0 || edgesSubgrade < 10.0) 9.0 else 10.0
        } else {
            rawCombined
        }

        val gemProbability = computeGemProbability(
            worstAxisPct = metrics.worstAxisPct,
            defectCap = defectCap,
            targetCompany = targetCompany,
        )

        val flagType = when {
            companyCenteringCap < 10.0 && companyCenteringCap <= defectCap -> RubricFlagType.CENTERING_CAPPED
            defectCap < 10.0 -> RubricFlagType.DEFECT_CAPPED
            else -> RubricFlagType.CLEAN_GEM_CONTENDER
        }

        return ProjectedGradeResult(
            centeringMetrics = metrics,
            cornersSubgrade = cornersSubgrade,
            surfaceSubgrade = surfaceSubgrade,
            edgesSubgrade = edgesSubgrade,
            projectedOverallGrade = projected,
            gemTenProbabilityPct = gemProbability,
            flagType = flagType,
        )
    }

    private fun computeGemProbability(
        worstAxisPct: Double,
        defectCap: Double,
        targetCompany: GradingCompany,
    ): Int {
        if (defectCap <= 8.0) return 5
        if (defectCap <= 9.0) return 15
        val baseFromCentering = when {
            worstAxisPct <= 51.5 -> 90
            worstAxisPct <= 53.5 -> 82
            worstAxisPct <= 55.0 -> 68
            worstAxisPct <= 57.5 -> 35
            worstAxisPct <= 60.0 -> 14
            else -> 5
        }
        val defectPenalty = if (defectCap < 10.0) 22 else 0
        val bgsStrictPenalty = if (targetCompany == GradingCompany.BGS && worstAxisPct > 51.5) 15 else 0
        return (baseFromCentering - defectPenalty - bgsStrictPenalty).coerceIn(5, 95)
    }
}
