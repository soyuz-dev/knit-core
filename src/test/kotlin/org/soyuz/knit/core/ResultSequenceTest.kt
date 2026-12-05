package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class ResultSequenceTest {
    @Test
    fun `combines successful results`() {
        val results = listOf(
            Result.success(1),
            Result.success(2),
            Result.success(3)
        )

        assertEquals(
            Result.success(listOf(1, 2, 3)),
            results.sequence()
        )
    }

    @Test
    fun `returns successful empty list for empty iterable`() {
        val results = emptyList<Result<Int>>()

        assertEquals(
            Result.success(emptyList()),
            results.sequence()
        )
    }

    @Test
    fun `preserves iteration order`() {
        val results = listOf(
            Result.success("third"),
            Result.success("first"),
            Result.success("second")
        )

        assertEquals(
            listOf("third", "first", "second"),
            results.sequence().getOrThrow()
        )
    }

    @Test
    fun `returns first failure`() {
        val first = IllegalArgumentException("First")
        val second = IllegalStateException("Second")

        val results = listOf(
            Result.success(1),
            Result.failure(first),
            Result.failure(second)
        )

        assertSame(
            first,
            results.sequence().exceptionOrNull()
        )
    }

    @Test
    fun `preserves original exception instance`() {
        val exception = IllegalStateException("Failure")

        val results = listOf(
            Result.failure<Int>(exception)
        )

        assertSame(
            exception,
            results.sequence().exceptionOrNull()
        )
    }

    @Test
    fun `supports nullable success values`() {
        val results = listOf(
            Result.success<String?>(null),
            Result.success("hello")
        )

        assertEquals(
            listOf(null, "hello"),
            results.sequence().getOrThrow()
        )
    }

    @Test
    fun `stops iterating after first failure`() {
        val exception = IllegalStateException("Failure")
        var visited = 0

        val results = sequence {
            visited++
            yield(Result.success(1))

            visited++
            yield(Result.failure<Int>(exception))

            visited++
            yield(Result.success(3))
        }.asIterable()

        val combined = results.sequence()

        assertSame(exception, combined.exceptionOrNull())
        assertEquals(2, visited)
    }

    @Test
    fun `does not modify source collection`() {
        val results = mutableListOf(
            Result.success(1),
            Result.success(2)
        )

        val combined = results.sequence()

        assertEquals(listOf(1, 2), combined.getOrThrow())
        assertEquals(2, results.size)
        assertEquals(1, results[0].getOrThrow())
        assertEquals(2, results[1].getOrThrow())
    }
}