package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class RepeatUntilTest {
    @Test
    fun `returns first satisfying result`() {
        var value = 0

        val result = repeatUntil(
            action = { ++value },
            condition = { it >= 5 }
        )

        assertEquals(5, result)
        assertEquals(5, value)
    }

    @Test
    fun `executes at least once`() {
        var calls = 0

        val result = repeatUntil(
            action = { ++calls },
            condition = { true }
        )

        assertEquals(1, result)
        assertEquals(1, calls)
    }

    @Test
    fun `checks condition once per attempt`() {
        var actions = 0
        var checks = 0

        val result = repeatUntil(
            action = { ++actions },
            condition = {
                checks++
                it == 3
            }
        )

        assertEquals(3, result)
        assertEquals(3, actions)
        assertEquals(3, checks)
    }

    @Test
    fun `supports nullable results`() {
        var calls = 0

        val result: String? = repeatUntil(
            action = {
                calls++
                if (calls == 3) "done" else null
            },
            condition = { it != null }
        )

        assertEquals("done", result)
        assertEquals(3, calls)
    }

    @Test
    fun `propagates action exceptions`() {
        val exception = IllegalStateException("Action failed")

        val thrown = assertFailsWith<IllegalStateException> {
            repeatUntil(
                action = { throw exception },
                condition = { true }
            )
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `propagates condition exceptions`() {
        val exception = IllegalArgumentException("Condition failed")

        val thrown = assertFailsWith<IllegalArgumentException> {
            repeatUntil(
                action = { 42 },
                condition = { throw exception }
            )
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `does not execute action after success`() {
        var calls = 0

        val result = repeatUntil(
            action = { ++calls },
            condition = { it == 2 }
        )

        assertEquals(2, result)
        assertEquals(2, calls)
    }
}