package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.BilingualStrings
import com.example.model.TypingLanguage
import com.example.ui.RaceTypeViewModel
import com.example.ui.components.ArcadeBackground
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LanguageSetupScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RaceTypeTheme

object RaceTypeRoutes {
    const val LANGUAGE_SETUP = "language_setup"
    const val MAIN_MENU = "main_menu"
    const val LEVEL_SELECT = "level_select"
    const val GAMEPLAY = "gameplay/{language}/{level}"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"

    fun gameplay(language: TypingLanguage, level: Int): String =
        "gameplay/${language.code}/$level"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            RaceTypeApp()
        }
    }
}

@Composable
fun RaceTypeApp(viewModel: RaceTypeViewModel = viewModel()) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val activeProgress by viewModel.activeProgress.collectAsStateWithLifecycle()
    val persianProgress by viewModel.persianProgress.collectAsStateWithLifecycle()
    val englishProgress by viewModel.englishProgress.collectAsStateWithLifecycle()
    val allRecentSessions by viewModel.allRecentSessions.collectAsStateWithLifecycle()
    val gameplayState by viewModel.gameplayState.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.soundEngine.stopMusic()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isPersianUi = prefs.uiLanguage.isRtl
    val strings = BilingualStrings.forLanguage(prefs.uiLanguage)
    val layoutDirection = if (isPersianUi) LayoutDirection.Rtl else LayoutDirection.Ltr

    RaceTypeTheme(isPersianUi = isPersianUi) {
        if (!prefs.isLoaded) {
            ArcadeBackground(crtEffectsEnabled = true) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonGreen)
                }
            }
            return@RaceTypeTheme
        }

        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            val navController = rememberNavController()
            val startDestination = if (prefs.hasSelectedInitialLanguage) {
                RaceTypeRoutes.MAIN_MENU
            } else {
                RaceTypeRoutes.LANGUAGE_SETUP
            }

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(RaceTypeRoutes.LANGUAGE_SETUP) {
                    LanguageSetupScreen(
                        onLanguageSelected = { selectedUiLang ->
                            viewModel.selectInitialUiLanguage(selectedUiLang)
                            navController.navigate(RaceTypeRoutes.MAIN_MENU) {
                                popUpTo(RaceTypeRoutes.LANGUAGE_SETUP) { inclusive = true }
                            }
                        }
                    )
                }

                composable(RaceTypeRoutes.MAIN_MENU) {
                    MainMenuScreen(
                        prefs = prefs,
                        activeProgress = activeProgress,
                        strings = strings,
                        onPlayCurrentLevel = { lang, level ->
                            viewModel.soundEngine.playUiTap()
                            viewModel.startLevel(lang, level)
                            navController.navigate(RaceTypeRoutes.gameplay(lang, level))
                        },
                        onSelectTypingLanguage = { viewModel.setTypingLanguage(it) },
                        onOpenLevels = {
                            viewModel.soundEngine.playUiTap()
                            navController.navigate(RaceTypeRoutes.LEVEL_SELECT)
                        },
                        onOpenStats = {
                            viewModel.soundEngine.playUiTap()
                            navController.navigate(RaceTypeRoutes.STATISTICS)
                        },
                        onOpenSettings = {
                            viewModel.soundEngine.playUiTap()
                            navController.navigate(RaceTypeRoutes.SETTINGS)
                        }
                    )
                }

                composable(RaceTypeRoutes.LEVEL_SELECT) {
                    LevelSelectScreen(
                        prefs = prefs,
                        progressBundle = activeProgress,
                        strings = strings,
                        onSelectTypingLanguage = { viewModel.setTypingLanguage(it) },
                        onStartLevel = { lang, level ->
                            viewModel.soundEngine.playUiTap()
                            viewModel.startLevel(lang, level)
                            navController.navigate(RaceTypeRoutes.gameplay(lang, level))
                        },
                        onBack = {
                            viewModel.soundEngine.playUiTap()
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = RaceTypeRoutes.GAMEPLAY,
                    arguments = listOf(
                        navArgument("language") { type = NavType.StringType },
                        navArgument("level") { type = NavType.IntType }
                    )
                ) {
                    GameplayScreen(
                        state = gameplayState,
                        prefs = prefs,
                        strings = strings,
                        onEnterScreen = { viewModel.onEnterGameplay() },
                        onLeaveScreen = { viewModel.onLeaveGameplay() },
                        onTypedInputChanged = { viewModel.onTypedInputChanged(it) },
                        onSwitchLanguage = { viewModel.switchLanguageInGameplay(it) },
                        onTogglePause = { viewModel.togglePause(it) },
                        onReplay = {
                            val current = gameplayState.level
                            viewModel.startLevel(current.language, current.number)
                        },
                        onNextLevel = { nextLevelNum ->
                            val lang = gameplayState.level.language
                            viewModel.startLevel(lang, nextLevelNum)
                        },
                        onExitToLevels = {
                            viewModel.soundEngine.playUiTap()
                            navController.navigate(RaceTypeRoutes.LEVEL_SELECT) {
                                popUpTo(RaceTypeRoutes.MAIN_MENU) { inclusive = false }
                            }
                        },
                        onExitToMenu = {
                            viewModel.soundEngine.playUiTap()
                            navController.popBackStack(RaceTypeRoutes.MAIN_MENU, inclusive = false)
                        }
                    )
                }

                composable(RaceTypeRoutes.STATISTICS) {
                    StatisticsScreen(
                        prefs = prefs,
                        persianProgress = persianProgress,
                        englishProgress = englishProgress,
                        allRecentSessions = allRecentSessions,
                        strings = strings,
                        onBack = {
                            viewModel.soundEngine.playUiTap()
                            navController.popBackStack()
                        }
                    )
                }

                composable(RaceTypeRoutes.SETTINGS) {
                    SettingsScreen(
                        prefs = prefs,
                        strings = strings,
                        onSetUiLanguage = { viewModel.setUiLanguage(it) },
                        onSetTypingLanguage = { viewModel.setTypingLanguage(it) },
                        onSetSoundEnabled = { viewModel.setSoundEnabled(it) },
                        onSetMusicEnabled = { viewModel.setMusicEnabled(it) },
                        onSetVibrationEnabled = { viewModel.setVibrationEnabled(it) },
                        onSetCrtEnabled = { viewModel.setCrtEffectsEnabled(it) },
                        onSetDifficultyMode = { viewModel.setDifficultyMode(it) },
                        onResetProgress = { done -> viewModel.resetAllProgress(done) },
                        onBack = {
                            viewModel.soundEngine.playUiTap()
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}
