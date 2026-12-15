package dolphin.desktop.apps.onitranslator.model

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_escape
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_jump_to_index
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_nav_prev_next
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_open_shortcuts
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_save_draft
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_save_file
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_search_focus
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_toggle_brigette
import dolphin.desktop.apps.onitranslator.generated.resources.shortcut_toggle_peek
import org.jetbrains.compose.resources.StringResource

enum class ShortcutScope(val label: String) {
    Global("Global"),
    Browser("Browser"),
    Editor("Editor"),
}

data class OniShortcut(
    val id: String,
    val scope: ShortcutScope,
    val badgeLabel: String,
    val descriptionRes: StringResource,
    val docAction: String,
    val docNote: String,
    val matches: (KeyEvent) -> Boolean,
)

/**
 * Single source of truth for all desktop keyboard shortcuts, UI badges, and documentation.
 */
object OniShortcuts {
    private val isMacOs: Boolean by lazy {
        System.getProperty("os.name").orEmpty().contains("Mac", ignoreCase = true)
    }

    private fun formatCombo(vararg parts: String): String =
        parts.joinToString("+") { part ->
            if (!isMacOs) part
            else when (part) {
                "Ctrl" -> "⌘"
                "Alt" -> "⌥"
                "Shift" -> "⇧"
                else -> part
            }
        }

    val SearchFocus = OniShortcut(
        id = "search_focus",
        scope = ShortcutScope.Global,
        badgeLabel = formatCombo("Ctrl", "F"),
        descriptionRes = Res.string.shortcut_search_focus,
        docAction = "聚焦 TopBar 搜尋框",
        docNote = "全選既有搜尋字詞方便直接覆寫",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed &&
                e.key == Key.F
        },
    )

    val Escape = OniShortcut(
        id = "escape",
        scope = ShortcutScope.Global,
        badgeLabel = "Esc",
        descriptionRes = Res.string.shortcut_escape,
        docAction = "依焦點與疊層優先級逐層退出",
        docNote = "Dialog → Drawer/Peek → 搜尋框",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                !e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed &&
                e.key == Key.Escape
        },
    )

    val SaveDraft = OniShortcut(
        id = "save_draft",
        scope = ShortcutScope.Global,
        badgeLabel = formatCombo("Ctrl", "S"),
        descriptionRes = Res.string.shortcut_save_draft,
        docAction = "儲存草稿 (`AppEvent.File.SaveDraft`)",
        docNote = "避免誤觸直接覆寫正式 `strings.po`",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed &&
                e.key == Key.S
        },
    )

    val SaveFile = OniShortcut(
        id = "save_file",
        scope = ShortcutScope.Global,
        badgeLabel = formatCombo("Ctrl", "Shift", "S"),
        descriptionRes = Res.string.shortcut_save_file,
        docAction = "正式存檔 (`AppEvent.File.Save(false)`)",
        docNote = "寫入正式檔需雙修飾鍵防護",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                e.isCtrlPressed && e.isShiftPressed && !e.isAltPressed &&
                e.key == Key.S
        },
    )

    val JumpToIndex = OniShortcut(
        id = "jump_to_index",
        scope = ShortcutScope.Global,
        badgeLabel = formatCombo("Ctrl", "J"),
        descriptionRes = Res.string.shortcut_jump_to_index,
        docAction = "開啟跳轉條目對話框 (`ShowJumpDialog`)",
        docNote = "搭配現有 Jump Dialog",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed &&
                e.key == Key.J
        },
    )

    val OpenShortcuts = OniShortcut(
        id = "open_shortcuts",
        scope = ShortcutScope.Global,
        badgeLabel = "F1 / ${formatCombo("Ctrl", "/")}",
        descriptionRes = Res.string.shortcut_open_shortcuts,
        docAction = "開啟「快捷鍵一覽」對話框",
        docNote = "隨時查閱所有快捷鍵",
        matches = { e ->
            e.type == KeyEventType.KeyDown && (
                (!e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed && e.key == Key.F1) ||
                    (e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed && e.key == Key.Slash)
                )
        },
    )

    val NavPrevNext = OniShortcut(
        id = "nav_prev_next",
        scope = ShortcutScope.Browser,
        badgeLabel = "${formatCombo("Alt", "Up")} / ${formatCombo("Alt", "Down")}",
        descriptionRes = Res.string.shortcut_nav_prev_next,
        docAction = "手動切換上一筆／下一筆條目",
        docNote = "不與編輯框內上下游標移動衝突",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                !e.isCtrlPressed && !e.isShiftPressed && e.isAltPressed &&
                (e.key == Key.DirectionUp || e.key == Key.DirectionDown)
        },
    )

    val ToggleBrigette = OniShortcut(
        id = "toggle_brigette",
        scope = ShortcutScope.Editor,
        badgeLabel = formatCombo("Ctrl", "B"),
        descriptionRes = Res.string.shortcut_toggle_brigette,
        docAction = "開啟／切換 BrigetteDesk 面板",
        docNote = "僅在有選中條目時生效",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed &&
                e.key == Key.B
        },
    )

    val TogglePeek = OniShortcut(
        id = "toggle_peek",
        scope = ShortcutScope.Editor,
        badgeLabel = formatCombo("Ctrl", "P"),
        descriptionRes = Res.string.shortcut_toggle_peek,
        docAction = "切換 NisbetPeek 預覽面板",
        docNote = "僅在當前條目支援 Peek 時生效",
        matches = { e ->
            e.type == KeyEventType.KeyDown &&
                e.isCtrlPressed && !e.isShiftPressed && !e.isAltPressed &&
                e.key == Key.P
        },
    )

    val all: List<OniShortcut> = listOf(
        SearchFocus,
        Escape,
        SaveDraft,
        SaveFile,
        JumpToIndex,
        OpenShortcuts,
        NavPrevNext,
        ToggleBrigette,
        TogglePeek,
    )

    fun byScope(scope: ShortcutScope): List<OniShortcut> = all.filter { it.scope == scope }

    fun renderMarkdownTable(): String = buildString {
        appendLine("| 作用域 | 快捷鍵 | 對應行為 | 備註 |")
        appendLine("| :--- | :--- | :--- | :--- |")
        all.forEach { shortcut ->
            val badge = shortcut.badgeLabel.split(" / ").joinToString(" / ") { "`$it`" }
            appendLine("| ${shortcut.scope.label} | $badge | ${shortcut.docAction} | ${shortcut.docNote} |")
        }
    }.trimEnd()
}
