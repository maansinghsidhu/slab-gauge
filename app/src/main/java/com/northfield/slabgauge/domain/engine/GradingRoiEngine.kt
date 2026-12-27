package com.northfield.slabgauge.domain.engine

import com.northfield.slabgauge.domain.model.RoiInput
import com.northfield.slabgauge.domain.model.RoiResult
import com.northfield.slabgauge.domain.model.RoiVerdict
import kotlin.math.max
import kotlin.math.round

object GradingRoiEngine {
    fun calculate(input: RoiInput): RoiResult {
        val rawCost = max(0.0, input.rawCost)
        val gradingFee = max(0.0, input.gradingFee)
        val shipping = max(0.0, input.shippingAndInsurance)
        val rawMarket = max(0.0, input.rawMarketValue)
        val targetSlab = max(0.0, input.targetSlabValue)
        val fallthrough = max(0.0, input.fallthroughValue)
        val prob = input.hitProbabilityPct.coerceIn(0, 100) / 100.0

        val totalBasis = roundCents(rawCost + gradingFee + shipping)
        val expectedSlabValue = roundCents((prob * targetSlab) + ((1.0 - prob) * fallthrough))
        val expectedNetProfit = roundCents(expectedSlabValue - totalBasis)
        val roiPct = if (totalBasis > 0.0) {
            roundTenth((expectedNetProfit / totalBasis) * 100.0)
        } else {
            0.0
        }

        val breakevenTarget = if (prob > 0.0) {
            val neededFromTarget = totalBasis - ((1.0 - prob) * fallthrough)
            roundCents(max(0.0, neededFromTarget / prob))
        } else {
            totalBasis
        }

        val valueLiftOverRaw = roundCents(expectedSlabValue - rawMarket - gradingFee - shipping)

        val verdict = when {
            expectedNetProfit > 15.0 && valueLiftOverRaw > 10.0 -> RoiVerdict.SUBMIT
            expectedNetProfit >= 0.0 && valueLiftOverRaw >= -5.0 -> RoiVerdict.BORDERLINE
            else -> RoiVerdict.HOLD_RAW
        }

        return RoiResult(
            totalBasis = totalBasis,
            expectedSlabValue = expectedSlabValue,
            expectedNetProfit = expectedNetProfit,
            roiPct = roiPct,
            breakevenTargetValue = breakevenTarget,
            valueLiftOverRaw = valueLiftOverRaw,
            verdict = verdict,
        )
    }

    private fun roundCents(value: Double): Double = round(value * 100.0) / 100.0
    private fun roundTenth(value: Double): Double = round(value * 10.0) / 10.0
}
