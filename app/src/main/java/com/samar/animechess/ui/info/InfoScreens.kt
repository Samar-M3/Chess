package com.samar.animechess.ui.info

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samar.animechess.R
import com.samar.animechess.ui.components.AnimeBackground
import com.samar.animechess.ui.components.AnimeCrownEmblem
import com.samar.animechess.ui.components.GameHeaderIconButton
import com.samar.animechess.ui.components.GameIcons
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography

@Composable
fun HowToPlayScreen(
    onBackClick: () -> Unit
) {
    val entries = listOf(
        stringResource(R.string.guide_controls_title) to stringResource(R.string.guide_controls_body),
        stringResource(R.string.guide_indicators_title) to stringResource(R.string.guide_indicators_body),
        stringResource(R.string.guide_special_title) to stringResource(R.string.guide_special_body),
        stringResource(R.string.guide_endings_title) to stringResource(R.string.guide_endings_body)
    )

    AnimeBackground(showHeroArt = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GameHeaderIconButton(
                        icon = GameIcons.Back,
                        contentDescription = stringResource(R.string.action_back),
                        onClick = onBackClick
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.action_how_to_play),
                        style = GameTypography.ScreenTitle,
                        color = GameColors.TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    entries.forEach { (title, body) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = GameColors.BackgroundSecondary.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, GameColors.Hairline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = GameTypography.Title,
                                    color = GameColors.Highlight
                                )
                                Text(
                                    text = body,
                                    style = GameTypography.Body,
                                    color = GameColors.TextSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    onBackClick: () -> Unit
) {
    AnimeBackground(showHeroArt = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GameHeaderIconButton(
                        icon = GameIcons.Back,
                        contentDescription = stringResource(R.string.action_back),
                        onClick = onBackClick
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.action_about),
                        style = GameTypography.ScreenTitle,
                        color = GameColors.TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    AnimeCrownEmblem(modifier = Modifier.size(84.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = GameTypography.ScreenTitle,
                            color = GameColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.app_version_short),
                            style = GameTypography.Figure,
                            color = GameColors.TextMuted
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = GameColors.BackgroundSecondary.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, GameColors.Hairline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.about_concept),
                                style = GameTypography.Body,
                                color = GameColors.TextSecondary
                            )
                            HorizontalDivider(color = GameColors.Hairline)
                            MetaRow(
                                label = stringResource(R.string.about_engine_label),
                                value = stringResource(R.string.about_engine_value)
                            )
                            MetaRow(
                                label = stringResource(R.string.about_ui_label),
                                value = stringResource(R.string.about_ui_value)
                            )
                            MetaRow(
                                label = stringResource(R.string.about_roadmap_label),
                                value = stringResource(R.string.about_roadmap_value)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun MetaRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = GameTypography.BodyMuted,
            color = GameColors.TextMuted
        )
        Text(
            text = value,
            style = GameTypography.BodyMuted,
            color = GameColors.TextPrimary
        )
    }
}
