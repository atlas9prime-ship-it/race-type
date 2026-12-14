package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameProgressRepository
import com.example.data.LevelCatalog
import com.example.data.RaceTypeDatabase
import com.example.data.UserPreferencesRepository
import com.example.domain.TypingEngine
import com.example.model.BilingualStrings
import com.example.model.DifficultyMode
import com.example.model.TypingLanguage
import com.example.model.UiLanguage
import com.example.ui.screens.LanguageSetupScreen
import com.example.ui.theme.RaceTypeTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app name and offline manifest permissions are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Race Type", appName)

        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toList() ?: emptyList()
        assertFalse("App must be 100% offline without INTERNET permission", perms.contains(android.Manifest.permission.INTERNET))
    }

    @Test
    fun `ui language and typing language persist independently across all combinations`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserPreferencesRepository(context)

        // Select Persian UI initially -> typing language remains independent (default English)
        repo.selectInitialUiLanguage(UiLanguage.PERSIAN)
        var state = repo.preferencesFlow.first()
        assertTrue(state.hasSelectedInitialLanguage)
        assertEquals(UiLanguage.PERSIAN, state.uiLanguage)
        assertEquals(TypingLanguage.ENGLISH, state.typingLanguage)

        // Change typing language to Persian -> UI stays Persian
        repo.setTypingLanguage(TypingLanguage.PERSIAN)
        state = repo.preferencesFlow.first()
        assertEquals(UiLanguage.PERSIAN, state.uiLanguage)
        assertEquals(TypingLanguage.PERSIAN, state.typingLanguage)

        // Change UI language to English -> typing language MUST stay Persian
        repo.setUiLanguage(UiLanguage.ENGLISH)
        state = repo.preferencesFlow.first()
        assertEquals(UiLanguage.ENGLISH, state.uiLanguage)
        assertEquals(TypingLanguage.PERSIAN, state.typingLanguage)
    }

    @Test
    fun `room database persists Persian and English records independently`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, RaceTypeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = GameProgressRepository(db)

        val faLevel1 = LevelCatalog.getLevel(TypingLanguage.PERSIAN, 1)
        val faResult = TypingEngine.computeLevelResult(
            level = faLevel1,
            difficultyMode = DifficultyMode.ARCADE,
            completedAllPrompts = true,
            correctChars = 25,
            totalKeystrokes = 25,
            correctKeystrokes = 25,
            elapsedMs = 8000L,
            timeLimitSeconds = faLevel1.baseTimeLimitSeconds,
            maxCombo = 12,
            previousBestWpm = 0,
            previousHighScore = 0,
            previousHighestUnlocked = 1
        )
        repo.recordAttempt(faResult, LevelCatalog.TOTAL_LEVELS)

        val faStats = repo.getSnapshotStats(TypingLanguage.PERSIAN)
        val enStats = repo.getSnapshotStats(TypingLanguage.ENGLISH)

        assertEquals(2, faStats.highestUnlockedLevel)
        assertTrue(faStats.totalXp > 0)
        assertEquals(1, enStats.highestUnlockedLevel)
        assertEquals(0, enStats.totalXp)

        db.close()
    }

    @Test
    fun `language setup screen renders CHOOSE YOUR LANGUAGE and selects Persian or English`() {
        var chosen: UiLanguage? = null
        composeRule.setContent {
            RaceTypeTheme(isPersianUi = false) {
                LanguageSetupScreen(onLanguageSelected = { chosen = it })
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(BilingualStrings.English.chooseLanguageTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("choose_ui_persian").performClick()
        assertEquals(UiLanguage.PERSIAN, chosen)
    }
}
