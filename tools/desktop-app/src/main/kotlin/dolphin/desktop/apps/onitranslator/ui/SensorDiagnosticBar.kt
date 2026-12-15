package dolphin.desktop.apps.onitranslator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_round_collapse
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_round_expand
import dolphin.desktop.apps.onitranslator.generated.resources.content_description_clear
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_accept_term
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_accepted_info
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_applied_success
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_apply_all_canonical
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_apply_canonical
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_conflict_alert
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_reset_canonical
import dolphin.desktop.apps.onitranslator.generated.resources.glossary_undo_apply
import dolphin.desktop.apps.onitranslator.generated.resources.ic_close
import dolphin.desktop.apps.onitranslator.generated.resources.ic_content_copy
import dolphin.desktop.apps.onitranslator.generated.resources.ic_done
import dolphin.desktop.apps.onitranslator.generated.resources.ic_report
import dolphin.desktop.apps.onitranslator.generated.resources.tag_align_all_newlines
import dolphin.desktop.apps.onitranslator.generated.resources.tag_align_all_styles
import dolphin.desktop.apps.onitranslator.generated.resources.tag_copy_newline
import dolphin.desktop.apps.onitranslator.generated.resources.tag_glossary_label
import dolphin.desktop.apps.onitranslator.generated.resources.tag_newline_mismatch_summary
import dolphin.desktop.apps.onitranslator.generated.resources.tag_sensor_label
import dolphin.desktop.apps.onitranslator.generated.resources.tag_sensor_mismatch
import dolphin.desktop.apps.onitranslator.generated.resources.tag_sensor_source_error
import dolphin.desktop.apps.onitranslator.generated.resources.tag_sensor_target_error
import dolphin.desktop.apps.onitranslator.generated.resources.tooltip_copy_canonical
import dolphin.desktop.apps.onitranslator.model.GlossaryCandidateSpan
import dolphin.desktop.apps.onitranslator.model.GlossaryConflict
import dolphin.desktop.apps.onitranslator.model.GlossaryDiagnostic
import dolphin.desktop.apps.onitranslator.model.TagCandidateSpan
import dolphin.desktop.apps.onitranslator.model.TagDiagnostic
import dolphin.desktop.apps.onitranslator.model.TagIssueType
import dolphin.desktop.apps.onitranslator.model.TagSensor
import dolphin.desktop.apps.onitranslator.theme.OniTranslatorTheme
import dolphin.desktop.apps.onitranslator.widget.TooltipIconButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal fun Modifier.onPointerHover(onHover: (Boolean) -> Unit): Modifier = this.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            when (event.type) {
                PointerEventType.Enter -> onHover(true)
                PointerEventType.Exit -> onHover(false)
            }
        }
    }
}

private enum class DiagnosticTab { TAG, GLOSSARY }

@Composable
internal fun DiagnosticTabChip(
    label: String,
    selected: Boolean,
    isAccepted: Boolean = false,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = if (selected) containerColor else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                painter = painterResource(if (isAccepted) Res.drawable.ic_done else Res.drawable.ic_report),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InteractiveDiagnosticBar(
    diagnostic: GlossaryDiagnostic?,
    tagDiagnostic: TagDiagnostic?,
    sourceText: String,
    editedText: String,
    glossarySpans: List<GlossaryCandidateSpan>,
    tagSpans: List<TagCandidateSpan>,
    undoState: Pair<String, String>?,
    onApplyCanonicalBatch: (GlossaryConflict, List<GlossaryCandidateSpan>) -> Unit,
    onApplyCanonicalSingle: (GlossaryConflict, GlossaryCandidateSpan) -> Unit,
    onApplyTagBatch: (List<TagCandidateSpan>) -> Unit,
    onApplyTagSingle: (TagCandidateSpan) -> Unit,
    onHoverSpan: (IntRange?) -> Unit,
    onUndoCanonical: () -> Unit,
    onDismissUndo: () -> Unit,
    onCopyToClipboard: (String) -> Unit,
    onAcceptNewTerm: () -> Unit,
    onResetToCanonical: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasGlossary = diagnostic != null && diagnostic.hasConflict
    val hasTagIssues = tagSpans.isNotEmpty() || tagDiagnostic?.hasIssue == true
    if (undoState == null && !hasGlossary && !hasTagIssues) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // In-place Undo Banner: stacked above any remaining diagnostic issues so sequential fixes keep working
        if (undoState != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painterResource(Res.drawable.ic_done),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(Res.string.glossary_applied_success, undoState.second),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onUndoCanonical,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = stringResource(Res.string.glossary_undo_apply),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TooltipIconButton(
                        painter = painterResource(Res.drawable.ic_close),
                        tooltip = stringResource(Res.string.content_description_clear),
                        position = TooltipAnchorPosition.Above,
                        onClick = onDismissUndo
                    )
                }
            }
        }

        if (hasGlossary || hasTagIssues) {
            val sourceNewlines = tagDiagnostic?.sourceTags?.get(TagSensor.NEWLINE_TOKEN) ?: 0
            val targetNewlines = tagDiagnostic?.targetTags?.get(TagSensor.NEWLINE_TOKEN) ?: 0
            val hasNewlineMismatch = sourceNewlines != targetNewlines
            val otherTagDiffs = tagDiagnostic?.getDiffReport()
                ?.filterKeys { it != TagSensor.NEWLINE_TOKEN }
                .orEmpty()
            val tagIssueCount = if (tagSpans.isNotEmpty()) {
                tagSpans.size
            } else {
                otherTagDiffs.size +
                    (if (hasNewlineMismatch) 1 else 0) +
                    (if (tagDiagnostic?.sourceError == true) 1 else 0) +
                    (if (tagDiagnostic?.targetError == true) 1 else 0)
            }

            var activeTab by remember(sourceText) {
                mutableStateOf(if (hasTagIssues) DiagnosticTab.TAG else DiagnosticTab.GLOSSARY)
            }
            if (activeTab == DiagnosticTab.TAG && !hasTagIssues && hasGlossary) {
                activeTab = DiagnosticTab.GLOSSARY
            } else if (activeTab == DiagnosticTab.GLOSSARY && !hasGlossary && hasTagIssues) {
                activeTab = DiagnosticTab.TAG
            }
            var isCollapsed by remember(sourceText) { mutableStateOf(false) }

            val cardAccentColor = when (activeTab) {
                DiagnosticTab.TAG -> MaterialTheme.colorScheme.tertiary
                DiagnosticTab.GLOSSARY -> if (diagnostic?.isAccepted == true) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            }
            val cardBgColor = when (activeTab) {
                DiagnosticTab.TAG -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
                DiagnosticTab.GLOSSARY -> if (diagnostic?.isAccepted == true) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = cardBgColor,
                border = BorderStroke(1.dp, cardAccentColor.copy(alpha = 0.4f)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Compact Tabbed + Collapsible Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (hasTagIssues) {
                            DiagnosticTabChip(
                                label = "${stringResource(Res.string.tag_sensor_label)} ($tagIssueCount)",
                                selected = activeTab == DiagnosticTab.TAG,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                onClick = {
                                    activeTab = DiagnosticTab.TAG
                                    isCollapsed = false
                                },
                            )
                        }
                        if (hasGlossary) {
                            val glossAccepted = diagnostic.isAccepted
                            DiagnosticTabChip(
                                label = "${stringResource(Res.string.tag_glossary_label)} (${diagnostic.conflicts.size})",
                                selected = activeTab == DiagnosticTab.GLOSSARY,
                                isAccepted = glossAccepted,
                                accentColor = if (glossAccepted) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                containerColor = if (glossAccepted) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                                },
                                onClick = {
                                    activeTab = DiagnosticTab.GLOSSARY
                                    isCollapsed = false
                                },
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = { isCollapsed = !isCollapsed },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (isCollapsed) Res.string.brigette_round_expand else Res.string.brigette_round_collapse
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    if (!isCollapsed) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (activeTab == DiagnosticTab.TAG) {
                                if (hasNewlineMismatch) {
                                    val sourceRuns = remember(sourceText) { TagSensor.findNewlineRuns(sourceText) }
                                    val targetRuns = remember(editedText) { TagSensor.findNewlineRuns(editedText) }
                                    val sourcePattern = sourceRuns.joinToString(", ") { "\\n".repeat(it.count) }.ifEmpty { "0" }
                                    val targetPattern = targetRuns.joinToString(", ") { "\\n".repeat(it.count) }.ifEmpty { "0" }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = stringResource(
                                                Res.string.tag_newline_mismatch_summary,
                                                sourceNewlines,
                                                sourcePattern,
                                                targetNewlines,
                                                targetPattern,
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                        OutlinedButton(
                                            onClick = { onCopyToClipboard("\\n") },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            shape = MaterialTheme.shapes.small,
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.tag_copy_newline),
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        }
                                    }
                                }

                                if (tagDiagnostic != null && (tagDiagnostic.sourceError || tagDiagnostic.targetError || otherTagDiffs.isNotEmpty())) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        if (tagDiagnostic.sourceError) {
                                            Text(
                                                text = stringResource(Res.string.tag_sensor_source_error),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OniColor.Highlight,
                                            )
                                        }
                                        if (tagDiagnostic.targetError) {
                                            Text(
                                                text = stringResource(Res.string.tag_sensor_target_error),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OniColor.Warning,
                                            )
                                        }
                                        otherTagDiffs.forEach { (tag, diff) ->
                                            Text(
                                                text = stringResource(Res.string.tag_sensor_mismatch, tag, diff.first, diff.second),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OniColor.Warning,
                                            )
                                        }
                                    }
                                }

                                if (tagSpans.isNotEmpty()) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val styleSpans = tagSpans.filter { it.issueType == TagIssueType.STYLE_MISMATCH }
                                        if (styleSpans.size > 1) {
                                            Button(
                                                onClick = { onApplyTagBatch(styleSpans) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                shape = MaterialTheme.shapes.small,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                                )
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.tag_align_all_styles, styleSpans.size),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }

                                        // Only allow batch alignment for 1:1 run-length repairs (Case A), never batch-delete excess breaks (Case B)
                                        val alignableNewlineSpans = tagSpans.filter {
                                            it.issueType == TagIssueType.NEWLINE_MISMATCH && it.replacement.isNotEmpty()
                                        }
                                        if (alignableNewlineSpans.size > 1) {
                                            Button(
                                                onClick = { onApplyTagBatch(alignableNewlineSpans) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                shape = MaterialTheme.shapes.small,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                                )
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.tag_align_all_newlines, alignableNewlineSpans.size),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }

                                        tagSpans.forEach { span ->
                                            FilledTonalButton(
                                                onClick = { onApplyTagSingle(span) },
                                                modifier = Modifier.onPointerHover { isHovered ->
                                                    onHoverSpan(if (isHovered) span.range else null)
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                shape = MaterialTheme.shapes.small,
                                            ) {
                                                Text(
                                                    text = span.description,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (diagnostic != null && diagnostic.hasConflict) {
                                if (diagnostic.isUnreviewed) {
                                    diagnostic.conflicts.forEachIndexed { conflictIndex, conflict ->
                                        val spansForConflict = glossarySpans.filter { it.conflict == conflict }
                                        val isLastConflict = conflictIndex == diagnostic.conflicts.lastIndex

                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    painterResource(Res.drawable.ic_report),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = stringResource(
                                                        Res.string.glossary_conflict_alert,
                                                        conflict.matchedSourceText.replace("\\\"", "\""),
                                                        conflict.canonicalTranslation
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TooltipIconButton(
                                                    painter = painterResource(Res.drawable.ic_content_copy),
                                                    tooltip = stringResource(Res.string.tooltip_copy_canonical, conflict.canonicalTranslation),
                                                    position = TooltipAnchorPosition.Above,
                                                    onClick = { onCopyToClipboard(conflict.canonicalTranslation) }
                                                )
                                            }

                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (spansForConflict.size > 1) {
                                                    Button(
                                                        onClick = { onApplyCanonicalBatch(conflict, spansForConflict) },
                                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                        shape = MaterialTheme.shapes.small,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = MaterialTheme.colorScheme.error,
                                                            contentColor = MaterialTheme.colorScheme.onError
                                                        )
                                                    ) {
                                                        Text(
                                                            text = stringResource(
                                                                Res.string.glossary_apply_all_canonical,
                                                                conflict.canonicalTranslation,
                                                                spansForConflict.size
                                                            ),
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    }

                                                    spansForConflict.forEachIndexed { index, span ->
                                                        OutlinedButton(
                                                            onClick = { onApplyCanonicalSingle(conflict, span) },
                                                            modifier = Modifier.onPointerHover { isHovered ->
                                                                onHoverSpan(if (isHovered) span.range else null)
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                            shape = MaterialTheme.shapes.small,
                                                        ) {
                                                            Text(
                                                                text = "#${index + 1}: ${span.text}",
                                                                style = MaterialTheme.typography.labelSmall
                                                            )
                                                        }
                                                    }
                                                } else if (spansForConflict.size == 1) {
                                                    val singleSpan = spansForConflict[0]
                                                    Button(
                                                        onClick = { onApplyCanonicalSingle(conflict, singleSpan) },
                                                        modifier = Modifier.onPointerHover { isHovered ->
                                                            onHoverSpan(if (isHovered) singleSpan.range else null)
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                        shape = MaterialTheme.shapes.small,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = MaterialTheme.colorScheme.error,
                                                            contentColor = MaterialTheme.colorScheme.onError
                                                        )
                                                    ) {
                                                        Text(
                                                            text = stringResource(Res.string.glossary_apply_canonical, conflict.canonicalTranslation),
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = { onApplyCanonicalBatch(conflict, emptyList()) },
                                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                        shape = MaterialTheme.shapes.small,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = MaterialTheme.colorScheme.error,
                                                            contentColor = MaterialTheme.colorScheme.onError
                                                        )
                                                    ) {
                                                        Text(
                                                            text = stringResource(Res.string.glossary_apply_canonical, conflict.canonicalTranslation),
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    }
                                                }

                                                if (isLastConflict) {
                                                    OutlinedButton(
                                                        onClick = onAcceptNewTerm,
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                        shape = MaterialTheme.shapes.small,
                                                        colors = ButtonDefaults.outlinedButtonColors(
                                                            contentColor = MaterialTheme.colorScheme.error
                                                        ),
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                                                    ) {
                                                        Text(
                                                            text = stringResource(Res.string.glossary_accept_term),
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else if (diagnostic.isAccepted) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            painterResource(Res.drawable.ic_done),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        val canonicals = diagnostic.conflicts.joinToString(", ") { it.canonicalTranslation }
                                        Text(
                                            text = stringResource(Res.string.glossary_accepted_info, canonicals),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = onResetToCanonical,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.glossary_reset_canonical),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SensorDiagnosticBarPreview() {
    OniTranslatorTheme(darkTheme = false) {
        Surface {
            InteractiveDiagnosticBar(
                diagnostic = null,
                tagDiagnostic = TagDiagnostic(
                    sourceTags = mapOf(TagSensor.NEWLINE_TOKEN to 2),
                    targetTags = mapOf(TagSensor.NEWLINE_TOKEN to 1),
                ),
                sourceText = "Line 1\\n\\nLine 2",
                editedText = "第一行\\n第二行",
                glossarySpans = emptyList(),
                tagSpans = emptyList(),
                undoState = "舊譯文" to "新譯文",
                onApplyCanonicalBatch = { _, _ -> },
                onApplyCanonicalSingle = { _, _ -> },
                onApplyTagBatch = {},
                onApplyTagSingle = {},
                onHoverSpan = {},
                onUndoCanonical = {},
                onDismissUndo = {},
                onCopyToClipboard = {},
                onAcceptNewTerm = {},
                onResetToCanonical = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
