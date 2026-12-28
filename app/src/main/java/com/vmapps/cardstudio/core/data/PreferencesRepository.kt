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
import kotlinx.coroutines.flow.onEach

private val Context.vmCardStudioPrefs: DataStore<Preferences> by preferencesDataStore(name = "vm_card_studio_prefs")

/**
 * Persistent device-local preferences (DataStore) with a lightweight synchronous
 * SharedPreferences mirror so frame 1 renders with the exact saved theme/language
 * and never flashes on cold start or post-update launch.
 */
class PreferencesRepository(private val context: Context) {

    private val syncPrefs = context.getSharedPreferences("vm_card_studio_prefs_sync", Context.MODE_PRIVATE)

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_KEY = stringPreferencesKey("accent_key")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AUTHORITY_CONFIRMED = booleanPreferencesKey("authority_confirmed")
        val UNIT_KEY = stringPreferencesKey("unit_key")
    }

    fun initialSnapshot(): AppPreferences = AppPreferences(
        languageCode = syncPrefs.getString("language_code", "hi") ?: "hi",
        themeModeKey = syncPrefs.getString("theme_mode", "system") ?: "system",
        accentKey = syncPrefs.getString("accent_key", "green") ?: "green",
        amoledBlack = syncPrefs.getBoolean("amoled_black", false),
        dynamicColor = syncPrefs.getBoolean("dynamic_color", false),
        authorityConfirmed = syncPrefs.getBoolean("authority_confirmed", false),
        unitKey = syncPrefs.getString("unit_key", "mm") ?: "mm"
    )

    private fun mirror(appPrefs: AppPreferences) {
        syncPrefs.edit()
            .putString("language_code", appPrefs.languageCode)
            .putString("theme_mode", appPrefs.themeModeKey)
            .putString("accent_key", appPrefs.accentKey)
            .putBoolean("amoled_black", appPrefs.amoledBlack)
            .putBoolean("dynamic_color", appPrefs.dynamicColor)
            .putBoolean("authority_confirmed", appPrefs.authorityConfirmed)
            .putString("unit_key", appPrefs.unitKey)
            .apply()
    }

    val preferences: Flow<AppPreferences> = context.vmCardStudioPrefs.data
        .map { prefs ->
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
        .onEach { mirror(it) }

    suspend fun setLanguage(languageCode: String) {
        syncPrefs.edit().putString("language_code", languageCode).apply()
        context.vmCardStudioPrefs.edit { it[Keys.LANGUAGE_CODE] = languageCode }
    }

    suspend fun setThemeMode(modeKey: String) {
        syncPrefs.edit().putString("theme_mode", modeKey).apply()
        context.vmCardStudioPrefs.edit { it[Keys.THEME_MODE] = modeKey }
    }

    suspend fun setAccent(accentKey: String) {
        syncPrefs.edit().putString("accent_key", accentKey).apply()
        context.vmCardStudioPrefs.edit { it[Keys.ACCENT_KEY] = accentKey }
    }

    suspend fun setAmoledBlack(enabled: Boolean) {
        syncPrefs.edit().putBoolean("amoled_black", enabled).apply()
        context.vmCardStudioPrefs.edit { it[Keys.AMOLED_BLACK] = enabled }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        syncPrefs.edit().putBoolean("dynamic_color", enabled).apply()
        context.vmCardStudioPrefs.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAuthorityConfirmed(confirmed: Boolean) {
        syncPrefs.edit().putBoolean("authority_confirmed", confirmed).apply()
        context.vmCardStudioPrefs.edit { it[Keys.AUTHORITY_CONFIRMED] = confirmed }
    }

    suspend fun setUnitKey(unitKey: String) {
        syncPrefs.edit().putString("unit_key", unitKey).apply()
        context.vmCardStudioPrefs.edit { it[Keys.UNIT_KEY] = unitKey }
    }
}
