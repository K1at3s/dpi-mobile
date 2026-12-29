package com.k1at3s.dpimobile.data

private const val BULLET = "• "
private val HEADING = Regex("^#{1,6}\\s+(.*)$")
private val LIST_ITEM = Regex("^[-*]\\s+(.*)$")
private val LINK = Regex("!?\\[([^\\]]*)]\\([^)]*\\)")

data class ReleaseNoteLine(val text: String, val isHeading: Boolean)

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
