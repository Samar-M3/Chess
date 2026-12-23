package com.samar.animechess.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.samar.animechess.ui.game.GameScreen
import com.samar.animechess.ui.home.HomeScreen

private enum class AppRoute {
    HOME,
    GAME
}

/**
 * Lightweight Compose navigation without pulling in extra navigation libraries.
 * Scales cleanly as Settings or Match Setup screens are added in later milestones.
 */
@Composable
fun AnimeChessNavHost() {
    var currentRoute by rememberSaveable { mutableStateOf(AppRoute.HOME) }

    BackHandler(enabled = currentRoute != AppRoute.HOME) {
        currentRoute = AppRoute.HOME
    }

    Crossfade(
        targetState = currentRoute,
        label = "appRouteTransition"
    ) { route ->
        when (route) {
            AppRoute.HOME -> {
                HomeScreen(
                    onPlayClick = { currentRoute = AppRoute.GAME }
                )
            }
            AppRoute.GAME -> {
                GameScreen(
                    onBackClick = { currentRoute = AppRoute.HOME }
                )
            }
        }
    }
}
