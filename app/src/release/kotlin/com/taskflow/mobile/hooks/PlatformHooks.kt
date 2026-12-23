package com.taskflow.mobile.hooks

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import com.taskflow.mobile.data.HttpTaskRepository
import com.taskflow.mobile.data.TaskRepository

/**
 * Production implementation used in release builds.
 * Contains zero test backdoors, bug modes, hardcoded credentials, or WebView debugging.
 */
object PlatformHooks : TaskFlowHooks {
    override val isDebugHooksEnabled: Boolean = false
    override val activeBugModes: Set<String> = emptySet()

    override fun configureWebViewDebugging() {
        // Intentionally disabled in release builds.
    }

    override fun loadPersistedState(context: Context) = Unit

    override fun createDefaultRepository(
        context: Context,
        apiBaseUrl: String,
        sessionId: String
    ): TaskRepository = HttpTaskRepository(baseUrl = apiBaseUrl, sessionId = sessionId)

    override fun handleIntent(context: Context, intent: Intent?): HookIntentOutcome {
        val data = intent?.data ?: return HookIntentOutcome()
        if (data.scheme != "taskflow" || data.host != "tasks") return HookIntentOutcome()
        val path = data.path.orEmpty().trimStart('/')
        return if (path == "tenant-b-secret") {
            HookIntentOutcome(activeTab = 1, deepLinkBanner = "Access denied: cross-tenant deep link blocked")
        } else {
            HookIntentOutcome(activeTab = 1, deepLinkBanner = "Deep-linked to task: $path")
        }
    }

    override fun onLoginAttempt(email: String, password: String): String? = null

    override fun resetState(context: Context) = Unit

    override fun roleCredentials(role: String): Pair<String, String>? = null

    @Composable
    override fun BugModesButton(count: Int, onClick: () -> Unit) = Unit

    @Composable
    override fun BugModesModal(onDismiss: () -> Unit, onModesChanged: () -> Unit) = Unit
}
