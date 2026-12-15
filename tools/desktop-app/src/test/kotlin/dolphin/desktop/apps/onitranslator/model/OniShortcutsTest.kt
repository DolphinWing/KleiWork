package dolphin.desktop.apps.onitranslator.model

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
}
