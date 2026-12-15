package dolphin.desktop.apps.onitranslator.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.button_refresh
import dolphin.desktop.apps.onitranslator.generated.resources.content_description_clear
import dolphin.desktop.apps.onitranslator.generated.resources.content_description_more_actions
import dolphin.desktop.apps.onitranslator.generated.resources.ic_close
import dolphin.desktop.apps.onitranslator.generated.resources.ic_dark_mode
import dolphin.desktop.apps.onitranslator.generated.resources.ic_delete_forever
import dolphin.desktop.apps.onitranslator.generated.resources.ic_drafts
import dolphin.desktop.apps.onitranslator.generated.resources.ic_import_export
import dolphin.desktop.apps.onitranslator.generated.resources.ic_light_mode
import dolphin.desktop.apps.onitranslator.generated.resources.ic_more_vert
import dolphin.desktop.apps.onitranslator.generated.resources.ic_refresh
import dolphin.desktop.apps.onitranslator.generated.resources.ic_report
import dolphin.desktop.apps.onitranslator.generated.resources.ic_save
import dolphin.desktop.apps.onitranslator.generated.resources.ic_search
import dolphin.desktop.apps.onitranslator.generated.resources.ic_settings
import dolphin.desktop.apps.onitranslator.generated.resources.menu_delete_draft
import dolphin.desktop.apps.onitranslator.generated.resources.menu_draft
import dolphin.desktop.apps.onitranslator.generated.resources.menu_export_glossary
import dolphin.desktop.apps.onitranslator.generated.resources.menu_jump_to_index
import dolphin.desktop.apps.onitranslator.generated.resources.menu_keyboard_shortcuts
import dolphin.desktop.apps.onitranslator.generated.resources.menu_save_file
import dolphin.desktop.apps.onitranslator.generated.resources.menu_settings
import dolphin.desktop.apps.onitranslator.generated.resources.menu_show_logs
import dolphin.desktop.apps.onitranslator.generated.resources.placeholder_search
import dolphin.desktop.apps.onitranslator.generated.resources.toolbar_status
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_theme_toggle
import dolphin.desktop.apps.onitranslator.model.AppState
import dolphin.desktop.apps.onitranslator.model.OniShortcuts
import dolphin.desktop.apps.onitranslator.theme.OniMonoTypography
import dolphin.desktop.apps.onitranslator.theme.OniTranslatorTheme
import dolphin.desktop.apps.onitranslator.widget.TooltipIconButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OniTranslatorTopBar(
    state: AppState,
    onEvent: (AppEvent) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    searchFocusRequester: FocusRequester = remember { FocusRequester() },
    onSearchFocusChange: (Boolean) -> Unit = {},
) {
    val filteredList = state.filteredList
    val changedList = state.changedList

    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = { Text(stringResource(Res.string.toolbar_status, filteredList.size, changedList.size)) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            actions = {
                CompactSearchField(
                    searchText = state.uiState.searchState.text,
                    onSearchTextChange = { onEvent(AppEvent.Search.TextChange(it)) },
                    focusRequester = searchFocusRequester,
                    onFocusChange = onSearchFocusChange,
                    modifier = Modifier.padding(end = 8.dp),
                )

                val isDark = state.uiState.darkTheme ?: isSystemInDarkTheme()
                TooltipIconButton(
                    painter = painterResource(if (isDark) Res.drawable.ic_light_mode else Res.drawable.ic_dark_mode),
                    tooltip = stringResource(Res.string.tooltip_theme_toggle),
                ) {
                    onEvent(AppEvent.Ui.ChangeTheme(!isDark))
                }

                MoreActionsMenu(state, onEvent)
            },
            scrollBehavior = scrollBehavior
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
    }
}

@Composable
private fun CompactSearchField(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var fieldValue by remember { mutableStateOf(TextFieldValue(searchText)) }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(searchText) {
        if (searchText != fieldValue.text) {
            fieldValue = TextFieldValue(
                text = searchText,
                selection = TextRange(searchText.length)
            )
        }
    }

    val borderColor = if (isFocused) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .width(260.dp)
            .height(36.dp),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (fieldValue.text.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.placeholder_search),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { next ->
                        fieldValue = next
                        if (next.text != searchText) {
                            onSearchTextChange(next.text)
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { focusState ->
                            val nowFocused = focusState.isFocused
                            if (nowFocused && !isFocused && fieldValue.text.isNotEmpty()) {
                                // Select existing text on focus for quick overwrite (Ctrl+F)
                                fieldValue = fieldValue.copy(
                                    selection = TextRange(0, fieldValue.text.length)
                                )
                            }
                            isFocused = nowFocused
                            onFocusChange(nowFocused)
                        },
                )
            }
            if (fieldValue.text.isNotEmpty()) {
                IconButton(
                    onClick = {
                        fieldValue = TextFieldValue("")
                        onSearchTextChange("")
                    },
                    modifier = Modifier.size(20.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = stringResource(Res.string.content_description_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }
            } else {
                Text(
                    text = OniShortcuts.SearchFocus.badgeLabel,
                    style = OniMonoTypography.shortcutBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                )
            }
        }
    }
}

@Composable
private fun ShortcutTrailingLabel(shortcut: String) {
    Text(
        text = shortcut,
        style = OniMonoTypography.shortcutBadge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun MoreActionsMenu(state: AppState, onEvent: (AppEvent) -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { menuExpanded = true }) {
            Icon(
                painterResource(Res.drawable.ic_more_vert),
                contentDescription = stringResource(Res.string.content_description_more_actions)
            )
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_save_file)) },
                onClick = {
                    onEvent(AppEvent.File.Save(false)) // false for regular save
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_save), contentDescription = null) },
                trailingIcon = { ShortcutTrailingLabel(OniShortcuts.SaveFile.badgeLabel) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_draft)) },
                onClick = {
                    onEvent(AppEvent.File.SaveDraft)
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_drafts), contentDescription = null) },
                trailingIcon = { ShortcutTrailingLabel(OniShortcuts.SaveDraft.badgeLabel) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_delete_draft)) },
                onClick = {
                    onEvent(AppEvent.File.DeleteDraft)
                    menuExpanded = false
                },
                enabled = state.hasDraft,
                leadingIcon = {
                    Icon(
                        painterResource(Res.drawable.ic_delete_forever),
                        contentDescription = null,
                    )
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.button_refresh)) },
                onClick = {
                    onEvent(AppEvent.File.RefreshSource)
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_refresh), contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_jump_to_index)) },
                onClick = {
                    onEvent(AppEvent.Ui.ShowJumpDialog)
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_search), contentDescription = null) },
                trailingIcon = { ShortcutTrailingLabel(OniShortcuts.JumpToIndex.badgeLabel) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_export_glossary)) },
                onClick = {
                    onEvent(AppEvent.File.ExportGlossary)
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_import_export), contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_show_logs)) },
                onClick = {
                    onEvent(AppEvent.Ui.ShowLogWindow)
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_report), contentDescription = null) }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_keyboard_shortcuts)) },
                onClick = {
                    onEvent(AppEvent.Ui.ShowShortcutsDialog)
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_report), contentDescription = null) },
                trailingIcon = { ShortcutTrailingLabel("F1") },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.menu_settings)) },
                onClick = {
                    onEvent(AppEvent.Ui.ShowConfig)
                    menuExpanded = false
                },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_settings), contentDescription = null) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun OniTranslatorTopBarPreview() {
    val appState = AppState()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        arrayOf(false, true).forEach { dark ->
            OniTranslatorTheme(darkTheme = dark) {
                Surface {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OniTranslatorTopBar(
                            state = appState,
                            onEvent = {},
                        )
                        OniTranslatorTopBar(
                            state = appState.copy(
                                uiState = appState.uiState.copy(
                                    searchState = appState.uiState.searchState.copy(text = "Oxygen")
                                )
                            ),
                            onEvent = {},
                        )
                    }
                }
            }
        }
    }
}
