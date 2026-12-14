package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LanguageProgressBundle
import com.example.data.LevelCatalog
import com.example.data.SessionHistoryEntity
import com.example.data.UserPreferencesState
import com.example.model.AppStrings
import com.example.model.TypingLanguage
import com.example.ui.components.ArcadeBackground
import com.example.ui.components.NeonCard
import com.example.ui.theme.ArcadeAmber
import com.example.ui.theme.ArcadeBorderSubtle
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceElevated
import com.example.ui.theme.ArcadeTextPrimary
import com.example.ui.theme.ArcadeTextSecondary
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonGreen
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun StatisticsScreen(
    prefs: UserPreferencesState,
    persianProgress: LanguageProgressBundle,
    englishProgress: LanguageProgressBundle,
    allRecentSessions: List<SessionHistoryEntity>,
    strings: AppStrings,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(strings.persianRecordsTab, strings.englishRecordsTab, strings.overviewTab)

    ArcadeBackground(crtEffectsEnabled = prefs.crtEffectsEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("stats_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back,
                            tint = NeonGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.statistics,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ArcadeTextPrimary
                    )
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ArcadeSurface,
                    contentColor = NeonGreen,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = NeonGreen
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("stats_tab_$index")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> LanguageRecordsView(
                            bundle = persianProgress,
                            accent = ElectricPurple,
                            strings = strings
                        )
                        1 -> LanguageRecordsView(
                            bundle = englishProgress,
                            accent = NeonGreen,
                            strings = strings
                        )
                        else -> OverviewRecordsView(
                            persian = persianProgress,
                            english = englishProgress,
                            recentSessions = allRecentSessions,
                            strings = strings
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun LanguageRecordsView(
    bundle: LanguageProgressBundle,
    accent: Color,
    strings: AppStrings
) {
    val stats = bundle.stats
    val rankTitle = resolveRank(stats.totalXp, strings)

    NeonCard(glowColor = accent, borderAlpha = 0.65f, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = ArcadeAmber
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = rankTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ArcadeAmber
                    )
                }
                Text(
                    text = "${stats.totalXp} XP",
                    style = MaterialTheme.typography.titleLarge,
                    color = accent
                )
            }

            LinearProgressIndicator(
                progress = { (bundle.completedCount.toFloat() / LevelCatalog.TOTAL_LEVELS).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = ArcadeSurfaceElevated
            )
        }
    }

    StatsGrid(
        items = listOf(
            StatPair(strings.currentLevelLabel, "${stats.highestUnlockedLevel}/${LevelCatalog.TOTAL_LEVELS}", accent),
            StatPair(strings.completedLevelsLabel, "${bundle.completedCount}/${LevelCatalog.TOTAL_LEVELS}", NeonGreen),
            StatPair(strings.bestWpmLabel, "${stats.bestWpm} ${strings.wpmUnit}", ArcadeCyan),
            StatPair(strings.averageWpmLabel, "${stats.averageWpm} ${strings.wpmUnit}", ElectricPurple),
            StatPair(strings.typingAccuracyLabel, "${stats.averageAccuracy.roundToInt()}%", NeonGreen),
            StatPair(strings.highScoreLabel, "${stats.highestScore}", ArcadeAmber),
            StatPair(strings.bestStreakLabel, "x${stats.bestStreak}", ElectricPurple),
            StatPair(strings.totalPlayTimeLabel, formatDuration(stats.totalPlayTimeMs), ArcadeCyan)
        )
    )

    RecentSessionsSection(sessions = bundle.recentSessions, strings = strings)
}

@Composable
private fun OverviewRecordsView(
    persian: LanguageProgressBundle,
    english: LanguageProgressBundle,
    recentSessions: List<SessionHistoryEntity>,
    strings: AppStrings
) {
    val totalXp = persian.stats.totalXp + english.stats.totalXp
    val totalCompleted = persian.completedCount + english.completedCount
    val bestOverallWpm = max(persian.stats.bestWpm, english.stats.bestWpm)
    val totalSessions = persian.stats.totalSessions + english.stats.totalSessions
    val avgWpm = if (totalSessions > 0) {
        (persian.stats.totalWpmSum + english.stats.totalWpmSum) / totalSessions
    } else 0
    val avgAcc = if (totalSessions > 0) {
        (persian.stats.totalAccuracySum + english.stats.totalAccuracySum) / totalSessions
    } else 0f
    val totalPlayMs = persian.stats.totalPlayTimeMs + english.stats.totalPlayTimeMs
    val highScore = max(persian.stats.highestScore, english.stats.highestScore)

    StatsGrid(
        items = listOf(
            StatPair(strings.totalXpLabel, "$totalXp", NeonGreen),
            StatPair(strings.completedLevelsLabel, "$totalCompleted/${LevelCatalog.TOTAL_LEVELS * 2}", ElectricPurple),
            StatPair(strings.bestWpmLabel, "$bestOverallWpm ${strings.wpmUnit}", ArcadeCyan),
            StatPair(strings.averageWpmLabel, "$avgWpm ${strings.wpmUnit}", ArcadeAmber),
            StatPair(strings.typingAccuracyLabel, "${avgAcc.roundToInt()}%", NeonGreen),
            StatPair(strings.highScoreLabel, "$highScore", ArcadeAmber),
            StatPair(strings.totalPlayTimeLabel, formatDuration(totalPlayMs), ArcadeCyan),
            StatPair(strings.bestStreakLabel, "x${max(persian.stats.bestStreak, english.stats.bestStreak)}", ElectricPurple)
        )
    )

    RecentSessionsSection(sessions = recentSessions, strings = strings)
}

@Composable
private fun RecentSessionsSection(
    sessions: List<SessionHistoryEntity>,
    strings: AppStrings
) {
    Text(
        text = strings.recentRunsTitle,
        style = MaterialTheme.typography.titleMedium,
        color = ElectricPurple,
        modifier = Modifier.padding(top = 6.dp)
    )

    if (sessions.isEmpty()) {
        NeonCard(glowColor = ArcadeBorderSubtle, borderAlpha = 0.5f, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = strings.noRunsYet,
                style = MaterialTheme.typography.bodyMedium,
                color = ArcadeTextSecondary,
                modifier = Modifier.padding(16.dp)
            )
        }
    } else {
        sessions.forEach { session ->
            val langBadge = if (session.typingLanguage == TypingLanguage.PERSIAN.name) {
                strings.persianBadge
            } else {
                strings.englishBadge
            }
            val statusColor = if (session.passed) NeonGreen else ArcadeCrimson
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ArcadeSurface,
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${strings.levelFormat(session.levelNumber)} • $langBadge",
                            style = MaterialTheme.typography.labelLarge,
                            color = ArcadeTextPrimary
                        )
                        Text(
                            text = "${session.wpm} ${strings.wpmUnit} • ${session.accuracy.roundToInt()}% • ${session.score} pts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArcadeTextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (session.passed) strings.passedLabel else strings.failedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class StatPair(val label: String, val value: String, val color: Color)

@Composable
private fun StatsGrid(items: List<StatPair>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { item ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeSurface,
                        border = BorderStroke(1.dp, item.color.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.value,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = item.color
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun resolveRank(totalXp: Int, strings: AppStrings): String = when {
    totalXp >= 6000 -> strings.rankGrandmaster
    totalXp >= 3000 -> strings.rankCyberSprinter
    totalXp >= 1200 -> strings.rankNeonTypist
    totalXp >= 400 -> strings.rankArcadeRunner
    else -> strings.rankRookie
}

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%02d:%02d".format(mins, secs)
}
