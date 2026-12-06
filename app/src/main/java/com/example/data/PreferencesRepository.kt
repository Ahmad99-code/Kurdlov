package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kurdlov_prefs")

enum class AppLanguage {
  ENGLISH,
  KURDISH,
}

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

data class UserPreferences(
  val language: AppLanguage = AppLanguage.ENGLISH,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val immersiveChat: Boolean = false,
  val keepScreenAwake: Boolean = false,
)

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val IMMERSIVE_CHAT = booleanPreferencesKey("immersive_chat")
    val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      val language =
        runCatching { AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.name) }
          .getOrDefault(AppLanguage.ENGLISH)
      val themeMode =
        runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
          .getOrDefault(ThemeMode.SYSTEM)
      UserPreferences(
        language = language,
        themeMode = themeMode,
        immersiveChat = prefs[Keys.IMMERSIVE_CHAT] ?: false,
        keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: false,
      )
    }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setThemeMode(themeMode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
  }

  suspend fun setImmersiveChat(enabled: Boolean) {
    context.dataStore.edit { it[Keys.IMMERSIVE_CHAT] = enabled }
  }

  suspend fun setKeepScreenAwake(enabled: Boolean) {
    context.dataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
  }
}
