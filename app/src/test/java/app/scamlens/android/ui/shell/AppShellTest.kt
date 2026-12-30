package app.scamlens.android.ui.shell

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.scamlens.android.ui.theme.ScamLensTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppShellTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appShell_switchesBetweenAllTabs() {
        composeTestRule.setContent {
            ScamLensTheme(darkTheme = false) {
                ScamLensApp()
            }
        }

        composeTestRule.onNodeWithText("ScamLens").assertIsDisplayed()
        composeTestRule.onNodeWithText("Example: Refund claim vs. QR evidence").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Check tab").performClick()
        composeTestRule.onNodeWithText("Check (Phase 2)").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("History tab").performClick()
        composeTestRule.onNodeWithText("History (Phase 1)").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Settings tab").performClick()
        composeTestRule.onNodeWithText("Settings (Phase 1)").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Home tab").performClick()
        composeTestRule.onNodeWithText("Build status: Phase 1 foundations").assertIsDisplayed()
    }

    @Test
    fun appShell_rendersDarkTheme() {
        composeTestRule.setContent {
            ScamLensTheme(darkTheme = true) {
                ScamLensApp()
            }
        }

        composeTestRule.onNodeWithText("ScamLens").assertIsDisplayed()
    }
}
