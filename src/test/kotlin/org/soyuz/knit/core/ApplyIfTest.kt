package org.soyuz.knit.core

import kotlin.test.*

class ApplyIfTest {

    @Test
    fun `applyIf executes block when condition is true`() {
        val source = mutableListOf(1, 2)

        source.applyIf(true) { add(3) }

        assertEquals(listOf(1, 2, 3), source)
    }

    @Test
    fun `applyIf skips block when condition is false`() {
        val source = mutableListOf(1, 2)

        source.applyIf(false) { fail("Unexpected invocation") }

        assertEquals(listOf(1, 2), source)
    }

    @Test
    fun `applyIf returns original receiver regardless of condition`() {
        val source = mutableListOf(1, 2)

        assertSame(source, source.applyIf(true) {})
        assertSame(source, source.applyIf(false) {})
    }

    @Test
    fun `applyIf invokes block exactly once`() {
        var calls = 0

        Unit.applyIf(true) { calls++ }

        assertEquals(1, calls)
    }

    @Test
    fun `applyIf propagates exceptions thrown by block`() {
        val error = IllegalStateException("Test")

        val thrown = assertFailsWith<IllegalStateException> {
            Unit.applyIf(true) { throw error }
        }

        assertSame(error, thrown)
    }

    @Test
    fun `applyIf supports nullable receivers`() {
        val source: String? = null
        var called = false

        val result = source.applyIf(true) {
            assertNull(this)
            called = true
        }

        assertTrue(called)
        assertNull(result)
    }

    @Test
    fun `applyIf executes block when predicate matches`() {
        val source = mutableListOf(1, 2)

        val result = source.applyIf({ it.size == 2 }) {
            add(3)
        }

        assertEquals(listOf(1, 2, 3), result)
        assertSame(source, result)
    }

    @Test
    fun `applyIf skips block when predicate does not match`() {
        val source = mutableListOf(1, 2)

        val result = source.applyIf({ it.isEmpty() }) {
            fail("Unexpected invocation")
        }

        assertSame(source, result)
        assertEquals(listOf(1, 2), result)
    }

    @Test
    fun `applyIf evaluates predicate exactly once`() {
        for (condition in listOf(true, false)) {
            var calls = 0

            Unit.applyIf({
                calls++
                condition
            }) {}

            assertEquals(1, calls)
        }
    }

    @Test
    fun `applyIf passes original receiver to predicate`() {
        val source = mutableListOf(1, 2)

        source.applyIf({
            assertSame(source, it)
            true
        }) {}
    }

    @Test
    fun `applyIf propagates exceptions thrown by predicate`() {
        val error = IllegalStateException("Test")

        val thrown = assertFailsWith<IllegalStateException> {
            Unit.applyIf({ throw error }) {
                fail("Unexpected invocation")
            }
        }

        assertSame(error, thrown)
    }

    @Test
    fun `applyIf predicate overload supports nullable receivers`() {
        val source: String? = null
        var called = false

        val result = source.applyIf({ it == null }) {
            assertNull(this)
            called = true
        }

        assertTrue(called)
        assertNull(result)
    }
}