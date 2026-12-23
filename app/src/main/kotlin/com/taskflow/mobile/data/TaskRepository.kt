package com.taskflow.mobile.data

interface TaskRepository {
    suspend fun fetchTasks(): LoadResult<List<TaskItem>>
    suspend fun createTask(title: String, priority: TaskPriority): LoadResult<TaskItem>
    suspend fun archiveTask(id: String): LoadResult<TaskItem>
    fun reset()
}
