package com.taskflow.mobile

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.web.assertion.WebViewAssertions.webMatches
import androidx.test.espresso.web.sugar.Web.onWebView
import androidx.test.espresso.web.webdriver.DriverAtoms.findElement
import androidx.test.espresso.web.webdriver.DriverAtoms.getText
import androidx.test.espresso.web.webdriver.DriverAtoms.webClick
import androidx.test.espresso.web.webdriver.Locator
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.taskflow.mobile.annotations.RegressionTest
import org.hamcrest.Matchers.containsString
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HybridInteropTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @RegressionTest
    @Test
    fun espressoWebInteractsWithHybridWebViewInsideCompose() {
        composeRule.onNodeWithTag("webview-tab").performClick()
        composeRule.waitForIdle()

        onWebView()
            .withElement(findElement(Locator.ID, "export-csv-btn"))
            .perform(webClick())

        onWebView()
            .withElement(findElement(Locator.ID, "report-status"))
            .check(webMatches(getText(), containsString("Exported CSV")))
    }

    @RegressionTest
    @Test
    fun uiAutomatorSeesComposeResourceIdViaTestTagsAsResourceId() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val node = device.wait(Until.findObject(By.res("login-submit")), 5_000)
        assertNotNull("Expected Compose testTag login-submit to be exposed as UI Automator resource-id", node)
    }
}
