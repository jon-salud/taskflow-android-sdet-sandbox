package com.taskflow.mobile

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToLog
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.taskflow.mobile.annotations.RegressionTest
import com.taskflow.mobile.annotations.SmokeTest
import com.taskflow.mobile.robots.dialogsRobot
import com.taskflow.mobile.robots.loginRobot
import com.taskflow.mobile.robots.tasksRobot
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginAndTasksComposeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetAppState() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as TaskFlowApp
        composeRule.runOnUiThread {
            app.resetAllState()
            composeRule.activity.resetUiFields()
            composeRule.activity.refreshTasks()
        }
    }

    @SmokeTest
    @Test
    fun loginShowsSeededTasksAndSupportsUnmergedSemanticsLookup() {
        composeRule.loginRobot {
            tapRole("admin")
            submit()
        }
        composeRule.tasksRobot {
            assertListVisible()
            assertTaskVisible("TF-101")
            assertTaskTitleUnmerged("TF-101", "Verify Compose semantics tree")
        }
        composeRule.onRoot(useUnmergedTree = true).printToLog("TaskFlowSemantics")
    }

    @RegressionTest
    @Test
    fun createAndArchiveTaskUpdatesList() {
        composeRule.loginRobot {
            tapRole("member")
            submit()
        }
        composeRule.tasksRobot {
            createTask("Audit release build flags", priority = "high")
            waitUntilCreateToast()
            assertTaskVisible("TF-200")
            archiveTask("TF-200")
            assertToastContains("Archived TF-200")
        }
    }

    @SmokeTest
    @Test
    fun confirmDialogUpdatesStatus() {
        composeRule.dialogsRobot {
            openTab()
            openConfirmDialog()
            confirm()
            assertConfirmStatus("Confirmed")
        }
    }

    private fun waitUntilCreateToast() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("status-toast").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
