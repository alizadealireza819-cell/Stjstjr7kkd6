package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AtlasColor
import com.example.data.ColorCategory
import com.example.data.ThemeMode
import com.example.data.toPersianDigits
import com.example.ui.ColorAtlasUiState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.ColorSwatchCard
import com.example.ui.components.ColorSwatchRow

@Composable
fun ExploreScreen(
  uiState: ColorAtlasUiState,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelected: (ColorCategory?) -> Unit,
  onToggleViewMode: () -> Unit,
  onCycleThemeMode: () -> Unit,
  onOpenColorDetail: (AtlasColor) -> Unit,
  onRandomColor: () -> Unit,
  onToggleFavorite: (String) -> Unit,
  onCopyHex: (AtlasColor) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize().statusBarsPadding()) {
    // Editorial Studio Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "اطلس رنگ",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "${uiState.filteredColors.size} رنگ".toPersianDigits(),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Text(
          text = "گنجینه ۶۰ رنگ منتخب برای طراحی و ایده",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onCycleThemeMode,
          modifier = Modifier.testTag("theme_toggle_button"),
        ) {
          Icon(
            imageVector =
              when (uiState.themeMode) {
                ThemeMode.LIGHT -> Icons.Filled.LightMode
                ThemeMode.DARK -> Icons.Filled.DarkMode
                ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
              },
            contentDescription = "تغییر تم (${uiState.themeMode.labelFa})",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }

        IconButton(
          onClick = onToggleViewMode,
          modifier = Modifier.testTag("view_mode_toggle_button"),
        ) {
          Icon(
            imageVector =
              if (uiState.isGridView) Icons.Filled.ViewAgenda else Icons.Filled.GridView,
            contentDescription =
              if (uiState.isGridView) "نمایش لیستی" else "نمایش شبکه‌ای",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Search + Random Inspiration Row
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = Modifier.weight(1f).testTag("search_color_input"),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        placeholder = {
          Text(
            text = "جستجوی نام، حس یا کد HEX…",
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "جستجو",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchQueryChange("") },
              modifier = Modifier.testTag("clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "پاک کردن جستجو",
              )
            }
          }
        },
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
      )

      FilledTonalButton(
        onClick = onRandomColor,
        modifier = Modifier.height(54.dp).testTag("random_color_button"),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = "رنگ تصادفی",
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "شانسی",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Category Chips
    CategoryFilterRow(
      selectedCategory = uiState.selectedCategory,
      onSelectCategory = onCategorySelected,
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Gallery Content
    if (uiState.filteredColors.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Palette,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "رنگی با این مشخصات پیدا نشد",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "عبارت جستجو را تغییر دهید یا فیلتر دسته‌بندی را بردارید.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
              onClick = {
                onSearchQueryChange("")
                onCategorySelected(null)
              },
              modifier = Modifier.testTag("reset_filters_button"),
            ) {
              Text("نمایش همه ۶۰ رنگ")
            }
          }
        }
      }
    } else if (uiState.isGridView) {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(uiState.filteredColors, key = { it.id }) { color ->
          ColorSwatchCard(
            color = color,
            isFavorite = color.id in uiState.favoriteIds,
            onClick = { onOpenColorDetail(color) },
            onToggleFavorite = { onToggleFavorite(color.id) },
            onCopyHex = { onCopyHex(color) },
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(uiState.filteredColors, key = { it.id }) { color ->
          ColorSwatchRow(
            color = color,
            isFavorite = color.id in uiState.favoriteIds,
            onClick = { onOpenColorDetail(color) },
            onToggleFavorite = { onToggleFavorite(color.id) },
            onCopyHex = { onCopyHex(color) },
          )
        }
      }
    }
  }
}
