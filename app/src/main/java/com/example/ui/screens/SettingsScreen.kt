package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferencesState
import com.example.model.AppStrings
import com.example.model.DifficultyMode
import com.example.model.TypingLanguage
import com.example.model.UiLanguage
import com.example.ui.components.ArcadeActionButton
import com.example.ui.components.ArcadeBackground
import com.example.ui.components.LanguageChipOption
import com.example.ui.components.NeonCard
import com.example.ui.components.TypingLanguagePillSelector
import com.example.ui.theme.ArcadeBorderSubtle
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceElevated
import com.example.ui.theme.ArcadeTextPrimary
import com.example.ui.theme.ArcadeTextSecondary
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonGreen
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    prefs: UserPreferencesState,
    strings: AppStrings,
    onSetUiLanguage: (UiLanguage) -> Unit,
    onSetTypingLanguage: (TypingLanguage) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetMusicEnabled: (Boolean) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onSetCrtEnabled: (Boolean) -> Unit,
    onSetDifficultyMode: (DifficultyMode) -> Unit,
    onResetProgress: (() -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ArcadeBackground(crtEffectsEnabled = prefs.crtEffectsEnabled) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.back,
                                tint = NeonGreen
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ArcadeTextPrimary
                        )
                    }

                    // 1. Application Interface Language (Strictly Independent)
                    NeonCard(glowColor = NeonGreen, borderAlpha = 0.55f, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = null,
                                    tint = NeonGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.interfaceLangSection,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonGreen
                                )
                            }
                            Text(
                                text = strings.interfaceLangDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ArcadeTextSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LanguageChipOption(
                                    label = strings.optionPersian,
                                    selected = prefs.uiLanguage == UiLanguage.PERSIAN,
                                    accent = ElectricPurple,
                                    onClick = { onSetUiLanguage(UiLanguage.PERSIAN) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_ui_persian")
                                )
                                LanguageChipOption(
                                    label = strings.optionEnglish,
                                    selected = prefs.uiLanguage == UiLanguage.ENGLISH,
                                    accent = NeonGreen,
                                    onClick = { onSetUiLanguage(UiLanguage.ENGLISH) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_ui_english")
                                )
                            }
                        }
                    }

                    // 2. Typing Practice Language (Strictly Independent)
                    NeonCard(glowColor = ElectricPurple, borderAlpha = 0.55f, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Keyboard,
                                    contentDescription = null,
                                    tint = ElectricPurple
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.typingLangSection,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectricPurple
                                )
                            }
                            Text(
                                text = strings.typingLangDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ArcadeTextSecondary
                            )
                            TypingLanguagePillSelector(
                                selectedLanguage = prefs.typingLanguage,
                                strings = strings,
                                onSelect = onSetTypingLanguage,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // 3. Audio, Vibration & CRT Visuals
                    NeonCard(glowColor = ArcadeCyan, borderAlpha = 0.5f, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.audioHapticsSection,
                                style = MaterialTheme.typography.titleMedium,
                                color = ArcadeCyan
                            )
                            SettingToggleRow(
                                title = strings.soundEffectsLabel,
                                subtitle = strings.soundEffectsDesc,
                                checked = prefs.soundEnabled,
                                onCheckedChange = onSetSoundEnabled,
                                testTag = "settings_sound_switch"
                            )
                            SettingToggleRow(
                                title = strings.bgMusicLabel,
                                subtitle = strings.bgMusicDesc,
                                checked = prefs.musicEnabled,
                                onCheckedChange = onSetMusicEnabled,
                                testTag = "settings_music_switch"
                            )
                            SettingToggleRow(
                                title = strings.vibrationLabel,
                                subtitle = strings.vibrationDesc,
                                checked = prefs.vibrationEnabled,
                                onCheckedChange = onSetVibrationEnabled,
                                testTag = "settings_vibration_switch"
                            )
                            SettingToggleRow(
                                title = strings.crtEffectsLabel,
                                subtitle = strings.crtEffectsDesc,
                                checked = prefs.crtEffectsEnabled,
                                onCheckedChange = onSetCrtEnabled,
                                testTag = "settings_crt_switch"
                            )
                        }
                    }

                    // 4. Difficulty Mode
                    NeonCard(glowColor = ElectricPurple, borderAlpha = 0.5f, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.difficultySection,
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricPurple
                            )
                            DifficultyOptionRow(
                                title = strings.difficultyRelaxed,
                                subtitle = strings.difficultyRelaxedDesc,
                                selected = prefs.difficultyMode == DifficultyMode.RELAXED,
                                onClick = { onSetDifficultyMode(DifficultyMode.RELAXED) },
                                testTag = "difficulty_relaxed"
                            )
                            DifficultyOptionRow(
                                title = strings.difficultyArcade,
                                subtitle = strings.difficultyArcadeDesc,
                                selected = prefs.difficultyMode == DifficultyMode.ARCADE,
                                onClick = { onSetDifficultyMode(DifficultyMode.ARCADE) },
                                testTag = "difficulty_arcade"
                            )
                            DifficultyOptionRow(
                                title = strings.difficultyHardcore,
                                subtitle = strings.difficultyHardcoreDesc,
                                selected = prefs.difficultyMode == DifficultyMode.HARDCORE,
                                onClick = { onSetDifficultyMode(DifficultyMode.HARDCORE) },
                                testTag = "difficulty_hardcore"
                            )
                        }
                    }

                    // 5. Reset Progress
                    NeonCard(glowColor = ArcadeCrimson, borderAlpha = 0.55f, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.dangerZoneSection,
                                style = MaterialTheme.typography.titleMedium,
                                color = ArcadeCrimson
                            )
                            Text(
                                text = strings.resetProgressDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ArcadeTextSecondary
                            )
                            ArcadeActionButton(
                                label = strings.resetProgressLabel,
                                icon = Icons.Filled.DeleteForever,
                                accentColor = ArcadeCrimson,
                                onClick = { showResetDialog = true },
                                testTag = "settings_reset_button"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ArcadeSurface,
            title = {
                Text(
                    text = strings.resetConfirmTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = ArcadeCrimson
                )
            },
            text = {
                Text(
                    text = strings.resetConfirmBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ArcadeTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress {
                            scope.launch {
                                snackbarHostState.showSnackbar(strings.progressResetDone)
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(strings.confirmReset, color = ArcadeCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.cancel, color = NeonGreen)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = ArcadeTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = ArcadeTextSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = ArcadeSurface,
                checkedTrackColor = NeonGreen,
                uncheckedThumbColor = ArcadeTextSecondary,
                uncheckedTrackColor = ArcadeSurfaceElevated
            )
        )
    }
}

@Composable
private fun DifficultyOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val shape = RoundedCornerShape(10.dp)
    Surface(
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = shape,
        color = if (selected) ElectricPurple.copy(alpha = 0.14f) else ArcadeSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) ElectricPurple else ArcadeBorderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = NeonGreen,
                    unselectedColor = ArcadeTextSecondary
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) NeonGreen else ArcadeTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ArcadeTextSecondary
                )
            }
        }
    }
}
