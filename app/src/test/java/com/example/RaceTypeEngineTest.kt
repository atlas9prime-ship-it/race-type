package com.example

import com.example.data.LevelCatalog
import com.example.domain.CharStatus
import com.example.domain.TypingEngine
import com.example.model.DifficultyMode
import com.example.model.PerformanceGrade
import com.example.model.TypingLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RaceTypeEngineTest {

    @Test
    fun `catalog contains 60 unique levels for both Persian and English`() {
        val enLevels = LevelCatalog.getLevelsForLanguage(TypingLanguage.ENGLISH)
        val faLevels = LevelCatalog.getLevelsForLanguage(TypingLanguage.PERSIAN)

        assertEquals(60, enLevels.size)
        assertEquals(60, faLevels.size)

        val enPrompts = enLevels.flatMap { it.prompts }
        val faPrompts = faLevels.flatMap { it.prompts }

        assertEquals(enPrompts.size, enPrompts.distinct().size)
        assertEquals(faPrompts.size, faPrompts.distinct().size)
    }

    @Test
    fun `persian normalization handles Arabic Kaf, Yeh, and ZWNJ transparently`() {
        val target = "کتاب می‌خوانیم"
        val arabicKeyboardTyped = "كتاب مي خوانيم"

        val eval = TypingEngine.evaluatePrompt(target, arabicKeyboardTyped, TypingLanguage.PERSIAN)
        assertTrue(eval.isComplete)
        assertEquals(0, eval.errorCount)
        assertTrue(eval.statuses.all { it == CharStatus.CORRECT })
    }

    @Test
    fun `real-time evaluation highlights correct, incorrect, current, and pending characters`() {
        val eval = TypingEngine.evaluatePrompt("neon", "nx", TypingLanguage.ENGLISH)
        assertFalse(eval.isComplete)
        assertEquals(
            listOf(CharStatus.CORRECT, CharStatus.INCORRECT, CharStatus.CURRENT, CharStatus.PENDING),
            eval.statuses
        )
        assertEquals(1, eval.correctCount)
        assertEquals(1, eval.errorCount)
    }

    @Test
    fun `scoring rewards high WPM, accuracy, combo, and unlocks next level`() {
        val level = LevelCatalog.getLevel(TypingLanguage.ENGLISH, 1)
        val result = TypingEngine.computeLevelResult(
            level = level,
            difficultyMode = DifficultyMode.ARCADE,
            completedAllPrompts = true,
            correctChars = 60,
            totalKeystrokes = 60,
            correctKeystrokes = 60,
            elapsedMs = 15_000L,
            timeLimitSeconds = level.baseTimeLimitSeconds,
            maxCombo = 15,
            previousBestWpm = 10,
            previousHighScore = 500,
            previousHighestUnlocked = 1
        )

        assertTrue(result.passed)
        assertTrue(result.unlockedNextLevel)
        assertTrue(result.isNewWpmRecord)
        assertTrue(result.isNewScoreRecord)
        assertEquals(3, result.stars)
        assertEquals(PerformanceGrade.S_PLUS, result.grade)
        assertTrue(result.xpEarned > level.baseXpReward)
        assertTrue(result.comboBonus > 0)
        assertTrue(result.timeBonus > 0)
    }

    @Test
    fun `time expiration fails level and does not unlock next level`() {
        val level = LevelCatalog.getLevel(TypingLanguage.PERSIAN, 3)
        val result = TypingEngine.computeLevelResult(
            level = level,
            difficultyMode = DifficultyMode.ARCADE,
            completedAllPrompts = false,
            correctChars = 10,
            totalKeystrokes = 12,
            correctKeystrokes = 10,
            elapsedMs = level.baseTimeLimitSeconds * 1000L,
            timeLimitSeconds = level.baseTimeLimitSeconds,
            maxCombo = 4,
            previousBestWpm = 25,
            previousHighScore = 900,
            previousHighestUnlocked = 3
        )

        assertFalse(result.passed)
        assertFalse(result.unlockedNextLevel)
        assertEquals(0, result.stars)
        assertEquals(PerformanceGrade.FAIL, result.grade)
    }
}
