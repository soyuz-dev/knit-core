package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ResettableLazyTest {
    @Test
    fun `does not initialize immediately`() {
        var calls = 0

        val lazy = resettableLazy {
            calls++
            42
        }

        assertEquals(0, calls)
        assertFalse(lazy.isInitialized())
    }

    @Test
    fun `initializes on first access`() {
        var calls = 0

        val lazy = resettableLazy {
            calls++
            42
        }

        assertEquals(42, lazy.value)
        assertEquals(1, calls)
        assertTrue(lazy.isInitialized())
    }

    @Test
    fun `caches initialized value`() {
        var calls = 0

        val lazy = resettableLazy { ++calls }

        assertEquals(1, lazy.value)
        assertEquals(1, lazy.value)
        assertEquals(1, calls)
    }

    @Test
    fun `reset invalidates cached value`() {
        var calls = 0

        val lazy = resettableLazy { ++calls }

        assertEquals(1, lazy.value)

        lazy.reset()

        assertFalse(lazy.isInitialized())
        assertEquals(1, calls)

        assertEquals(2, lazy.value)
        assertTrue(lazy.isInitialized())
    }

    @Test
    fun `reset before initialization does nothing`() {
        var calls = 0

        val lazy = resettableLazy { ++calls }

        lazy.reset()

        assertFalse(lazy.isInitialized())
        assertEquals(0, calls)
        assertEquals(1, lazy.value)
    }

    @Test
    fun `repeated resets are allowed`() {
        var calls = 0

        val lazy = resettableLazy { ++calls }

        assertEquals(1, lazy.value)

        lazy.reset()
        lazy.reset()

        assertEquals(2, lazy.value)
        assertEquals(2, calls)
    }

    @Test
    fun `retries initialization after exception`() {
        var calls = 0

        val lazy = resettableLazy {
            calls++

            if (calls == 1) {
                throw IllegalStateException("Failed")
            }

            42
        }

        assertFailsWith<IllegalStateException> {
            lazy.value
        }

        assertFalse(lazy.isInitialized())
        assertEquals(42, lazy.value)
        assertEquals(2, calls)
    }

    @Test
    fun `caches nullable values`() {
        var calls = 0

        val lazy = resettableLazy<String?> {
            calls++
            null
        }

        assertNull(lazy.value)
        assertNull(lazy.value)
        assertTrue(lazy.isInitialized())
        assertEquals(1, calls)
    }

    @Test
    fun `supports property delegation`() {
        var calls = 0

        val lazy = resettableLazy { ++calls }
        val value by lazy

        assertEquals(1, value)
        assertEquals(1, value)

        lazy.reset()

        assertEquals(2, value)
    }

    @Test
    fun `implements Lazy interface`() {
        val resettable = resettableLazy { 42 }
        val standard: Lazy<Int> = resettable

        assertEquals(42, standard.value)
        assertTrue(standard.isInitialized())
    }
}