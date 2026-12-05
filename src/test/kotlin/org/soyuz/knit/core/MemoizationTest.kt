package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class MemoizationTest {
    @Test
    fun `computes result on first invocation`() {
        var calls = 0

        val function = { x: Int ->
            calls++
            x * 2
        }.memoized()

        assertEquals(10, function(5))
        assertEquals(1, calls)
    }

    @Test
    fun `reuses cached result for same argument`() {
        var calls = 0

        val function = { x: Int ->
            calls++
            x * 2
        }.memoized()

        assertEquals(10, function(5))
        assertEquals(10, function(5))
        assertEquals(1, calls)
    }

    @Test
    fun `computes separately for different arguments`() {
        var calls = 0

        val function = { x: Int ->
            calls++
            x * 2
        }.memoized()

        assertEquals(10, function(5))
        assertEquals(12, function(6))
        assertEquals(2, calls)
    }

    @Test
    fun `uses argument equality rather than identity`() {
        var calls = 0

        val function = { value: List<Int> ->
            calls++
            value.sum()
        }.memoized()

        assertEquals(6, function(listOf(1, 2, 3)))
        assertEquals(6, function(listOf(1, 2, 3)))
        assertEquals(1, calls)
    }

    @Test
    fun `supports nullable arguments`() {
        var calls = 0

        val function = { value: String? ->
            calls++
            value?.length ?: 0
        }.memoized()

        assertEquals(0, function(null))
        assertEquals(0, function(null))
        assertEquals(1, calls)
    }

    @Test
    fun `caches nullable results`() {
        var calls = 0

        val function = { value: Int ->
            calls++
            if (value > 0) null else "negative"
        }.memoized()

        assertNull(function(5))
        assertNull(function(5))
        assertEquals(1, calls)
    }

    @Test
    fun `does not cache exceptions`() {
        var calls = 0

        val function = { _: Int ->
            calls++
            throw IllegalStateException("Failure")
        }.memoized()

        repeat(2) {
            assertFailsWith<IllegalStateException> {
                function(5)
            }
        }

        assertEquals(2, calls)
    }

    @Test
    fun `caches successful result after previous failure`() {
        var calls = 0

        val function = { value: Int ->
            calls++

            if (calls == 1) {
                throw IllegalStateException("Temporary failure")
            }

            value * 2
        }.memoized()

        assertFailsWith<IllegalStateException> {
            function(5)
        }

        assertEquals(10, function(5))
        assertEquals(10, function(5))
        assertEquals(2, calls)
    }

    @Test
    fun `maintains independent caches`() {
        var calls = 0

        val original = { x: Int ->
            calls++
            x * 2
        }

        val first = original.memoized()
        val second = original.memoized()

        assertEquals(10, first(5))
        assertEquals(10, second(5))
        assertEquals(2, calls)

        assertEquals(10, first(5))
        assertEquals(10, second(5))
        assertEquals(2, calls)
    }
}