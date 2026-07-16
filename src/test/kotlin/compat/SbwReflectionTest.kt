package ru.lavafrai.uncomplicatedfpv.compat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class SbwReflectionTest {
    @Test
    fun inheritedFieldsAreResolved() {
        val field = assertNotNull(SbwReflection.findFieldInHierarchy(Child::class.java, "value"))
        assertEquals(Parent::class.java, field.declaringClass)
    }

    @Test
    fun nearestFieldWinsWhenSubclassDefinesReplacement() {
        val field = assertNotNull(SbwReflection.findFieldInHierarchy(ReplacementChild::class.java, "value"))
        assertEquals(ReplacementChild::class.java, field.declaringClass)
    }

    private open class Parent {
        @Suppress("unused")
        private val value = 1
    }

    private class Child : Parent()

    private class ReplacementChild : Parent() {
        @Suppress("unused")
        private val value = 2
    }
}
