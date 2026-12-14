package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ArcadeSoundEngine
import com.example.data.GameProgressRepository
import com.example.data.LanguageProgressBundle
import com.example.data.LevelCatalog
import com.example.data.RaceTypeDatabase
import com.example.data.SessionHistoryEntity
import com.example.data.UserPreferencesRepository
import com.example.data.UserPreferencesState
import com.example.domain.CharStatus
import com.example.domain.PromptEvaluation
import com.example.domain.TypingEngine
import com.example.model.ArcadeLevel
import com.example.model.DifficultyMode
import com.example.model.LevelResult
import com.example.model.TypingLanguage
import com.example.model.UiLanguage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

data class GameplayUiState(
    val sessionId: Long = 0L,
    val level: ArcadeLevel = LevelCatalog.getLevel(TypingLanguage.ENGLISH, 1),
    val difficultyMode: DifficultyMode = DifficultyMode.ARCADE,
    val promptIndex: Int = 0,
    val typedText: String = "",
    val evaluation: PromptEvaluation = TypingEngine.evaluatePrompt(
        LevelCatalog.getLevel(TypingLanguage.ENGLISH, 1).prompts.first(),
        "",
        TypingLanguage.ENGLISH
    ),
    val timeLimitSeconds: Int = 35,
    val remainingMillis: Long = 35_000L,
    val elapsedMillis: Long = 0L,
    val timerStarted: Boolean = false,
    val isPaused: Boolean = false,
    val liveWpm: Int = 0,
    val liveAccuracy: Float = 100f,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val completedChars: Int = 0,
    val totalKeystrokes: Int = 0,
    val correctKeystrokes: Int = 0,
    val result: LevelResult? = null
) {
    val currentPrompt: String
        get() = level.prompts.getOrElse(promptIndex) { "" }

    val remainingSeconds: Int
        get() = ((remainingMillis + 999L) / 1000L).toInt().coerceAtLeast(0)

    val timeProgress: Float
        get() = if (timeLimitSeconds <= 0) 0f
        else (remainingMillis.toFloat() / (timeLimitSeconds * 1000f)).coerceIn(0f, 1f)
}

class RaceTypeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val database = RaceTypeDatabase.getInstance(application)
    private val progressRepo = GameProgressRepository(database)
    val soundEngine = ArcadeSoundEngine(application)

    val preferences: StateFlow<UserPreferencesState> = prefsRepo.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferencesState()
        )

    val persianProgress: StateFlow<LanguageProgressBundle> = progressRepo
        .observeProgress(TypingLanguage.PERSIAN)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LanguageProgressBundle(
                stats = com.example.data.LanguageStatsEntity(TypingLanguage.PERSIAN.name),
                levels = emptyMap(),
                completedCount = 0,
                recentSessions = emptyList()
            )
        )

    val englishProgress: StateFlow<LanguageProgressBundle> = progressRepo
        .observeProgress(TypingLanguage.ENGLISH)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LanguageProgressBundle(
                stats = com.example.data.LanguageStatsEntity(TypingLanguage.ENGLISH.name),
                levels = emptyMap(),
                completedCount = 0,
                recentSessions = emptyList()
            )
        )

    val activeProgress: StateFlow<LanguageProgressBundle> = combine(
        preferences,
        persianProgress,
        englishProgress
    ) { prefs, fa, en ->
        if (prefs.typingLanguage == TypingLanguage.PERSIAN) fa else en
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LanguageProgressBundle(
            stats = com.example.data.LanguageStatsEntity(TypingLanguage.ENGLISH.name),
            levels = emptyMap(),
            completedCount = 0,
            recentSessions = emptyList()
        )
    )

    val allRecentSessions: StateFlow<List<SessionHistoryEntity>> = progressRepo
        .observeAllRecentSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _gameplayState = MutableStateFlow(GameplayUiState())
    val gameplayState: StateFlow<GameplayUiState> = _gameplayState.asStateFlow()

    private var timerJob: Job? = null
    private var inGameplayScreen: Boolean = false

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                soundEngine.soundEnabled = prefs.soundEnabled
                soundEngine.musicEnabled = prefs.musicEnabled
                soundEngine.vibrationEnabled = prefs.vibrationEnabled
                if (inGameplayScreen && prefs.musicEnabled && prefs.soundEnabled) {
                    soundEngine.startMusic()
                } else {
                    soundEngine.stopMusic()
                }
            }
        }
    }

    fun selectInitialUiLanguage(language: UiLanguage) {
        soundEngine.playUiTap()
        viewModelScope.launch {
            prefsRepo.selectInitialUiLanguage(language)
        }
    }

    fun setUiLanguage(language: UiLanguage) {
        soundEngine.playUiTap()
        viewModelScope.launch {
            prefsRepo.setUiLanguage(language)
        }
    }

    fun setTypingLanguage(language: TypingLanguage) {
        soundEngine.playUiTap()
        viewModelScope.launch {
            prefsRepo.setTypingLanguage(language)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(enabled)
            if (enabled) soundEngine.playUiTap()
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        soundEngine.playUiTap()
        viewModelScope.launch {
            prefsRepo.setMusicEnabled(enabled)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setVibrationEnabled(enabled)
            if (enabled) soundEngine.playUiTap()
        }
    }

    fun setCrtEffectsEnabled(enabled: Boolean) {
        soundEngine.playUiTap()
        viewModelScope.launch {
            prefsRepo.setCrtEffectsEnabled(enabled)
        }
    }

    fun setDifficultyMode(mode: DifficultyMode) {
        soundEngine.playUiTap()
        viewModelScope.launch {
            prefsRepo.setDifficultyMode(mode)
        }
    }

    fun resetAllProgress(onComplete: () -> Unit = {}) {
        soundEngine.playUiTap()
        viewModelScope.launch {
            progressRepo.resetAllProgress()
            onComplete()
        }
    }

    fun onEnterGameplay() {
        inGameplayScreen = true
        val prefs = preferences.value
        if (prefs.musicEnabled && prefs.soundEnabled) {
            soundEngine.startMusic()
        }
    }

    fun onLeaveGameplay() {
        inGameplayScreen = false
        timerJob?.cancel()
        soundEngine.stopMusic()
    }

    fun startLevel(language: TypingLanguage, levelNumber: Int) {
        timerJob?.cancel()
        val mode = preferences.value.difficultyMode
        val level = LevelCatalog.getLevel(language, levelNumber)
        val effectiveTimeSec = (level.baseTimeLimitSeconds * mode.timeMultiplier)
            .roundToInt()
            .coerceAtLeast(15)
        val initialPrompt = level.prompts.first()

        _gameplayState.value = GameplayUiState(
            sessionId = System.currentTimeMillis(),
            level = level,
            difficultyMode = mode,
            promptIndex = 0,
            typedText = "",
            evaluation = TypingEngine.evaluatePrompt(initialPrompt, "", language),
            timeLimitSeconds = effectiveTimeSec,
            remainingMillis = effectiveTimeSec * 1000L,
            elapsedMillis = 0L,
            timerStarted = false,
            isPaused = false,
            liveWpm = 0,
            liveAccuracy = 100f,
            combo = 0,
            maxCombo = 0,
            completedChars = 0,
            totalKeystrokes = 0,
            correctKeystrokes = 0,
            result = null
        )
    }

    fun switchLanguageInGameplay(newLanguage: TypingLanguage) {
        if (newLanguage == _gameplayState.value.level.language) return
        soundEngine.playUiTap()
        viewModelScope.launch {
            prefsRepo.setTypingLanguage(newLanguage)
            val stats = progressRepo.getSnapshotStats(newLanguage)
            val targetLevel = _gameplayState.value.level.number.coerceAtMost(stats.highestUnlockedLevel)
            startLevel(newLanguage, targetLevel)
        }
    }

    fun togglePause(paused: Boolean) {
        val current = _gameplayState.value
        if (current.result != null) return
        soundEngine.playUiTap()
        _gameplayState.update { it.copy(isPaused = paused) }
    }

    fun onTypedInputChanged(rawNewText: String) {
        val state = _gameplayState.value
        if (state.isPaused || state.result != null) return

        val language = state.level.language
        val target = state.currentPrompt
        val normTarget = TypingEngine.normalizeString(target, language)

        // Prevent excessive overflow beyond prompt length
        val sanitizedNew = TypingEngine.sanitizeInput(rawNewText, language)
        val clampedInput = if (sanitizedNew.length > normTarget.length + 3) {
            sanitizedNew.take(normTarget.length + 3)
        } else {
            sanitizedNew
        }

        if (!state.timerStarted && clampedInput.isNotEmpty()) {
            startTimerLoop()
        }

        val prevText = TypingEngine.sanitizeInput(state.typedText, language)
        val normPrev = TypingEngine.normalizeString(prevText, language)
        var newTotalKeys = state.totalKeystrokes
        var newCorrectKeys = state.correctKeystrokes
        var newCombo = state.combo
        var newMaxCombo = state.maxCombo

        val normNew = TypingEngine.normalizeString(clampedInput, language)
        if (normNew.length > normPrev.length) {
            val startIdx = normPrev.length
            for (idx in startIdx until normNew.length) {
                newTotalKeys++
                val isMatch = idx < normTarget.length && normNew[idx] == normTarget[idx]
                if (isMatch) {
                    newCorrectKeys++
                    newCombo++
                    newMaxCombo = max(newMaxCombo, newCombo)
                    soundEngine.playKeyClick(true)
                } else {
                    newCombo = 0
                    soundEngine.playKeyClick(false)
                }
            }
        }

        val eval = TypingEngine.evaluatePrompt(target, clampedInput, language)
        val currentPromptCorrect = eval.statuses.count { it == CharStatus.CORRECT }
        val totalCorrectSoFar = state.completedChars + currentPromptCorrect
        val liveWpm = if (state.elapsedMillis > 500L) {
            TypingEngine.calculateWpm(totalCorrectSoFar, state.elapsedMillis)
        } else {
            0
        }
        val liveAcc = TypingEngine.calculateAccuracy(newCorrectKeys, newTotalKeys)

        if (eval.isComplete) {
            val nextPromptIdx = state.promptIndex + 1
            val updatedCompletedChars = state.completedChars + target.length

            if (nextPromptIdx < state.level.prompts.size) {
                soundEngine.playWaveClear()
                val nextPrompt = state.level.prompts[nextPromptIdx]
                _gameplayState.update {
                    it.copy(
                        promptIndex = nextPromptIdx,
                        typedText = "",
                        evaluation = TypingEngine.evaluatePrompt(nextPrompt, "", language),
                        completedChars = updatedCompletedChars,
                        totalKeystrokes = newTotalKeys,
                        correctKeystrokes = newCorrectKeys,
                        combo = newCombo,
                        maxCombo = newMaxCombo,
                        liveWpm = liveWpm,
                        liveAccuracy = liveAcc,
                        timerStarted = true
                    )
                }
            } else {
                // Stage cleared!
                _gameplayState.update {
                    it.copy(
                        typedText = clampedInput,
                        evaluation = eval,
                        completedChars = updatedCompletedChars,
                        totalKeystrokes = newTotalKeys,
                        correctKeystrokes = newCorrectKeys,
                        combo = newCombo,
                        maxCombo = newMaxCombo,
                        liveWpm = liveWpm,
                        liveAccuracy = liveAcc,
                        timerStarted = true
                    )
                }
                finishLevel(completedAllPrompts = true)
            }
        } else {
            _gameplayState.update {
                it.copy(
                    typedText = clampedInput,
                    evaluation = eval,
                    totalKeystrokes = newTotalKeys,
                    correctKeystrokes = newCorrectKeys,
                    combo = newCombo,
                    maxCombo = newMaxCombo,
                    liveWpm = liveWpm,
                    liveAccuracy = liveAcc,
                    timerStarted = it.timerStarted || clampedInput.isNotEmpty()
                )
            }
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        _gameplayState.update { it.copy(timerStarted = true) }
        timerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTick).coerceIn(0L, 500L)
                lastTick = now

                val state = _gameplayState.value
                if (state.result != null) break
                if (state.isPaused) continue

                val newRemaining = (state.remainingMillis - delta).coerceAtLeast(0L)
                val newElapsed = state.elapsedMillis + delta
                val currentCorrect = state.completedChars +
                    state.evaluation.statuses.count { it == CharStatus.CORRECT }
                val updatedWpm = TypingEngine.calculateWpm(currentCorrect, newElapsed)

                _gameplayState.update {
                    it.copy(
                        remainingMillis = newRemaining,
                        elapsedMillis = newElapsed,
                        liveWpm = updatedWpm
                    )
                }

                if (newRemaining <= 0L) {
                    finishLevel(completedAllPrompts = false)
                    break
                }
            }
        }
    }

    private fun finishLevel(completedAllPrompts: Boolean) {
        timerJob?.cancel()
        val state = _gameplayState.value
        if (state.result != null) return

        viewModelScope.launch {
            val prevStats = progressRepo.getSnapshotStats(state.level.language)
            val totalCorrectChars = if (completedAllPrompts) {
                state.completedChars
            } else {
                state.completedChars + state.evaluation.statuses.count { it == CharStatus.CORRECT }
            }

            val result = TypingEngine.computeLevelResult(
                level = state.level,
                difficultyMode = state.difficultyMode,
                completedAllPrompts = completedAllPrompts,
                correctChars = totalCorrectChars,
                totalKeystrokes = state.totalKeystrokes,
                correctKeystrokes = state.correctKeystrokes,
                elapsedMs = state.elapsedMillis.coerceAtLeast(1000L),
                timeLimitSeconds = state.timeLimitSeconds,
                maxCombo = state.maxCombo,
                previousBestWpm = prevStats.bestWpm,
                previousHighScore = prevStats.highestScore,
                previousHighestUnlocked = prevStats.highestUnlockedLevel
            )

            progressRepo.recordAttempt(result, LevelCatalog.TOTAL_LEVELS)

            if (result.passed) {
                soundEngine.playLevelSuccess()
                if (result.unlockedNextLevel) {
                    delay(320L)
                    soundEngine.playLevelUp()
                }
            } else {
                soundEngine.playLevelFail()
            }

            _gameplayState.update { it.copy(result = result) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundEngine.stopMusic()
    }
}
