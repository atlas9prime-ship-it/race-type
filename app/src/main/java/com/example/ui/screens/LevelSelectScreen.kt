package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LanguageProgressBundle
import com.example.data.LevelCatalog
import com.example.data.LevelProgressEntity
import com.example.data.UserPreferencesState
import com.example.model.AppStrings
import com.example.model.ArcadeLevel
import com.example.model.DifficultyTier
import com.example.model.TypingLanguage
import com.example.ui.components.ArcadeBackground
import com.example.ui.components.TypingLanguagePillSelector
import com.example.ui.theme.ArcadeAmber
import com.example.ui.theme.ArcadeBorderSubtle
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceElevated
import com.example.ui.theme.ArcadeTextMuted
import com.example.ui.theme.ArcadeTextPrimary
import com.example.ui.theme.ArcadeTextSecondary
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonGreen

@Composable
fun LevelSelectScreen(
    prefs: UserPreferencesState,
    progressBundle: LanguageProgressBundle,
    strings: AppStrings,
    onSelectTypingLanguage: (TypingLanguage) -> Unit,
    onStartLevel: (TypingLanguage, Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedTier by remember { mutableStateOf<DifficultyTier?>(null) }

    val allLevels = remember(prefs.typingLanguage) {
        LevelCatalog.getLevelsForLanguage(prefs.typingLanguage)
    }
    val filteredLevels = remember(allLevels, selectedTier) {
        if (selectedTier == null) allLevels else allLevels.filter { it.tier == selectedTier }
    }
    val highestUnlocked = progressBundle.stats.highestUnlockedLevel

    ArcadeBackground(crtEffectsEnabled = prefs.crtEffectsEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("levels_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back,
                            tint = NeonGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.levelSelection,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ArcadeTextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${progressBundle.completedCount}/${LevelCatalog.TOTAL_LEVELS}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonGreen
                    )
                }

                // Independent Typing Language Switcher
                TypingLanguagePillSelector(
                    selectedLanguage = prefs.typingLanguage,
                    strings = strings,
                    onSelect = onSelectTypingLanguage,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Difficulty Tier Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TierFilterChip(
                        label = strings.tierAll,
                        selected = selectedTier == null,
                        accent = NeonGreen,
                        onClick = { selectedTier = null }
                    )
                    TierFilterChip(
                        label = strings.tierBeginner,
                        selected = selectedTier == DifficultyTier.BEGINNER,
                        accent = NeonGreen,
                        onClick = { selectedTier = DifficultyTier.BEGINNER }
                    )
                    TierFilterChip(
                        label = strings.tierEasy,
                        selected = selectedTier == DifficultyTier.EASY,
                        accent = ArcadeCyan,
                        onClick = { selectedTier = DifficultyTier.EASY }
                    )
                    TierFilterChip(
                        label = strings.tierIntermediate,
                        selected = selectedTier == DifficultyTier.INTERMEDIATE,
                        accent = ArcadeAmber,
                        onClick = { selectedTier = DifficultyTier.INTERMEDIATE }
                    )
                    TierFilterChip(
                        label = strings.tierAdvanced,
                        selected = selectedTier == DifficultyTier.ADVANCED,
                        accent = ElectricPurple,
                        onClick = { selectedTier = DifficultyTier.ADVANCED }
                    )
                    TierFilterChip(
                        label = strings.tierExpert,
                        selected = selectedTier == DifficultyTier.EXPERT,
                        accent = ArcadeCrimson,
                        onClick = { selectedTier = DifficultyTier.EXPERT }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 60-Level Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredLevels, key = { it.number }) { level ->
                        val isUnlocked = level.number <= highestUnlocked
                        val levelStats = progressBundle.levels[level.number]
                        LevelGridCard(
                            level = level,
                            levelStats = levelStats,
                            isUnlocked = isUnlocked,
                            isNextTarget = level.number == highestUnlocked,
                            strings = strings,
                            onClick = {
                                if (isUnlocked) onStartLevel(prefs.typingLanguage, level.number)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = ArcadeSurfaceElevated,
            labelColor = ArcadeTextSecondary,
            selectedContainerColor = accent.copy(alpha = 0.2f),
            selectedLabelColor = accent
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = ArcadeBorderSubtle,
            selectedBorderColor = accent
        )
    )
}

@Composable
private fun LevelGridCard(
    level: ArcadeLevel,
    levelStats: LevelProgressEntity?,
    isUnlocked: Boolean,
    isNextTarget: Boolean,
    strings: AppStrings,
    onClick: () -> Unit
) {
    val tierColor = when (level.tier) {
        DifficultyTier.BEGINNER -> NeonGreen
        DifficultyTier.EASY -> ArcadeCyan
        DifficultyTier.INTERMEDIATE -> ArcadeAmber
        DifficultyTier.ADVANCED -> ElectricPurple
        DifficultyTier.EXPERT -> ArcadeCrimson
    }
    val borderColor = when {
        !isUnlocked -> ArcadeBorderSubtle
        isNextTarget -> NeonGreen
        levelStats?.isCompleted == true -> tierColor.copy(alpha = 0.75f)
        else -> tierColor.copy(alpha = 0.5f)
    }

    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .testTag("level_card_${level.number}")
            .fillMaxWidth()
            .height(114.dp)
            .clip(shape)
            .clickable(enabled = isUnlocked, role = Role.Button, onClick = onClick),
        shape = shape,
        color = if (isUnlocked) ArcadeSurface else ArcadeSurface.copy(alpha = 0.5f),
        border = BorderStroke(if (isNextTarget) 2.dp else 1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.levelFormat(level.number),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isUnlocked) tierColor else ArcadeTextMuted
                )
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = strings.locked,
                        tint = ArcadeTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (isUnlocked) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stars = levelStats?.stars ?: 0
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (i <= stars) ArcadeAmber else ArcadeTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = if ((levelStats?.bestWpm ?: 0) > 0) {
                        "${levelStats?.bestWpm} ${strings.wpmUnit}"
                    } else {
                        strings.targetWpmShort(level.targetWpm)
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if ((levelStats?.bestWpm ?: 0) > 0) NeonGreen else ArcadeTextSecondary,
                    maxLines = 1
                )
            } else {
                Text(
                    text = strings.locked,
                    style = MaterialTheme.typography.labelSmall,
                    color = ArcadeTextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
