package dolphin.desktop.apps.onitranslator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.button_close
import dolphin.desktop.apps.onitranslator.generated.resources.shortcuts_dialog_title
import dolphin.desktop.apps.onitranslator.generated.resources.shortcuts_group_browser
import dolphin.desktop.apps.onitranslator.generated.resources.shortcuts_group_editor
import dolphin.desktop.apps.onitranslator.generated.resources.shortcuts_group_global
import dolphin.desktop.apps.onitranslator.model.OniShortcut
import dolphin.desktop.apps.onitranslator.model.OniShortcuts
import dolphin.desktop.apps.onitranslator.model.ShortcutScope
import dolphin.desktop.apps.onitranslator.theme.OniMonoTypography
import dolphin.desktop.apps.onitranslator.theme.OniTranslatorTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun ShortcutsDialog(
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = stringResource(Res.string.shortcuts_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(min = 420.dp, max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ShortcutGroupSection(
                    title = stringResource(Res.string.shortcuts_group_global),
                    shortcuts = OniShortcuts.byScope(ShortcutScope.Global),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ShortcutGroupSection(
                    title = stringResource(Res.string.shortcuts_group_browser),
                    shortcuts = OniShortcuts.byScope(ShortcutScope.Browser),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ShortcutGroupSection(
                    title = stringResource(Res.string.shortcuts_group_editor),
                    shortcuts = OniShortcuts.byScope(ShortcutScope.Editor),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.button_close))
            }
        },
    )
}

@Composable
private fun ShortcutGroupSection(
    title: String,
    shortcuts: List<OniShortcut>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        shortcuts.forEach { shortcut ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(shortcut.descriptionRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.extraSmall,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = shortcut.badgeLabel,
                        style = OniMonoTypography.shortcutBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ShortcutsDialogPreview() {
    OniTranslatorTheme(darkTheme = false) {
        ShortcutsDialog(onDismissRequest = {})
    }
}
