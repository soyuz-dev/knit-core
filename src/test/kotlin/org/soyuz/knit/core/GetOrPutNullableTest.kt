package org.soyuz.knit.core

import kotlin.test.*

class GetOrPutNullableTest {

    @Test
    fun `absent key computes and stores value`() {
        val map = mutableMapOf<String, Int>()

        assertEquals(42, map.getOrPutNullable("a") { 42 })
        assertEquals(42, map["a"])
    }

    @Test
    fun `existing non-null value is returned`() {
        val map = mutableMapOf("a" to 42)

        assertEquals(42, map.getOrPutNullable("a") { 100 })
        assertEquals(42, map["a"])
    }

    @Test
    fun `existing null value is preserved`() {
        val map = mutableMapOf<String, Int?>("a" to null)

        assertNull(map.getOrPutNullable("a") { 42 })
        assertNull(map["a"])
        assertTrue("a" in map)
    }

    @Test
    fun `computed null value is stored`() {
        val map = mutableMapOf<String, Int?>()

        assertNull(map.getOrPutNullable("a") { null })
        assertTrue("a" in map)
        assertNull(map["a"])
    }

    @Test
    fun `default value is computed exactly once for absent key`() {
        val map = mutableMapOf<String, Int>()
        var calls = 0

        map.getOrPutNullable("a") { ++calls }

        assertEquals(1, calls)
    }

    @Test
    fun `default value is not computed for existing non-null value`() {
        val map = mutableMapOf("a" to 42)

        map.getOrPutNullable("a") {
            fail("Default value should not be computed")
        }
    }

    @Test
    fun `default value is not computed for existing null value`() {
        val map = mutableMapOf<String, Int?>("a" to null)

        map.getOrPutNullable("a") {
            fail("Default value should not be computed")
        }
    }

    @Test
    fun `computed null prevents subsequent computation`() {
        val map = mutableMapOf<String, Int?>()

        map.getOrPutNullable("a") { null }

        assertNull(
            map.getOrPutNullable("a") {
                fail("Default value should not be recomputed")
            }
        )
    }

    @Test
    fun `nullable keys are supported`() {
        val map = mutableMapOf<String?, Int>()

        assertEquals(42, map.getOrPutNullable(null) { 42 })
        assertEquals(42, map.getOrPutNullable(null) { 100 })
        assertEquals(42, map[null])
    }

    @Test
    fun `exception from default value is propagated`() {
        val map = mutableMapOf<String, Int>()
        val exception = IllegalStateException("Failure")

        val thrown = assertFailsWith<IllegalStateException> {
            map.getOrPutNullable("a") { throw exception }
        }

        assertSame(exception, thrown)
        assertFalse("a" in map)
    }

    @Test
    fun `unrelated mappings are preserved`() {
        val map = mutableMapOf("a" to 1, "b" to 2)

        map.getOrPutNullable("c") { 3 }

        assertEquals(
            mapOf("a" to 1, "b" to 2, "c" to 3),
            map,
        )
    }

    @Test
    fun `non-nullable map retains non-nullable return type`() {
        val map = mutableMapOf<String, Int>()

        val result: Int = map.getOrPutNullable("a") { 42 }

        assertEquals(42, result)
    }

    @Test
    fun `computed value overwrites mapping inserted by defaultValue`() {
        val map = mutableMapOf<String, Int>()

        val result = map.getOrPutNullable("a") {
            map["a"] = 10
            42
        }

        assertEquals(42, result)
        assertEquals(42, map["a"])
    }
}