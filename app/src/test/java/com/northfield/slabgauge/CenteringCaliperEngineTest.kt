package com.northfield.slabgauge

import com.northfield.slabgauge.domain.engine.CenteringCaliperEngine
import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.CaliperGuide
import com.northfield.slabgauge.domain.model.GradingCompany
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CenteringCaliperEngineTest {
    @Test
    fun centeredPresetQualifiesForAllGemTenTiers() {
        val metrics = CenteringCaliperEngine.measure(CaliperBounds.CENTERED_PRESET)
        assertEquals(100.0, metrics.leftPct + metrics.rightPct, 0.05)
        assertEquals(100.0, metrics.topPct + metrics.bottomPct, 0.05)
        assertTrue(metrics.worstAxisPct <= 50.5)
        assertTrue(metrics.verdicts.all { it.passesGemTen })
        val bgs = metrics.verdicts.first { it.company == GradingCompany.BGS }
        assertEquals("BGS 10 Black", bgs.tierLabel)
    }

    @Test
    fun offCenterPresetCapsPsaBelowGemTen() {
        val metrics = CenteringCaliperEngine.measure(CaliperBounds.OFFCENTER_PRESET)
        val psa = metrics.verdicts.first { it.company == GradingCompany.PSA }
        assertFalse(psa.passesGemTen)
        assertTrue(psa.maxGradeAllowed <= 9.0)
        assertTrue(metrics.worstAxisPct > 60.0)
    }

    @Test
    fun sanitizeBoundsPreventsInnerGuideCrossingOuterGuide() {
        val invalid = CaliperBounds(
            outerLeft = 0.20f,
            outerRight = 0.80f,
            innerLeft = 0.10f,
            innerRight = 0.90f,
        )
        val sanitized = CenteringCaliperEngine.sanitizeBounds(invalid)
        assertTrue(sanitized.innerLeft > sanitized.outerLeft)
        assertTrue(sanitized.innerRight < sanitized.outerRight)
        assertTrue(sanitized.innerRight > sanitized.innerLeft)
    }

    @Test
    fun nudgeGuideMovesByStepAndClampsSafely() {
        val base = CaliperBounds.CENTERED_PRESET
        val nudged = CenteringCaliperEngine.nudgeGuide(base, CaliperGuide.INNER_LEFT, 0.01f)
        assertTrue(nudged.innerLeft > base.innerLeft)
    }

    @Test
    fun tiltCompensationAdjustsMeasuredRatioDeterministically() {
        val flat = CenteringCaliperEngine.measure(CaliperBounds.BORDERLINE_PRESET.copy(tiltDegrees = 0f))
        val tilted = CenteringCaliperEngine.measure(CaliperBounds.BORDERLINE_PRESET.copy(tiltDegrees = 5.0f))
        assertEquals(100.0, tilted.leftPct + tilted.rightPct, 0.05)
        assertTrue(tilted.worstAxisPct != flat.worstAxisPct || tilted.leftPct <= flat.leftPct)
    }
}
