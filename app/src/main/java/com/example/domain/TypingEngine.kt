package com.example.domain

import com.example.model.ArcadeLevel
import com.example.model.DifficultyMode
import com.example.model.FailureReason
import com.example.model.LevelResult
import com.example.model.PerformanceGrade
import com.example.model.TypingLanguage
import kotlin.math.roundToInt

enum class CharStatus {
    CORRECT,
    INCORRECT,
    CURRENT,
    PENDING
}

data class PromptEvaluation(
    val statuses: List<CharStatus>,
    val isComplete: Boolean,
    val correctCount: Int,
    val errorCount: Int,
    val progress: Float
)

object TypingEngine {

    /**
     * Normalizes a single character so Arabic/Persian keyboard layout differences
     * (e.g., Arabic Kaf/Yeh vs Persian Kaf/Yeh, ZWNJ vs Space, typographic quotes)
     * never penalize valid user input.
     */
    fun normalizeChar(ch: Char, language: TypingLanguage): Char {
        return when (language) {
            TypingLanguage.PERSIAN -> when (ch) {
                '\u0643' -> '\u06A9' // Arabic Kaf ك -> Persian Kaf ک
                '\u064A', '\u0649', '\u0626' -> if (ch == '\u0626') '\u0626' else '\u06CC' // Arabic Yeh ي / ى -> Persian ی
                '\u0629', '\u06C0' -> '\u0647' // Teh Marbuta ة / Heh with Yeh ۀ -> ه
                '\u0623', '\u0625', '\u0671' -> '\u0627' // Alef variants -> ا (keep آ distinct)
                '\u200C' -> ' ' // ZWNJ (نیم‌فاصله) treated equivalently to Space for mobile keyboard ergonomics
                '\u060C' -> ',' // Arabic/Persian comma
                '\u061B' -> ';' // Arabic/Persian semicolon
                '\u061F' -> '?' // Arabic/Persian question mark
                in '\u06F0'..'\u06F9' -> ('0'.code + (ch.code - '\u06F0'.code)).toChar()
                in '\u0660'..'\u0669' -> ('0'.code + (ch.code - '\u0660'.code)).toChar()
                else -> ch
            }
            TypingLanguage.ENGLISH -> when (ch) {
                '\u2018', '\u2019' -> '\''
                '\u201C', '\u201D' -> '"'
                '\u2013', '\u2014' -> '-'
                else -> ch
            }
        }
    }

    fun sanitizeInput(rawInput: String, language: TypingLanguage): String {
        if (language != TypingLanguage.PERSIAN) return rawInput
        // Strip optional Arabic diacritics (tashkeel) that some keyboards insert unintentionally
        return buildString(rawInput.length) {
            for (c in rawInput) {
                val code = c.code
                val isDiacritic = code in 0x064B..0x065F || code == 0x0670 || code == 0x200D
                if (!isDiacritic) append(c)
            }
        }
    }

    fun normalizeString(text: String, language: TypingLanguage): String {
        val cleaned = sanitizeInput(text, language)
        return buildString(cleaned.length) {
            for (c in cleaned) {
                append(normalizeChar(c, language))
            }
        }
    }

    fun evaluatePrompt(
        target: String,
        typed: String,
        language: TypingLanguage
    ): PromptEvaluation {
        val normTarget = normalizeString(target, language)
        val normTyped = normalizeString(typed, language)

        val statuses = ArrayList<CharStatus>(normTarget.length)
        var correctCount = 0
        var errorCount = 0

        for (i in normTarget.indices) {
            when {
                i < normTyped.length -> {
                    if (normTyped[i] == normTarget[i]) {
                        statuses.add(CharStatus.CORRECT)
                        correctCount++
                    } else {
                        statuses.add(CharStatus.INCORRECT)
                        errorCount++
                    }
                }
                i == normTyped.length -> {
                    statuses.add(CharStatus.CURRENT)
                }
                else -> {
                    statuses.add(CharStatus.PENDING)
                }
            }
        }

        val isComplete = normTyped.length == normTarget.length &&
            normTyped == normTarget &&
            normTarget.isNotEmpty()

        val progress = if (normTarget.isEmpty()) 0f
        else (correctCount.toFloat() / normTarget.length.toFloat()).coerceIn(0f, 1f)

        return PromptEvaluation(
            statuses = statuses,
            isComplete = isComplete,
            correctCount = correctCount,
            errorCount = errorCount,
            progress = progress
        )
    }

    fun calculateWpm(correctCharsTyped: Int, elapsedMs: Long): Int {
        if (correctCharsTyped <= 0) return 0
        val effectiveMinutes = (elapsedMs.coerceAtLeast(1500L) / 60_000.0)
        return ((correctCharsTyped / 5.0) / effectiveMinutes).roundToInt().coerceIn(0, 260)
    }

    fun calculateAccuracy(correctKeystrokes: Int, totalKeystrokes: Int): Float {
        if (totalKeystrokes <= 0) return 100f
        return ((correctKeystrokes.toFloat() / totalKeystrokes.toFloat()) * 100f)
            .coerceIn(0f, 100f)
    }

    fun computeLevelResult(
        level: ArcadeLevel,
        difficultyMode: DifficultyMode,
        completedAllPrompts: Boolean,
        correctChars: Int,
        totalKeystrokes: Int,
        correctKeystrokes: Int,
        elapsedMs: Long,
        timeLimitSeconds: Int,
        maxCombo: Int,
        previousBestWpm: Int,
        previousHighScore: Int,
        previousHighestUnlocked: Int
    ): LevelResult {
        val accuracy = calculateAccuracy(correctKeystrokes, totalKeystrokes)
        val wpm = calculateWpm(correctChars, elapsedMs)
        val remainingSec = (timeLimitSeconds - (elapsedMs / 1000L).toInt()).coerceAtLeast(0)

        val failureReason = when {
            !completedAllPrompts -> FailureReason.TIME_UP
            accuracy < difficultyMode.minAccuracyRequired -> FailureReason.LOW_ACCURACY
            else -> null
        }
        val passed = failureReason == null

        val baseScore = if (passed) {
            ((wpm * 12) + (accuracy * 8f).roundToInt() + (level.number * 25))
        } else {
            (correctChars * 3)
        }
        val comboBonus = if (passed) maxCombo * 45 else maxCombo * 10
        val timeBonus = if (passed) remainingSec * 30 else 0

        val rawTotal = baseScore + comboBonus + timeBonus
        val totalScore = (rawTotal * difficultyMode.scoreMultiplier).roundToInt()

        val xpEarned = if (passed) {
            val speedBonusXp = if (wpm >= level.targetWpm) 35 else 10
            val accuracyBonusXp = if (accuracy >= 95f) 30 else if (accuracy >= 88f) 15 else 0
            ((level.baseXpReward + speedBonusXp + accuracyBonusXp) * difficultyMode.scoreMultiplier).roundToInt()
        } else {
            // Participation XP so players still feel rewarded for effort
            (12 + (correctChars / 8)).coerceAtMost(35)
        }

        val stars = when {
            !passed -> 0
            accuracy >= 95f && wpm >= level.targetWpm + 8 -> 3
            accuracy >= 88f && wpm >= level.targetWpm -> 2
            else -> 1
        }

        val grade = when {
            !passed -> PerformanceGrade.FAIL
            accuracy >= 98f && wpm >= level.targetWpm + 16 -> PerformanceGrade.S_PLUS
            accuracy >= 95f && wpm >= level.targetWpm + 8 -> PerformanceGrade.S
            accuracy >= 90f && wpm >= level.targetWpm -> PerformanceGrade.A
            accuracy >= 82f -> PerformanceGrade.B
            else -> PerformanceGrade.C
        }

        val unlockedNext = passed &&
            level.number >= previousHighestUnlocked &&
            level.number < 60

        return LevelResult(
            levelNumber = level.number,
            typingLanguage = level.language,
            passed = passed,
            wpm = wpm,
            accuracy = accuracy,
            completionTimeMs = elapsedMs,
            timeRemainingSeconds = remainingSec,
            maxCombo = maxCombo,
            baseScore = baseScore,
            comboBonus = comboBonus,
            timeBonus = timeBonus,
            totalScore = totalScore,
            xpEarned = xpEarned,
            stars = stars,
            grade = grade,
            isNewWpmRecord = passed && wpm > previousBestWpm && wpm > 0,
            isNewScoreRecord = passed && totalScore > previousHighScore && totalScore > 0,
            unlockedNextLevel = unlockedNext,
            failureReason = failureReason
        )
    }
}
