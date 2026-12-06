package org.soyuz.knit.core

import kotlin.test.Test
import kotlin.test.assertEquals

class SequenceTakeUntilTest {

    @Test
    fun `takeUntil includes terminating element`() {
        val result = sequenceOf(1, 2, 3, 4, 5)
            .takeUntil { it == 3 }

        assertEquals(listOf(1, 2, 3), result.toList())
    }

    @Test
    fun `takeUntil returns all elements when predicate never matches`() {
        val result = sequenceOf(1, 2, 3, 4, 5)
            .takeUntil { it > 5 }

        assertEquals(listOf(1, 2, 3, 4, 5), result.toList())
    }

    @Test
    fun `takeUntil returns only first element when it matches`() {
        val result = sequenceOf(1, 2, 3, 4, 5)
            .takeUntil { it == 1 }

        assertEquals(listOf(1), result.toList())
    }

    @Test
    fun `takeUntil supports empty sequences`() {
        val result = emptySequence<Int>()
            .takeUntil { true }

        assertEquals(emptyList<Int>(), result.toList())
    }

    @Test
    fun `takeUntil supports nullable elements`() {
        val result = sequenceOf("Knit", null, "Yarn")
            .takeUntil { it == null }

        assertEquals(listOf("Knit", null), result.toList())
    }

    @Test
    fun `takeUntil does not evaluate anything before consumption`() {
        var produced = 0
        var checked = 0
        val source = sequence {
            for (i in 1..3) {
                produced++
                yield(i)
            }
        }
        val result = source.takeUntil {
            checked++
            it == 2
        }
        assertEquals(0, produced)
        assertEquals(0, checked)

        val list = result.toList()

        assertEquals(2, produced)
        assertEquals(2, checked)
        assertEquals(listOf(1, 2), list)
    }

    @Test
    fun `takeUntil evaluates predicate exactly once per element`() {
        val source = sequenceOf(1, 2, 3, 4, 5)
        var counter = 0
        val result = source.takeUntil {
            counter++
            it == 3
        }

        assertEquals(listOf(1, 2, 3), result.toList())
        assertEquals(3, counter)
    }

    @Test
    fun `takeUntil evaluates predicate before yielding element`() {
        val source = sequenceOf(1, 2, 3, 4, 5)
        var counter = 0
        source.takeUntil {
            counter++
            it == 2
        }.first()

        assertEquals(1, counter)
    }

    @Test
    fun `takeUntil works with infinite sequences`() {
        val source = generateSequence(1) { it + 1 }
        val result = source.takeUntil { it == 5 }

        assertEquals(listOf(1, 2, 3, 4, 5), result.toList())
    }

    @Test
    fun `takeUntil supports repeated iteration over reusable sequences`() {
        val source = sequenceOf(1, 2, 3, 4, 5)
        val result = source.takeUntil { it == 3 }

        val expected = listOf(1, 2, 3)

        assertEquals(expected, result.toList())
        assertEquals(expected, result.toList())
        assertEquals(expected, result.toList())
    }
}