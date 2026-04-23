package com.books.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

/**
 * Basic smoke tests for navigation and key entry points in the Android app shell.
 */
class BooksUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    // The home screen should render the app title after launch.
    fun showsHomeTitle() { composeRule.onNodeWithText("BOOKS").assertIsDisplayed() }

    @Test
    // The home screen should expose the Call entry point.
    fun showsCallButton() { composeRule.onNodeWithText("Open Call").assertIsDisplayed() }

    @Test
    // The home screen should expose the Buy entry point.
    fun showsBuyButton() { composeRule.onNodeWithText("Open Buy").assertIsDisplayed() }

    @Test
    // The home screen should expose the Sell entry point.
    fun showsSellButton() { composeRule.onNodeWithText("Open Sell").assertIsDisplayed() }

    @Test
    // The home screen should expose the Sync entry point.
    fun showsSyncButton() { composeRule.onNodeWithText("Open Sync").assertIsDisplayed() }

    @Test
    // Tapping Call should navigate to the call screen.
    fun navigatesCall() { composeRule.onNodeWithText("Open Call").performClick(); composeRule.onNodeWithText("Call").assertIsDisplayed() }

    @Test
    // Tapping Buy should navigate to the buy screen.
    fun navigatesBuy() { composeRule.onNodeWithText("Open Buy").performClick(); composeRule.onNodeWithText("Buy").assertIsDisplayed() }

    @Test
    // Tapping Sell should navigate to the sell screen.
    fun navigatesSell() { composeRule.onNodeWithText("Open Sell").performClick(); composeRule.onNodeWithText("Sell").assertIsDisplayed() }

    @Test
    // Tapping Sync should navigate to the sync screen.
    fun navigatesToSync() { composeRule.onNodeWithText("Open Sync").performClick(); composeRule.onNodeWithText("Sync").assertIsDisplayed() }

    @Test
    // The buy screen should expose its default sort indicator after navigation.
    fun buyShowsSortButton() {
        composeRule.onNodeWithText("Open Buy").performClick()
        composeRule.onNodeWithText("Sort: TITLE").assertIsDisplayed()
    }
}
