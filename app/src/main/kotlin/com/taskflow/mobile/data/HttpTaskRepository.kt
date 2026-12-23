package com.taskflow.mobile.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class HttpTaskRepository(
    private val baseUrl: String,
    private val sessionId: String,
    private val client: OkHttpClient = OkHttpClient()
) : TaskRepository {

    override suspend fun fetchTasks(): LoadResult<List<TaskItem>> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/v1/tasks")
            .header("X-Session-Id", sessionId)
            .get()
            .build()
        runCatching {
            client.newCall(request).execute().use { response ->
                val body = response.body.string()
                if (!response.isSuccessful) {
                    return@withContext LoadResult.Failure(response.code, "HTTP ${response.code}")
                }
                val json = JSONArray(body)
                val items = buildList {
                    for (i in 0 until json.length()) {
                        val obj = json.getJSONObject(i)
                        add(
                            TaskItem(
                                id = obj.getString("id"),
                                title = obj.getString("title"),
                                priority = TaskPriority.fromWire(obj.optString("priority", "medium")),
                                archived = obj.optBoolean("archived", false)
                            )
                        )
                    }
                }
                LoadResult.Success(items)
            }
        }.getOrElse { err ->
            LoadResult.Failure(0, err.message ?: "Network error")
        }
    }

    override suspend fun createTask(title: String, priority: TaskPriority): LoadResult<TaskItem> =
        withContext(Dispatchers.IO) {
            val payload = JSONObject()
                .put("title", title.trim())
                .put("priority", priority.wireName)
                .toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/v1/tasks")
                .header("X-Session-Id", sessionId)
                .post(payload)
                .build()

            runCatching {
                client.newCall(request).execute().use { response ->
                    val body = response.body.string()
                    if (!response.isSuccessful) {
                        return@withContext LoadResult.Failure(response.code, "HTTP ${response.code}")
                    }
                    val obj = JSONObject(body)
                    LoadResult.Success(
                        TaskItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            priority = TaskPriority.fromWire(obj.optString("priority", priority.wireName)),
                            archived = obj.optBoolean("archived", false)
                        )
                    )
                }
            }.getOrElse { err ->
                LoadResult.Failure(0, err.message ?: "Network error")
            }
        }

    override suspend fun archiveTask(id: String): LoadResult<TaskItem> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/v1/tasks/$id/archive")
            .header("X-Session-Id", sessionId)
            .post("{}".toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val body = response.body.string()
                if (!response.isSuccessful) {
                    return@withContext LoadResult.Failure(response.code, "HTTP ${response.code}")
                }
                val obj = JSONObject(body)
                LoadResult.Success(
                    TaskItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        priority = TaskPriority.fromWire(obj.optString("priority", "medium")),
                        archived = obj.optBoolean("archived", true)
                    )
                )
            }
        }.getOrElse { err ->
            LoadResult.Failure(0, err.message ?: "Network error")
        }
    }

    override fun reset() {
        // Remote HTTP repository does not store local mutable task fixtures.
    }
}
