package dolphin.desktop.apps.onitranslator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.ic_auto_awesome
import dolphin.desktop.apps.onitranslator.generated.resources.ic_content_copy
import dolphin.desktop.apps.onitranslator.generated.resources.ic_content_paste
import dolphin.desktop.apps.onitranslator.generated.resources.ic_link
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_brigette_translate
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_copy_this_text
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_show_link
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_toggle_old_source
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_toggle_simplified
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_toggle_translated
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_use_this_text
import dolphin.desktop.apps.onitranslator.model.EditorData
import dolphin.desktop.apps.onitranslator.model.EntryTagType
import dolphin.desktop.apps.onitranslator.model.OniShortcuts
import dolphin.desktop.apps.onitranslator.theme.OniTranslatorTheme
import dolphin.desktop.apps.onitranslator.widget.TooltipIconButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReferenceSection(
    entry: EditorData,
    onCopyToClipboard: (String) -> Unit,
    onReplace: ((String) -> Unit),
    onBrigetteRequest: (() -> Unit)? = null,
    sourceHighlights: List<HighlightSpan> = emptyList(),
    oldSourceVisible: Boolean = true,
    chsRefsVisible: Boolean = true,
    poSaveVisible: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ReferenceView(
            entry.sourceText, type = EntryTagType.Source,
            highlights = sourceHighlights,
            onCopyToClipboard = { text ->
                val textToCopy = text.ifBlank {
                    var t = "msgctxt \"${entry.target.key()}\"\n"
                    t += "msgid \"${entry.sourceText}\"\n"
                    t += "msgstr \"${entry.target.msgStr()}\""
                    t
                }
                onCopyToClipboard.invoke(textToCopy)
            },
            onBrigetteRequest = onBrigetteRequest,
        )
        entry.oldSourceText?.let { text ->
            if (text.isNotBlank() && oldSourceVisible) {
                ReferenceView(
                    text,
                    type = EntryTagType.OldSource
                )
            }
        }
        entry.chsReference?.let { text ->
            if (text.isNotBlank() && chsRefsVisible) {
                ReferenceView(
                    text,
                    type = EntryTagType.ChsRef,
                    onReplace = { onReplace.invoke(text) },
                )
            }
        }
        entry.poText?.let { text ->
            if (text.isNotBlank() && poSaveVisible) {
                ReferenceView(
                    text,
                    type = EntryTagType.PoSave,
                    onReplace = { onReplace.invoke(text) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReferenceView(
    text: String,
    type: EntryTagType,
    highlights: List<HighlightSpan> = emptyList(),
    onReplace: (() -> Unit)? = null,
    onCopyToClipboard: ((String) -> Unit)? = null,
    onBrigetteRequest: (() -> Unit)? = null,
) {
    var linkSelector by remember { mutableStateOf(false) }
    // use regex to find link content
    // sample: <link="DATABANK">Data Banks</link>
    val regex = Regex("<link=([^>]+)>([^<]+)</link>")
    val links = regex.findAll(text)

    if (linkSelector) {
        Dialog(onDismissRequest = { linkSelector = false }) {
            LinkSelectorContent(links, onSelected = {
                onCopyToClipboard?.invoke(it)
                linkSelector = false
            })
        }
    }

    val renderedText = remember(text, highlights) {
        if (highlights.isEmpty() || text.isEmpty()) {
            null
        } else {
            buildAnnotatedString {
                append(text)
                val len = text.length
                for (span in highlights) {
                    val start = span.range.first.coerceIn(0, len)
                    val end = (span.range.last + 1).coerceIn(start, len)
                    if (start < end) {
                        addStyle(
                            SpanStyle(
                                background = span.backgroundColor,
                                fontWeight = if (span.isHovered) FontWeight.Bold else FontWeight.Normal,
                            ),
                            start = start,
                            end = end,
                        )
                    }
                }
            }
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = type.containerColor(MaterialTheme.colorScheme),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (renderedText != null) {
                Text(
                    text = renderedText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = type.contentColor(MaterialTheme.colorScheme),
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = type.contentColor(MaterialTheme.colorScheme),
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f),
                )
            }

            onCopyToClipboard?.let { listener ->
                if (links.count() > 0) {
                    TooltipIconButton(
                        painter = painterResource(Res.drawable.ic_link),
                        tooltip = stringResource(Res.string.tooltip_show_link),
                    ) {
                        linkSelector = !linkSelector
                    }
                }
                TooltipIconButton(
                    painter = painterResource(Res.drawable.ic_content_copy),
                    tooltip = stringResource(Res.string.tooltip_copy_this_text),
                ) {
                    listener.invoke("")
                }
            }
            onBrigetteRequest?.let { listener ->
                TooltipIconButton(
                    painter = painterResource(Res.drawable.ic_auto_awesome),
                    tooltip = stringResource(Res.string.tooltip_brigette_translate),
                    shortcut = OniShortcuts.ToggleBrigette.badgeLabel,
                    onClick = listener,
                )
            }
            onReplace?.let { listener ->
                TooltipIconButton(
                    painter = painterResource(Res.drawable.ic_content_paste),
                    tooltip = stringResource(Res.string.tooltip_use_this_text),
                    onClick = listener,
                )
            }
        }
    }
}

@Preview
@Composable
private fun ReferenceViewPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        arrayOf(false, true).forEach { darkTheme ->
            OniTranslatorTheme(darkTheme) {
                Surface {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReferenceView(
                            "template text <link=\"DATABANK\">Data Banks</link>",
                            EntryTagType.Source,
                            onCopyToClipboard = {}
                        )
                        ReferenceView("old template text", EntryTagType.OldSource)
                        ReferenceView("simplified text", EntryTagType.ChsRef, onReplace = {})
                        ReferenceView("translated text", EntryTagType.PoSave, onReplace = {})
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SimpleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    type: EntryTagType,
    modifier: Modifier = Modifier
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            val tooltipText = when (type) {
                EntryTagType.OldSource -> stringResource(Res.string.tooltip_toggle_old_source)
                EntryTagType.ChsRef -> stringResource(Res.string.tooltip_toggle_simplified)
                EntryTagType.PoSave -> stringResource(Res.string.tooltip_toggle_translated)
                else -> stringResource(type.label)
            }
            Surface(
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                tonalElevation = 4.dp,
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Text(
                    tooltipText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        },
        state = rememberTooltipState(),
    ) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = type.contentColor(MaterialTheme.colorScheme).copy(alpha = 0.4f),
                checkedTrackColor = type.containerColor(MaterialTheme.colorScheme),
                checkedBorderColor = type.contentColor(MaterialTheme.colorScheme).copy(alpha = 0.4f),
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = type.containerColor(MaterialTheme.colorScheme).copy(alpha = 0.6f),
                uncheckedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
            ),
            modifier = modifier,
        )
    }
}

@Preview
@Composable
private fun SimpleSwitchPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        arrayOf(false, true).forEach { darkTheme ->
            OniTranslatorTheme(darkTheme) {
                EntryTagType.entries.forEach { type ->
                    Surface {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(stringResource(type.label))
                            SimpleSwitch(true, {}, type)
                            SimpleSwitch(false, {}, type)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LinkSelectorContent(links: Sequence<MatchResult>, onSelected: (String) -> Unit) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        links.forEach {
            val link = it.groupValues[1].trim { c -> c == '"' || c == '\\' }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onSelected(link) }) {
                    Text(link)
                }
                IconButton(onClick = { onSelected("<link=\"${link}\"></link>") }) {
                    Icon(painterResource(Res.drawable.ic_link), contentDescription = null)
                }
            }
        }
    }
}

@Preview
@Composable
private fun LinkSelectorPreview() {
    val text = "Sample <link=\"DATABANK\">Data Banks</link> and <link=\"MAP\">Map</link>"
    val regex = Regex("<link=([^>]+)>([^<]+)</link>")
    val links = regex.findAll(text)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OniTranslatorTheme(darkTheme = false) {
            Surface {
                LinkSelectorContent(links = links, onSelected = {})
            }
        }
        OniTranslatorTheme(darkTheme = true) {
            Surface {
                LinkSelectorContent(links = links, onSelected = {})
            }
        }
    }
}
