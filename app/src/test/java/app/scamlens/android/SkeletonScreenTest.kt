package app.scamlens.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import app.scamlens.android.ui.theme.ScamLensTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SkeletonScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun skeletonScreen_displaysAppNameAndPhaseLabel() {
        composeTestRule.setContent {
            ScamLensTheme {
                SkeletonScreen()
            }
        }

        composeTestRule.onNodeWithText("ScamLens").assertIsDisplayed()
        composeTestRule.onNodeWithText("Phase 0 skeleton").assertIsDisplayed()
    }
}
