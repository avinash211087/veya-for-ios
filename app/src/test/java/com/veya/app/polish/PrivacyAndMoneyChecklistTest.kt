package com.veya.app.polish

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Static §15 checklist: only Gemini HTTP; money packages stay on BigDecimal.
 */
class PrivacyAndMoneyChecklistTest {

    private val mainJava = File("src/main/java")

    @Test
    fun onlyGeminiMakesHttpCalls() {
        val httpHits = mainJava.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    val trimmed = line.trim()
                    if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                        return@mapIndexedNotNull null
                    }
                    val url = Regex("""https?://[^\s"']+""").find(line)?.value ?: return@mapIndexedNotNull null
                    Triple(file.relativeTo(mainJava).path, index + 1, url)
                }
            }
            .toList()
        val offenders = httpHits.filterNot { (_, _, url) ->
            url.contains("generativelanguage.googleapis.com")
        }
        assertTrue(
            "Unexpected HTTP URLs outside Gemini:\n" +
                offenders.joinToString("\n") { "${it.first}:${it.second} → ${it.third}" },
            offenders.isEmpty(),
        )
        assertTrue("Expected at least one Gemini URL", httpHits.isNotEmpty())
    }

    @Test
    fun moneyAndMathAvoidDoubleFloat() {
        val roots = listOf(
            File(mainJava, "com/veya/app/data/money"),
            File(mainJava, "com/veya/app/data/math"),
        )
        val pattern = Regex("""\b(Double|Float|toDouble\s*\(|toFloat\s*\()""")
        val offenders = roots.flatMap { root ->
            root.walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .flatMap { file ->
                    file.readLines().mapIndexedNotNull { index, line ->
                        if (pattern.containsMatchIn(line) && !line.contains("never Double/Float")) {
                            "${file.relativeTo(mainJava).path}:${index + 1}: $line"
                        } else {
                            null
                        }
                    }
                }
        }
        assertTrue(
            "Double/Float found in money/math:\n${offenders.joinToString("\n")}",
            offenders.isEmpty(),
        )
    }
}
