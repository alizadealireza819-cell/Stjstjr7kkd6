package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AtlasColor
import com.example.data.ColorCategory
import com.example.data.toPersianDigits
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ColorSwatchCard(
  color: AtlasColor,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onCopyHex: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val contentOnSwatch = if (color.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("swatch_card_${color.id}"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(126.dp)
            .padding(8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.composeColor)
      ) {
        // Swatch index badge
        Surface(
          modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
          shape = RoundedCornerShape(8.dp),
          color = contentOnSwatch.copy(alpha = 0.16f),
        ) {
          Text(
            text = color.formattedNumber.toPersianDigits(),
            style = MaterialTheme.typography.labelMedium,
            color = contentOnSwatch,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }

        // Favorite toggle with full 48dp touch target
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.align(Alignment.TopEnd).testTag("favorite_btn_${color.id}"),
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "حذف از برگزیده‌ها" else "افزودن به برگزیده‌ها",
            tint = if (isFavorite) Color(0xFFFF4D6D) else contentOnSwatch.copy(alpha = 0.9f),
            modifier = Modifier.size(22.dp),
          )
        }

        // Subtle mood pill bottom start
        Surface(
          modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
          shape = RoundedCornerShape(8.dp),
          color = contentOnSwatch.copy(alpha = 0.14f),
        ) {
          Text(
            text = color.moodTag,
            style = MaterialTheme.typography.bodySmall,
            color = contentOnSwatch,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }

      Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 2.dp)) {
        Text(
          text = color.persianName,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = color.englishName,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CopyableHexChip(hex = color.hex, onClick = onCopyHex)
        }
      }
    }
  }
}

@Composable
fun ColorSwatchRow(
  color: AtlasColor,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onCopyHex: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val contentOnSwatch = if (color.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("swatch_row_${color.id}"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color.composeColor),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = color.formattedNumber.toPersianDigits(),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = contentOnSwatch,
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = color.persianName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = color.moodTag,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = "${color.englishName}  •  ${color.category.titleFa}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CopyableHexChip(hex = color.hex, onClick = onCopyHex)
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = "RGB(${color.rgbString})",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier.testTag("favorite_row_btn_${color.id}"),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = if (isFavorite) "حذف از برگزیده‌ها" else "افزودن به برگزیده‌ها",
          tint =
            if (isFavorite) Color(0xFFFF4D6D)
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun CopyableHexChip(
  hex: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Surface(
      onClick = onClick,
      modifier = modifier,
      shape = RoundedCornerShape(8.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = hex,
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Icon(
          imageVector = Icons.Filled.ContentCopy,
          contentDescription = "کپی کد $hex",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(12.dp),
        )
      }
    }
  }
}

@Composable
fun CategoryFilterRow(
  selectedCategory: ColorCategory?,
  onSelectCategory: (ColorCategory?) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item {
      CategoryChip(
        label = "همه (۶۰)",
        dotColor = null,
        selected = selectedCategory == null,
        onClick = { onSelectCategory(null) },
        testTag = "category_chip_all",
      )
    }
    items(ColorCategory.entries) { category ->
      CategoryChip(
        label = category.titleFa,
        dotColor = category.dotColor,
        selected = selectedCategory == category,
        onClick = {
          onSelectCategory(if (selectedCategory == category) null else category)
        },
        testTag = "category_chip_${category.name.lowercase()}",
      )
    }
  }
}

@Composable
private fun CategoryChip(
  label: String,
  dotColor: Color?,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val bgColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
      label = "chip_bg",
    )
  val textColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
      label = "chip_fg",
    )

  Surface(
    onClick = onClick,
    modifier = Modifier.height(48.dp).testTag(testTag),
    shape = RoundedCornerShape(24.dp),
    color = bgColor,
    border =
      if (selected) null
      else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (dotColor != null) {
        Box(
          modifier =
            Modifier.size(12.dp)
              .clip(CircleShape)
              .background(dotColor)
              .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = textColor,
      )
    }
  }
}
