package com.northfield.slabgauge

import android.app.Application
import android.os.Looper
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
import org.robolectric.Shadows

@RunWith(RobolectricTestRunner::class)
class SlabGaugeViewModelTest {
    @Test
    fun saveCardAndRoiScenarioPersistThroughViewModel() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = SlabGaugeViewModel(app)
        vm.applyPreset(CaliperBounds.CENTERED_PRESET)
        vm.openSaveSheet(true)
        awaitCondition { vm.uiState.value.showSaveSheet }
        assertTrue(vm.uiState.value.showSaveSheet)

        vm.saveCardToBinder(
            cardName = "Pikachu Illustrator Test",
            setAndParallel = "1998 Promo",
            binderName = "Vault",
            targetCompany = GradingCompany.PSA,
            declaredValueUsd = 500.0,
            queuedForSubmission = true,
        )

        awaitCondition { vm.uiState.value.cards.any { it.cardName == "Pikachu Illustrator Test" } }
        assertFalse(vm.uiState.value.showSaveSheet)
        assertTrue(vm.uiState.value.cards.any { it.cardName == "Pikachu Illustrator Test" })

        vm.saveRoiScenario()
        awaitCondition { vm.uiState.value.roiLogs.isNotEmpty() }
        assertEquals(1, vm.uiState.value.roiLogs.size)
    }

    private suspend fun awaitCondition(condition: () -> Boolean) {
        var attempts = 0
        while (!condition() && attempts < 100) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(50)
            attempts++
        }
    }
}
