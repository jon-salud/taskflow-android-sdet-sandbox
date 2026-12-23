package com.taskflow.mobile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.taskflow.mobile.data.LoadResult
import com.taskflow.mobile.data.TaskItem
import com.taskflow.mobile.data.TaskPriority
import com.taskflow.mobile.ui.TaskFlowScaffold
import com.taskflow.mobile.ui.TaskFlowTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val app: TaskFlowApp
        get() = application as TaskFlowApp

    var sessionId by mutableStateOf("mobile-local-demo")
        private set
    var apiBaseUrl by mutableStateOf(TaskFlowApp.DEFAULT_API_BASE_URL)
        private set
    var activeTab by mutableIntStateOf(0)
        private set
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var authStatus by mutableStateOf("Signed out")
        private set
    var permissionStatus by mutableStateOf("Not requested")
        private set
    var confirmStatus by mutableStateOf("Idle")
        private set
    var networkBanner by mutableStateOf<String?>(null)
        private set
    var deepLinkBanner by mutableStateOf<String?>(null)
        private set
    var toastMessage by mutableStateOf<String?>(null)
        private set
    var isLoadingTasks by mutableStateOf(false)
        private set
    var tasks by mutableStateOf<List<TaskItem>>(emptyList())
        private set
    var activeBugModes by mutableStateOf<Set<String>>(emptySet())
        private set
    var showBugDialog by mutableStateOf(false)

    private val requestCameraLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionStatus = if (granted) "Granted" else "Denied"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app.hooks.configureWebViewDebugging()

        sessionId = app.sessionStore.sessionId
        handleIncomingIntent(intent)
        syncBugModes()
        refreshTasks()

        setContent {
            TaskFlowTheme {
                TaskFlowScaffold(activity = this, hooks = app.hooks)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
        syncBugModes()
        refreshTasks()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val outcome = app.hooks.handleIntent(this, intent)
        if (outcome.shouldResetState) {
            // Hooks already cleared and re-applied any bug_modes extra from this intent.
            app.sessionStore.clearAll()
            app.repository.reset()
            resetUiFields()
        }
        outcome.sessionId?.let {
            sessionId = it
            app.sessionStore.sessionId = it
        }
        outcome.apiBaseUrl?.let { apiBaseUrl = it }
        outcome.activeTab?.let { activeTab = it }
        if (outcome.deepLinkBanner != null) {
            deepLinkBanner = outcome.deepLinkBanner
        }
    }

    fun syncBugModes() {
        activeBugModes = app.hooks.activeBugModes
        networkBanner = if ("api-500" in activeBugModes) {
            "HTTP 500 from API sandbox: offline retry queue active"
        } else {
            null
        }
    }

    fun selectTab(index: Int) {
        activeTab = index
    }

    fun fillRole(role: String) {
        val creds = app.hooks.roleCredentials(role) ?: return
        email = creds.first
        password = creds.second
    }

    fun performLogin() {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || password.isEmpty()) {
            authStatus = "Email and password required"
            return
        }
        val hookError = app.hooks.onLoginAttempt(trimmedEmail, password)
        if (hookError != null) {
            app.sessionStore.currentRole = null
            authStatus = hookError
            return
        }
        val role = trimmedEmail.substringBefore("@").ifBlank { "member" }
        app.sessionStore.currentRole = role
        authStatus = "Signed in as $role"
        activeTab = 1
        refreshTasks()
    }

    fun performBiometricStubLogin() {
        if (!app.hooks.isDebugHooksEnabled) return
        fillRole("member")
        app.sessionStore.currentRole = "member"
        authStatus = "Signed in via Biometric Stub (member)"
        activeTab = 1
        refreshTasks()
    }

    fun refreshTasks() {
        syncBugModes()
        if ("api-500" in activeBugModes) {
            networkBanner = "HTTP 500 from API sandbox: offline retry queue active"
            return
        }
        if ("background-anr-crash" in activeBugModes) {
            Log.e(TAG, "[FATAL_WORKER] Simulated background sync ANR / crash in background-anr-crash mode")
        }
        lifecycleScope.launch {
            if ("slow-hydration" in activeBugModes) {
                isLoadingTasks = true
                delay(2200L)
            }
            when (val result = app.repository.fetchTasks()) {
                is LoadResult.Success -> {
                    tasks = if ("dom-reorder" in activeBugModes) {
                        result.value.reversed()
                    } else {
                        result.value
                    }
                    networkBanner = null
                }
                is LoadResult.Failure -> {
                    networkBanner = result.message
                }
            }
            isLoadingTasks = false
        }
    }

    fun createTask(title: String, priority: TaskPriority) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        if ("race-condition" in activeBugModes && tasks.any { it.title == clean && !it.archived }) {
            showBannerToast("Race conflict: duplicate write")
            return
        }
        lifecycleScope.launch {
            when (val result = app.repository.createTask(clean, priority)) {
                is LoadResult.Success -> {
                    refreshTasks()
                    showBannerToast("Created ${result.value.id}")
                }
                is LoadResult.Failure -> {
                    showBannerToast("Failed: ${result.message}")
                }
            }
        }
    }

    fun archiveTask(id: String) {
        lifecycleScope.launch {
            when (val result = app.repository.archiveTask(id)) {
                is LoadResult.Success -> {
                    refreshTasks()
                    showBannerToast("Archived ${result.value.id}")
                }
                is LoadResult.Failure -> {
                    showBannerToast("Failed: ${result.message}")
                }
            }
        }
    }

    fun requestCameraPermission() {
        if ("permission-deny-loop" in activeBugModes) {
            permissionStatus = "Denied (permission-deny-loop active)"
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            permissionStatus = "Granted"
        } else {
            requestCameraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun updateConfirmStatus(result: String) {
        confirmStatus = result
    }

    private fun showBannerToast(message: String) {
        toastMessage = message
        val delayMs = if ("stale-toast" in activeBugModes) 900L else 2500L
        lifecycleScope.launch {
            delay(delayMs)
            if (toastMessage == message) {
                toastMessage = null
            }
        }
    }

    fun resetUiFields() {
        sessionId = app.sessionStore.sessionId
        apiBaseUrl = TaskFlowApp.DEFAULT_API_BASE_URL
        activeTab = 0
        email = ""
        password = ""
        authStatus = "Signed out"
        permissionStatus = "Not requested"
        confirmStatus = "Idle"
        networkBanner = null
        deepLinkBanner = null
        toastMessage = null
        isLoadingTasks = false
        syncBugModes()
    }

    companion object {
        private const val TAG = "TaskFlowMobile"
    }
}
