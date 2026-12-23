package com.taskflow.mobile

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.taskflow.mobile.annotations.RegressionTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SynchronizationAndBugsTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @RegressionTest
    @Test
    fun slowHydrationResolvesUsingWaitUntilWithoutSleep() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java).apply {
            putExtra("reset_state", true)
            putExtra("bug_modes", "slow-hydration")
        }
        ActivityScenario.launch<MainActivity>(intent).use {
            composeRule.onNodeWithTag("tasks-tab").performClick()
            composeRule.waitUntil(timeoutMillis = 6_000) {
                composeRule.onAllNodesWithTag("task-card-TF-101").fetchSemanticsNodes().isNotEmpty()
            }
            assertTrue(composeRule.onAllNodesWithTag("tasks-loading").fetchSemanticsNodes().isEmpty())
        }
    }

    @RegressionTest
    @Test
    fun crossTenantDeepLinkBlockedWithoutBugMode() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("taskflow://tasks/tenant-b-secret")).apply {
            setPackage(ApplicationProvider.getApplicationContext<TaskFlowApp>().packageName)
            putExtra("reset_state", true)
        }
        ActivityScenario.launch<MainActivity>(intent).use {
            composeRule.onNodeWithTag("deeplink-banner")
                .assertTextContains("Access denied", substring = true)
        }
    }

    @RegressionTest
    @Test
    fun authExpiryPreventsSignIn() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java).apply {
            putExtra("reset_state", true)
            putExtra("bug_modes", "auth-expiry")
        }
        ActivityScenario.launch<MainActivity>(intent).use {
            composeRule.onNodeWithTag("role-member").performClick()
            composeRule.onNodeWithTag("login-submit").performClick()
            composeRule.onNodeWithTag("auth-status")
                .assertTextContains("Session expired", substring = true)
        }
    }
}
