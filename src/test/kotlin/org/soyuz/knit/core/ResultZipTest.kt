package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ResultZipTest {
    @Test
    fun `zip combines 2 successful results`() {
        val a = Result.success(14)
        val b = Result.success(15)
        val zipped = a.zip(b) { a, b -> a + b }

        assertTrue { zipped.isSuccess }
        assertEquals(29, zipped.getOrThrow())
    }

    @Test
    fun `zip preserves receiver failure`() {
        val eror = IllegalStateException("Test")
        val a = Result.failure<Int>(eror)
        val b = Result.success(20434)
        val zipped = a.zip(b) { a, b -> a + b }

        assertTrue { zipped.isFailure }
        assertSame(eror, zipped.exceptionOrNull())
    }

    @Test
    fun `zip preserves other failure`() {
        val eror = IllegalStateException("Test")
        val a = Result.success(14343524536)
        val b = Result.failure<Int>(eror)
        val zipped = a.zip(b) { a, b -> a + b }

        assertTrue { zipped.isFailure }
        assertSame(eror, zipped.exceptionOrNull())
    }

    @Test
    fun `zip prioritises receiver failure when both fail`() {
        val eror = IllegalStateException("Test")
        val eror2 = IllegalArgumentException("Test2")
        val a = Result.failure<Int>(eror)
        val b = Result.failure<Int>(eror2)
        val zipped = a.zip(b) { a, b -> a + b }

        assertTrue { zipped.isFailure }
        assertSame(eror, zipped.exceptionOrNull())
    }

    @Test
    fun `zip does not invoke transform when either fails`() {
        val eror = IllegalStateException("Test")
        val a = Result.success(19573)
        val b = Result.failure<Int>(eror)
        var calls = 0
        val transform: (Int, Int) -> Int = { a, b -> calls++; a + b }
        val aZipped = a.zip(b, transform)
        val bZipped = b.zip(a, transform)

        assertTrue { aZipped.isFailure && bZipped.isFailure }
        assertEquals(0, calls)
    }

    @Test
    fun `zip invokes transform when both succeed`() {
        val a = Result.success(19573)
        val b = Result.success(1)
        var calls = 0
        val transform: (Int, Int) -> Int = { a, b -> calls++; a + b }
        val zipped = a.zip(b, transform)
        assertTrue { zipped.isSuccess }

        assertEquals(19574, zipped.getOrThrow())
        assertEquals(1, calls)
    }

    @Test
    fun `zip propagates thrown by transform`() {
        val a = Result.success(19573)
        val b = Result.success(1)
        val eror = IllegalStateException("Test123")
        val e = assertFailsWith<IllegalStateException> {
            a.zip(b) { _, _ -> throw eror }
        }

        assertSame(eror, e)
    }

    @Test
    fun `zip supports nullable input types`() {
        val a = Result.success("Knit")
        val b = Result.success<String?>(null)
        val zipped = a.zip(b) { a, b -> a + b }

        assertTrue { zipped.isSuccess }
        assertEquals("Knitnull", zipped.getOrThrow())
    }

    @Test
    fun `zip supports nullable output types`() {
        val a = Result.success("Knit")
        val b = Result.success("Yarn")
        val zipped: Result<String?> = a.zip(b) { _, _ -> null }

        assertTrue { zipped.isSuccess }
        assertNull(zipped.getOrThrow())
    }
}