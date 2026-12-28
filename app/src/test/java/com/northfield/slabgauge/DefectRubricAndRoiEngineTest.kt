package com.northfield.slabgauge

import com.northfield.slabgauge.domain.engine.DefectRubricEngine
import com.northfield.slabgauge.domain.engine.GradingRoiEngine
import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.CornerSeverity
import com.northfield.slabgauge.domain.model.DefectRubric
import com.northfield.slabgauge.domain.model.GradingCompany
import com.northfield.slabgauge.domain.model.RoiInput
import com.northfield.slabgauge.domain.model.RoiVerdict
import com.northfield.slabgauge.domain.model.RubricFlagType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefectRubricAndRoiEngineTest {
    @Test
    fun cornerDingCapsGradeEvenWithPerfectCentering() {
        val result = DefectRubricEngine.evaluate(
            bounds = CaliperBounds.CENTERED_PRESET,
            rubric = DefectRubric(topLeft = CornerSeverity.DING),
            targetCompany = GradingCompany.PSA,
        )
        assertEquals(8.0, result.projectedOverallGrade, 0.01)
        assertEquals(RubricFlagType.DEFECT_CAPPED, result.flagType)
        assertEquals(5, result.gemTenProbabilityPct)
    }

    @Test
    fun cleanCardWithCenteredPresetIsGemContender() {
        val result = DefectRubricEngine.evaluate(
            bounds = CaliperBounds.CENTERED_PRESET,
            rubric = DefectRubric(),
            targetCompany = GradingCompany.PSA,
        )
        assertEquals(10.0, result.projectedOverallGrade, 0.01)
        assertEquals(RubricFlagType.CLEAN_GEM_CONTENDER, result.flagType)
        assertTrue(result.gemTenProbabilityPct >= 85)
    }

    @Test
    fun roiCalculatorReturnsSubmitForHighEvScenario() {
        val result = GradingRoiEngine.calculate(
            RoiInput(
                rawCost = 40.0,
                gradingFee = 25.0,
                shippingAndInsurance = 15.0,
                rawMarketValue = 50.0,
                targetSlabValue = 240.0,
                fallthroughValue = 75.0,
                hitProbabilityPct = 80,
            ),
        )
        assertEquals(80.0, result.totalBasis, 0.01)
        assertEquals(207.0, result.expectedSlabValue, 0.01)
        assertEquals(127.0, result.expectedNetProfit, 0.01)
        assertEquals(RoiVerdict.SUBMIT, result.verdict)
    }

    @Test
    fun roiCalculatorReturnsHoldRawOnZeroBasisAndZeroTarget() {
        val result = GradingRoiEngine.calculate(
            RoiInput(
                rawCost = 0.0,
                gradingFee = 25.0,
                shippingAndInsurance = 15.0,
                rawMarketValue = 80.0,
                targetSlabValue = 60.0,
                fallthroughValue = 25.0,
                hitProbabilityPct = 0,
            ),
        )
        assertFalse(result.roiPct.isNaN())
        assertFalse(result.breakevenTargetValue.isNaN())
        assertEquals(RoiVerdict.HOLD_RAW, result.verdict)
    }
}
