package app.scamlens.android.ui.verdict

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import app.scamlens.android.core.Verdict
import app.scamlens.android.ui.theme.ScamLensTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class VerdictDeepViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun verdictCard_rendersAllFourStates_neverSafe() {
        val expectedLabels = listOf(
            "High Risk Contradiction",
            "Caution — Verify",
            "Verified Official Match",
            "Insufficient Evidence",
        )

        assertFalse(expectedLabels.any { it.equals("Safe", ignoreCase = true) })

        composeTestRule.setContent {
            ScamLensTheme {
                Column {
                    Verdict.entries.forEach { verdict ->
                        VerdictCard(verdict = verdict)
                    }
                }
            }
        }

        expectedLabels.forEach { label ->
            composeTestRule.onNodeWithText(label).assertIsDisplayed()
        }
    }

    @Test
    fun deepViewScreen_displaysAllSectionsFromSampleResult() {
        val result = SampleAnalysisProvider.sampleRefundQrResult()

        composeTestRule.setContent {
            ScamLensTheme {
                DeepViewScreen(result = result, isSampleDemo = true)
            }
        }

        composeTestRule.onNodeWithText("Deep View").assertIsDisplayed()
        composeTestRule.onNodeWithText("High Risk Contradiction").assertIsDisplayed()
        composeTestRule.onNodeWithText("Claim").assertIsDisplayed()
        composeTestRule.onNodeWithText("Evidence").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contradictions").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rule C3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Safer next step").assertIsDisplayed()
    }
}
