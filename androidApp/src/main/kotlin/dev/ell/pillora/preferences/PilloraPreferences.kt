package dev.ell.pillora.preferences

import android.content.Context
import android.content.SharedPreferences
import android.media.RingtoneManager
import android.net.Uri
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object PilloraPreferences {

    private const val PREFS_NAME = "pillora_user_settings"

    const val KEY_REMINDERS_ENABLED = "key_reminders_enabled"
    const val KEY_SOUND_ENABLED = "key_sound_enabled"
    const val KEY_SELECTED_SOUND_TITLE = "key_selected_sound_title"
    const val KEY_SELECTED_SOUND_URI = "key_selected_sound_uri"
    const val KEY_VIBRATION_ENABLED = "key_vibration_enabled"
    const val KEY_SNOOZE_MINUTES = "key_snooze_minutes"
    const val KEY_THEME_MODE = "key_theme_mode"

    const val THEME_SYSTEM = "SYSTEM"
    const val THEME_LIGHT = "LIGHT"
    const val THEME_DARK = "DARK"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isRemindersEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_REMINDERS_ENABLED, true)
    }

    fun setRemindersEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply()
    }

    fun isSoundEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_SOUND_ENABLED, true)
    }

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun getSelectedSoundTitle(context: Context): String {
        return getPrefs(context).getString(KEY_SELECTED_SOUND_TITLE, "Default Notification") ?: "Default Notification"
    }

    fun getSelectedSoundUri(context: Context): Uri? {
        val uriStr = getPrefs(context).getString(KEY_SELECTED_SOUND_URI, null)
        return if (uriStr != null) {
            Uri.parse(uriStr)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
    }

    fun setSelectedSound(context: Context, title: String, uri: Uri?) {
        getPrefs(context).edit()
            .putString(KEY_SELECTED_SOUND_TITLE, title)
            .putString(KEY_SELECTED_SOUND_URI, uri?.toString())
            .apply()
    }

    fun isVibrationEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_VIBRATION_ENABLED, true)
    }

    fun setVibrationEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply()
    }

    fun getSnoozeMinutes(context: Context): Int {
        return getPrefs(context).getInt(KEY_SNOOZE_MINUTES, 10)
    }

    fun setSnoozeMinutes(context: Context, minutes: Int) {
        getPrefs(context).edit().putInt(KEY_SNOOZE_MINUTES, minutes).apply()
    }

    fun getThemeMode(context: Context): String {
        return getPrefs(context).getString(KEY_THEME_MODE, THEME_SYSTEM) ?: THEME_SYSTEM
    }

    fun setThemeMode(context: Context, mode: String) {
        getPrefs(context).edit().putString(KEY_THEME_MODE, mode).apply()
    }

    fun getThemeModeFlow(context: Context): Flow<String> = callbackFlow {
        val prefs = getPrefs(context)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_THEME_MODE) {
                trySend(getThemeMode(context))
            }
        }
        trySend(getThemeMode(context))
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
}
