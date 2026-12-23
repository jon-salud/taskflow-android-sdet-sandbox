package com.taskflow.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.mobile.MainActivity
import com.taskflow.mobile.hooks.TaskFlowHooks

@Composable
fun TaskFlowScaffold(
    activity: MainActivity,
    hooks: TaskFlowHooks
) {
    val tabLabels = listOf(
        "Login" to "login-tab",
        "Tasks" to "tasks-tab",
        "Dialogs" to "dialogs-tab",
        "Report" to "webview-tab"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaskFlowColors.Surface)
            .safeDrawingPadding()
            .semantics { testTagsAsResourceId = true }
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TaskFlow // ${activity.sessionId}",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TaskFlowColors.Text,
                modifier = Modifier
                    .weight(1f)
                    .testTag("session-header")
            )
            if (hooks.isDebugHooksEnabled) {
                hooks.BugModesButton(
                    count = activity.activeBugModes.size,
                    onClick = { activity.showBugDialog = true }
                )
            }
        }
        HorizontalDivider(color = TaskFlowColors.Border)

        // Network banner
        activity.networkBanner?.let { banner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TaskFlowColors.BannerOrangeBg)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = banner,
                    color = TaskFlowColors.BannerOrangeText,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("offline-retry-banner")
                )
                TextButton(
                    onClick = { activity.refreshTasks() },
                    modifier = Modifier.testTag("retry-sync-btn")
                ) {
                    Text("Retry", color = TaskFlowColors.BannerOrangeText)
                }
            }
        }

        // Deep link banner
        activity.deepLinkBanner?.let { banner ->
            Text(
                text = banner,
                color = TaskFlowColors.BannerBlueText,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TaskFlowColors.BannerBlueBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("deeplink-banner")
            )
        }

        // Main content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(TaskFlowColors.Bg)
        ) {
            when (activity.activeTab) {
                0 -> LoginScreen(activity = activity, showDebugAuth = hooks.isDebugHooksEnabled)
                1 -> TasksScreen(activity = activity)
                2 -> DialogsScreen(activity = activity)
                else -> ReportWebViewScreen(
                    sessionId = activity.sessionId,
                    slowWebView = "webview-delay" in activity.activeBugModes
                )
            }
        }

        HorizontalDivider(color = TaskFlowColors.Border)

        // Bottom navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TaskFlowColors.Surface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabLabels.forEachIndexed { index, (label, tag) ->
                val selected = activity.activeTab == index
                TextButton(
                    onClick = { activity.selectTab(index) },
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (selected) TaskFlowColors.AccentSoft else Color.Transparent,
                        contentColor = if (selected) TaskFlowColors.Accent else TaskFlowColors.Muted
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tag)
                ) {
                    Text(
                        text = label,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (hooks.isDebugHooksEnabled && activity.showBugDialog) {
        hooks.BugModesModal(
            onDismiss = {
                activity.showBugDialog = false
                activity.syncBugModes()
            },
            onModesChanged = { activity.syncBugModes() }
        )
    }
}
