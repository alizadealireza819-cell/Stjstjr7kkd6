package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AtlasColor
import com.example.data.AtlasColorsRepository
import com.example.data.ColorCategory
import com.example.data.ThemeMode
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudioSlot(
  val color: AtlasColor,
  val isLocked: Boolean = false,
)

data class ColorAtlasUiState(
  val allColors: List<AtlasColor> = AtlasColorsRepository.allColors,
  val filteredColors: List<AtlasColor> = AtlasColorsRepository.allColors,
  val searchQuery: String = "",
  val selectedCategory: ColorCategory? = null,
  val favoriteIds: Set<String> = emptySet(),
  val isGridView: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val studioSlots: List<StudioSlot> = emptyList(),
) {
  val favoriteColors: List<AtlasColor>
    get() = allColors.filter { it.id in favoriteIds }
}

class ColorAtlasViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepository = UserPreferencesRepository(application.applicationContext)

  private val searchQuery = MutableStateFlow("")
  private val selectedCategory = MutableStateFlow<ColorCategory?>(null)
  private val studioSlots =
    MutableStateFlow(
      listOf(
        StudioSlot(AtlasColorsRepository.findById("c31") ?: AtlasColorsRepository.allColors[0]),
        StudioSlot(AtlasColorsRepository.findById("c10") ?: AtlasColorsRepository.allColors[9]),
        StudioSlot(AtlasColorsRepository.findById("c54") ?: AtlasColorsRepository.allColors[53]),
        StudioSlot(AtlasColorsRepository.findById("c36") ?: AtlasColorsRepository.allColors[35]),
      )
    )

  val uiState: StateFlow<ColorAtlasUiState> =
    combine(
      searchQuery,
      selectedCategory,
      prefsRepository.favoriteIdsFlow,
      prefsRepository.isGridViewFlow,
      prefsRepository.themeModeFlow,
      studioSlots,
    ) { values ->
      val query = values[0] as String
      val category = values[1] as ColorCategory?
      @Suppress("UNCHECKED_CAST")
      val favorites = values[2] as Set<String>
      val isGrid = values[3] as Boolean
      val theme = values[4] as ThemeMode
      @Suppress("UNCHECKED_CAST")
      val slots = values[5] as List<StudioSlot>

      val trimmed = query.trim()
      val filtered =
        AtlasColorsRepository.allColors.filter { color ->
          val matchesCategory = category == null || color.category == category
          val matchesQuery =
            trimmed.isEmpty() ||
              color.persianName.contains(trimmed, ignoreCase = true) ||
              color.englishName.contains(trimmed, ignoreCase = true) ||
              color.hex.contains(trimmed, ignoreCase = true) ||
              color.moodTag.contains(trimmed, ignoreCase = true) ||
              color.formattedNumber.contains(trimmed)
          matchesCategory && matchesQuery
        }

      ColorAtlasUiState(
        allColors = AtlasColorsRepository.allColors,
        filteredColors = filtered,
        searchQuery = query,
        selectedCategory = category,
        favoriteIds = favorites,
        isGridView = isGrid,
        themeMode = theme,
        studioSlots = slots,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = ColorAtlasUiState(studioSlots = studioSlots.value),
    )

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query
  }

  fun onCategorySelected(category: ColorCategory?) {
    selectedCategory.value = category
  }

  fun toggleFavorite(colorId: String) {
    viewModelScope.launch { prefsRepository.toggleFavorite(colorId) }
  }

  fun toggleViewMode() {
    viewModelScope.launch { prefsRepository.setGridView(!uiState.value.isGridView) }
  }

  fun cycleThemeMode() {
    viewModelScope.launch { prefsRepository.cycleThemeMode() }
  }

  fun randomColor(): AtlasColor {
    val pool = uiState.value.filteredColors.ifEmpty { AtlasColorsRepository.allColors }
    return pool.random()
  }

  fun toggleSlotLock(index: Int) {
    val current = studioSlots.value.toMutableList()
    if (index in current.indices) {
      current[index] = current[index].copy(isLocked = !current[index].isLocked)
      studioSlots.value = current
    }
  }

  fun replaceSlotColor(index: Int, color: AtlasColor) {
    val current = studioSlots.value.toMutableList()
    if (index in current.indices) {
      current[index] = current[index].copy(color = color)
      studioSlots.value = current
    }
  }

  fun generateStudioPalette() {
    val current = studioSlots.value.toMutableList()
    val usedIds = current.filter { it.isLocked }.map { it.color.id }.toMutableSet()
    val pool = AtlasColorsRepository.allColors.shuffled()
    for (i in current.indices) {
      if (!current[i].isLocked) {
        val nextColor = pool.firstOrNull { it.id !in usedIds } ?: pool[i % pool.size]
        usedIds.add(nextColor.id)
        current[i] = StudioSlot(color = nextColor, isLocked = false)
      }
    }
    studioSlots.value = current
  }

  fun loadHarmonyPaletteFromColor(baseColor: AtlasColor) {
    val harmonies = baseColor.harmonies()
    val comp = AtlasColorsRepository.findClosestAtlasColor(harmonies.complementaryHex, baseColor.id)
    val ana =
      AtlasColorsRepository.findClosestAtlasColor(harmonies.analogousHexes.first, baseColor.id)
    val neutral =
      AtlasColorsRepository.allColors
        .filter { it.category == ColorCategory.NEUTRALS && it.id != baseColor.id }
        .random()

    val chosen = listOf(baseColor, comp, ana, neutral).distinctBy { it.id }.toMutableList()
    while (chosen.size < 4) {
      val extra = AtlasColorsRepository.allColors.first { c -> chosen.none { it.id == c.id } }
      chosen.add(extra)
    }
    studioSlots.value = chosen.map { StudioSlot(it, isLocked = false) }
  }
}
