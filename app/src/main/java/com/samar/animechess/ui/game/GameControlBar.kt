package com.samar.animechess.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samar.animechess.R
import com.samar.animechess.ui.components.GameControlItem
import com.samar.animechess.ui.components.GameIcons

/**
 * Compact studio-grade gameplay control bar sitting cleanly beneath the player panel.
 */
@Composable
fun GameControlBar(
    canUndo: Boolean,
    isGameOver: Boolean,
    onUndoClick: () -> Unit,
    onRestartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GameControlItem(
            label = stringResource(R.string.action_undo),
            icon = GameIcons.Undo,
            enabled = canUndo,
            onClick = onUndoClick,
            modifier = Modifier.weight(1f)
        )

        GameControlItem(
            label = stringResource(R.string.action_restart),
            icon = GameIcons.Restart,
            enabled = true,
            accented = isGameOver,
            onClick = onRestartClick,
            modifier = Modifier.weight(1f)
        )

        GameControlItem(
            label = stringResource(R.string.action_settings),
            icon = GameIcons.Settings,
            enabled = true,
            onClick = onSettingsClick,
            modifier = Modifier.weight(1f)
        )
    }
}
