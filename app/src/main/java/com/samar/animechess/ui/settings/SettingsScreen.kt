package com.samar.animechess.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samar.animechess.R
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessPieceType
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.settings.BoardTheme
import com.samar.animechess.settings.GameSettings
import com.samar.animechess.settings.PieceTheme
import com.samar.animechess.ui.components.AnimeBackground
import com.samar.animechess.ui.components.GameHeaderIconButton
import com.samar.animechess.ui.components.GameIcons
import com.samar.animechess.ui.game.ChessPieceGlyph
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onAnimationsChange: (Boolean) -> Unit,
    onBoardThemeChange: (BoardTheme) -> Unit,
    onPieceThemeChange: (PieceTheme) -> Unit,
    onAboutClick: () -> Unit,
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
                // Header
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
                        text = stringResource(R.string.action_settings),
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
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Feedback & motion toggles
                    SettingsSection(title = stringResource(R.string.settings_section_experience)) {
                        SettingsToggleRow(
                            icon = if (settings.soundEnabled) GameIcons.SoundOn else GameIcons.SoundOff,
                            title = stringResource(R.string.settings_sound),
                            subtitle = stringResource(R.string.settings_sound_desc),
                            checked = settings.soundEnabled,
                            onCheckedChange = onSoundChange
                        )
                        SectionDivider()
                        SettingsToggleRow(
                            icon = GameIcons.Vibrate,
                            title = stringResource(R.string.settings_vibration),
                            subtitle = stringResource(R.string.settings_vibration_desc),
                            checked = settings.vibrationEnabled,
                            onCheckedChange = onVibrationChange
                        )
                        SectionDivider()
                        SettingsToggleRow(
                            icon = GameIcons.Motion,
                            title = stringResource(R.string.settings_animations),
                            subtitle = stringResource(R.string.settings_animations_desc),
                            checked = settings.animationsEnabled,
                            onCheckedChange = onAnimationsChange
                        )
                    }

                    // Board theme selector
                    SettingsSection(title = stringResource(R.string.settings_section_board_theme)) {
                        BoardTheme.entries.forEachIndexed { index, theme ->
                            if (index > 0) SectionDivider()
                            BoardThemeOptionRow(
                                theme = theme,
                                selected = settings.boardTheme == theme,
                                onClick = { onBoardThemeChange(theme) }
                            )
                        }
                    }

                    // Piece theme selector
                    SettingsSection(title = stringResource(R.string.settings_section_piece_theme)) {
                        PieceTheme.entries.forEachIndexed { index, theme ->
                            if (index > 0) SectionDivider()
                            PieceThemeOptionRow(
                                theme = theme,
                                selected = settings.pieceTheme == theme,
                                boardTheme = settings.boardTheme,
                                onClick = { onPieceThemeChange(theme) }
                            )
                        }
                    }

                    // About AnimeChess row
                    SettingsSection(title = stringResource(R.string.settings_section_about)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onAboutClick)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = GameIcons.Info,
                                contentDescription = null,
                                tint = GameColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.about_title),
                                    style = GameTypography.Title.copy(fontSize = 15.sp),
                                    color = GameColors.TextPrimary
                                )
                                Text(
                                    text = stringResource(R.string.about_subtitle_short),
                                    style = GameTypography.BodyMuted,
                                    color = GameColors.TextSecondary
                                )
                            }
                            Text(
                                text = stringResource(R.string.app_version_short),
                                style = GameTypography.Figure,
                                color = GameColors.TextMuted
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
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = GameTypography.SectionTitle,
            color = GameColors.TextSecondary,
            modifier = Modifier.padding(start = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = GameColors.BackgroundSecondary.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, GameColors.Hairline)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) GameColors.PrimarySoft else GameColors.TextMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = GameTypography.Title.copy(fontSize = 15.sp),
                color = GameColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = GameTypography.BodyMuted,
                color = GameColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GameColors.TextPrimary,
                checkedTrackColor = GameColors.Primary,
                checkedBorderColor = GameColors.Primary,
                uncheckedThumbColor = GameColors.TextSecondary,
                uncheckedTrackColor = GameColors.Surface,
                uncheckedBorderColor = GameColors.HairlineStrong
            )
        )
    }
}

@Composable
private fun BoardThemeOptionRow(
    theme: BoardTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Live 2x2 swatch preview
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(
                    width = 1.dp,
                    color = if (selected) theme.frameAccent else GameColors.HairlineStrong,
                    shape = RoundedCornerShape(6.dp)
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(theme.lightSquare))
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(theme.darkSquare))
                }
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(theme.darkSquare))
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(theme.lightSquare))
                }
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = theme.displayName,
            style = GameTypography.Title.copy(fontSize = 15.sp),
            color = if (selected) GameColors.TextPrimary else GameColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )

        if (selected) {
            Icon(
                imageVector = GameIcons.Check,
                contentDescription = stringResource(R.string.cd_selected),
                tint = GameColors.Highlight,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PieceThemeOptionRow(
    theme: PieceTheme,
    selected: Boolean,
    boardTheme: BoardTheme,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Live preview of White & Black kings on the active board squares
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .border(
                    width = 1.dp,
                    color = if (selected) GameColors.Highlight else GameColors.HairlineStrong,
                    shape = RoundedCornerShape(6.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(boardTheme.darkSquare),
                contentAlignment = Alignment.Center
            ) {
                ChessPieceGlyph(
                    piece = ChessPiece(ChessSide.WHITE, ChessPieceType.KING),
                    fontSize = 20.sp,
                    pieceTheme = theme
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(boardTheme.lightSquare),
                contentAlignment = Alignment.Center
            ) {
                ChessPieceGlyph(
                    piece = ChessPiece(ChessSide.BLACK, ChessPieceType.QUEEN),
                    fontSize = 20.sp,
                    pieceTheme = theme
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = theme.displayName,
            style = GameTypography.Title.copy(fontSize = 15.sp),
            color = if (selected) GameColors.TextPrimary else GameColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )

        if (selected) {
            Icon(
                imageVector = GameIcons.Check,
                contentDescription = stringResource(R.string.cd_selected),
                tint = GameColors.Highlight,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        color = GameColors.Hairline,
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
