package com.taskflow.mobile

import com.taskflow.mobile.data.TaskIdValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskIdValidatorTest {

    @Test
    fun acceptsValidTaskIds() {
        assertTrue(TaskIdValidator.isValid("TF-101"))
        assertTrue(TaskIdValidator.isValid(" TF-99999 "))
    }

    @Test
    fun rejectsMalformedTaskIds() {
        assertFalse(TaskIdValidator.isValid(null))
        assertFalse(TaskIdValidator.isValid(""))
        assertFalse(TaskIdValidator.isValid("TF-012"))
        assertFalse(TaskIdValidator.isValid("tf-101"))
        assertFalse(TaskIdValidator.isValid("TASK-101"))
    }

    @Test
    fun normalizesLowercaseAndWhitespace() {
        assertEquals("TF-205", TaskIdValidator.normalizeOrNull("  tf-205  "))
        assertNull(TaskIdValidator.normalizeOrNull("bad-id"))
    }
}
