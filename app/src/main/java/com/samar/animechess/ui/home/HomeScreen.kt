package com.samar.animechess.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samar.animechess.R
import com.samar.animechess.ui.components.AnimeBackground
import com.samar.animechess.ui.components.AnimeCrownEmblem
import com.samar.animechess.ui.components.AnimePrimaryButton
import com.samar.animechess.ui.components.AnimeSecondaryButton
import com.samar.animechess.ui.components.GameIcons
import com.samar.animechess.ui.theme.AnimeChessTheme
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onPlayClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onHowToPlayClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    animationsEnabled: Boolean = true
) {
    val contentAlpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val contentOffsetY = remember { Animatable(if (animationsEnabled) 18f else 0f) }

    LaunchedEffect(animationsEnabled) {
        if (animationsEnabled) {
            launch {
                contentAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                )
            }
            launch {
                contentOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                )
            }
        } else {
            contentAlpha.snapTo(1f)
            contentOffsetY.snapTo(0f)
        }
    }

    AnimeBackground(showHeroArt = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 28.dp, vertical = 24.dp)
                    .graphicsLayer {
                        alpha = contentAlpha.value
                        translationY = contentOffsetY.value
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Subtle top edition meta line
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_edition_label),
                        style = GameTypography.Figure,
                        color = GameColors.TextMuted
                    )
                    Text(
                        text = stringResource(R.string.app_version_short),
                        style = GameTypography.Figure,
                        color = GameColors.TextMuted
                    )
                }

                // Hero crest & wordmark framed inside the celestial astrolabe
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    AnimeCrownEmblem(
                        modifier = Modifier.size(104.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = GameTypography.DisplayLogo,
                        color = GameColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, GameColors.Highlight.copy(alpha = 0.65f))
                                    )
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = GameTypography.Body,
                            color = GameColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(GameColors.Highlight.copy(alpha = 0.65f), Color.Transparent)
                                    )
                                )
                        )
                    }
                }

                // Primary and secondary menu cluster over the calm lower horizon
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimePrimaryButton(
                        text = stringResource(R.string.action_play),
                        leadingIcon = GameIcons.Play,
                        onClick = onPlayClick
                    )

                    AnimeSecondaryButton(
                        text = stringResource(R.string.action_settings),
                        leadingIcon = GameIcons.Settings,
                        onClick = onSettingsClick
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimeSecondaryButton(
                            text = stringResource(R.string.action_how_to_play),
                            leadingIcon = GameIcons.Book,
                            onClick = onHowToPlayClick,
                            modifier = Modifier.weight(1f)
                        )
                        AnimeSecondaryButton(
                            text = stringResource(R.string.action_about),
                            leadingIcon = GameIcons.Info,
                            onClick = onAboutClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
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
