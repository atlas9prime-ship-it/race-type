package com.example.data

import com.example.model.ArcadeLevel
import com.example.model.DifficultyTier
import com.example.model.TypingLanguage

object LevelCatalog {
    const val TOTAL_LEVELS = 60

    fun getLevelsForLanguage(language: TypingLanguage): List<ArcadeLevel> {
        val raw = when (language) {
            TypingLanguage.ENGLISH -> EnglishLevelData.promptsByLevel
            TypingLanguage.PERSIAN -> PersianLevelData.promptsByLevel
        }
        return raw.mapIndexed { idx, prompts ->
            val levelNumber = idx + 1
            val tier = DifficultyTier.forLevel(levelNumber)
            val totalChars = prompts.sumOf { it.length }

            val targetWpm = when (tier) {
                DifficultyTier.BEGINNER -> 14 + levelNumber * 2          // 16..24 WPM
                DifficultyTier.EASY -> 24 + (levelNumber - 5) * 2       // 26..34 WPM
                DifficultyTier.INTERMEDIATE -> 34 + (levelNumber - 10)  // 35..44 WPM
                DifficultyTier.ADVANCED -> 44 + (levelNumber - 20)      // 45..59 WPM
                DifficultyTier.EXPERT -> 58 + ((levelNumber - 35) * 2) / 3 // 58..74 WPM
            }

            // Compute generous-to-strict time limit based on character count & tier
            val charsPerSec = (targetWpm * 5f) / 60f
            val baseBufferSec = when (tier) {
                DifficultyTier.BEGINNER -> 28
                DifficultyTier.EASY -> 22
                DifficultyTier.INTERMEDIATE -> 18
                DifficultyTier.ADVANCED -> 14
                DifficultyTier.EXPERT -> 10
            }
            val computedSeconds = ((totalChars / charsPerSec) + baseBufferSec).toInt()
                .coerceIn(22, 95)

            val xpReward = 40 + (levelNumber * 12) + when (tier) {
                DifficultyTier.BEGINNER -> 0
                DifficultyTier.EASY -> 25
                DifficultyTier.INTERMEDIATE -> 60
                DifficultyTier.ADVANCED -> 120
                DifficultyTier.EXPERT -> 200
            }

            ArcadeLevel(
                number = levelNumber,
                language = language,
                tier = tier,
                prompts = prompts,
                baseTimeLimitSeconds = computedSeconds,
                targetWpm = targetWpm,
                baseXpReward = xpReward
            )
        }
    }

    fun getLevel(language: TypingLanguage, levelNumber: Int): ArcadeLevel {
        val clamped = levelNumber.coerceIn(1, TOTAL_LEVELS)
        return getLevelsForLanguage(language)[clamped - 1]
    }
}
