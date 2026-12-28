package com.northfield.slabgauge.domain.engine

import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.CaliperGuide
import com.northfield.slabgauge.domain.model.CenteringMetrics
import com.northfield.slabgauge.domain.model.CompanyCenteringVerdict
import com.northfield.slabgauge.domain.model.GradingCompany
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

object CenteringCaliperEngine {
    private const val MIN_GUIDE_GAP = 0.015f
    private const val MIN_BORDER = 0.002f
    private const val FULL_PCT = 100.0
    private const val TENTHS_SCALE = 10.0

    fun sanitizeBounds(raw: CaliperBounds): CaliperBounds {
        val outerL = raw.outerLeft.coerceIn(0.02f, 0.40f)
        val outerR = raw.outerRight.coerceIn(outerL + 0.25f, 0.98f)
        val outerT = raw.outerTop.coerceIn(0.02f, 0.40f)
        val outerB = raw.outerBottom.coerceIn(outerT + 0.25f, 0.98f)

        val innerL = raw.innerLeft.coerceIn(outerL + MIN_BORDER, outerR - MIN_GUIDE_GAP * 2)
        val innerR = raw.innerRight.coerceIn(innerL + MIN_GUIDE_GAP, outerR - MIN_BORDER)
        val innerT = raw.innerTop.coerceIn(outerT + MIN_BORDER, outerB - MIN_GUIDE_GAP * 2)
        val innerB = raw.innerBottom.coerceIn(innerT + MIN_GUIDE_GAP, outerB - MIN_BORDER)

        val tilt = raw.tiltDegrees.coerceIn(-8.0f, 8.0f)
        return CaliperBounds(
            outerLeft = outerL,
            outerRight = outerR,
            outerTop = outerT,
            outerBottom = outerB,
            innerLeft = innerL,
            innerRight = innerR,
            innerTop = innerT,
            innerBottom = innerB,
            tiltDegrees = tilt,
        )
    }

    fun updateGuide(
        current: CaliperBounds,
        guide: CaliperGuide,
        newPosition: Float,
    ): CaliperBounds {
        val updated = when (guide) {
            CaliperGuide.OUTER_LEFT -> current.copy(outerLeft = newPosition)
            CaliperGuide.OUTER_RIGHT -> current.copy(outerRight = newPosition)
            CaliperGuide.OUTER_TOP -> current.copy(outerTop = newPosition)
            CaliperGuide.OUTER_BOTTOM -> current.copy(outerBottom = newPosition)
            CaliperGuide.INNER_LEFT -> current.copy(innerLeft = newPosition)
            CaliperGuide.INNER_RIGHT -> current.copy(innerRight = newPosition)
            CaliperGuide.INNER_TOP -> current.copy(innerTop = newPosition)
            CaliperGuide.INNER_BOTTOM -> current.copy(innerBottom = newPosition)
        }
        return sanitizeBounds(updated)
    }

    fun nudgeGuide(
        current: CaliperBounds,
        guide: CaliperGuide,
        delta: Float,
    ): CaliperBounds {
        val currentVal = when (guide) {
            CaliperGuide.OUTER_LEFT -> current.outerLeft
            CaliperGuide.OUTER_RIGHT -> current.outerRight
            CaliperGuide.OUTER_TOP -> current.outerTop
            CaliperGuide.OUTER_BOTTOM -> current.outerBottom
            CaliperGuide.INNER_LEFT -> current.innerLeft
            CaliperGuide.INNER_RIGHT -> current.innerRight
            CaliperGuide.INNER_TOP -> current.innerTop
            CaliperGuide.INNER_BOTTOM -> current.innerBottom
        }
        return updateGuide(current, guide, currentVal + delta)
    }

    fun measure(rawBounds: CaliperBounds): CenteringMetrics {
        val bounds = sanitizeBounds(rawBounds)
        // Perspective foreshortening correction factor for slight camera angle tilt
        val tiltRad = Math.toRadians(abs(bounds.tiltDegrees.toDouble()))
        val foreshortenFactor = max(0.85, cos(tiltRad))

        val leftWidth = max(MIN_BORDER.toDouble(), (bounds.innerLeft - bounds.outerLeft).toDouble()) * foreshortenFactor
        val rightWidth = max(MIN_BORDER.toDouble(), (bounds.outerRight - bounds.innerRight).toDouble())
        val topWidth = max(MIN_BORDER.toDouble(), (bounds.innerTop - bounds.outerTop).toDouble()) * foreshortenFactor
        val bottomWidth = max(MIN_BORDER.toDouble(), (bounds.outerBottom - bounds.innerBottom).toDouble())

        val hTotal = leftWidth + rightWidth
        val vTotal = topWidth + bottomWidth

        val leftPct = roundTenth((leftWidth / hTotal) * FULL_PCT)
        val rightPct = roundTenth(FULL_PCT - leftPct)
        val topPct = roundTenth((topWidth / vTotal) * FULL_PCT)
        val bottomPct = roundTenth(FULL_PCT - topPct)

        val worstH = max(leftPct, rightPct)
        val worstV = max(topPct, bottomPct)
        val worstAxis = max(worstH, worstV)

        val verdicts = listOf(
            evaluatePsa(worstAxis),
            evaluateBgs(worstH, worstV, worstAxis),
            evaluateCgc(worstAxis),
            evaluateSgc(worstAxis),
        )

        return CenteringMetrics(
            leftPct = leftPct,
            rightPct = rightPct,
            topPct = topPct,
            bottomPct = bottomPct,
            worstHorizontalPct = worstH,
            worstVerticalPct = worstV,
            worstAxisPct = worstAxis,
            verdicts = verdicts,
        )
    }

    private fun evaluatePsa(worstAxis: Double): CompanyCenteringVerdict {
        val (grade, label) = when {
            worstAxis <= 55.0 -> 10.0 to "PSA 10 Gem"
            worstAxis <= 60.0 -> 9.0 to "PSA 9 Mint"
            worstAxis <= 65.0 -> 8.0 to "PSA 8 NM-MT"
            worstAxis <= 70.0 -> 7.0 to "PSA 7 NM"
            else -> 6.0 to "PSA 6 EX-MT"
        }
        return CompanyCenteringVerdict(
            company = GradingCompany.PSA,
            maxGradeAllowed = grade,
            tierLabel = label,
            passesGemTen = grade >= 10.0,
        )
    }

    private fun evaluateBgs(
        worstH: Double,
        worstV: Double,
        worstAxis: Double,
    ): CompanyCenteringVerdict {
        val minWorst = min(worstH, worstV)
        val (grade, label) = when {
            worstAxis <= 50.5 -> 10.0 to "BGS 10 Black"
            minWorst <= 50.5 && worstAxis <= 55.0 -> 10.0 to "BGS 10 Pristine"
            worstAxis <= 55.0 -> 9.5 to "BGS 9.5 Gem"
            worstAxis <= 60.0 -> 9.0 to "BGS 9 Mint"
            worstAxis <= 65.0 -> 8.5 to "BGS 8.5 NM-MT+"
            else -> 8.0 to "BGS 8 NM-MT"
        }
        return CompanyCenteringVerdict(
            company = GradingCompany.BGS,
            maxGradeAllowed = grade,
            tierLabel = label,
            passesGemTen = grade >= 9.5,
        )
    }

    private fun evaluateCgc(worstAxis: Double): CompanyCenteringVerdict {
        val (grade, label) = when {
            worstAxis <= 52.0 -> 10.0 to "CGC 10 Pristine"
            worstAxis <= 55.0 -> 10.0 to "CGC 10 Gem"
            worstAxis <= 60.0 -> 9.0 to "CGC 9 Mint"
            worstAxis <= 65.0 -> 8.5 to "CGC 8.5 NM-MT+"
            else -> 8.0 to "CGC 8 NM-MT"
        }
        return CompanyCenteringVerdict(
            company = GradingCompany.CGC,
            maxGradeAllowed = grade,
            tierLabel = label,
            passesGemTen = grade >= 10.0,
        )
    }

    private fun evaluateSgc(worstAxis: Double): CompanyCenteringVerdict {
        val (grade, label) = when {
            worstAxis <= 52.0 -> 10.0 to "SGC 10 Gold"
            worstAxis <= 55.0 -> 10.0 to "SGC 10 GM"
            worstAxis <= 60.0 -> 9.0 to "SGC 9 Mint"
            worstAxis <= 65.0 -> 8.5 to "SGC 8.5 NM-MT+"
            else -> 8.0 to "SGC 8 NM-MT"
        }
        return CompanyCenteringVerdict(
            company = GradingCompany.SGC,
            maxGradeAllowed = grade,
            tierLabel = label,
            passesGemTen = grade >= 10.0,
        )
    }

    private fun roundTenth(value: Double): Double = round(value * TENTHS_SCALE) / TENTHS_SCALE
}
