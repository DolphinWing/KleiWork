@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)

package dolphin.desktop.apps.onitranslator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dolphin.desktop.apps.onitranslator.app.AppEvent
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.button_apply
import dolphin.desktop.apps.onitranslator.generated.resources.button_cancel
import dolphin.desktop.apps.onitranslator.generated.resources.ic_auto_awesome
import dolphin.desktop.apps.onitranslator.generated.resources.ic_settings_backup_restore
import dolphin.desktop.apps.onitranslator.generated.resources.ic_visibility
import dolphin.desktop.apps.onitranslator.generated.resources.ic_visibility_off
import dolphin.desktop.apps.onitranslator.generated.resources.label_translated_text
import dolphin.desktop.apps.onitranslator.generated.resources.nisbet_ponder
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_peek_close
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_peek_open
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_smart_paste
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_undo_paste
import dolphin.desktop.apps.onitranslator.model.BrigetteDeskState
import dolphin.desktop.apps.onitranslator.model.EditorData
import dolphin.desktop.apps.onitranslator.model.EntryTagType
import dolphin.desktop.apps.onitranslator.model.GeminiSessionStats
import dolphin.desktop.apps.onitranslator.model.GlossarySensor
import dolphin.desktop.apps.onitranslator.model.GlossaryTerm
import dolphin.desktop.apps.onitranslator.model.OniShortcuts
import dolphin.desktop.apps.onitranslator.model.PoEntry
import dolphin.desktop.apps.onitranslator.model.TagDiagnostic
import dolphin.desktop.apps.onitranslator.model.TagIssueType
import dolphin.desktop.apps.onitranslator.model.TagSensor
import dolphin.desktop.apps.onitranslator.theme.OniTranslatorTheme
import dolphin.desktop.apps.onitranslator.widget.TooltipIconButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable

@Composable
fun EntryEditor(
    entry: EditorData?,
    onEvent: (AppEvent) -> Unit,
    modifier: Modifier = Modifier,
    onConvert: (String) -> String = { it },
    terms: List<GlossaryTerm> = emptyList(),
    brigetteDesk: BrigetteDeskState = BrigetteDeskState(),
    isPeeking: Boolean = false,
    geminiModel: String = "",
    sessionStats: GeminiSessionStats = GeminiSessionStats(),
) {
    if (entry == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(
                painterResource(Res.drawable.nisbet_ponder),
                contentDescription = null,
                modifier = Modifier.size(240.dp),
                alpha = 0.5f
            )
        }
    } else {
        key(entry) { // reset all states
            EntryEditorSection(entry, onEvent, onConvert, modifier, terms, brigetteDesk, isPeeking, geminiModel, sessionStats)
        }
    }
}

/**
 * Internal logic for handling Smart Paste from clipboard.
 */
private fun performSmartPaste(
    scope: CoroutineScope,
    clipboard: Clipboard,
    target: PoEntry,
    onParsed: (String) -> Unit,
    onSave: (PoEntry, String) -> Unit,
    onError: (String) -> Unit
) {
    scope.launch {
        try {
            // Using the modern LocalClipboard API
            // Ref: https://medium.com/@yamin.khan.mahdi/reading-clipboard-text-across-all-platforms-in-compose-multiplatform-cmp-7474ffc03f09
            clipboard.getClipEntry()?.let { clipEntry ->
                val transferable = clipEntry.nativeClipEntry as? Transferable
                if (transferable != null && transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                    val clipboardText = transferable.getTransferData(DataFlavor.stringFlavor) as? String
                    if (clipboardText != null) {
                        extractMsgStr(clipboardText)?.let { parsedText ->
                            onParsed(parsedText)
                            onSave(target, parsedText)
                        } ?: onError("Invalid msgstr format. $clipboardText")
                    } else {
                        onError("No clip entry available.")
                    }
                } else {
                    onError("No such clip entry.")
                }
            } ?: onError("No clip entry found.")
        } catch (e: Exception) {
            onError(e.message ?: "fail to get clip entry")
        }
    }
}

@Composable
private fun EntryEditorSection(
    entry: EditorData,
    onEvent: (AppEvent) -> Unit,
    onConvert: (String) -> String,
    modifier: Modifier = Modifier,
    terms: List<GlossaryTerm> = emptyList(),
    brigetteDesk: BrigetteDeskState = BrigetteDeskState(),
    isPeeking: Boolean = false,
    geminiModel: String = "",
    sessionStats: GeminiSessionStats = GeminiSessionStats(),
) {
    var editedText by remember { mutableStateOf(entry.target.msgStr()) }
    var backupText by remember { mutableStateOf<String?>(null) }
    var undoCanonicalState by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showOldSource by remember { mutableStateOf(true) }
    var showRefs by remember { mutableStateOf(false) }
    var showPoSave by remember { mutableStateOf(false) }
    var hoveredSpanRange by remember { mutableStateOf<IntRange?>(null) }
    val isChanged = editedText != (entry.target.str.trim())
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    // emotion state is now encapsulated
    val emotion = remember(isPeeking, editedText) {
        if (isPeeking) NisbetEmotion.random(editedText) else null
    }

    // Live tag sensor diagnostic
    val liveDiagnostic = remember(editedText, entry.sourceText) {
        TagSensor.diagnose(entry.sourceText, editedText)
    }

    // Live glossary sensor diagnostic
    val liveGlossaryDiag = remember(editedText, entry.sourceText, terms, entry.target.glossaryDiag?.isAccepted) {
        if (terms.isNotEmpty()) {
            GlossarySensor.diagnose(
                sourceText = entry.sourceText,
                targetText = editedText,
                terms = terms,
                isAccepted = entry.target.glossaryDiag?.isAccepted == true
            )
        } else {
            entry.target.glossaryDiag
        }
    }

    // Live Candidate Spans for interactive quick-fixes
    val glossarySpans = remember(editedText, liveGlossaryDiag) {
        if (liveGlossaryDiag != null && liveGlossaryDiag.isUnreviewed) {
            GlossarySensor.findAllCandidateSpans(editedText, liveGlossaryDiag.conflicts, entry.chsReference)
        } else {
            emptyList()
        }
    }

    val tagSpans = remember(editedText, entry.sourceText, terms, entry.chsReference) {
        TagSensor.findCandidateSpans(entry.sourceText, editedText, terms, entry.chsReference)
    }

    val hasNewlineMismatch = (liveDiagnostic.sourceTags[TagSensor.NEWLINE_TOKEN] ?: 0) !=
        (liveDiagnostic.targetTags[TagSensor.NEWLINE_TOKEN] ?: 0)

    val sourceHighlights = remember(entry.sourceText, liveDiagnostic) {
        val list = mutableListOf<HighlightSpan>()
        if (hasNewlineMismatch) {
            TagSensor.findNewlineRuns(entry.sourceText).forEach { run ->
                list.add(
                    HighlightSpan(
                        range = run.range,
                        backgroundColor = Color(0x4526A69A),
                        isHovered = true,
                    )
                )
            }
        }
        val missingWrapTags = buildSet {
            if ((liveDiagnostic.sourceTags["link"] ?: 0) > (liveDiagnostic.targetTags["link"] ?: 0)) add("link")
            if ((liveDiagnostic.sourceTags["style"] ?: 0) > (liveDiagnostic.targetTags["style"] ?: 0)) add("style")
        }
        if (missingWrapTags.isNotEmpty()) {
            TagSensor.findTagRangesByNames(entry.sourceText, missingWrapTags).forEach { range ->
                list.add(
                    HighlightSpan(
                        range = range,
                        backgroundColor = Color(0x3029B6F6),
                    )
                )
            }
        }
        list
    }

    val highlightSpans = remember(glossarySpans, tagSpans, hoveredSpanRange, hasNewlineMismatch, editedText) {
        val list = mutableListOf<HighlightSpan>()
        glossarySpans.forEach { span ->
            val isTagText = span.conflict.linkTarget != null
            val isHovered = hoveredSpanRange == span.range
            // Purple for Situation A (link tag text mismatch), Red for standard plain-text glossary conflict
            val baseColor = if (isTagText) Color(0x35AB47BC) else Color(0x35EF5350)
            list.add(
                HighlightSpan(
                    range = span.range,
                    backgroundColor = if (isHovered) baseColor.copy(alpha = 0.65f) else baseColor,
                    isHovered = isHovered,
                )
            )
        }
        tagSpans.forEach { span ->
            val isHovered = hoveredSpanRange == span.range
            val baseColor = when (span.issueType) {
                TagIssueType.STYLE_MISMATCH -> Color(0x35FFA726)
                TagIssueType.MISSING_TAG_WRAP -> Color(0x3529B6F6)
                TagIssueType.NEWLINE_MISMATCH -> Color(0x3526A69A)
            }
            list.add(
                HighlightSpan(
                    range = span.range,
                    backgroundColor = if (isHovered) baseColor.copy(alpha = 0.65f) else baseColor,
                    isHovered = isHovered,
                )
            )
        }
        if (hasNewlineMismatch && tagSpans.none { it.issueType == TagIssueType.NEWLINE_MISMATCH }) {
            // Case C (missing entire breaks): highlight remaining \n runs softly for visual comparison with Source
            TagSensor.findNewlineRuns(editedText).forEach { run ->
                list.add(
                    HighlightSpan(
                        range = run.range,
                        backgroundColor = Color(0x2826A69A),
                    )
                )
            }
        }
        list
    }

    LaunchedEffect(entry.target.key) {
        editedText = entry.target.msgStr()
        backupText = null
        undoCanonicalState = null
        showOldSource = true
        onEvent(AppEvent.Editor.SetPeeking(false))
        hoveredSpanRange = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val availableViewportHeight = (maxHeight - 24.dp).coerceAtLeast(0.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    EditorStretchLayout(
                        viewportHeight = availableViewportHeight,
                        minEditorHeight = 200.dp,
                        spacing = 12.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                entry.target.key,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth()
                            )

                            ReferenceSection(
                                entry,
                                onCopyToClipboard = { onEvent(AppEvent.Ui.CopyToClipboard(it)) },
                                onReplace = { editedText = onConvert(it) },
                                onBrigetteRequest = {
                                    onEvent(AppEvent.Editor.SetPeeking(false))
                                    onEvent(AppEvent.Brigette.Open(entry))
                                },
                                sourceHighlights = sourceHighlights,
                                oldSourceVisible = showOldSource,
                                chsRefsVisible = showRefs,
                                poSaveVisible = showPoSave,
                            )
                        }

                        OutlinedTextField(
                            value = editedText,
                            onValueChange = {
                                editedText = it
                                undoCanonicalState = null
                            },
                            label = { Text(stringResource(Res.string.label_translated_text)) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 6,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            shape = MaterialTheme.shapes.medium,
                            visualTransformation = remember(highlightSpans) { DiagnosticVisualTransformation(highlightSpans) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            )
                        )

                        Box(modifier = Modifier.fillMaxWidth()) {
                            InteractiveDiagnosticBar(
                                diagnostic = liveGlossaryDiag,
                                tagDiagnostic = liveDiagnostic,
                                sourceText = entry.sourceText,
                                editedText = editedText,
                                glossarySpans = glossarySpans,
                                tagSpans = tagSpans,
                                undoState = undoCanonicalState,
                                onApplyCanonicalBatch = { conflict, spans ->
                                    val applied = if (spans.isNotEmpty()) {
                                        GlossarySensor.applyBatchReplacement(editedText, spans)
                                    } else {
                                        GlossarySensor.applyCanonical(editedText, conflict, entry.chsReference)
                                    }
                                    if (applied != editedText) {
                                        backupText = editedText
                                        undoCanonicalState = Pair(editedText, conflict.canonicalTranslation)
                                        hoveredSpanRange = null
                                        editedText = applied
                                        onEvent(AppEvent.Editor.Save(entry.target, applied))
                                    } else {
                                        onEvent(AppEvent.Ui.CopyToClipboard(conflict.canonicalTranslation))
                                    }
                                },
                                onApplyCanonicalSingle = { conflict, span ->
                                    val applied = GlossarySensor.applySingleReplacement(editedText, span)
                                    if (applied != editedText) {
                                        backupText = editedText
                                        undoCanonicalState = Pair(editedText, conflict.canonicalTranslation)
                                        hoveredSpanRange = null
                                        editedText = applied
                                        onEvent(AppEvent.Editor.Save(entry.target, applied))
                                    }
                                },
                                onApplyTagBatch = { spans ->
                                    val applied = TagSensor.applyBatchReplacement(editedText, spans)
                                    if (applied != editedText) {
                                        backupText = editedText
                                        undoCanonicalState = Pair(editedText, spans.firstOrNull()?.description ?: "Tag Fix")
                                        hoveredSpanRange = null
                                        editedText = applied
                                        onEvent(AppEvent.Editor.Save(entry.target, applied))
                                    }
                                },
                                onApplyTagSingle = { span ->
                                    val applied = TagSensor.applySingleReplacement(editedText, span)
                                    if (applied != editedText) {
                                        backupText = editedText
                                        undoCanonicalState = Pair(editedText, span.description)
                                        hoveredSpanRange = null
                                        editedText = applied
                                        onEvent(AppEvent.Editor.Save(entry.target, applied))
                                    }
                                },
                                onHoverSpan = { range ->
                                    hoveredSpanRange = range
                                },
                                onUndoCanonical = {
                                    undoCanonicalState?.let { (prevText, _) ->
                                        hoveredSpanRange = null
                                        editedText = prevText
                                        onEvent(AppEvent.Editor.Save(entry.target, prevText))
                                        undoCanonicalState = null
                                        backupText = null
                                    }
                                },
                                onDismissUndo = {
                                    undoCanonicalState = null
                                },
                                onCopyToClipboard = { text ->
                                    onEvent(AppEvent.Ui.CopyToClipboard(text))
                                },
                                onAcceptNewTerm = {
                                    onEvent(AppEvent.Glossary.AcceptNewTerm(entry.target.key))
                                },
                                onResetToCanonical = {
                                    onEvent(AppEvent.Glossary.ResetToCanonical(entry.target.key))
                                }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                EditorActionRow(
                    entry = entry,
                    editedText = editedText,
                    showOldSource = showOldSource,
                    onShowOldSourceChange = { showOldSource = it },
                    showRefs = showRefs,
                    onShowRefsChange = { showRefs = it },
                    showPoSave = showPoSave,
                    onShowPoSaveChange = { showPoSave = it },
                    isPeeking = isPeeking,
                    onPeekingChange = { nextPeeking ->
                        onEvent(AppEvent.Editor.SetPeeking(nextPeeking))
                    },
                    backupText = backupText,
                    onEditedTextChange = { editedText = it },
                    onBackupTextChange = { backupText = it },
                    isChanged = isChanged,
                    onEvent = onEvent,
                    clipboard = clipboard,
                    scope = scope,
                    diagnostic = liveDiagnostic
                )
            }
        }

        NisbetPeekDrawer(
            visible = isPeeking && !brigetteDesk.visible && editedText.shouldPeek(liveDiagnostic),
            text = editedText,
            emotion = emotion,
            diagnostic = liveDiagnostic,
            onDismiss = { onEvent(AppEvent.Editor.SetPeeking(false)) },
            modifier = Modifier.align(Alignment.CenterEnd)
        )

        BrigetteDeskDrawer(
            state = brigetteDesk,
            sourceText = entry.sourceText,
            glossaryTerms = terms,
            configuredModel = geminiModel,
            sessionStats = sessionStats,
            onEvent = onEvent,
            onToggleContextOptions = { opts ->
                onEvent(AppEvent.Brigette.UpdateContextOptions(entry, opts))
            },
            onSendRequest = { opts, prompt ->
                onEvent(AppEvent.Brigette.Request(entry, optionsOverride = opts, promptOverride = prompt))
            },
            onApplyTranslation = { text ->
                backupText = editedText
                editedText = text
                onEvent(AppEvent.Brigette.ApplyOption(entry.target, text))
            },
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

@Composable
private fun EditorStretchLayout(
    viewportHeight: Dp,
    minEditorHeight: Dp,
    spacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        require(measurables.size == 3) { "EditorStretchLayout expects exactly 3 children." }
        val gapPx = spacing.roundToPx()
        val viewportPx = viewportHeight.roundToPx()
        val minEditorPx = minEditorHeight.roundToPx()

        val unconstrainedVertical = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        val topPlaceable = measurables[0].measure(unconstrainedVertical)
        val bottomPlaceable = measurables[2].measure(unconstrainedVertical)

        val bottomGapPx = if (bottomPlaceable.height > 0) gapPx else 0
        val remainingForEditor = viewportPx - topPlaceable.height - gapPx - bottomGapPx - bottomPlaceable.height
        val effectiveMinEditorPx = maxOf(minEditorPx, remainingForEditor)

        val editorPlaceable = measurables[1].measure(
            constraints.copy(minHeight = effectiveMinEditorPx, maxHeight = Constraints.Infinity)
        )

        val totalHeight = topPlaceable.height + gapPx + editorPlaceable.height + bottomGapPx + bottomPlaceable.height
        layout(constraints.maxWidth, totalHeight) {
            var y = 0
            topPlaceable.placeRelative(0, y)
            y += topPlaceable.height + gapPx
            editorPlaceable.placeRelative(0, y)
            y += editorPlaceable.height + bottomGapPx
            if (bottomPlaceable.height > 0) {
                bottomPlaceable.placeRelative(0, y)
            }
        }
    }
}

@Composable
private fun EditorActionRow(
    entry: EditorData,
    editedText: String,
    showOldSource: Boolean,
    onShowOldSourceChange: (Boolean) -> Unit,
    showRefs: Boolean,
    onShowRefsChange: (Boolean) -> Unit,
    showPoSave: Boolean,
    onShowPoSaveChange: (Boolean) -> Unit,
    isPeeking: Boolean,
    onPeekingChange: (Boolean) -> Unit,
    backupText: String?,
    onEditedTextChange: (String) -> Unit,
    onBackupTextChange: (String?) -> Unit,
    isChanged: Boolean,
    onEvent: (AppEvent) -> Unit,
    clipboard: Clipboard,
    scope: CoroutineScope,
    diagnostic: TagDiagnostic? = null,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val hasSwitches = (entry.oldSourceText?.isNotBlank() == true) ||
                (entry.chsReference?.isNotBlank() == true) ||
                (entry.poText?.isNotBlank() == true)

        if (hasSwitches) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                entry.oldSourceText?.takeIf { it.isNotBlank() }?.let {
                    SimpleSwitch(checked = showOldSource, onCheckedChange = onShowOldSourceChange, type = EntryTagType.OldSource)
                }
                entry.chsReference?.takeIf { it.isNotBlank() }?.let {
                    SimpleSwitch(checked = showRefs, onCheckedChange = onShowRefsChange, type = EntryTagType.ChsRef)
                }
                entry.poText?.takeIf { it.isNotBlank() }?.let {
                    SimpleSwitch(checked = showPoSave, onCheckedChange = onShowPoSaveChange, type = EntryTagType.PoSave)
                }
            }
            Spacer(Modifier.width(16.dp))
        }

        TooltipIconButton(
            painter = painterResource(Res.drawable.ic_auto_awesome),
            tooltip = stringResource(Res.string.tooltip_smart_paste),
            position = TooltipAnchorPosition.Above,
            onClick = {
                performSmartPaste(
                    scope = scope,
                    clipboard = clipboard,
                    target = entry.target,
                    onParsed = { parsed ->
                        onBackupTextChange(editedText)
                        onEditedTextChange(parsed)
                    },
                    onSave = { target, text -> onEvent(AppEvent.Editor.Save(target, text)) },
                    onError = { onEvent(AppEvent.Editor.SmartCopyError(it)) }
                )
            }
        )

        if (backupText != null) {
            TooltipIconButton(
                painter = painterResource(Res.drawable.ic_settings_backup_restore),
                tooltip = stringResource(Res.string.tooltip_undo_paste),
                position = TooltipAnchorPosition.Above,
                onClick = {
                    onEditedTextChange(backupText)
                    onEvent(AppEvent.Editor.Save(entry.target, backupText))
                    onBackupTextChange(null)
                }
            )
        }

        Spacer(Modifier.weight(1f))

        if (editedText.shouldPeek(diagnostic)) {
            val peekBg = if (isPeeking) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
            val peekContent = if (isPeeking) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            Surface(
                shape = CircleShape,
                color = peekBg,
                contentColor = peekContent,
            ) {
                TooltipIconButton(
                    painter = painterResource(if (isPeeking) Res.drawable.ic_visibility_off else Res.drawable.ic_visibility),
                    tooltip = if (isPeeking) stringResource(Res.string.tooltip_peek_close) else stringResource(Res.string.tooltip_peek_open),
                    shortcut = OniShortcuts.TogglePeek.badgeLabel,
                    position = TooltipAnchorPosition.Above,
                    onClick = { onPeekingChange(!isPeeking) }
                )
            }
            Spacer(Modifier.width(8.dp))
            VerticalDivider(
                modifier = Modifier.height(18.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            Spacer(Modifier.width(8.dp))
        }

        TextButton(onClick = { onEvent(AppEvent.Editor.Select(null)) }) {
            Text(stringResource(Res.string.button_cancel))
        }
        TextButton(
            onClick = { onEvent(AppEvent.Editor.Save(entry.target, editedText)) },
            enabled = isChanged,
        ) {
            Text(stringResource(Res.string.button_apply))
        }
    }
}

/**
 * Extracts msgstr content from a PO-formatted string.
 * Supports multi-line format and preserves escape characters like \n.
 */
private fun extractMsgStr(text: String): String? {
    // Look for msgstr "..." pattern. 
    // This regex matches the content inside the first msgstr found.
    val regex = Regex("""msgstr\s+"((?:[^"\\]|\\.)*)"""")
    val match = regex.find(text)
    return match?.groupValues?.get(1) // Return the raw captured content, preserving \n
}

@Preview
@Composable
private fun EntryEditorPreview() {
    val entry = EditorData(
        target = PoEntry(
            key = "STRINGS.BUILDINGS.PREFABS.BASE_OUTHOUSE.NAME",
            text = "STRINGS.BUILDINGS.PREFABS.BASE_OUTHOUSE.NAME",
            id = "Outhouse",
            str = "戶外廁所",
            msgidChanged = true
        ),
        sourceText = "Outhouse (New)",
        oldSourceText = "Outhouse",
        chsReference = "旱厕",
        poText = "戶外廁所"
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OniTranslatorTheme(darkTheme = false) {
            Surface {
                EntryEditor(entry = entry, onEvent = {})
            }
        }
        OniTranslatorTheme(darkTheme = true) {
            Surface {
                EntryEditor(entry = entry, onEvent = {})
            }
        }
    }
}

