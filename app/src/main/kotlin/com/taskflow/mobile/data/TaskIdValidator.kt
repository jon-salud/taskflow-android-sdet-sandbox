package com.taskflow.mobile.data

object TaskIdValidator {
    private val TASK_ID_REGEX = Regex("^TF-[1-9][0-9]{2,4}$")

    fun isValid(raw: String?): Boolean {
        val candidate = raw?.trim().orEmpty()
        return TASK_ID_REGEX.matches(candidate)
    }

    fun normalizeOrNull(raw: String?): String? {
        val candidate = raw?.trim()?.uppercase().orEmpty()
        return candidate.takeIf { TASK_ID_REGEX.matches(it) }
    }
}
