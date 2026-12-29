package com.k1at3s.dpimobile.data

import com.k1at3s.dpimobile.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ReleaseNotesTest {

    @Test
    fun keepsHeadingsAndItemsAndDropsTitleAndDownloadSection() {
        val markdown = """
            ## DPI Mobile v0.7.9

            ### Added
            - Added `release_local.py` and **bold** text, see [docs](https://example.com/a).

            ### Fixed
            * Fixed history.
            Plain line.

            ### Download & verify

            - `dpi-mobile-android-universal.apk` — signed build

            Full changelog: [CHANGELOG.md](https://example.com)
        """.trimIndent().replace("\n", "\r\n")

        assertEquals(
            listOf(
                ReleaseNoteLine("Added", isHeading = true),
                ReleaseNoteLine("• Added release_local.py and bold text, see docs.", isHeading = false),
                ReleaseNoteLine("Fixed", isHeading = true),
                ReleaseNoteLine("• Fixed history.", isHeading = false),
                ReleaseNoteLine("Plain line.", isHeading = false),
            ),
            parseReleaseNotes(markdown),
        )
    }

    @Test
    fun picksTheAppLanguageAndFallsBackToEnglish() {
        val notes = ReleaseNotes.fromJson("""{"en":["One"," Two "],"tr":["Bir","İki"],"de":[]}""")!!
        assertEquals(listOf("• Bir", "• İki"), notes.forLanguage("tr").map { it.text })
        assertEquals(listOf("• One", "• Two"), notes.forLanguage("de").map { it.text })
        assertEquals(listOf("• One", "• Two"), notes.forLanguage("fr").map { it.text })
    }

    @Test
    fun rejectsBrokenOrIncompleteNotes() {
        assertNull(ReleaseNotes.fromJson(""))
        assertNull(ReleaseNotes.fromJson("<html>404</html>"))
        assertNull(ReleaseNotes.fromJson("""{"en":"text"}"""))
        assertNull(ReleaseNotes.fromJson("""{"tr":["Bir"]}"""))
        assertNull(ReleaseNotes.fromMarkdown("## DPI Mobile v1.0.0"))
    }

    /** Fails the build when a release forgets its notes or a language. */
    @Test
    fun thisVersionHasNotesInEveryAppLanguage() {
        val version = UpdateChecker.releaseVersion(BuildConfig.VERSION_NAME)
        val notes = ReleaseNotes.fromJson(File("../../release-notes/$version.json").readText())!!
        val languages = File("src/main/assets/i18n").listFiles().orEmpty().map { it.nameWithoutExtension }
        assertTrue(languages.size > 100)
        val english = notes.forLanguage("en")
        val untranslated = languages.filter { it != "en" }.filter { code ->
            notes.forLanguage(code).let { it.size != english.size || it == english }
        }
        assertEquals(emptyList<String>(), untranslated)
    }

    @Test
    fun emptyNotesGiveNoLines() {
        assertTrue(parseReleaseNotes("").isEmpty())
        assertTrue(parseReleaseNotes("## DPI Mobile v1.0.0\n\n### Download & verify\n- x").isEmpty())
    }

    @Test
    fun asksForTheInstalledVersion() {
        assertEquals("0.7.9", UpdateChecker.releaseVersion("v0.7.9"))
        assertEquals("0.7.9", UpdateChecker.releaseVersion("0.7.9-debug"))
        assertEquals(
            "https://github.com/K1at3s/dpi-mobile/releases/tag/v0.7.9",
            UpdateChecker.releasePageUrl("0.7.9"),
        )
    }

    /** The real changelog must survive the parser: every item of the newest version is shown. */
    @Test
    fun parsesTheProjectChangelog() {
        val section = File("../../CHANGELOG.md").readText()
            .substringAfter("\n## [0.7.9]").substringAfter('\n').substringBefore("\n## [")
        val lines = parseReleaseNotes(section)
        assertEquals(section.lines().count { it.startsWith("- ") }, lines.count { it.text.startsWith("• ") })
        assertTrue(lines.none { '`' in it.text || "**" in it.text || "](" in it.text })
    }
}
