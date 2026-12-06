package org.soyuz.knit.core

import kotlin.test.*

class ResultFlatMapTest {

    @Test
    fun `successful result is transformed into another success`() {
        val result = Result.success(21)
            .flatMap { Result.success(it * 2) }

        assertEquals(Result.success(42), result)
    }

    @Test
    fun `successful result can be transformed into failure`() {
        val exception = IllegalStateException("Failure")

        val result = Result.success(42)
            .flatMap { Result.failure<String>(exception) }

        assertTrue(result.isFailure)
        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `original failure is preserved`() {
        val exception = IllegalStateException("Failure")

        val result = Result.failure<Int>(exception)
            .flatMap { Result.success(it.toString()) }

        assertTrue(result.isFailure)
        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `transform is invoked exactly once on success`() {
        var calls = 0

        Result.success(42).flatMap {
            calls++
            Result.success(it)
        }

        assertEquals(1, calls)
    }

    @Test
    fun `transform is not invoked on failure`() {
        Result.failure<Int>(IllegalStateException()).flatMap<Int, String> {
            fail("Transform should not be invoked")
        }
    }

    @Test
    fun `transform can change the value type`() {
        val result: Result<String> = Result.success(42)
            .flatMap { Result.success(it.toString()) }

        assertEquals(Result.success("42"), result)
    }

    @Test
    fun `nullable input is supported`() {
        val result = Result.success<Int?>(null)
            .flatMap { Result.success(it ?: 42) }

        assertEquals(Result.success(42), result)
    }

    @Test
    fun `nullable output is supported`() {
        val result = Result.success(42)
            .flatMap { Result.success<String?>(null) }

        assertTrue(result.isSuccess)
        assertNull(result.getOrThrow())
    }

    @Test
    fun `exception thrown by transform is propagated`() {
        val exception = IllegalStateException("Failure")

        val thrown = assertFailsWith<IllegalStateException> {
            Result.success(42).flatMap<Int, String> {
                throw exception
            }
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `multiple flatMap operations can be chained`() {
        val result = Result.success(10)
            .flatMap { Result.success(it * 2) }
            .flatMap { Result.success(it + 1) }
            .flatMap { Result.success(it.toString()) }

        assertEquals(Result.success("21"), result)
    }

    @Test
    fun `failure short circuits chained flatMap operations`() {
        val exception = IllegalStateException("Failure")

        val result = Result.success(42)
            .flatMap { Result.failure<Int>(exception) }
            .flatMap<Int, String> {
                fail("Transform should not be invoked")
            }

        assertSame(exception, result.exceptionOrNull())
    }
}