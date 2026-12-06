package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.test.fail

class MapIfTest {
    @Test
    fun `transforms when condition is true`() {
        assertEquals(10, 5.mapIf(true) { it * 2 })
    }

    @Test
    fun `preserves value when condition is false`() {
        assertEquals(5, 5.mapIf(false) { it * 2 })
    }

    @Test
    fun `does not invoke transform when condition is false`() {
        var calls = 0

        val result = 5.mapIf(false) {
            calls++
            it * 2
        }

        assertEquals(5, result)
        assertEquals(0, calls)
    }

    @Test
    fun `invokes transform exactly once when condition is true`() {
        var calls = 0

        val result = 5.mapIf(true) {
            calls++
            it * 2
        }

        assertEquals(10, result)
        assertEquals(1, calls)
    }

    @Test
    fun `supports nullable receivers`() {
        val value: String? = null

        assertEquals("default", value.mapIf(true) { it ?: "default" })
        assertNull(value.mapIf(false) { "default" })
    }

    @Test
    fun `propagates transform exceptions`() {
        assertFailsWith<IllegalStateException> {
            5.mapIf(true) {
                throw IllegalStateException("Failed")
            }
        }
    }

    @Test
    fun `mapIf transforms receiver when predicate matches`() {
        assertEquals(20, 10.mapIf({ it == 10 }) { it * 2 })
    }

    @Test
    fun `mapIf preserves receiver when predicate does not match`() {
        assertEquals(10, 10.mapIf({ it < 5 }) {
            fail("Unexpected invocation")
        })
    }

    @Test
    fun `mapIf evaluates predicate exactly once`() {
        for (condition in listOf(true, false)) {
            var calls = 0

            10.mapIf({
                calls++
                condition
            }) { it * 2 }

            assertEquals(1, calls)
        }
    }

    @Test
    fun `mapIf passes original receiver to predicate`() {
        val source = mutableListOf(1, 2)
        var called = false

        source.mapIf({
            assertSame(source, it)
            called = true
            false
        }) { fail("Unexpected invocation") }

        assertTrue(called)
    }

    @Test
    fun `mapIf propagates exceptions thrown by predicate`() {
        val error = IllegalStateException("Test")

        val thrown = assertFailsWith<IllegalStateException> {
            10.mapIf({ throw error }) {
                fail("Unexpected invocation")
            }
        }

        assertSame(error, thrown)
    }

    @Test
    fun `mapIf predicate overload supports nullable receivers`() {
        val source: String? = null

        val result = source.mapIf({ it == null }) { "Knit" }

        assertEquals("Knit", result)
    }
}