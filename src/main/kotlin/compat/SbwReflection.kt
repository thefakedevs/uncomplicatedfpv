package ru.lavafrai.uncomplicatedfpv.compat

import java.lang.reflect.Field

internal object SbwReflection {
    fun findFieldInHierarchy(startClass: Class<*>, fieldName: String): Field? {
        var currentClass: Class<*>? = startClass
        while (currentClass != null) {
            try {
                return currentClass.getDeclaredField(fieldName).also { it.isAccessible = true }
            } catch (_: NoSuchFieldException) {
                currentClass = currentClass.superclass
            }
        }
        return null
    }
}
