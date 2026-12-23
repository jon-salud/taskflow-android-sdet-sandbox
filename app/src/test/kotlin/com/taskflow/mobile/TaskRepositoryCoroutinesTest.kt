package com.taskflow.mobile

import com.taskflow.mobile.data.LoadResult
import com.taskflow.mobile.data.TaskPriority
import com.taskflow.mobile.hooks.SeededDebugTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskRepositoryCoroutinesTest {

    @Test
    fun createArchiveAndResetIsolateState() = runTest {
        val repo = SeededDebugTaskRepository()
        val initial = repo.fetchTasks()
        assertTrue(initial is LoadResult.Success)
        assertEquals(3, (initial as LoadResult.Success).value.size)

        val created = repo.createTask("Write Robolectric check", TaskPriority.HIGH)
        assertTrue(created is LoadResult.Success)
        val createdItem = (created as LoadResult.Success).value
        assertEquals("TF-200", createdItem.id)

        val archived = repo.archiveTask(createdItem.id)
        assertTrue(archived is LoadResult.Success)
        assertTrue((archived as LoadResult.Success).value.archived)

        repo.reset()
        val afterReset = repo.fetchTasks() as LoadResult.Success
        assertEquals(3, afterReset.value.size)
        assertTrue(afterReset.value.none { it.id == "TF-200" })
    }
}
