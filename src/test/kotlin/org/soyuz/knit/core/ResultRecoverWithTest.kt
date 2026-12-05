package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ResultRecoverWithTest {
    @Test
    fun `recoverWith preserves successful result`() {
        val t = Result.success("Test123")
        val r = t.recoverWith {
            Result.failure(it)
        }

        assertEquals(t, r)
    }

    @Test
    fun `recoverWith does not invoke transform on success`() {
        val t = Result.success("Test123")
        var count = 0
        val transform: (Throwable) -> Result<String> = { count++; Result.failure(it) }
        val r = t.recoverWith(transform)

        assertEquals(t, r)
        assertEquals(0, count)
    }

    @Test
    fun `recoverWith recovers failure with success`() {
        val e = IllegalStateException("Test234")
        val m = "dasfa"
        val t = Result.failure<String>(e)
        val r = t.recoverWith { Result.success(m) }

        assertTrue(r.isSuccess)
        assertEquals(m, r.getOrThrow())
    }

    @Test
    fun `recoverWith recovers failure with another failure`() {
        val e = IllegalStateException("Test234")
        val e2 = IllegalArgumentException("dasfa")
        val t = Result.failure<String>(e)
        val r = t.recoverWith { Result.failure(e2) }

        assertTrue(r.isFailure)
        assertSame(e2, r.exceptionOrNull())
    }

    @Test
    fun `recoverWith passes original exception to transform`() {
        val e = IllegalStateException("Test234")
        val t = Result.failure<String>(e)
        var called = false
        t.recoverWith {
            assertSame(e, it)
            called = true
            Result.failure(it)
        }
        assertTrue(called)
    }

    @Test
    fun `recoverWith invokes transform exactly once on failure`() {
        val e = IllegalStateException("Test234")
        val t = Result.failure<String>(e)
        var called = 0
        t.recoverWith {
            called++
            Result.failure(it)
        }

        assertEquals(1, called)
    }

    @Test
    fun `recoverWith propagates exceptions thrown by transform`() {
        val e = IllegalStateException("Test234")
        val t = Result.failure<String>(IllegalArgumentException("dasfa"))
        val eror = assertFailsWith<IllegalStateException> {
            t.recoverWith { throw e }
        }

        assertSame(e, eror)
    }

    @Test
    fun `recoverWith supports nullable values on success`() {
        val t = Result.success<String?>(null)
        val r = t.recoverWith { Result.failure(it) }

        assertTrue(r.isSuccess)
        assertNull(r.getOrThrow())
    }

    @Test
    fun `recoverWith supports nullable values on failure`() {
        val e = IllegalStateException("Test234")
        val t = Result.failure<String>(e)
        val r: Result<String?> = t.recoverWith { Result.success(null) }

        assertTrue(r.isSuccess)
        assertNull(r.getOrThrow())
    }
}