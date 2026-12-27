package com.northfield.slabgauge

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.GradingCompany
import com.northfield.slabgauge.ui.SlabGaugeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SlabGaugeViewModelTest {
    @Test
    fun saveCardAndRoiScenarioPersistThroughViewModel() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = SlabGaugeViewModel(app)
        vm.applyPreset(CaliperBounds.CENTERED_PRESET)
        vm.openSaveSheet(true)
        assertTrue(vm.uiState.value.showSaveSheet)

        vm.saveCardToBinder(
            cardName = "Pikachu Illustrator Test",
            setAndParallel = "1998 Promo",
            binderName = "Vault",
            targetCompany = GradingCompany.PSA,
            declaredValueUsd = 500.0,
            queuedForSubmission = true,
        )

        var attempts = 0
        while (vm.uiState.value.cards.isEmpty() && attempts < 40) {
            delay(50)
            attempts++
        }
        assertFalse(vm.uiState.value.showSaveSheet)
        assertTrue(vm.uiState.value.cards.any { it.cardName == "Pikachu Illustrator Test" })

        vm.saveRoiScenario()
        attempts = 0
        while (vm.uiState.value.roiLogs.isEmpty() && attempts < 40) {
            delay(50)
            attempts++
        }
        assertEquals(1, vm.uiState.value.roiLogs.size)
    }
}
