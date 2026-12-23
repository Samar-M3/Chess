package com.samar.animechess.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samar.animechess.R
import com.samar.animechess.ui.components.AnimeBackground
import com.samar.animechess.ui.components.AnimeCrownEmblem
import com.samar.animechess.ui.components.AnimePrimaryButton
import com.samar.animechess.ui.components.AnimeSecondaryButton
import com.samar.animechess.ui.theme.AnimeChessTheme
import com.samar.animechess.ui.theme.CrimsonPrimary
import com.samar.animechess.ui.theme.ElevatedSurface
import com.samar.animechess.ui.theme.MoonlightGold
import com.samar.animechess.ui.theme.TextPrimary
import com.samar.animechess.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onPlayClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val playMessage = stringResource(R.string.milestone_play_message)
    val settingsMessage = stringResource(R.string.milestone_settings_message)

    AnimeBackground {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedSurface,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top branding area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 72.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimeCrownEmblem(
                        modifier = Modifier.size(96.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Accent divider rule
                    Box(
                        modifier = Modifier
                            .width(88.dp)
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        CrimsonPrimary,
                                        MoonlightGold,
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.home_subtitle).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary
                    )
                }

                // Bottom action area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnimePrimaryButton(
                        text = stringResource(R.string.action_play),
                        onClick = {
                            if (onPlayClick != null) {
                                onPlayClick()
                            } else {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(playMessage)
                                }
                            }
                        }
                    )

                    AnimeSecondaryButton(
                        text = stringResource(R.string.action_settings),
                        onClick = {
                            if (onSettingsClick != null) {
                                onSettingsClick()
                            } else {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(settingsMessage)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    AnimeChessTheme {
        HomeScreen()
    }
}
