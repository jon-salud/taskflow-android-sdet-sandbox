package com.taskflow.mobile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h915dp-420dpi")
class TaskFlowRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun roleQuickFillAndSignInShowsTasksWithoutEmulator() {
        composeRule.onNodeWithTag("role-member").performClick()
        composeRule.onNodeWithTag("login-submit").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tasks-scroll-list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tasks-scroll-list").assertIsDisplayed()
        composeRule.onNodeWithTag("task-card-TF-101").assertIsDisplayed()
    }
}
