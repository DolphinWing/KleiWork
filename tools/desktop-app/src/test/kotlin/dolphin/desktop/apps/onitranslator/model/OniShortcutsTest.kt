package dolphin.desktop.apps.onitranslator.model

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OniShortcutsTest {
    @Test
    fun `all shortcuts have unique ids and non-blank badges`() {
        val ids = OniShortcuts.all.map { it.id }
        assertEquals(ids.distinct().size, ids.size, "Duplicate shortcut ids found")
        OniShortcuts.all.forEach { shortcut ->
            assertTrue(shortcut.badgeLabel.isNotBlank(), "Blank badgeLabel for ${shortcut.id}")
            assertTrue(shortcut.docAction.isNotBlank(), "Blank docAction for ${shortcut.id}")
        }
    }

    @Test
    fun `renderMarkdownTable includes all shortcuts`() {
        val table = OniShortcuts.renderMarkdownTable()
        OniShortcuts.all.forEach { shortcut ->
            assertTrue(table.contains(shortcut.docAction), "Missing ${shortcut.id} in rendered table")
        }
    }

    @Test
    fun `ARCHITECTURE md shortcuts table stays in sync with OniShortcuts`() {
        val docFile = File("ARCHITECTURE.md")
        assertTrue(docFile.exists(), "ARCHITECTURE.md not found at ${docFile.absolutePath}")

        val content = docFile.readText().replace("\r\n", "\n")
        val startMarker = "<!-- SHORTCUTS_TABLE_START -->"
        val endMarker = "<!-- SHORTCUTS_TABLE_END -->"
        val startIndex = content.indexOf(startMarker)
        val endIndex = content.indexOf(endMarker)
        assertTrue(startIndex >= 0 && endIndex > startIndex, "Shortcuts table markers missing in ARCHITECTURE.md")

        val actualTable = content.substring(startIndex + startMarker.length, endIndex).trim()
        val expectedTable = OniShortcuts.renderMarkdownTable().replace("\r\n", "\n").trim()

        assertEquals(
            expectedTable,
            actualTable,
            "ARCHITECTURE.md shortcuts table is out of sync with OniShortcuts. Replace the block with:\n$expectedTable"
        )
    }
}
