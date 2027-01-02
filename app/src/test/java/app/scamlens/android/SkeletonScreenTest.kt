package app.scamlens.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SkeletonScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun skeletonScreen_displaysAppNameAndPhaseLabel() {
        composeTestRule.onNodeWithText("ScamLens").assertIsDisplayed()
        composeTestRule.onNodeWithText("Phase 0 skeleton").assertIsDisplayed()
    }
}
