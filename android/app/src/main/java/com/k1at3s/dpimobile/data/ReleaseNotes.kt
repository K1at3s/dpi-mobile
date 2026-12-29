package com.k1at3s.dpimobile.data

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

private const val BULLET = "• "
private const val FALLBACK_LANGUAGE = "en"
private val LOCALIZED_NOTES = MapSerializer(String.serializer(), ListSerializer(String.serializer()))
private val HEADING = Regex("^#{1,6}\\s+(.*)$")
private val LIST_ITEM = Regex("^[-*]\\s+(.*)$")
private val LINK = Regex("!?\\[([^\\]]*)]\\([^)]*\\)")

data class ReleaseNoteLine(val text: String, val isHeading: Boolean)

/** The notes of one release, by app language code. */
data class ReleaseNotes(private val byLanguage: Map<String, List<ReleaseNoteLine>>) {
    fun forLanguage(code: String): List<ReleaseNoteLine> =
        byLanguage[code] ?: byLanguage[FALLBACK_LANGUAGE].orEmpty()

    companion object {
        /** Reads the `release-notes.json` release asset: `{"en": ["item", …], "tr": […], …}`. */
        fun fromJson(raw: String): ReleaseNotes? {
            val items = runCatching { Json.decodeFromString(LOCALIZED_NOTES, raw) }.getOrNull() ?: return null
            val lines = items
                .mapValues { (_, texts) ->
                    texts.filter { it.isNotBlank() }.map { ReleaseNoteLine(BULLET + it.trim(), isHeading = false) }
                }
                .filterValues { it.isNotEmpty() }
            return ReleaseNotes(lines).takeIf { FALLBACK_LANGUAGE in lines }
        }

        /** Reads the English text of the GitHub release page. */
        fun fromMarkdown(markdown: String): ReleaseNotes? =
            parseReleaseNotes(markdown).takeIf { it.isNotEmpty() }
                ?.let { ReleaseNotes(mapOf(FALLBACK_LANGUAGE to it)) }
    }
}

/**
 * Turns GitHub release Markdown into plain lines for the "What's new" dialog. The title and
 * everything from the download instructions on are left out.
 */
fun parseReleaseNotes(markdown: String): List<ReleaseNoteLine> {
    val lines = mutableListOf<ReleaseNoteLine>()
    for (raw in markdown.lineSequence()) {
        val line = raw.trim()
        val heading = HEADING.find(line)?.groupValues?.get(1)?.let(::stripInlineMarkdown)
        when {
            line.isEmpty() -> Unit
            heading != null -> when {
                heading.startsWith("Download", ignoreCase = true) -> break
                heading.startsWith("DPI Mobile", ignoreCase = true) -> Unit
                else -> lines += ReleaseNoteLine(heading, isHeading = true)
            }
            line.startsWith("Full changelog", ignoreCase = true) -> Unit
            else -> {
                val item = LIST_ITEM.find(line)?.groupValues?.get(1)
                lines += ReleaseNoteLine(
                    text = if (item != null) BULLET + stripInlineMarkdown(item) else stripInlineMarkdown(line),
                    isHeading = false,
                )
            }
        }
    }
    return lines
}

private fun stripInlineMarkdown(text: String): String =
    text.replace(LINK, "$1").replace("**", "").replace("`", "").trim()
