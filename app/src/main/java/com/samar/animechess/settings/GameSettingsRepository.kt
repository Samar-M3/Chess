package com.samar.animechess.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists user preferences locally using SharedPreferences so settings
 * survive app restarts without adding DataStore or external dependencies.
 */
class GameSettingsRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    fun setSoundEnabled(enabled: Boolean) {
        update(_settings.value.copy(soundEnabled = enabled))
    }

    fun setVibrationEnabled(enabled: Boolean) {
        update(_settings.value.copy(vibrationEnabled = enabled))
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        update(_settings.value.copy(animationsEnabled = enabled))
    }

    fun setBoardTheme(theme: BoardTheme) {
        update(_settings.value.copy(boardTheme = theme))
    }

    fun setPieceTheme(theme: PieceTheme) {
        update(_settings.value.copy(pieceTheme = theme))
    }

    private fun readSettings(): GameSettings {
        return GameSettings(
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
            animationsEnabled = prefs.getBoolean(KEY_ANIMATIONS, true),
            boardTheme = BoardTheme.fromId(prefs.getString(KEY_BOARD_THEME, null)),
            pieceTheme = PieceTheme.fromId(prefs.getString(KEY_PIECE_THEME, null))
        )
    }

    private fun update(newSettings: GameSettings) {
        _settings.value = newSettings
        prefs.edit()
            .putBoolean(KEY_SOUND, newSettings.soundEnabled)
            .putBoolean(KEY_VIBRATION, newSettings.vibrationEnabled)
            .putBoolean(KEY_ANIMATIONS, newSettings.animationsEnabled)
            .putString(KEY_BOARD_THEME, newSettings.boardTheme.id)
            .putString(KEY_PIECE_THEME, newSettings.pieceTheme.id)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "animechess_settings"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_VIBRATION = "vibration_enabled"
        const val KEY_ANIMATIONS = "animations_enabled"
        const val KEY_BOARD_THEME = "board_theme"
        const val KEY_PIECE_THEME = "piece_theme"
    }
}
