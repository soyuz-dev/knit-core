package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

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
}