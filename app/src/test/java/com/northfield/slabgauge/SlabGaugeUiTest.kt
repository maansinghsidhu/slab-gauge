package com.northfield.slabgauge

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.northfield.slabgauge.data.ai.CardParallelAiAnalyzer
import com.northfield.slabgauge.data.export.SubmissionPdfGenerator
import com.northfield.slabgauge.data.local.CardEntryEntity
import com.northfield.slabgauge.domain.engine.DefectRubricEngine
import com.northfield.slabgauge.domain.model.CaliperBounds
import com.northfield.slabgauge.domain.model.DefectRubric
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class SlabGaugeUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun caliperCanvasPresetsUpdateGradeVerdict() {
        composeRule.onNodeWithTag("caliper_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("badge_lr_ratio").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_preset_offcenter").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("PSA 8 NM-MT", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("verdict_psa").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("PSA 8 NM-MT", substring = true).assertIsDisplayed()
    }

    @Test
    fun saveCardPersistsToBinderAndCanNavigateToRoiAndProPreview() {
        composeRule.onNodeWithTag("btn_open_save_sheet").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("input_save_card_name").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("input_save_card_name").performTextReplacement("Charizard Base Holo")
        composeRule.onNodeWithTag("input_save_card_name").assertTextContains("Charizard Base Holo")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_save_confirm")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("input_save_card_name").fetchSemanticsNodes().isEmpty()
        }

        composeRule.onNodeWithTag("nav_binder").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Charizard Base Holo").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Charizard Base Holo").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_roi").performClick()
        composeRule.onNodeWithTag("roi_verdict_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_save_roi_log")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("% Hit", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("switch_debug_pro_preview")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_caliper").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("PRO").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_ai_triage")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_run_ai_analysis").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_run_ai_analysis")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("ai_result_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_result_card").assertIsDisplayed()
    }

    @Test
    fun offlineAiFallbackAndSubmissionPdfGeneratorWorkCleanly() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val analyzer = CardParallelAiAnalyzer(app)
        val grade = DefectRubricEngine.evaluate(CaliperBounds.CENTERED_PRESET, DefectRubric())
        val aiRes = analyzer.analyzeCard(null, "Silver Prizm", grade)
        assertFalse(aiRes.isLiveAi)
        assertTrue(aiRes.detectedEdition.contains("Silver Prizm", ignoreCase = true))

        val pdf = SubmissionPdfGenerator.generateManifestPdf(
            app,
            listOf(
                CardEntryEntity(
                    id = 1L,
                    cardName = "Shohei Ohtani Chrome",
                    setAndParallel = "2024 Topps Chrome Refractor",
                    binderName = "Main Binder",
                    targetCompany = "PSA",
                    leftPct = 51.0,
                    rightPct = 49.0,
                    topPct = 50.5,
                    bottomPct = 49.5,
                    projectedGrade = 10.0,
                    cornersSubgrade = 10.0,
                    surfaceSubgrade = 10.0,
                    edgesSubgrade = 10.0,
                    declaredValueUsd = 220.0,
                    queuedForSubmission = true,
                    notes = "",
                    aiTriageSummary = "",
                    photoUri = null,
                    updatedAtEpochMs = 1L,
                ),
            ),
        )
        assertTrue(pdf.exists() && pdf.length() > 100L)
    }
}
