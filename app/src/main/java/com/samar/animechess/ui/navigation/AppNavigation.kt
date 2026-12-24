package com.samar.animechess.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.samar.animechess.settings.GameFeedbackManager
import com.samar.animechess.settings.GameSettingsRepository
import com.samar.animechess.settings.SoundCue
import com.samar.animechess.ui.game.GameScreen
import com.samar.animechess.ui.game.GameViewModel
import com.samar.animechess.ui.home.HomeScreen
import com.samar.animechess.ui.info.AboutScreen
import com.samar.animechess.ui.info.HowToPlayScreen
import com.samar.animechess.ui.settings.SettingsScreen

private enum class AppRoute {
    HOME,
    GAME,
    SETTINGS,
    HOW_TO_PLAY,
    ABOUT
}

/**
 * Lightweight stack-based Compose navigation without extra dependencies.
 * Keeps [GameViewModel] alive across Home -> Game -> Settings -> Back transitions
 * so opening Settings mid-match never loses board progress.
 */
@Composable
fun AnimeChessNavHost() {
    val context = LocalContext.current
    val settingsRepository = remember(context) { GameSettingsRepository(context) }
    val feedbackManager = remember(context) { GameFeedbackManager(context) }
    val settings by settingsRepository.settings.collectAsState()
    val gameViewModel: GameViewModel = viewModel()

    DisposableEffect(feedbackManager) {
        onDispose { feedbackManager.release() }
    }

    // Track navigation stack as a comma-separated string so rememberSaveable works cleanly.
    var routeStackRaw by rememberSaveable { mutableStateOf(AppRoute.HOME.name) }
    val routeStack = routeStackRaw.split(",").mapNotNull { name ->
        AppRoute.entries.firstOrNull { it.name == name }
    }.ifEmpty { listOf(AppRoute.HOME) }
    val currentRoute = routeStack.last()

    fun navigateTo(route: AppRoute) {
        if (currentRoute == route) return
        routeStackRaw = (routeStack + route).joinToString(",") { it.name }
    }

    fun navigateBack() {
        if (routeStack.size > 1) {
            routeStackRaw = routeStack.dropLast(1).joinToString(",") { it.name }
        }
    }

    fun triggerCue(cue: SoundCue) {
        feedbackManager.playCue(cue, settings)
    }

    BackHandler(enabled = routeStack.size > 1) {
        triggerCue(SoundCue.BUTTON)
        navigateBack()
    }

    AnimatedContent(
        targetState = currentRoute,
        transitionSpec = {
            if (settings.animationsEnabled) {
                val isForward = targetState.ordinal >= initialState.ordinal
                val slideIn = if (isForward) {
                    slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 14 }
                } else {
                    slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 14 }
                }
                val slideOut = if (isForward) {
                    slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { -it / 18 }
                } else {
                    slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 18 }
                }
                (fadeIn(tween(220)) + slideIn) togetherWith (fadeOut(tween(170)) + slideOut)
            } else {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            }
        },
        label = "appRouteTransition"
    ) { route ->
        when (route) {
            AppRoute.HOME -> {
                HomeScreen(
                    animationsEnabled = settings.animationsEnabled,
                    onPlayClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateTo(AppRoute.GAME)
                    },
                    onSettingsClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateTo(AppRoute.SETTINGS)
                    },
                    onHowToPlayClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateTo(AppRoute.HOW_TO_PLAY)
                    },
                    onAboutClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateTo(AppRoute.ABOUT)
                    }
                )
            }
            AppRoute.GAME -> {
                GameScreen(
                    viewModel = gameViewModel,
                    settings = settings,
                    onFeedbackCue = ::triggerCue,
                    onBackClick = { navigateBack() },
                    onSettingsClick = { navigateTo(AppRoute.SETTINGS) }
                )
            }
            AppRoute.SETTINGS -> {
                SettingsScreen(
                    settings = settings,
                    onSoundChange = { enabled ->
                        settingsRepository.setSoundEnabled(enabled)
                        if (enabled) feedbackManager.playCue(SoundCue.BUTTON, settings.copy(soundEnabled = true))
                    },
                    onVibrationChange = { enabled ->
                        settingsRepository.setVibrationEnabled(enabled)
                        if (enabled) feedbackManager.playCue(SoundCue.BUTTON, settings.copy(vibrationEnabled = true))
                    },
                    onAnimationsChange = { enabled ->
                        settingsRepository.setAnimationsEnabled(enabled)
                        triggerCue(SoundCue.BUTTON)
                    },
                    onBoardThemeChange = { theme ->
                        settingsRepository.setBoardTheme(theme)
                        triggerCue(SoundCue.BUTTON)
                    },
                    onPieceThemeChange = { theme ->
                        settingsRepository.setPieceTheme(theme)
                        triggerCue(SoundCue.BUTTON)
                    },
                    onAboutClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateTo(AppRoute.ABOUT)
                    },
                    onBackClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateBack()
                    }
                )
            }
            AppRoute.HOW_TO_PLAY -> {
                HowToPlayScreen(
                    onBackClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateBack()
                    }
                )
            }
            AppRoute.ABOUT -> {
                AboutScreen(
                    onBackClick = {
                        triggerCue(SoundCue.BUTTON)
                        navigateBack()
                    }
                )
            }
        }
    }
}
