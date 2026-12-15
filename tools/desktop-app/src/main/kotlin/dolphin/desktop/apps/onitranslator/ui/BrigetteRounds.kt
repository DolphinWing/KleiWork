@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package dolphin.desktop.apps.onitranslator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dolphin.desktop.apps.onitranslator.app.AppEvent
import dolphin.desktop.apps.onitranslator.generated.resources.NisbetThinking
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.bottom_bar_ai_stats
import dolphin.desktop.apps.onitranslator.generated.resources.bottom_bar_ai_stats_detail
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_apply_option
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_apply_option_from_round
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_copy_handoff_tooltip
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_ctx_glossary
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_ctx_recent
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_ctx_siblings
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_desk_title
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_error_cancelled
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_error_missing_key
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_error_missing_model
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_error_rate_daily
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_error_rate_generic
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_error_rate_minute_delay
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_error_unauthorized
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_followup_placeholder
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_followup_send
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_loading_elapsed
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_open_settings
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_preview_hide
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_preview_show
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_prompt_char_count
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_prompt_editor_label
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_prompt_reset
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_recommended
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_resend
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_retry
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_retry_followup
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_round_collapse
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_round_expand
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_round_followup
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_round_initial
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_round_selected_badge
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_send_request
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_sensor_glossary_ok
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_sensor_glossary_warn
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_sensor_newlines_ok
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_sensor_newlines_warn
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_sensor_tags_ok
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_sensor_tags_warn
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_show_prompt
import dolphin.desktop.apps.onitranslator.generated.resources.button_cancel
import dolphin.desktop.apps.onitranslator.generated.resources.button_close
import dolphin.desktop.apps.onitranslator.generated.resources.ic_auto_awesome
import dolphin.desktop.apps.onitranslator.generated.resources.ic_close
import dolphin.desktop.apps.onitranslator.generated.resources.ic_content_copy
import dolphin.desktop.apps.onitranslator.generated.resources.ic_done
import dolphin.desktop.apps.onitranslator.generated.resources.ic_report
import dolphin.desktop.apps.onitranslator.generated.resources.ic_visibility
import dolphin.desktop.apps.onitranslator.generated.resources.ic_visibility_off
import dolphin.desktop.apps.onitranslator.model.BrigetteDeskState
import dolphin.desktop.apps.onitranslator.model.BrigetteRound
import dolphin.desktop.apps.onitranslator.model.GeminiError
import dolphin.desktop.apps.onitranslator.model.GeminiOption
import dolphin.desktop.apps.onitranslator.model.GeminiPayload
import dolphin.desktop.apps.onitranslator.model.GeminiSessionStats
import dolphin.desktop.apps.onitranslator.model.GeminiTranslationResult
import dolphin.desktop.apps.onitranslator.model.GeminiUsage
import dolphin.desktop.apps.onitranslator.model.GlossarySensor
import dolphin.desktop.apps.onitranslator.model.GlossaryTerm
import dolphin.desktop.apps.onitranslator.model.PromptContextOptions
import dolphin.desktop.apps.onitranslator.model.PromptContextSnapshot
import dolphin.desktop.apps.onitranslator.model.SiblingContext
import dolphin.desktop.apps.onitranslator.model.TagSensor
import dolphin.desktop.apps.onitranslator.theme.OniTranslatorTheme
import dolphin.desktop.apps.onitranslator.widget.TooltipIconButton
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import java.util.Locale

/**
 * BrigetteDeskDrawer: Slide-in AI localization review overlay layered over the right-hand editor.
 * Supports Stage-then-Send editable prompt preview before dispatching to Gemini, followed by
 * scored Brigette translation options with live Tag/Glossary sensor checks and inline
 * [NisbetPeekCard] in-game previews before applying.
 */
@Composable

internal fun HistoryRoundSummaryCard(
    roundIndex: Int,
    round: BrigetteRound,
    hasSelectedInRound: Boolean,
    selectedOptionIndex: Int,
    onExpand: () -> Unit,
) {
    val payload = round.result.payload
    val previewOption = if (hasSelectedInRound) {
        payload.options.getOrNull(selectedOptionIndex)
    } else {
        payload.options.getOrNull(payload.recommendedIndex) ?: payload.options.firstOrNull()
    }
    val roundLabel = if (round.isFollowUp) {
        stringResource(Res.string.brigette_round_followup, roundIndex + 1)
    } else {
        stringResource(Res.string.brigette_round_initial, roundIndex + 1)
    }

    Surface(
        onClick = onExpand,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (hasSelectedInRound) 1.5.dp else 1.dp,
            color = if (hasSelectedInRound) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = roundLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (hasSelectedInRound) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(Res.string.brigette_round_selected_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(Res.string.brigette_round_expand),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (round.isFollowUp && round.userPrompt.isNotBlank()) {
                Text(
                    text = round.userPrompt,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            previewOption?.let { opt ->
                Text(
                    text = opt.text,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun RoundDetailSection(
    roundIndex: Int,
    totalRounds: Int,
    round: BrigetteRound,
    isLatest: Boolean,
    hasSelectedInRound: Boolean,
    selectedOptionIndex: Int,
    sourceText: String,
    glossaryTerms: List<GlossaryTerm>,
    previewPairs: Set<Pair<Int, Int>>,
    onCollapse: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onTogglePreview: (Int) -> Unit,
) {
    val payload = round.result.payload
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (totalRounds > 1) {
            val roundLabel = if (round.isFollowUp) {
                stringResource(Res.string.brigette_round_followup, roundIndex + 1)
            } else {
                stringResource(Res.string.brigette_round_initial, roundIndex + 1)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = roundLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (hasSelectedInRound && !isLatest) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(Res.string.brigette_round_selected_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (!isLatest) {
                    TextButton(
                        onClick = onCollapse,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.brigette_round_collapse),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }

        if (round.isFollowUp && round.userPrompt.isNotBlank()) {
            FollowUpPromptBanner(prompt = round.userPrompt)
        }

        if (payload.analysis.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = payload.analysis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        payload.options.forEachIndexed { index, option ->
            val isSelected = hasSelectedInRound && index == selectedOptionIndex
            val isRecommended = index == payload.recommendedIndex
            val isPreviewVisible = (roundIndex to index) in previewPairs

            ScoredOptionCard(
                option = option,
                sourceText = sourceText,
                glossaryTerms = glossaryTerms,
                isSelected = isSelected,
                isRecommended = isRecommended,
                previewVisible = isPreviewVisible,
                onSelect = { onSelectOption(index) },
                onTogglePreview = { onTogglePreview(index) },
            )
        }

        if (payload.conclusion.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = payload.conclusion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}

@Composable
internal fun FollowUpPromptBanner(prompt: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = prompt,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@Composable
internal fun FollowUpInputBar(
    text: String,
    enabled: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            enabled = enabled,
            minLines = 1,
            maxLines = 3,
            placeholder = {
                Text(
                    text = stringResource(Res.string.brigette_followup_placeholder),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            textStyle = MaterialTheme.typography.bodySmall,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .weight(1f)
                .onPreviewKeyEvent { event ->
                    // Only submit on Ctrl+Enter; never intercept plain Enter so Windows Zhuyin IME candidate confirmation works safely
                    if (event.type == KeyEventType.KeyDown &&
                        event.isCtrlPressed &&
                        (event.key == Key.Enter || event.key == Key.NumPadEnter)
                    ) {
                        onSend()
                        true
                    } else {
                        false
                    }
                },
        )
        FilledTonalButton(
            onClick = onSend,
            enabled = enabled && text.isNotBlank(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_auto_awesome),
                contentDescription = null,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(Res.string.brigette_followup_send),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
internal fun ScoredOptionCard(
    option: GeminiOption,
    sourceText: String,
    glossaryTerms: List<GlossaryTerm>,
    isSelected: Boolean,
    isRecommended: Boolean,
    previewVisible: Boolean,
    onSelect: () -> Unit,
    onTogglePreview: () -> Unit,
) {
    val tagDiag = remember(option.text, sourceText) {
        TagSensor.diagnose(sourceText, option.text)
    }
    val glossDiag = remember(option.text, sourceText, glossaryTerms) {
        if (glossaryTerms.isNotEmpty()) GlossarySensor.diagnose(sourceText, option.text, glossaryTerms) else null
    }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = option.label.ifBlank { "Option" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (isRecommended) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Text(
                            text = stringResource(Res.string.brigette_recommended),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (option.score >= 9) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                ) {
                    Text(
                        text = "${option.score}/10",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (option.score >= 9) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = option.text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp),
                )
            }

            if (option.rationale.isNotBlank()) {
                Text(
                    text = option.rationale,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SensorPill(
                    text = if (tagDiag.hasIssue) {
                        stringResource(Res.string.brigette_sensor_tags_warn)
                    } else {
                        stringResource(Res.string.brigette_sensor_tags_ok)
                    },
                    isWarning = tagDiag.hasIssue,
                )

                if (glossDiag != null) {
                    SensorPill(
                        text = if (glossDiag.hasConflict) {
                            stringResource(Res.string.brigette_sensor_glossary_warn, glossDiag.conflicts.size)
                        } else {
                            stringResource(Res.string.brigette_sensor_glossary_ok)
                        },
                        isWarning = glossDiag.hasConflict,
                    )
                }

                val sourceNewlines = tagDiag.sourceTags[TagSensor.NEWLINE_TOKEN] ?: 0
                val targetNewlines = tagDiag.targetTags[TagSensor.NEWLINE_TOKEN] ?: 0
                if (sourceNewlines > 0 || targetNewlines > 0) {
                    val newlineMismatch = sourceNewlines != targetNewlines
                    SensorPill(
                        text = if (newlineMismatch) {
                            stringResource(Res.string.brigette_sensor_newlines_warn, sourceNewlines, targetNewlines)
                        } else {
                            stringResource(Res.string.brigette_sensor_newlines_ok, targetNewlines)
                        },
                        isWarning = newlineMismatch,
                    )
                }

                Spacer(Modifier.weight(1f))

                TextButton(
                    onClick = onTogglePreview,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Icon(
                        painter = painterResource(
                            if (previewVisible) Res.drawable.ic_visibility_off else Res.drawable.ic_visibility
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (previewVisible) Res.string.brigette_preview_hide else Res.string.brigette_preview_show
                        ),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            if (previewVisible) {
                NisbetPeekCard(text = option.text)
            }
        }
    }
}

@Composable
internal fun SensorPill(
    text: String,
    isWarning: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = if (isWarning) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (isWarning) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            },
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}

