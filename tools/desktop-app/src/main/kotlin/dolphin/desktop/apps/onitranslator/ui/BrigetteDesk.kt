@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package dolphin.desktop.apps.onitranslator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dolphin.desktop.apps.onitranslator.app.AppEvent
import dolphin.desktop.apps.onitranslator.generated.resources.Res
import dolphin.desktop.apps.onitranslator.generated.resources.bottom_bar_ai_stats
import dolphin.desktop.apps.onitranslator.generated.resources.bottom_bar_ai_stats_detail
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_apply_option
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_apply_option_from_round
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_copy_handoff_tooltip
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_desk_title
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_resend
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_retry_followup
import dolphin.desktop.apps.onitranslator.generated.resources.brigette_send_request
import dolphin.desktop.apps.onitranslator.generated.resources.button_close
import dolphin.desktop.apps.onitranslator.generated.resources.ic_auto_awesome
import dolphin.desktop.apps.onitranslator.generated.resources.ic_close
import dolphin.desktop.apps.onitranslator.generated.resources.ic_content_copy
import dolphin.desktop.apps.onitranslator.generated.resources.ic_done
import dolphin.desktop.apps.onitranslator.model.BrigetteDeskState
import dolphin.desktop.apps.onitranslator.model.BrigetteRound
import dolphin.desktop.apps.onitranslator.model.GeminiError
import dolphin.desktop.apps.onitranslator.model.GeminiOption
import dolphin.desktop.apps.onitranslator.model.GeminiPayload
import dolphin.desktop.apps.onitranslator.model.GeminiSessionStats
import dolphin.desktop.apps.onitranslator.model.GeminiTranslationResult
import dolphin.desktop.apps.onitranslator.model.GeminiUsage
import dolphin.desktop.apps.onitranslator.model.GlossaryTerm
import dolphin.desktop.apps.onitranslator.model.PromptContextOptions
import dolphin.desktop.apps.onitranslator.model.PromptContextSnapshot
import dolphin.desktop.apps.onitranslator.model.SiblingContext
import dolphin.desktop.apps.onitranslator.theme.OniTranslatorTheme
import dolphin.desktop.apps.onitranslator.widget.TooltipIconButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import java.util.*

/**
 * BrigetteDeskDrawer: Slide-in AI localization review overlay layered over the right-hand editor.
 * Supports Stage-then-Send editable prompt preview before dispatching to Gemini, followed by
 * scored Brigette translation options with live Tag/Glossary sensor checks and inline
 * [NisbetPeekCard] in-game previews before applying.
 */
@Composable
fun BrigetteDeskDrawer(
    state: BrigetteDeskState,
    sourceText: String,
    glossaryTerms: List<GlossaryTerm>,
    configuredModel: String,
    onEvent: (AppEvent) -> Unit,
    onToggleContextOptions: (PromptContextOptions) -> Unit,
    onSendRequest: (PromptContextOptions, String) -> Unit,
    onApplyTranslation: (String) -> Unit,
    modifier: Modifier = Modifier,
    sessionStats: GeminiSessionStats = GeminiSessionStats(),
    initialPreviewIndices: Set<Int> = emptySet(),
    initialExpandedHistoryRounds: Set<Int> = emptySet(),
    initialFollowUpDraft: String = "",
) {
    AnimatedVisibility(
        visible = state.visible,
        enter = slideInHorizontally { it } + fadeIn(),
        exit = slideOutHorizontally { it } + fadeOut(),
        modifier = modifier.fillMaxSize().padding(start = 32.dp),
    ) {
        var showGlossaryDetails by remember(state.entryKey) { mutableStateOf(false) }
        var showPromptInResult by remember(state.entryKey) { mutableStateOf(false) }
        var followUpText by remember(state.entryKey) { mutableStateOf(initialFollowUpDraft) }
        var expandedHistoryRounds by remember(state.entryKey, state.rounds.size) {
            mutableStateOf(initialExpandedHistoryRounds)
        }
        var previewPairs by remember(state.entryKey, state.rounds.size) {
            val latestIdx = state.rounds.lastIndex.coerceAtLeast(0)
            mutableStateOf(initialPreviewIndices.map { latestIdx to it }.toSet())
        }
        val lastSentOptions = remember(state.entryKey, state.startedAtMs, state.rounds.size) {
            state.contextOptions
        }
        val hasRounds = state.rounds.isNotEmpty()
        val optionsDirty = hasRounds && state.contextOptions != lastSentOptions
        val activeModel = state.result?.usage?.modelName?.ifBlank { configuredModel }
            ?: configuredModel.ifBlank { "—" }

        fun submitFollowUp() {
            val trimmed = followUpText.trim()
            if (trimmed.isBlank() || state.isLoading) return
            followUpText = ""
            onEvent(AppEvent.Brigette.FollowUp(trimmed))
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_auto_awesome),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(Res.string.brigette_desk_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = activeModel,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (hasRounds) {
                        TooltipIconButton(
                            painter = painterResource(Res.drawable.ic_content_copy),
                            tooltip = stringResource(Res.string.brigette_copy_handoff_tooltip),
                            modifier = Modifier.size(28.dp),
                            onClick = { onEvent(AppEvent.Brigette.CopyHandoff(draftFollowUp = followUpText)) },
                        )
                    }
                    IconButton(
                        onClick = { onEvent(AppEvent.Brigette.Dismiss) },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_close),
                            contentDescription = stringResource(Res.string.button_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Dynamic Context Controls
                ContextControlBar(
                    state = state,
                    showGlossaryDetails = showGlossaryDetails,
                    onToggleGlossaryDetails = { showGlossaryDetails = !showGlossaryDetails },
                    showPromptInResult = showPromptInResult,
                    onTogglePromptInResult = { showPromptInResult = !showPromptInResult },
                    optionsDirty = optionsDirty,
                    onEvent = onEvent,
                    onToggleContextOptions = onToggleContextOptions,
                    onSendRequest = onSendRequest,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Main Content (Multi-turn Conversation / Initial Loading / Initial Error / Ready Editable Prompt Preview)
                when {
                    hasRounds -> {
                        val conversationScrollState = rememberScrollState()
                        LaunchedEffect(state.rounds.size, state.isLoading, state.error) {
                            if (state.rounds.size > 1 || state.isLoading || state.error != null) {
                                conversationScrollState.animateScrollTo(conversationScrollState.maxValue)
                            }
                        }
                        DeskScrollContainer(
                            modifier = Modifier.weight(1f),
                            scrollState = conversationScrollState,
                        ) {
                            state.rounds.forEachIndexed { roundIndex, round ->
                                val isLatest = roundIndex == state.rounds.lastIndex
                                val isExpanded = isLatest || roundIndex in expandedHistoryRounds
                                val hasSelectedInRound = roundIndex == state.selectedRoundIndex

                                if (isExpanded) {
                                    RoundDetailSection(
                                        roundIndex = roundIndex,
                                        totalRounds = state.rounds.size,
                                        round = round,
                                        isLatest = isLatest,
                                        hasSelectedInRound = hasSelectedInRound,
                                        selectedOptionIndex = state.selectedOptionIndex,
                                        sourceText = sourceText,
                                        glossaryTerms = glossaryTerms,
                                        previewPairs = previewPairs,
                                        onCollapse = { expandedHistoryRounds = expandedHistoryRounds - roundIndex },
                                        onSelectOption = { optIndex ->
                                            onEvent(AppEvent.Brigette.SelectOption(optIndex, roundIndex))
                                        },
                                        onTogglePreview = { optIndex ->
                                            val pair = roundIndex to optIndex
                                            previewPairs = if (pair in previewPairs) {
                                                previewPairs - pair
                                            } else {
                                                previewPairs + pair
                                            }
                                        },
                                    )
                                } else {
                                    HistoryRoundSummaryCard(
                                        roundIndex = roundIndex,
                                        round = round,
                                        hasSelectedInRound = hasSelectedInRound,
                                        selectedOptionIndex = state.selectedOptionIndex,
                                        onExpand = { expandedHistoryRounds = expandedHistoryRounds + roundIndex },
                                    )
                                }
                            }

                            if (state.isLoading) {
                                if (state.pendingFollowUp.isNotBlank()) {
                                    FollowUpPromptBanner(prompt = state.pendingFollowUp)
                                }
                                BrigetteLoadingView(
                                    startedAtMs = state.startedAtMs,
                                    onCancel = { onEvent(AppEvent.Brigette.Cancel) },
                                )
                            } else if (state.error != null) {
                                if (state.pendingFollowUp.isNotBlank()) {
                                    FollowUpPromptBanner(prompt = state.pendingFollowUp)
                                }
                                BrigetteErrorView(
                                    error = state.error,
                                    onOpenSettings = { onEvent(AppEvent.Ui.ShowConfig) },
                                    onRetry = {
                                        val msg = state.pendingFollowUp.ifBlank { followUpText.trim() }
                                        if (msg.isNotBlank()) {
                                            onEvent(AppEvent.Brigette.FollowUp(msg))
                                        } else {
                                            onSendRequest(state.contextOptions, state.editablePrompt)
                                        }
                                    },
                                    retryLabel = if (state.pendingFollowUp.isNotBlank()) {
                                        stringResource(Res.string.brigette_retry_followup)
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    }

                    state.isLoading -> {
                        DeskScrollContainer(modifier = Modifier.weight(1f)) {
                            BrigetteLoadingView(
                                startedAtMs = state.startedAtMs,
                                onCancel = { onEvent(AppEvent.Brigette.Cancel) },
                            )
                        }
                    }

                    state.error != null -> {
                        DeskScrollContainer(modifier = Modifier.weight(1f)) {
                            BrigetteErrorView(
                                error = state.error,
                                onOpenSettings = { onEvent(AppEvent.Ui.ShowConfig) },
                                onRetry = { onSendRequest(state.contextOptions, state.editablePrompt) },
                            )
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            EditablePromptCard(
                                promptText = state.editablePrompt,
                                isEdited = state.isPromptEdited,
                                onPromptChange = { onEvent(AppEvent.Brigette.UpdatePrompt(it)) },
                                onReset = { onEvent(AppEvent.Brigette.ResetPrompt) },
                                fillHeight = true,
                            )
                        }
                    }
                }

                // Option A: Permanent single-line follow-up input bar whenever at least 1 round exists
                if (hasRounds) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    FollowUpInputBar(
                        text = followUpText,
                        enabled = !state.isLoading,
                        onTextChange = { followUpText = it },
                        onSend = ::submitFollowUp,
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Sticky Footer: Usage Telemetry & Primary Actions
                val selectedOption = state.selectedOption
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.result?.usage?.let { usage ->
                        val secText = String.format(Locale.US, "%.1f", usage.elapsedMs / 1000.0)
                        val thoughtsSuffix = if (usage.thoughtsTokens > 0) " / Think ${usage.thoughtsTokens}" else ""
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "⏱ ${secText}s · In ${usage.promptTokens} / Out ${usage.candidateTokens}$thoughtsSuffix · Total ${usage.totalTokens} tok",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            SessionStatsFooterText(sessionStats)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (hasRounds) {
                            val isPickingEarlierRound = state.rounds.size > 1 && state.selectedRoundIndex != state.rounds.lastIndex
                            OutlinedButton(
                                onClick = { onSendRequest(state.contextOptions, state.editablePrompt) },
                                enabled = !state.isLoading,
                            ) {
                                Text(stringResource(Res.string.brigette_resend))
                            }
                            Spacer(Modifier.weight(1f))
                            Button(
                                onClick = {
                                    selectedOption?.let { onApplyTranslation(it.text) }
                                },
                                enabled = !state.isLoading && selectedOption != null && selectedOption.text.isNotEmpty(),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_done),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (isPickingEarlierRound) {
                                        stringResource(Res.string.brigette_apply_option_from_round, state.selectedRoundIndex + 1)
                                    } else {
                                        stringResource(Res.string.brigette_apply_option)
                                    }
                                )
                            }
                        } else {
                            SessionStatsFooterText(sessionStats)
                            Spacer(Modifier.weight(1f))
                            Button(
                                onClick = { onSendRequest(state.contextOptions, state.editablePrompt) },
                                enabled = !state.isLoading && state.editablePrompt.isNotBlank(),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_auto_awesome),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(Res.string.brigette_send_request))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeskScrollContainer(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun SessionStatsFooterText(stats: GeminiSessionStats) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            Surface(
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                tonalElevation = 4.dp,
                shape = MaterialTheme.shapes.extraSmall,
            ) {
                val totalSeconds = String.format(Locale.US, "%.1f", stats.totalElapsedMs / 1000.0)
                Text(
                    text = stringResource(
                        Res.string.bottom_bar_ai_stats_detail,
                        stats.requestCount,
                        stats.totalPromptTokens,
                        stats.totalCandidateTokens,
                        stats.totalThoughtsTokens,
                        stats.totalTokens,
                        totalSeconds,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        },
        state = rememberTooltipState(),
    ) {
        Text(
            text = stringResource(Res.string.bottom_bar_ai_stats, stats.requestCount, stats.totalTokens),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = if (stats.requestCount > 0) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun BrigetteDeskReadyPreview() {
    val terms = listOf(
        GlossaryTerm("ELEMENTS", "Oxygen", "氧氣", "STRINGS.ELEMENTS.OXYGEN.NAME"),
    )
    val promptSample = """
        ## Target Entry
        ```po
        #. STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC
        msgctxt "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC"
        msgid "Carries <link=\"OXYGEN\">Oxygen</link>."
        msgstr ""
        ```

        ## Locked Glossary Terms
        - Oxygen => 氧氣 (STRINGS.ELEMENTS.OXYGEN.NAME)
    """.trimIndent()
    val deskState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC",
        contextSnapshot = PromptContextSnapshot(matchedTerms = terms),
        builtPromptPreview = promptSample,
        editablePrompt = promptSample,
    )

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        arrayOf(false, true).forEach { dark ->
            OniTranslatorTheme(darkTheme = dark) {
                Surface(modifier = Modifier.width(760.dp).height(540.dp)) {
                    BrigetteDeskDrawer(
                        state = deskState,
                        sourceText = "Carries <link=\"OXYGEN\">Oxygen</link>.",
                        glossaryTerms = terms,
                        configuredModel = "gemini-3.6-flash",
                        sessionStats = GeminiSessionStats(
                            requestCount = 3,
                            totalPromptTokens = 1620,
                            totalCandidateTokens = 640,
                            totalThoughtsTokens = 150,
                            totalTokens = 2410,
                            totalElapsedMs = 6400L,
                        ),
                        onEvent = {},
                        onToggleContextOptions = {},
                        onSendRequest = { _, _ -> },
                        onApplyTranslation = {},
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun BrigetteDeskSuccessPreview() {
    val terms = listOf(
        GlossaryTerm("ELEMENTS", "Oxygen", "氧氣", "STRINGS.ELEMENTS.OXYGEN.NAME"),
        GlossaryTerm("BUILDINGS.PREFABS", "Gas Pipe", "氣體管道", "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.NAME"),
    )
    val source = "Carries <link=\"OXYGEN\">Oxygen</link> between <style=\"KKeyword\">Gas Pipe</style> vents."
    val deskState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC",
        contextSnapshot = PromptContextSnapshot(
            matchedTerms = terms,
            siblings = listOf(
                SiblingContext(
                    key = "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.NAME",
                    suffix = "NAME",
                    sourceText = "Gas Pipe",
                    currentTranslation = "氣體管道",
                )
            ),
        ),
        builtPromptPreview = "## Target Entry\nmsgid \"$source\"",
        editablePrompt = "## Target Entry\nmsgid \"$source\"",
        rounds = listOf(
            BrigetteRound(
                userPrompt = "## Target Entry\nmsgid \"$source\"",
                isFollowUp = false,
                result = GeminiTranslationResult(
                    payload = GeminiPayload(
                        matchedTerms = listOf("Oxygen => 氧氣", "Gas Pipe => 氣體管道"),
                        analysis = "建築物功能說明，需保留 <link> 與 <style> 標籤並鎖定既有術語。",
                        options = listOf(
                            GeminiOption(
                                label = "選項 A（鎖定術語）",
                                score = 10,
                                text = "在<style=\"KKeyword\">氣體管道</style>通風口之間輸送<link=\"OXYGEN\">氧氣</link>。",
                                rationale = "術語與遊戲內標籤完全對齊，句型簡潔自然。",
                            ),
                            GeminiOption(
                                label = "選項 B（口語流暢）",
                                score = 8,
                                text = "負責將<link=\"OXYGEN\">氧氣</link>輸送至各個<style=\"KKeyword\">氣體管道</style>通風口。",
                                rationale = "較為口語，但略偏離原文結構。",
                            ),
                        ),
                        recommendedIndex = 0,
                        conclusion = "建議採用選項 A，術語鎖定與標籤對稱皆已達標。",
                    ),
                    usage = GeminiUsage(
                        promptTokens = 540,
                        candidateTokens = 210,
                        thoughtsTokens = 64,
                        totalTokens = 814,
                        elapsedMs = 2150L,
                        modelName = "gemini-3.6-flash",
                    ),
                    rawJson = "{}",
                ),
            )
        ),
        selectedRoundIndex = 0,
        selectedOptionIndex = 0,
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        arrayOf(false, true).forEach { dark ->
            OniTranslatorTheme(darkTheme = dark) {
                Surface(modifier = Modifier.width(760.dp).height(720.dp)) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        BrigetteDeskDrawer(
                            state = deskState,
                            sourceText = source,
                            glossaryTerms = terms,
                            configuredModel = "gemini-3.6-flash",
                            onEvent = {},
                            onToggleContextOptions = {},
                            onSendRequest = { _, _ -> },
                            onApplyTranslation = {},
                            initialPreviewIndices = setOf(0),
                            modifier = Modifier.align(Alignment.CenterEnd),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun BrigetteDeskLoadingAndErrorPreview() {
    val loadingState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.ELEMENTS.OXYGEN.DESC",
        isLoading = true,
        startedAtMs = System.currentTimeMillis() - 1500L,
    )
    val errorState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.ELEMENTS.OXYGEN.DESC",
        error = GeminiError.RateLimited(
            message = "RESOURCE_EXHAUSTED: Quota exceeded for GenerateRequestsPerMinute",
            retryDelaySeconds = 18,
            quotaId = "GenerateRequestsPerMinutePerProjectPerModel-FreeTier",
        ),
    )

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OniTranslatorTheme(darkTheme = false) {
            Surface(modifier = Modifier.width(760.dp).height(480.dp)) {
                BrigetteDeskDrawer(
                    state = loadingState,
                    sourceText = "Oxygen",
                    glossaryTerms = emptyList(),
                    configuredModel = "gemini-3.6-flash",
                    onEvent = {},
                    onToggleContextOptions = {},
                    onSendRequest = { _, _ -> },
                    onApplyTranslation = {},
                )
            }
        }
        OniTranslatorTheme(darkTheme = true) {
            Surface(modifier = Modifier.width(760.dp).height(480.dp)) {
                BrigetteDeskDrawer(
                    state = errorState,
                    sourceText = "Oxygen",
                    glossaryTerms = emptyList(),
                    configuredModel = "gemini-3.6-flash",
                    onEvent = {},
                    onToggleContextOptions = {},
                    onSendRequest = { _, _ -> },
                    onApplyTranslation = {},
                )
            }
        }
    }
}

private fun sampleMultiRoundFixtures(): Pair<List<GlossaryTerm>, List<BrigetteRound>> {
    val terms = listOf(
        GlossaryTerm("ELEMENTS", "Oxygen", "氧氣", "STRINGS.ELEMENTS.OXYGEN.NAME"),
        GlossaryTerm("BUILDINGS.PREFABS", "Gas Pipe", "氣體管道", "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.NAME"),
    )
    val round1 = BrigetteRound(
        userPrompt = "## Target Entry\nmsgid \"Carries <link=\\\"OXYGEN\\\">Oxygen</link> cleanly.\"",
        isFollowUp = false,
        result = GeminiTranslationResult(
            payload = GeminiPayload(
                analysis = "建築物功能說明，需保留 <link> 標籤與鎖定術語。",
                options = listOf(
                    GeminiOption(
                        label = "選項 A（標準）",
                        score = 9,
                        text = "穩定輸送<link=\"OXYGEN\">氧氣</link>。",
                        rationale = "精準簡潔，完整保留連結標籤。",
                    ),
                    GeminiOption(
                        label = "選項 B（口語）",
                        score = 8,
                        text = "用來乾淨輸送<link=\"OXYGEN\">氧氣</link>的管線。",
                        rationale = "語氣較自然，略帶「管線」補充。",
                    ),
                ),
                recommendedIndex = 0,
                conclusion = "建議採用選項 A，術語與標籤皆對齊。",
            ),
            usage = GeminiUsage(520, 180, 40, 740, 1800L, "gemini-3.6-flash"),
            rawJson = "{}",
        ),
    )
    val round2 = BrigetteRound(
        userPrompt = "選項 B 的「乾淨」好像有點怪，有沒有更適合 UI 的講法？",
        isFollowUp = true,
        result = GeminiTranslationResult(
            payload = GeminiPayload(
                analysis = "「cleanly」在建築說明裡多指順暢無阻，避免翻成表面字義的「乾淨」。",
                options = listOf(
                    GeminiOption(
                        label = "選項 A2（順暢）",
                        score = 10,
                        text = "順暢輸送<link=\"OXYGEN\">氧氣</link>。",
                        rationale = "保留動作感又不失 UI 簡潔度。",
                    ),
                    GeminiOption(
                        label = "選項 B2（緊湊）",
                        score = 9,
                        text = "純淨輸送<link=\"OXYGEN\">氧氣</link>。",
                        rationale = "貼近原句重心，字數精簡。",
                    ),
                ),
                recommendedIndex = 0,
                conclusion = "建議改用「順暢輸送」作為第 2 輪定案。",
            ),
            usage = GeminiUsage(920, 195, 55, 1170, 2100L, "gemini-3.6-flash"),
            rawJson = "{}",
        ),
    )
    return terms to listOf(round1, round2)
}

@Preview
@Composable
private fun BrigetteDeskFollowUpConversationPreview() {
    val (terms, rounds) = sampleMultiRoundFixtures()
    val deskState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC",
        contextSnapshot = PromptContextSnapshot(matchedTerms = terms),
        builtPromptPreview = rounds.first().userPrompt,
        editablePrompt = rounds.first().userPrompt,
        rounds = rounds,
        selectedRoundIndex = 1,
        selectedOptionIndex = 0,
    )

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        arrayOf(false, true).forEach { dark ->
            OniTranslatorTheme(darkTheme = dark) {
                Surface(modifier = Modifier.width(760.dp).height(760.dp)) {
                    BrigetteDeskDrawer(
                        state = deskState,
                        sourceText = "Carries <link=\"OXYGEN\">Oxygen</link> cleanly.",
                        glossaryTerms = terms,
                        configuredModel = "gemini-3.6-flash",
                        sessionStats = GeminiSessionStats(2, 1440, 375, 95, 1910, 3900L),
                        initialFollowUpDraft = "如果想改成四字詞綴會不會更好？",
                        onEvent = {},
                        onToggleContextOptions = {},
                        onSendRequest = { _, _ -> },
                        onApplyTranslation = {},
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun BrigetteDeskFollowUpExpandedHistoryPreview() {
    val (terms, rounds) = sampleMultiRoundFixtures()
    val deskState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC",
        contextSnapshot = PromptContextSnapshot(matchedTerms = terms),
        builtPromptPreview = rounds.first().userPrompt,
        editablePrompt = rounds.first().userPrompt,
        rounds = rounds,
        selectedRoundIndex = 0,
        selectedOptionIndex = 1,
    )

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        arrayOf(false, true).forEach { dark ->
            OniTranslatorTheme(darkTheme = dark) {
                Surface(modifier = Modifier.width(760.dp).height(820.dp)) {
                    BrigetteDeskDrawer(
                        state = deskState,
                        sourceText = "Carries <link=\"OXYGEN\">Oxygen</link> cleanly.",
                        glossaryTerms = terms,
                        configuredModel = "gemini-3.6-flash",
                        initialExpandedHistoryRounds = setOf(0),
                        onEvent = {},
                        onToggleContextOptions = {},
                        onSendRequest = { _, _ -> },
                        onApplyTranslation = {},
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun BrigetteDeskFollowUpLoadingAndErrorPreview() {
    val (terms, rounds) = sampleMultiRoundFixtures()
    val round1Only = listOf(rounds.first())
    val loadingState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC",
        contextSnapshot = PromptContextSnapshot(matchedTerms = terms),
        builtPromptPreview = round1Only.first().userPrompt,
        editablePrompt = round1Only.first().userPrompt,
        rounds = round1Only,
        selectedRoundIndex = 0,
        selectedOptionIndex = 0,
        isLoading = true,
        startedAtMs = System.currentTimeMillis() - 1800L,
        pendingFollowUp = "請幫我把語氣調得更簡短精煉一點",
    )
    val errorState = BrigetteDeskState(
        visible = true,
        entryKey = "STRINGS.BUILDINGS.PREFABS.GASCONDUIT.DESC",
        contextSnapshot = PromptContextSnapshot(matchedTerms = terms),
        builtPromptPreview = round1Only.first().userPrompt,
        editablePrompt = round1Only.first().userPrompt,
        rounds = round1Only,
        selectedRoundIndex = 0,
        selectedOptionIndex = 0,
        pendingFollowUp = "請幫我把語氣調得更簡短精煉一點",
        error = GeminiError.RateLimited(
            message = "RESOURCE_EXHAUSTED: Quota exceeded for GenerateRequestsPerMinute",
            retryDelaySeconds = 12,
            quotaId = "GenerateRequestsPerMinutePerProjectPerModel-FreeTier",
        ),
    )

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OniTranslatorTheme(darkTheme = false) {
            Surface(modifier = Modifier.width(760.dp).height(760.dp)) {
                BrigetteDeskDrawer(
                    state = loadingState,
                    sourceText = "Carries <link=\"OXYGEN\">Oxygen</link> cleanly.",
                    glossaryTerms = terms,
                    configuredModel = "gemini-3.6-flash",
                    onEvent = {},
                    onToggleContextOptions = {},
                    onSendRequest = { _, _ -> },
                    onApplyTranslation = {},
                )
            }
        }
        OniTranslatorTheme(darkTheme = true) {
            Surface(modifier = Modifier.width(760.dp).height(760.dp)) {
                BrigetteDeskDrawer(
                    state = errorState,
                    sourceText = "Carries <link=\"OXYGEN\">Oxygen</link> cleanly.",
                    glossaryTerms = terms,
                    configuredModel = "gemini-3.6-flash",
                    onEvent = {},
                    onToggleContextOptions = {},
                    onSendRequest = { _, _ -> },
                    onApplyTranslation = {},
                )
            }
        }
    }
}
