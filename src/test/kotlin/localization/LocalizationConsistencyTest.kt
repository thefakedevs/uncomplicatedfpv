package ru.lavafrai.uncomplicatedfpv.localization

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalizationConsistencyTest {
    private val projectRoot: Path = Path.of("").toAbsolutePath()
    private val langDirectory: Path = projectRoot.resolve("src/main/resources/assets/uncomplicatedfpv/lang")
    private val localeKeyPattern = Regex("""(?m)^\s*"([^"]+)"\s*:""")
    private val translationReferencePattern = Regex(
        """"((?:itemGroup|item|entity|tips|subtitles|uncomplicatedfpv|screen|message|command|text|hud|pack)\.[A-Za-z0-9_.-]+)"""",
    )

    @Test
    fun allLocalesContainExactlyTheSameKeys() {
        val locales = localeKeys()
        val englishKeys = locales.getValue("en_us.json")

        for ((name, keys) in locales) {
            assertEquals(englishKeys, keys, "$name must contain exactly the same keys as en_us.json")
        }
    }

    @Test
    fun allReferencedAndImplicitTranslationKeysExist() {
        val englishKeys = localeKeys().getValue("en_us.json")
        val referencedKeys = mutableSetOf<String>()

        Files.walk(projectRoot.resolve("src/main")).use { paths ->
            paths.filter { it.isRegularFile() && it.extension in setOf("kt", "java", "json", "mcmeta") }
                .forEach { path ->
                    val content = Files.readString(path)
                    translationReferencePattern.findAll(content).forEach { referencedKeys += it.groupValues[1] }
                }
        }

        val itemsSource = Files.readString(projectRoot.resolve("src/main/kotlin/registry/ModItems.kt"))
        Regex("""ITEMS\.register\("([^"]+)"\)""").findAll(itemsSource)
            .forEach { referencedKeys += "item.uncomplicatedfpv.${it.groupValues[1]}" }

        val entitiesSource = Files.readString(projectRoot.resolve("src/main/kotlin/registry/ModEntityTypes.kt"))
        Regex("""ENTITY_TYPES\.register\("([^"]+)"\)""").findAll(entitiesSource)
            .forEach { referencedKeys += "entity.uncomplicatedfpv.${it.groupValues[1]}" }

        val missing = referencedKeys - englishKeys
        assertTrue(missing.isEmpty(), "Missing en_us translation keys: ${missing.sorted().joinToString()}")
    }

    @Test
    fun sourceContainsNoLiteralComponentsOrEmbeddedCyrillicUiText() {
        val violations = mutableListOf<String>()
        Files.walk(projectRoot.resolve("src/main")).use { paths ->
            paths.filter { it.isRegularFile() && it.extension in setOf("kt", "java") }
                .forEach { path ->
                    val content = Files.readString(path)
                    if ("Component.literal(" in content || CYRILLIC.containsMatchIn(content)) {
                        violations += projectRoot.relativize(path).toString()
                    }
                }
        }

        assertTrue(violations.isEmpty(), "Non-localized UI text found in: ${violations.sorted().joinToString()}")
    }

    private fun localeKeys(): Map<String, Set<String>> {
        val locales = linkedMapOf<String, Set<String>>()
        Files.list(langDirectory).use { paths ->
            paths.filter { it.isRegularFile() && it.extension == "json" }
                .forEach { path ->
                    locales[path.name] = localeKeyPattern.findAll(Files.readString(path)).map { it.groupValues[1] }.toSet()
                }
        }
        return locales
    }

    companion object {
        private val CYRILLIC = Regex("[А-Яа-яЁё]")
    }
}
