package com.taskflow.mobile.data

enum class TaskPriority(val wireName: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    companion object {
        fun fromWire(value: String): TaskPriority =
            entries.firstOrNull { it.wireName.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

data class TaskItem(
    val id: String,
    val title: String,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val archived: Boolean = false
)

sealed interface LoadResult<out T> {
    data class Success<T>(val value: T) : LoadResult<T>
    data class Failure(val code: Int, val message: String) : LoadResult<Nothing>
}
