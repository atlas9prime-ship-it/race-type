package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LanguageProgressBundle
import com.example.data.LevelCatalog
import com.example.data.UserPreferencesState
import com.example.model.AppStrings
import com.example.model.TypingLanguage
import com.example.ui.components.ArcadeActionButton
import com.example.ui.components.ArcadeBackground
import com.example.ui.components.NeonCard
import com.example.ui.components.TypingLanguagePillSelector
import com.example.ui.theme.ArcadeAmber
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceElevated
import com.example.ui.theme.ArcadeTextPrimary
import com.example.ui.theme.ArcadeTextSecondary
import com.example.ui.theme.ArcadeViolet
import com.example.ui.theme.ArcadeVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonGreen

@Composable
fun MainMenuScreen(
    prefs: UserPreferencesState,
    activeProgress: LanguageProgressBundle,
    strings: AppStrings,
    onPlayCurrentLevel: (TypingLanguage, Int) -> Unit,
    onSelectTypingLanguage: (TypingLanguage) -> Unit,
    onOpenLevels: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var showTypingLangDialog by remember { mutableStateOf(false) }

    val stats = activeProgress.stats
    val currentLevel = stats.highestUnlockedLevel.coerceIn(1, LevelCatalog.TOTAL_LEVELS)
    val overallProgressFraction = (activeProgress.completedCount.toFloat() / LevelCatalog.TOTAL_LEVELS.toFloat())
        .coerceIn(0f, 1f)
    val overallProgressPercent = (overallProgressFraction * 100).toInt()

    ArcadeBackground(crtEffectsEnabled = prefs.crtEffectsEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Arcade Cabinet Header
                NeonCard(
                    glowColor = NeonGreen,
                    borderAlpha = 0.7f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_arcade_hero_1797278936085),
                            contentDescription = "Retro arcade horizon grid",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.58f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            ArcadeVoid.copy(alpha = 0.35f),
                                            ArcadeSurface.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = NeonGreen.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = strings.offlineBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonGreen,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = strings.appTitleSecondary,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectricPurple
                                )
                            }

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = NeonGreen,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.appTitlePrimary,
                                        style = MaterialTheme.typography.displayMedium,
                                        color = NeonGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = strings.tagline,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ArcadeTextPrimary.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }

                // Independent Typing Language Quick-Selector
                NeonCard(
                    glowColor = ArcadeViolet,
                    borderAlpha = 0.55f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Keyboard,
                                    contentDescription = null,
                                    tint = ElectricPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.activeTypingLangLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricPurple
                                )
                            }
                            Text(
                                text = strings.switchTypingLangHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        TypingLanguagePillSelector(
                            selectedLanguage = prefs.typingLanguage,
                            strings = strings,
                            onSelect = onSelectTypingLanguage,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Arcade Stats Ticker (Reflects selected typing language)
                NeonCard(
                    glowColor = NeonGreen,
                    borderAlpha = 0.45f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTile(
                                label = strings.currentLevelLabel,
                                value = "$currentLevel/${LevelCatalog.TOTAL_LEVELS}",
                                accent = NeonGreen,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = strings.totalXpLabel,
                                value = "${stats.totalXp}",
                                accent = ElectricPurple,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTile(
                                label = strings.bestWpmLabel,
                                value = "${stats.bestWpm}",
                                accent = ArcadeCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = strings.highScoreLabel,
                                value = "${stats.highestScore}",
                                accent = ArcadeAmber,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.overallProgressLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcadeTextSecondary
                                )
                                Text(
                                    text = "$overallProgressPercent% (${activeProgress.completedCount}/${LevelCatalog.TOTAL_LEVELS})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { overallProgressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = NeonGreen,
                                trackColor = ArcadeSurfaceElevated
                            )
                        }
                    }
                }

                // 5 Primary Menu Buttons
                ArcadeActionButton(
                    label = strings.continueLevel(currentLevel),
                    icon = Icons.Filled.PlayArrow,
                    accentColor = NeonGreen,
                    filled = true,
                    onClick = { onPlayCurrentLevel(prefs.typingLanguage, currentLevel) },
                    testTag = "menu_play_button"
                )

                ArcadeActionButton(
                    label = strings.typingLanguageMenu,
                    icon = Icons.Filled.Keyboard,
                    accentColor = ElectricPurple,
                    onClick = { showTypingLangDialog = true },
                    testTag = "menu_typing_language_button"
                )

                ArcadeActionButton(
                    label = strings.levelSelection,
                    icon = Icons.Filled.GridView,
                    accentColor = ArcadeCyan,
                    onClick = onOpenLevels,
                    testTag = "menu_levels_button"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArcadeActionButton(
                        label = strings.statistics,
                        icon = Icons.Filled.BarChart,
                        accentColor = ArcadeAmber,
                        onClick = onOpenStats,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_stats_button"
                    )
                    ArcadeActionButton(
                        label = strings.settings,
                        icon = Icons.Filled.Settings,
                        accentColor = ElectricPurple,
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_settings_button"
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    if (showTypingLangDialog) {
        AlertDialog(
            onDismissRequest = { showTypingLangDialog = false },
            containerColor = ArcadeSurface,
            title = {
                Text(
                    text = strings.selectTypingLangTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = NeonGreen
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = strings.selectTypingLangDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArcadeTextSecondary
                    )
                    TypingLanguagePillSelector(
                        selectedLanguage = prefs.typingLanguage,
                        strings = strings,
                        onSelect = {
                            onSelectTypingLanguage(it)
                            showTypingLangDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTypingLangDialog = false }) {
                    Text(strings.cancel, color = ElectricPurple)
                }
            }
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ArcadeSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ArcadeTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}
