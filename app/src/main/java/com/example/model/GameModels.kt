package com.example.model

enum class UiLanguage(val code: String, val isRtl: Boolean) {
    PERSIAN("fa", true),
    ENGLISH("en", false);

    companion object {
        fun fromCode(code: String?): UiLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class TypingLanguage(val code: String, val isRtl: Boolean) {
    PERSIAN("fa", true),
    ENGLISH("en", false);

    companion object {
        fun fromCode(code: String?): TypingLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class DifficultyMode(
    val id: String,
    val timeMultiplier: Float,
    val scoreMultiplier: Float,
    val minAccuracyRequired: Float
) {
    RELAXED("relaxed", 1.30f, 0.85f, 70f),
    ARCADE("arcade", 1.00f, 1.00f, 80f),
    HARDCORE("hardcore", 0.80f, 1.35f, 90f);

    companion object {
        fun fromId(id: String?): DifficultyMode =
            entries.firstOrNull { it.id == id } ?: ARCADE
    }
}

enum class DifficultyTier(val range: IntRange) {
    BEGINNER(1..5),
    EASY(6..10),
    INTERMEDIATE(11..20),
    ADVANCED(21..35),
    EXPERT(36..60);

    companion object {
        fun forLevel(levelNumber: Int): DifficultyTier =
            entries.firstOrNull { levelNumber in it.range } ?: EXPERT
    }
}

enum class PerformanceGrade(val label: String) {
    S_PLUS("S+"),
    S("S"),
    A("A"),
    B("B"),
    C("C"),
    FAIL("F")
}

data class ArcadeLevel(
    val number: Int,
    val language: TypingLanguage,
    val tier: DifficultyTier,
    val prompts: List<String>,
    val baseTimeLimitSeconds: Int,
    val targetWpm: Int,
    val baseXpReward: Int
)

data class LevelResult(
    val levelNumber: Int,
    val typingLanguage: TypingLanguage,
    val passed: Boolean,
    val wpm: Int,
    val accuracy: Float,
    val completionTimeMs: Long,
    val timeRemainingSeconds: Int,
    val maxCombo: Int,
    val baseScore: Int,
    val comboBonus: Int,
    val timeBonus: Int,
    val totalScore: Int,
    val xpEarned: Int,
    val stars: Int,
    val grade: PerformanceGrade,
    val isNewWpmRecord: Boolean,
    val isNewScoreRecord: Boolean,
    val unlockedNextLevel: Boolean,
    val failureReason: FailureReason? = null
)

enum class FailureReason {
    TIME_UP,
    LOW_ACCURACY
}
