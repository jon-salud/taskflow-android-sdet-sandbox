package com.taskflow.mobile

import android.app.Application
import com.taskflow.mobile.data.SessionStore
import com.taskflow.mobile.data.TaskRepository
import com.taskflow.mobile.hooks.PlatformHooks
import com.taskflow.mobile.hooks.TaskFlowHooks

class TaskFlowApp : Application() {
    val hooks: TaskFlowHooks = PlatformHooks
    lateinit var sessionStore: SessionStore
        private set
    lateinit var repository: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()
        sessionStore = SessionStore(this)
        hooks.loadPersistedState(this)
        repository = hooks.createDefaultRepository(
            context = this,
            apiBaseUrl = DEFAULT_API_BASE_URL,
            sessionId = sessionStore.sessionId
        )
    }

    fun replaceRepository(newRepository: TaskRepository) {
        repository = newRepository
    }

    fun resetAllState() {
        sessionStore.clearAll()
        hooks.resetState(this)
        repository.reset()
    }

    companion object {
        const val DEFAULT_API_BASE_URL = "http://10.0.2.2:8787"
    }
}
