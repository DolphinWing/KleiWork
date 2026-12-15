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

internal fun ContextControlBar(
    state: BrigetteDeskState,
    showGlossaryDetails: Boolean,
    onToggleGlossaryDetails: () -> Unit,
    showPromptInResult: Boolean,
    onTogglePromptInResult: () -> Unit,
    optionsDirty: Boolean,
    onEvent: (AppEvent) -> Unit,
    onToggleContextOptions: (PromptContextOptions) -> Unit,
    onSendRequest: (PromptContextOptions, String) -> Unit,
) {
    val snapshot = state.contextSnapshot
    val isReadyPreview = !state.isLoading && state.result == null && state.error == null
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            DeskContextChip(
                label = stringResource(Res.string.brigette_ctx_glossary, snapshot?.matchedTerms?.size ?: 0),
                selected = showGlossaryDetails,
                showCheckmark = false,
                onClick = onToggleGlossaryDetails,
            )
            DeskContextChip(
                label = stringResource(Res.string.brigette_ctx_siblings, snapshot?.siblings?.size ?: 0),
                selected = state.contextOptions.includeSiblings,
                enabled = !state.isLoading,
                onClick = {
                    onToggleContextOptions(
                        state.contextOptions.copy(includeSiblings = !state.contextOptions.includeSiblings)
                    )
                },
            )
            DeskContextChip(
                label = stringResource(Res.string.brigette_ctx_recent, snapshot?.recent?.size ?: 0),
                selected = state.contextOptions.includeRecent,
                enabled = !state.isLoading,
                onClick = {
                    onToggleContextOptions(
                        state.contextOptions.copy(includeRecent = !state.contextOptions.includeRecent)
                    )
                },
            )
            if (!isReadyPreview && state.editablePrompt.isNotBlank()) {
                DeskContextChip(
                    label = stringResource(Res.string.brigette_show_prompt),
                    selected = showPromptInResult,
                    showCheckmark = false,
                    onClick = onTogglePromptInResult,
                )
            }
            if ((optionsDirty || state.isPromptEdited) && state.result != null && !state.isLoading) {
                FilledTonalButton(
                    onClick = { onSendRequest(state.contextOptions, state.editablePrompt) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                ) {
                    Text(stringResource(Res.string.brigette_resend), style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (showGlossaryDetails && snapshot != null && snapshot.matchedTerms.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().heightIn(max = 120.dp),
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    snapshot.matchedTerms.forEach { term ->
                        Text(
                            text = "${term.english} => ${term.canonicalCht}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (!isReadyPreview && showPromptInResult && state.editablePrompt.isNotBlank()) {
            EditablePromptCard(
                promptText = state.editablePrompt,
                isEdited = state.isPromptEdited,
                onPromptChange = { onEvent(AppEvent.Brigette.UpdatePrompt(it)) },
                onReset = { onEvent(AppEvent.Brigette.ResetPrompt) },
                fillHeight = false,
                minLines = 5,
                maxLines = 8,
            )
        }
    }
}

@Composable
internal fun DeskContextChip(
    label: String,
    selected: Boolean,
    enabled: Boolean = true,
    showCheckmark: Boolean = true,
    onClick: () -> Unit,
) {
    val chipShape = RoundedCornerShape(8.dp)
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }

    Surface(
        shape = chipShape,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .clip(chipShape)
                .clickable(enabled = enabled, onClick = onClick)
                .pointerHoverIcon(PointerIcon.Hand)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (selected && showCheckmark) {
                Icon(
                    painter = painterResource(Res.drawable.ic_done),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = contentColor,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) contentColor else contentColor.copy(alpha = 0.5f),
            )
        }
    }
}

@Composable
internal fun EditablePromptCard(
    promptText: String,
    isEdited: Boolean,
    onPromptChange: (String) -> Unit,
    onReset: () -> Unit,
    fillHeight: Boolean = false,
    minLines: Int = 8,
    maxLines: Int = Int.MAX_VALUE,
) {
    Column(
        modifier = if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(Res.string.brigette_prompt_editor_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(Res.string.brigette_prompt_char_count, promptText.length),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isEdited) {
                TextButton(
                    onClick = onReset,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.brigette_prompt_reset),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        OutlinedTextField(
            value = promptText,
            onValueChange = onPromptChange,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            shape = MaterialTheme.shapes.medium,
            modifier = if (fillHeight) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun BrigetteLoadingView(
    startedAtMs: Long,
    onCancel: () -> Unit,
) {
    var elapsedMs by remember(startedAtMs) {
        mutableLongStateOf(
            if (startedAtMs > 0L) (System.currentTimeMillis() - startedAtMs).coerceAtLeast(0L) else 0L
        )
    }
    LaunchedEffect(startedAtMs) {
        while (true) {
            elapsedMs = if (startedAtMs > 0L) {
                (System.currentTimeMillis() - startedAtMs).coerceAtLeast(0L)
            } else {
                elapsedMs + 100L
            }
            delay(100L)
        }
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.NisbetThinking),
                contentDescription = null,
                modifier = Modifier.size(84.dp),
            )
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            val elapsedSec = String.format(Locale.US, "%.1f", elapsedMs / 1000.0)
            Text(
                text = stringResource(Res.string.brigette_loading_elapsed, elapsedSec),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = onCancel) {
                Text(stringResource(Res.string.button_cancel))
            }
        }
    }
}

@Composable
internal fun BrigetteErrorView(
    error: GeminiError,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    retryLabel: String? = null,
) {
    val guidance = when (error) {
        is GeminiError.MissingApiKey -> stringResource(Res.string.brigette_error_missing_key)
        is GeminiError.ModelNotFound -> stringResource(Res.string.brigette_error_missing_model)
        is GeminiError.Unauthorized -> stringResource(Res.string.brigette_error_unauthorized, error.httpStatus ?: 401)
        is GeminiError.RateLimited -> when {
            error.isDailyQuota -> stringResource(Res.string.brigette_error_rate_daily)
            error.retryDelaySeconds != null -> stringResource(
                Res.string.brigette_error_rate_minute_delay,
                error.retryDelaySeconds,
            )
            else -> stringResource(Res.string.brigette_error_rate_generic)
        }
        is GeminiError.Cancelled -> stringResource(Res.string.brigette_error_cancelled)
        else -> error.message
    }
    val showSettingsButton = error is GeminiError.MissingApiKey ||
        error is GeminiError.ModelNotFound ||
        error is GeminiError.Unauthorized ||
        (error is GeminiError.RateLimited && error.isDailyQuota)

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_report),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = guidance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (guidance != error.message && error.message.isNotBlank()) {
                Text(
                    text = error.message,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showSettingsButton) {
                    TextButton(onClick = onOpenSettings) {
                        Text(stringResource(Res.string.brigette_open_settings))
                    }
                    Spacer(Modifier.width(8.dp))
                }
                OutlinedButton(onClick = onRetry) {
                    Text(retryLabel ?: stringResource(Res.string.brigette_retry))
                }
            }
        }
    }
}

