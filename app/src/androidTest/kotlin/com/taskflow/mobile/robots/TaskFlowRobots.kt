package com.taskflow.mobile.robots

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput

class LoginRobot(private val rule: ComposeTestRule) {
    fun tapRole(role: String): LoginRobot {
        rule.onNodeWithTag("role-$role").performClick()
        return this
    }

    fun enterEmail(value: String): LoginRobot {
        rule.onNodeWithTag("email-input").performTextClearance()
        rule.onNodeWithTag("email-input").performTextInput(value)
        return this
    }

    fun enterPassword(value: String): LoginRobot {
        rule.onNodeWithTag("password-input").performTextClearance()
        rule.onNodeWithTag("password-input").performTextInput(value)
        return this
    }

    fun submit(): LoginRobot {
        rule.onNodeWithTag("login-submit").performClick()
        return this
    }

    fun assertAuthStatus(expected: String): LoginRobot {
        rule.onNodeWithTag("auth-status").assertTextContains(expected, substring = true)
        return this
    }
}

class TasksRobot(private val rule: ComposeTestRule) {
    fun openTab(): TasksRobot {
        rule.onNodeWithTag("tasks-tab").performClick()
        return this
    }

    fun assertListVisible(): TasksRobot {
        rule.onNodeWithTag("tasks-scroll-list").assertIsDisplayed()
        return this
    }

    fun assertTaskVisible(taskId: String): TasksRobot {
        rule.onNodeWithTag("tasks-scroll-list").performScrollToNode(hasTestTag("task-card-$taskId"))
        rule.onNodeWithTag("task-card-$taskId").assertIsDisplayed()
        return this
    }

    fun assertTaskTitleUnmerged(taskId: String, expectedTitle: String): TasksRobot {
        rule.onNodeWithTag("task-title-$taskId", useUnmergedTree = true)
            .assertTextContains(expectedTitle, substring = true)
        return this
    }

    fun createTask(title: String, priority: String = "medium"): TasksRobot {
        rule.onNodeWithTag("open-create-task").performClick()
        rule.onNodeWithTag("task-title-input").performTextInput(title)
        rule.onNodeWithTag("task-priority-picker").performClick()
        rule.onNodeWithTag("priority-option-$priority").performClick()
        rule.onNodeWithTag("save-task-btn").performClick()
        return this
    }

    fun archiveTask(taskId: String): TasksRobot {
        rule.onNodeWithTag("task-archive-$taskId", useUnmergedTree = true).performClick()
        return this
    }

    fun assertToastContains(expected: String): TasksRobot {
        rule.onNodeWithTag("status-toast").assertTextContains(expected, substring = true)
        return this
    }

    fun refresh(): TasksRobot {
        rule.onNodeWithTag("refresh-tasks-btn").performClick()
        return this
    }
}

class DialogsRobot(private val rule: ComposeTestRule) {
    fun openTab(): DialogsRobot {
        rule.onNodeWithTag("dialogs-tab").performClick()
        return this
    }

    fun openConfirmDialog(): DialogsRobot {
        rule.onNodeWithTag("open-confirm-dialog").performClick()
        return this
    }

    fun confirm(): DialogsRobot {
        rule.onNodeWithTag("confirm-dialog-positive").performClick()
        return this
    }

    fun assertConfirmStatus(expected: String): DialogsRobot {
        rule.onNodeWithTag("confirm-status").assertTextContains(expected, substring = true)
        return this
    }
}

fun ComposeTestRule.loginRobot(block: LoginRobot.() -> Unit) = LoginRobot(this).apply(block)
fun ComposeTestRule.tasksRobot(block: TasksRobot.() -> Unit) = TasksRobot(this).apply(block)
fun ComposeTestRule.dialogsRobot(block: DialogsRobot.() -> Unit) = DialogsRobot(this).apply(block)
