package com.colourmaster.shahid.free

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.colourmaster.shahid.free.core.designsystem.ColourMasterTheme
import com.colourmaster.shahid.free.features.onboarding.TutorialScreen
import org.junit.Rule
import org.junit.Test

class ColourMasterUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tutorialScreenRendersRulesAndControls() {
        composeRule.setContent {
            ColourMasterTheme {
                TutorialScreen(onBack = {}, onFinish = {})
            }
        }
        composeRule.onNodeWithText("How to Play").assertIsDisplayed()
        composeRule.onNodeWithText("Rules").assertIsDisplayed()
        composeRule.onNodeWithText("Reset").assertIsDisplayed()
    }
}
