package com.taskflow.mobile.hooks

import android.content.Context
import android.content.Intent
import android.util.Log
import android.webkit.WebView
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import com.taskflow.mobile.data.LoadResult
import com.taskflow.mobile.data.TaskItem
import com.taskflow.mobile.data.TaskPriority
import com.taskflow.mobile.data.TaskRepository
import com.taskflow.mobile.ui.TaskFlowColors

class SeededDebugTaskRepository : TaskRepository {
    private val items = mutableListOf<TaskItem>()
    private var nextId = 200

    init {
        reset()
    }

    override suspend fun fetchTasks(): LoadResult<List<TaskItem>> =
        LoadResult.Success(items.toList())

    override suspend fun createTask(title: String, priority: TaskPriority): LoadResult<TaskItem> {
        val item = TaskItem(
            id = "TF-${nextId++}",
            title = title.trim(),
            priority = priority
        )
        items.add(0, item)
        return LoadResult.Success(item)
    }

    override suspend fun archiveTask(id: String): LoadResult<TaskItem> {
        val idx = items.indexOfFirst { it.id == id }
        if (idx < 0) return LoadResult.Failure(404, "Task not found: $id")
        val updated = items[idx].copy(archived = true)
        items[idx] = updated
        return LoadResult.Success(updated)
    }

    override fun reset() {
        nextId = 200
        items.clear()
        items.addAll(
            listOf(
                TaskItem("TF-101", "Verify Compose semantics tree", TaskPriority.HIGH),
                TaskItem("TF-102", "Replace Thread.sleep waits", TaskPriority.MEDIUM),
                TaskItem("TF-103", "Mask sensitive login logs", TaskPriority.HIGH)
            )
        )
    }
}

/**
 * Debug-only implementation containing opt-in bug modes, quick-fill role helpers,
 * intent extras, and WebView remote debugging. Excluded from release builds.
 */
object PlatformHooks : TaskFlowHooks {
    private const val TAG = "TaskFlowMobile"
    private const val PREFS_NAME = "taskflow_debug_prefs"
    private const val KEY_BUG_MODES = "bug_modes"

    val ALL_BUG_MODES = listOf(
        "auth-expiry",
        "cross-tenant-deeplink",
        "sensitive-log-leak",
        "missing-a11y-id",
        "dom-reorder",
        "slow-hydration",
        "stale-toast",
        "permission-deny-loop",
        "webview-delay",
        "api-500",
        "small-screen-clip",
        "race-condition",
        "background-anr-crash"
    )

    private val modes = linkedSetOf<String>()

    override val isDebugHooksEnabled: Boolean = true
    override val activeBugModes: Set<String>
        get() = modes.toSet()

    override fun configureWebViewDebugging() {
        WebView.setWebContentsDebuggingEnabled(true)
    }

    override fun loadPersistedState(context: Context) {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BUG_MODES, "")
            .orEmpty()
        applyBugModeString(context, saved)
    }

    override fun createDefaultRepository(
        context: Context,
        apiBaseUrl: String,
        sessionId: String
    ): TaskRepository = SeededDebugTaskRepository()

    override fun handleIntent(context: Context, intent: Intent?): HookIntentOutcome {
        if (intent == null) return HookIntentOutcome()
        val extraSession = intent.getStringExtra("session_id")?.takeIf { it.isNotBlank() }
        val extraApi = intent.getStringExtra("api_base_url")?.takeIf { it.isNotBlank() }
        val shouldReset = intent.getBooleanExtra("reset_state", false)
        if (shouldReset) {
            resetState(context)
        }
        val extraModes = intent.getStringExtra("bug_modes")
        if (extraModes != null) {
            applyBugModeString(context, extraModes)
        }

        val data = intent.data
        var tab: Int? = null
        var banner: String? = null
        var resolvedSession = extraSession

        if (data != null && data.scheme == "taskflow") {
            val host = data.host.orEmpty()
            val path = data.path.orEmpty().trimStart('/')
            when (host) {
                "bug-mode" -> {
                    val modeParam = data.getQueryParameter("mode").orEmpty()
                    applyBugModeString(context, modeParam)
                    banner = "Bug modes set: ${modes.joinToString(", ")}"
                }
                "session" -> if (path.isNotEmpty()) {
                    resolvedSession = path
                    banner = "Session set: $path"
                }
                "tasks" -> {
                    tab = 1
                    banner = if (path == "tenant-b-secret") {
                        if (modes.contains("cross-tenant-deeplink")) {
                            "BUG: Opened Tenant-B Secret Task via deep link!"
                        } else {
                            "Access denied: cross-tenant deep link blocked"
                        }
                    } else {
                        "Deep-linked to task: $path"
                    }
                }
            }
        }

        return HookIntentOutcome(
            sessionId = resolvedSession,
            apiBaseUrl = extraApi,
            activeTab = tab,
            deepLinkBanner = banner,
            shouldResetState = shouldReset
        )
    }

    override fun onLoginAttempt(email: String, password: String): String? {
        if (modes.contains("sensitive-log-leak")) {
            Log.d(TAG, "[DEBUG_LEAK] email=$email password=$password")
        }
        if (modes.contains("auth-expiry")) {
            return "Session expired (auth-expiry bug mode)"
        }
        return null
    }

    override fun resetState(context: Context) {
        modes.clear()
        saveModes(context)
    }

    override fun roleCredentials(role: String): Pair<String, String>? {
        if (role !in listOf("admin", "member", "viewer")) return null
        return "$role@taskflow.local" to "TaskFlow-$role-Pass1!"
    }

    fun setBugMode(context: Context, mode: String, enabled: Boolean) {
        if (enabled) modes.add(mode) else modes.remove(mode)
        saveModes(context)
    }

    private fun applyBugModeString(context: Context, raw: String) {
        modes.clear()
        raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { modes.add(it) }
        saveModes(context)
    }

    private fun saveModes(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BUG_MODES, modes.joinToString(","))
            .commit()
    }

    @Composable
    override fun BugModesButton(count: Int, onClick: () -> Unit) {
        OutlinedButton(
            onClick = onClick,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (count > 0) TaskFlowColors.WarnSoft else TaskFlowColors.Bg,
                contentColor = if (count > 0) TaskFlowColors.Warn else TaskFlowColors.Muted
            ),
            modifier = Modifier.testTag("open-bug-modes")
        ) {
            Text(text = "Bugs ($count)", fontSize = 12.sp)
        }
    }

    @Composable
    override fun BugModesModal(onDismiss: () -> Unit, onModesChanged: () -> Unit) {
        BugModesDialog(onDismiss = onDismiss, onModesChanged = onModesChanged)
    }
}
