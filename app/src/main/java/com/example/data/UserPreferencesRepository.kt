package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "color_atlas_prefs")

enum class ThemeMode(val labelFa: String) {
  SYSTEM("خودکار"),
  LIGHT("روز"),
  DARK("شب"),
}

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
    val IS_GRID_VIEW = booleanPreferencesKey("is_grid_view")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val favoriteIdsFlow: Flow<Set<String>> =
    context.dataStore.data.map { prefs -> prefs[Keys.FAVORITE_IDS] ?: setOf("c31", "c10", "c01", "c16") }

  val isGridViewFlow: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.IS_GRID_VIEW] ?: true }

  val themeModeFlow: Flow<ThemeMode> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
      runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

  suspend fun toggleFavorite(colorId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_IDS] ?: setOf("c31", "c10", "c01", "c16")
      prefs[Keys.FAVORITE_IDS] =
        if (colorId in current) current - colorId else current + colorId
    }
  }

  suspend fun setGridView(isGrid: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.IS_GRID_VIEW] = isGrid }
  }

  suspend fun cycleThemeMode() {
    context.dataStore.edit { prefs ->
      val current =
        runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
          .getOrDefault(ThemeMode.SYSTEM)
      val next =
        when (current) {
          ThemeMode.SYSTEM -> ThemeMode.LIGHT
          ThemeMode.LIGHT -> ThemeMode.DARK
          ThemeMode.DARK -> ThemeMode.SYSTEM
        }
      prefs[Keys.THEME_MODE] = next.name
    }
  }
}
