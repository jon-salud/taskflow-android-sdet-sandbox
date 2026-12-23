package com.taskflow.mobile

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.taskflow.mobile.annotations.SmokeTest
import com.taskflow.mobile.data.LoadResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StateIsolationAndSafetyTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetState() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as TaskFlowApp
        composeRule.runOnUiThread {
            app.resetAllState()
            composeRule.activity.resetUiFields()
            composeRule.activity.refreshTasks()
        }
    }

    @SmokeTest
    @Test
    fun debugBuildExposesHooksWhileResetClearsState() = runTest {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as TaskFlowApp
        assertEquals(BuildConfig.DEBUG, app.hooks.isDebugHooksEnabled)

        val items = app.repository.fetchTasks() as LoadResult.Success
        assertEquals(3, items.value.size)
        assertTrue(app.hooks.activeBugModes.isEmpty())
        composeRule.onNodeWithTag("session-header").assertExists()
    }
}
