package com.vmapps.cardstudio.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vmCardStudioPrefs: DataStore<Preferences> by preferencesDataStore(name = "vm_card_studio_prefs")

/**
 * Persistent device-local preferences (DataStore).
 * First-screen default language is Hindi (Devanagari).
 */
class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_KEY = stringPreferencesKey("accent_key")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AUTHORITY_CONFIRMED = booleanPreferencesKey("authority_confirmed")
        val UNIT_KEY = stringPreferencesKey("unit_key")
    }

    val preferences: Flow<AppPreferences> = context.vmCardStudioPrefs.data.map { prefs ->
        AppPreferences(
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "hi",
            themeModeKey = prefs[Keys.THEME_MODE] ?: "system",
            accentKey = prefs[Keys.ACCENT_KEY] ?: "green",
            amoledBlack = prefs[Keys.AMOLED_BLACK] ?: false,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            authorityConfirmed = prefs[Keys.AUTHORITY_CONFIRMED] ?: false,
            unitKey = prefs[Keys.UNIT_KEY] ?: "mm"
        )
    }

    suspend fun setLanguage(languageCode: String) {
        context.vmCardStudioPrefs.edit { it[Keys.LANGUAGE_CODE] = languageCode }
    }

    suspend fun setThemeMode(modeKey: String) {
        context.vmCardStudioPrefs.edit { it[Keys.THEME_MODE] = modeKey }
    }

    suspend fun setAccent(accentKey: String) {
        context.vmCardStudioPrefs.edit { it[Keys.ACCENT_KEY] = accentKey }
    }

    suspend fun setAmoledBlack(enabled: Boolean) {
        context.vmCardStudioPrefs.edit { it[Keys.AMOLED_BLACK] = enabled }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.vmCardStudioPrefs.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAuthorityConfirmed(confirmed: Boolean) {
        context.vmCardStudioPrefs.edit { it[Keys.AUTHORITY_CONFIRMED] = confirmed }
    }

    suspend fun setUnitKey(unitKey: String) {
        context.vmCardStudioPrefs.edit { it[Keys.UNIT_KEY] = unitKey }
    }
}
