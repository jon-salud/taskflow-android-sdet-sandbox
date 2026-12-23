package com.taskflow.mobile.hooks

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import com.taskflow.mobile.data.TaskRepository

data class HookIntentOutcome(
    val sessionId: String? = null,
    val apiBaseUrl: String? = null,
    val activeTab: Int? = null,
    val deepLinkBanner: String? = null,
    val shouldResetState: Boolean = false
)

/**
 * Clean boundary separating production behavior (src/release) from
 * opt-in training/testability hooks (src/debug).
 */
interface TaskFlowHooks {
    val isDebugHooksEnabled: Boolean
    val activeBugModes: Set<String>

    fun configureWebViewDebugging()
    fun loadPersistedState(context: Context)
    fun createDefaultRepository(context: Context, apiBaseUrl: String, sessionId: String): TaskRepository
    fun handleIntent(context: Context, intent: Intent?): HookIntentOutcome
    fun onLoginAttempt(email: String, password: String): String?
    fun resetState(context: Context)
    fun roleCredentials(role: String): Pair<String, String>?

    @Composable
    fun BugModesButton(count: Int, onClick: () -> Unit)

    @Composable
    fun BugModesModal(onDismiss: () -> Unit, onModesChanged: () -> Unit)
}
