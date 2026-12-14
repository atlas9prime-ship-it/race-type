package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.data.LevelCatalog
import com.example.data.UserPreferencesState
import com.example.domain.CharStatus
import com.example.model.AppStrings
import com.example.model.FailureReason
import com.example.model.LevelResult
import com.example.model.TypingLanguage
import com.example.ui.GameplayUiState
import com.example.ui.components.ArcadeActionButton
import com.example.ui.components.ArcadeBackground
import com.example.ui.components.NeonCard
import com.example.ui.components.TypingLanguagePillSelector
import com.example.ui.theme.ArcadeAmber
import com.example.ui.theme.ArcadeBorderSubtle
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceElevated
import com.example.ui.theme.ArcadeTextPrimary
import com.example.ui.theme.ArcadeTextSecondary
import com.example.ui.theme.ArcadeVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.VazirmatnFamily
import kotlin.math.roundToInt

@Composable
fun GameplayScreen(
    state: GameplayUiState,
    prefs: UserPreferencesState,
    strings: AppStrings,
    onEnterScreen: () -> Unit,
    onLeaveScreen: () -> Unit,
    onTypedInputChanged: (String) -> Unit,
    onSwitchLanguage: (TypingLanguage) -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onReplay: () -> Unit,
    onNextLevel: (Int) -> Unit,
    onExitToLevels: () -> Unit,
    onExitToMenu: () -> Unit
) {
    DisposableEffect(Unit) {
        onEnterScreen()
        onDispose {
            onLeaveScreen()
        }
    }

    BackHandler {
        if (state.result != null) {
            onExitToMenu()
        } else {
            onTogglePause(!state.isPaused)
        }
    }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val typingLang = state.level.language
    val promptLayoutDirection = if (typingLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typingFontFamily = if (typingLang == TypingLanguage.PERSIAN) VazirmatnFamily else JetBrainsMonoFamily

    var textFieldValue by remember(state.sessionId) {
        mutableStateOf(TextFieldValue(text = state.typedText, selection = TextRange(state.typedText.length)))
    }

    LaunchedEffect(state.sessionId, state.promptIndex) {
        if (state.typedText.isEmpty() && textFieldValue.text.isNotEmpty()) {
            textFieldValue = TextFieldValue(text = "", selection = TextRange.Zero)
        }
    }

    LaunchedEffect(state.sessionId, state.promptIndex, state.isPaused, state.result) {
        if (!state.isPaused && state.result == null) {
            delay(60L)
            try {
                focusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Throwable) {
            }
        }
    }

    val timerColor by animateColorAsState(
        targetValue = when {
            state.remainingSeconds <= 5 -> ArcadeCrimson
            state.remainingSeconds <= 10 -> ArcadeAmber
            else -> NeonGreen
        },
        label = "timer_color"
    )
    val animatedTimeProgress by animateFloatAsState(
        targetValue = state.timeProgress,
        label = "timer_bar"
    )

    ArcadeBackground(crtEffectsEnabled = prefs.crtEffectsEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top HUD Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onTogglePause(true) },
                        modifier = Modifier.testTag("gameplay_pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = strings.pauseTitle,
                            tint = NeonGreen
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.levelFormat(state.level.number),
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonGreen
                        )
                        Text(
                            text = strings.stageFormat(state.promptIndex + 1, state.level.prompts.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricPurple
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = timerColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, timerColor)
                    ) {
                        Text(
                            text = "${state.remainingSeconds}s",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = timerColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Countdown Progress Bar
                LinearProgressIndicator(
                    progress = { animatedTimeProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = timerColor,
                    trackColor = ArcadeSurfaceElevated
                )

                // Gameplay Language Switcher (allows switching Persian/English right inside gameplay)
                if (state.result == null) {
                    TypingLanguagePillSelector(
                        selectedLanguage = typingLang,
                        strings = strings,
                        onSelect = onSwitchLanguage,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Live Telemetry Row: WPM, Accuracy, Combo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudMetricChip(
                        label = strings.wpmUnit,
                        value = "${state.liveWpm}",
                        accent = ArcadeCyan,
                        modifier = Modifier.weight(1f)
                    )
                    HudMetricChip(
                        label = strings.accuracyLabel,
                        value = "${state.liveAccuracy.roundToInt()}%",
                        accent = NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                    HudMetricChip(
                        label = strings.comboLabel,
                        value = "x${state.combo}",
                        accent = if (state.combo >= 5) ArcadeAmber else ElectricPurple,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Prompt Stage Card with Real-time Character Highlighting
                NeonCard(
                    glowColor = if (state.evaluation.errorCount > 0) ArcadeCrimson else NeonGreen,
                    borderAlpha = 0.75f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            focusRequester.requestFocus()
                            keyboardController?.show()
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Typing Prompt Progress inside stage
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (typingLang == TypingLanguage.PERSIAN) {
                                    strings.keyboardSwitchNoticeFa
                                } else {
                                    strings.keyboardSwitchNoticeEn
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricPurple
                            )
                            Text(
                                text = "${(state.evaluation.progress * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGreen
                            )
                        }

                        LinearProgressIndicator(
                            progress = { state.evaluation.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = ElectricPurple,
                            trackColor = ArcadeSurfaceElevated
                        )

                        // Prompt Text rendered in the TYPING language's direction (RTL for Persian, LTR for English)
                        CompositionLocalProvider(LocalLayoutDirection provides promptLayoutDirection) {
                            val annotatedPrompt = remember(
                                state.currentPrompt,
                                state.evaluation.statuses
                            ) {
                                buildAnnotatedString {
                                    state.currentPrompt.forEachIndexed { idx, ch ->
                                        val status = state.evaluation.statuses.getOrElse(idx) { CharStatus.PENDING }
                                        val style = when (status) {
                                            CharStatus.CORRECT -> SpanStyle(
                                                color = NeonGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                            CharStatus.INCORRECT -> SpanStyle(
                                                color = ArcadeCrimson,
                                                background = ArcadeCrimson.copy(alpha = 0.28f),
                                                fontWeight = FontWeight.Bold
                                            )
                                            CharStatus.CURRENT -> SpanStyle(
                                                color = ArcadeTextPrimary,
                                                background = ElectricPurple.copy(alpha = 0.35f),
                                                textDecoration = TextDecoration.Underline,
                                                fontWeight = FontWeight.Bold
                                            )
                                            CharStatus.PENDING -> SpanStyle(
                                                color = ArcadeTextSecondary
                                            )
                                        }
                                        withStyle(style) {
                                            append(ch)
                                        }
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ArcadeVoid.copy(alpha = 0.65f))
                                    .padding(horizontal = 16.dp, vertical = 18.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = annotatedPrompt,
                                    fontFamily = typingFontFamily,
                                    fontSize = if (state.currentPrompt.length > 55) 20.sp else 25.sp,
                                    lineHeight = if (state.currentPrompt.length > 55) 32.sp else 36.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("gameplay_prompt_text")
                                )
                            }
                        }

                        // Real-time Input Box (keeps BasicTextField mounted for seamless IME flow across prompts)
                        CompositionLocalProvider(LocalLayoutDirection provides promptLayoutDirection) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ArcadeSurfaceElevated,
                                border = BorderStroke(1.5.dp, ElectricPurple.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        focusRequester.requestFocus()
                                        keyboardController?.show()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    if (state.typedText.isEmpty()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Keyboard,
                                                contentDescription = null,
                                                tint = ArcadeTextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.tapToTypeHint,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = ArcadeTextSecondary
                                            )
                                        }
                                    }

                                    BasicTextField(
                                        value = textFieldValue,
                                        onValueChange = { newValue ->
                                            textFieldValue = newValue
                                            onTypedInputChanged(newValue.text)
                                        },
                                        enabled = !state.isPaused && state.result == null,
                                        textStyle = TextStyle(
                                            fontFamily = typingFontFamily,
                                            fontSize = 18.sp,
                                            color = ArcadeTextPrimary
                                        ),
                                        cursorBrush = SolidColor(NeonGreen),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            autoCorrectEnabled = false,
                                            capitalization = KeyboardCapitalization.None,
                                            imeAction = ImeAction.Done
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(focusRequester)
                                            .testTag("gameplay_typing_input")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Animated Result Overlay
            val levelResult = state.result
            AnimatedVisibility(
                visible = levelResult != null,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.9f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                )
            ) {
                if (levelResult != null) {
                    ResultOverlay(
                        result = levelResult,
                        requiredAccuracy = state.difficultyMode.minAccuracyRequired.roundToInt(),
                        strings = strings,
                        onReplay = onReplay,
                        onNextLevel = {
                            onNextLevel((levelResult.levelNumber + 1).coerceAtMost(LevelCatalog.TOTAL_LEVELS))
                        },
                        onBackToLevels = onExitToLevels,
                        onBackToMenu = onExitToMenu
                    )
                }
            }
        }
    }

    if (state.isPaused && state.result == null) {
        AlertDialog(
            onDismissRequest = { onTogglePause(false) },
            containerColor = ArcadeSurface,
            title = {
                Text(
                    text = strings.pauseTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonGreen
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ArcadeActionButton(
                        label = strings.resumeGame,
                        icon = Icons.Filled.PlayArrow,
                        accentColor = NeonGreen,
                        filled = true,
                        onClick = { onTogglePause(false) },
                        testTag = "pause_resume_button"
                    )
                    ArcadeActionButton(
                        label = strings.restartStage,
                        icon = Icons.Filled.Refresh,
                        accentColor = ElectricPurple,
                        onClick = onReplay,
                        testTag = "pause_restart_button"
                    )
                    ArcadeActionButton(
                        label = strings.exitToMenu,
                        accentColor = ArcadeCrimson,
                        onClick = onExitToMenu,
                        testTag = "pause_exit_button"
                    )
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun HudMetricChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ArcadeSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ArcadeTextSecondary
            )
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun ResultOverlay(
    result: LevelResult,
    requiredAccuracy: Int,
    strings: AppStrings,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onBackToLevels: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val accent = if (result.passed) NeonGreen else ArcadeCrimson

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeVoid.copy(alpha = 0.88f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        NeonCard(
            glowColor = accent,
            borderAlpha = 0.9f,
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (result.passed) Icons.Filled.EmojiEvents else Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (result.passed) strings.levelCleared else strings.missionFailed,
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent,
                        textAlign = TextAlign.Center
                    )
                }

                if (!result.passed) {
                    val reasonText = when (result.failureReason) {
                        FailureReason.TIME_UP -> strings.timeUpReason
                        FailureReason.LOW_ACCURACY -> strings.lowAccuracyReason(requiredAccuracy)
                        null -> strings.timeUpReason
                    }
                    Text(
                        text = reasonText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArcadeTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                // Grade + Stars
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, accent)
                    ) {
                        Text(
                            text = result.grade.label,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= result.stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = if (i <= result.stars) ArcadeAmber else ArcadeTextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                if (result.isNewWpmRecord || result.isNewScoreRecord) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ArcadeAmber.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, ArcadeAmber)
                    ) {
                        Text(
                            text = strings.newRecordBadge,
                            style = MaterialTheme.typography.labelLarge,
                            color = ArcadeAmber,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }

                // Core Metrics Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudMetricChip(
                        label = strings.wpmUnit,
                        value = "${result.wpm}",
                        accent = ArcadeCyan,
                        modifier = Modifier.weight(1f)
                    )
                    HudMetricChip(
                        label = strings.accuracyLabel,
                        value = "${result.accuracy.roundToInt()}%",
                        accent = NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                    HudMetricChip(
                        label = strings.completionTimeLabel,
                        value = "${(result.completionTimeMs / 1000.0).let { "%.1f".format(it) }}s",
                        accent = ElectricPurple,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Score Breakdown Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArcadeSurfaceElevated,
                    border = BorderStroke(1.dp, ArcadeBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.scoreBreakdown,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricPurple
                        )
                        ScoreRow(strings.baseScoreLabel, "${result.baseScore}")
                        ScoreRow(strings.comboBonusLabel, "+${result.comboBonus} (x${result.maxCombo})")
                        ScoreRow(strings.timeBonusLabel, "+${result.timeBonus}")
                        HorizontalDivider(color = ArcadeBorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        ScoreRow(strings.totalScoreLabel, "${result.totalScore}", valueColor = ArcadeAmber, bold = true)
                        ScoreRow(strings.xpEarnedLabel, "+${result.xpEarned} XP", valueColor = NeonGreen, bold = true)
                    }
                }

                if (result.passed && result.levelNumber < LevelCatalog.TOTAL_LEVELS) {
                    ArcadeActionButton(
                        label = strings.nextLevel,
                        icon = Icons.Filled.PlayArrow,
                        accentColor = NeonGreen,
                        filled = true,
                        onClick = onNextLevel,
                        testTag = "result_next_level_button"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArcadeActionButton(
                        label = strings.replayLevel,
                        icon = Icons.Filled.Refresh,
                        accentColor = ElectricPurple,
                        onClick = onReplay,
                        modifier = Modifier.weight(1f),
                        testTag = "result_replay_button"
                    )
                    ArcadeActionButton(
                        label = strings.backToLevels,
                        accentColor = ArcadeCyan,
                        onClick = onBackToLevels,
                        modifier = Modifier.weight(1f),
                        testTag = "result_levels_button"
                    )
                }

                ArcadeActionButton(
                    label = strings.backToMenu,
                    accentColor = ArcadeTextSecondary,
                    onClick = onBackToMenu,
                    testTag = "result_menu_button"
                )
            }
        }
    }
}

@Composable
private fun ScoreRow(
    label: String,
    value: String,
    valueColor: Color = ArcadeTextPrimary,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ArcadeTextSecondary,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}
