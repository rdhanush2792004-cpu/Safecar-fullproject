package com.example.safecar.testing.pages

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

/**
 * Base Page Object helper for Jetpack Compose UI instrumentation tests.
 */
open class BaseScreen(protected val composeRule: ComposeContentTestRule) {
    fun tapText(label: String) {
        composeRule.onNodeWithText(label, substring = true).performClick()
    }

    fun assertTextVisible(label: String) {
        composeRule.onNodeWithText(label, substring = true).assertExists()
    }
}
