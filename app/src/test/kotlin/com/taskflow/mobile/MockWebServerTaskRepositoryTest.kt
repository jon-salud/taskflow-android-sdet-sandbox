package com.taskflow.mobile

import com.taskflow.mobile.data.HttpTaskRepository
import com.taskflow.mobile.data.LoadResult
import com.taskflow.mobile.data.TaskPriority
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MockWebServerTaskRepositoryTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun fetchTasksParsesJsonAndSendsSessionHeader() = runTest {
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body("""[{"id":"TF-101","title":"Stubbed task","priority":"high","archived":false}]""")
                .build()
        )
        val repo = HttpTaskRepository(
            baseUrl = server.url("/").toString(),
            sessionId = "session-local-42"
        )

        val result = repo.fetchTasks()
        assertTrue(result is LoadResult.Success)
        val items = (result as LoadResult.Success).value
        assertEquals(1, items.size)
        assertEquals("TF-101", items.first().id)
        assertEquals(TaskPriority.HIGH, items.first().priority)

        val recorded = server.takeRequest()
        assertEquals("/api/v1/tasks", recorded.target)
        assertEquals("session-local-42", recorded.headers["X-Session-Id"])
    }

    @Test
    fun fetchTasksReturnsFailureOnHttp500() = runTest {
        server.enqueue(MockResponse.Builder().code(500).body("""{"error":"boom"}""").build())
        val repo = HttpTaskRepository(
            baseUrl = server.url("/").toString(),
            sessionId = "session-err"
        )

        val result = repo.fetchTasks()
        assertTrue(result is LoadResult.Failure)
        assertEquals(500, (result as LoadResult.Failure).code)
    }

    @Test
    fun createAndArchiveSendExpectedRequests() = runTest {
        server.enqueue(
            MockResponse.Builder()
                .code(201)
                .body("""{"id":"TF-301","title":"New task","priority":"low","archived":false}""")
                .build()
        )
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .body("""{"id":"TF-301","title":"New task","priority":"low","archived":true}""")
                .build()
        )
        val repo = HttpTaskRepository(
            baseUrl = server.url("/").toString(),
            sessionId = "session-crud"
        )

        val created = repo.createTask("New task", TaskPriority.LOW) as LoadResult.Success
        assertEquals("TF-301", created.value.id)
        val createReq = server.takeRequest()
        assertEquals("POST", createReq.method)
        assertEquals("/api/v1/tasks", createReq.target)

        val archived = repo.archiveTask("TF-301") as LoadResult.Success
        assertTrue(archived.value.archived)
        val archiveReq = server.takeRequest()
        assertEquals("POST", archiveReq.method)
        assertEquals("/api/v1/tasks/TF-301/archive", archiveReq.target)
    }
}
