package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.AtlasColorsRepository
import com.example.data.toPersianDigits
import com.example.ui.StudioSlot
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
  slots: List<StudioSlot>,
  onGeneratePalette: () -> Unit,
  onToggleLock: (Int) -> Unit,
  onReplaceSlot: (Int, AtlasColor) -> Unit,
  onCopyText: (label: String, value: String) -> Unit,
  onOpenColorDetail: (AtlasColor) -> Unit,
  modifier: Modifier = Modifier,
) {
  var pickingSlotIndex by remember { mutableStateOf<Int?>(null) }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .statusBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Column {
      Text(
        text = "استودیو ترکیب رنگ",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "رنگ‌های دلخواه را قفل کنید و پالت‌های جدید بسازید",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // 4-Color Interactive Palette Stack
    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.clip(MaterialTheme.shapes.large)) {
        slots.forEachIndexed { index, slot ->
          val c = slot.color
          val fg = if (c.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .height(84.dp)
                .background(c.composeColor)
                .clickable { onOpenColorDetail(c) }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = c.persianName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text = "${c.hex}  •  ${c.englishName}",
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelSmall,
                  color = fg.copy(alpha = 0.85f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { onCopyText(c.persianName, c.hex) },
                modifier = Modifier.testTag("studio_copy_$index"),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = "کپی کد رنگ",
                  tint = fg,
                )
              }
              IconButton(
                onClick = { pickingSlotIndex = index },
                modifier = Modifier.testTag("studio_swap_$index"),
              ) {
                Icon(
                  imageVector = Icons.Filled.SwapHoriz,
                  contentDescription = "تعویض رنگ از ۶۰ رنگ",
                  tint = fg,
                )
              }
              IconButton(
                onClick = { onToggleLock(index) },
                modifier = Modifier.testTag("studio_lock_$index"),
              ) {
                Icon(
                  imageVector = if (slot.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                  contentDescription = if (slot.isLocked) "باز کردن قفل" else "قفل کردن رنگ",
                  tint = fg,
                )
              }
            }
          }
        }
      }
    }

    // Studio Action Buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Button(
        onClick = onGeneratePalette,
        modifier = Modifier.weight(1f).height(50.dp).testTag("studio_generate_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("ترکیب جدید")
      }

      FilledTonalButton(
        onClick = {
          val allHexes = slots.joinToString("  ") { it.color.hex }
          onCopyText("پالت ۴ رنگی", allHexes)
        },
        modifier = Modifier.weight(1f).height(50.dp).testTag("studio_copy_all_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.ContentCopy,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("کپی پالت")
      }
    }

    // Live UI Preview Card using the 4 selected colors
    if (slots.size >= 4) {
      val primaryColor = slots[0].color
      val accentColor = slots[1].color
      val surfaceColor = slots[2].color
      val inkColor = slots[3].color

      val onSurface =
        if (surfaceColor.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)
      val onPrimary =
        if (primaryColor.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)
      val onAccent =
        if (accentColor.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)

      Text(
        text = "پیش‌نمایش زنده در رابط کاربری",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )

      Surface(
        shape = MaterialTheme.shapes.large,
        color = surfaceColor.composeColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = accentColor.composeColor,
            ) {
              Text(
                text = "برچسب نمونه",
                style = MaterialTheme.typography.labelMedium,
                color = onAccent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Box(
              modifier =
                Modifier.size(28.dp).clip(CircleShape).background(inkColor.composeColor)
            )
          }

          Text(
            text = "هماهنگی رنگ‌ها در عمل",
            style = MaterialTheme.typography.titleLarge,
            color = onSurface,
          )
          Text(
            text =
              "این کارت با ۴ رنگ فعلی پالت شما رنگ‌آمیزی شده است تا تعادل پس‌زمینه، تاکید و کنتراست را ببینید.",
            style = MaterialTheme.typography.bodyMedium,
            color = onSurface.copy(alpha = 0.82f),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = primaryColor.composeColor,
            ) {
              Text(
                text = "دکمه اصلی",
                style = MaterialTheme.typography.labelLarge,
                color = onPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              )
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = inkColor.composeColor,
            ) {
              val onInk =
                if (inkColor.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)
              Text(
                text = "تاکید چهارم",
                style = MaterialTheme.typography.labelLarge,
                color = onInk,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
  }

  // Color Picker Sheet for Swapping a Slot
  if (pickingSlotIndex != null) {
    val slotIdx = pickingSlotIndex!!
    ModalBottomSheet(onDismissRequest = { pickingSlotIndex = null }) {
      Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(
          text = "انتخاب رنگ از اطلس ۶۰ رنگ",
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        LazyColumn(
          modifier = Modifier.height(420.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(AtlasColorsRepository.allColors, key = { it.id }) { candidate ->
            Surface(
              onClick = {
                onReplaceSlot(slotIdx, candidate)
                pickingSlotIndex = null
              },
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.size(40.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(candidate.composeColor)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${candidate.formattedNumber.toPersianDigits()} • ${candidate.persianName}",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = candidate.englishName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Text(
                    text = candidate.hex,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
