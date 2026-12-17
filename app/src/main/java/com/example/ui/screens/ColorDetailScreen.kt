package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.parseHexToColor
import com.example.data.relativeLuminance
import com.example.data.toPersianDigits
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale

@Composable
fun ColorDetailScreen(
  color: AtlasColor,
  isFavorite: Boolean,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onCopyText: (label: String, value: String) -> Unit,
  onOpenColor: (AtlasColor) -> Unit,
  onSendToStudio: (AtlasColor) -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFullScreenPreview by remember { mutableStateOf(false) }
  val onSwatch = if (color.isLightBackground) Color(0xFF17191F) else Color(0xFFFDFCFA)
  val shades = remember(color.id) { color.shadesAndTints() }
  val harmonies = remember(color.id) { color.harmonies() }

  Box(modifier = modifier.fillMaxSize()) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(bottom = 28.dp)
    ) {
      // Full-bleed Hero Swatch Header
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(color.composeColor)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = CircleShape,
              color = onSwatch.copy(alpha = 0.14f),
            ) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "بازگشت",
                  tint = onSwatch,
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                shape = CircleShape,
                color = onSwatch.copy(alpha = 0.14f),
              ) {
                IconButton(
                  onClick = { isFullScreenPreview = true },
                  modifier = Modifier.testTag("fullscreen_preview_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Fullscreen,
                    contentDescription = "پیش‌نمایش تمام‌صفحه",
                    tint = onSwatch,
                  )
                }
              }

              Surface(
                shape = CircleShape,
                color = onSwatch.copy(alpha = 0.14f),
              ) {
                IconButton(
                  onClick = onToggleFavorite,
                  modifier = Modifier.testTag("detail_favorite_button"),
                ) {
                  Icon(
                    imageVector =
                      if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "نشان‌کردن رنگ",
                    tint = if (isFavorite) Color(0xFFFF4D6D) else onSwatch,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(28.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = onSwatch.copy(alpha = 0.16f),
            ) {
              Text(
                text = "شماره ${color.formattedNumber}".toPersianDigits(),
                style = MaterialTheme.typography.labelMedium,
                color = onSwatch,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = onSwatch.copy(alpha = 0.16f),
            ) {
              Text(
                text = color.category.titleFa,
                style = MaterialTheme.typography.labelMedium,
                color = onSwatch,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = onSwatch.copy(alpha = 0.16f),
            ) {
              Text(
                text = color.moodTag,
                style = MaterialTheme.typography.labelMedium,
                color = onSwatch,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = color.persianName,
            style = MaterialTheme.typography.displaySmall,
            color = onSwatch,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = color.englishName,
              style = MaterialTheme.typography.titleMedium,
              color = onSwatch.copy(alpha = 0.82f),
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = color.hex,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.titleLarge,
                color = onSwatch,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
        }
      }

      // Body Sections
      Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Quick Action Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { onCopyText("HEX", color.hex) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("copy_hex_button"),
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = color.composeColor,
                contentColor = onSwatch,
              ),
          ) {
            Icon(
              imageVector = Icons.Filled.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("کپی HEX")
          }

          OutlinedButton(
            onClick = { onSendToStudio(color) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("send_to_studio_button"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.ColorLens,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("ساخت پالت")
          }
        }

        // Description Card
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Text(
            text = color.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp),
          )
        }

        // Technical Codes Grid (HEX, RGB, HSL, CMYK)
        Text(
          text = "کدهای استاندارد رنگ",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CodeValueCard(
              title = "HEX",
              value = color.hex,
              onClick = { onCopyText("HEX", color.hex) },
              modifier = Modifier.weight(1f),
            )
            CodeValueCard(
              title = "RGB",
              value = color.rgbString,
              onClick = { onCopyText("RGB", "rgb(${color.rgbString})") },
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CodeValueCard(
              title = "HSL",
              value = color.hslString,
              onClick = { onCopyText("HSL", "hsl(${color.hslString})") },
              modifier = Modifier.weight(1f),
            )
            CodeValueCard(
              title = "CMYK",
              value = color.cmykString,
              onClick = { onCopyText("CMYK", color.cmykString) },
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Shades & Tints Strip
        Text(
          text = "طیف روشنایی و سایه (لمس برای کپی)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
            ) {
              shades.forEach { step ->
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .height(64.dp)
                      .background(step.color)
                      .clickable { onCopyText(step.label, step.hex) }
                      .testTag("shade_step_${step.hex}"),
                  contentAlignment = Alignment.BottomCenter,
                ) {
                  Text(
                    text = step.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (step.isLight) Color(0xFF17191F) else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 6.dp, start = 2.dp, end = 2.dp),
                  )
                }
              }
            }
          }
        }

        // WCAG Contrast Checker
        Text(
          text = "خوانایی متن روی این رنگ (WCAG)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ContrastPreviewCard(
            bgColor = color.composeColor,
            textColor = Color.White,
            label = "متن سفید",
            ratio = color.contrastOnWhite,
            modifier = Modifier.weight(1f),
          )
          ContrastPreviewCard(
            bgColor = color.composeColor,
            textColor = Color(0xFF111318),
            label = "متن تیره",
            ratio = color.contrastOnBlack,
            modifier = Modifier.weight(1f),
          )
        }

        // Color Harmonies
        Text(
          text = "هارمونی و رنگ‌های هم‌نشین",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            HarmonyRow(
              title = "رنگ مکمل (تضاد جذاب)",
              hexes = listOf(harmonies.complementaryHex),
              currentColorId = color.id,
              onCopyHex = { hex -> onCopyText("مکمل", hex) },
              onOpenClosest = onOpenColor,
            )
            HarmonyRow(
              title = "رنگ‌های هم‌خانواده",
              hexes = listOf(harmonies.analogousHexes.first, harmonies.analogousHexes.second),
              currentColorId = color.id,
              onCopyHex = { hex -> onCopyText("هم‌خانواده", hex) },
              onOpenClosest = onOpenColor,
            )
            HarmonyRow(
              title = "هارمونی سه‌گانه",
              hexes = listOf(harmonies.triadicHexes.first, harmonies.triadicHexes.second),
              currentColorId = color.id,
              onCopyHex = { hex -> onCopyText("سه‌گانه", hex) },
              onOpenClosest = onOpenColor,
            )
          }
        }
      }
    }

    // Full-Screen Swatch Inspection Mode
    AnimatedVisibility(
      visible = isFullScreenPreview,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(color.composeColor)
            .clickable { isFullScreenPreview = false }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("fullscreen_overlay")
      ) {
        Surface(
          modifier = Modifier.align(Alignment.TopEnd),
          shape = CircleShape,
          color = onSwatch.copy(alpha = 0.16f),
        ) {
          IconButton(
            onClick = { isFullScreenPreview = false },
            modifier = Modifier.testTag("close_fullscreen_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "بستن پیش‌نمایش تمام‌صفحه",
              tint = onSwatch,
            )
          }
        }

        Surface(
          modifier = Modifier.align(Alignment.BottomCenter),
          shape = RoundedCornerShape(20.dp),
          color = onSwatch.copy(alpha = 0.14f),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = color.persianName,
              style = MaterialTheme.typography.titleLarge,
              color = onSwatch,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = "${color.hex}  •  RGB(${color.rgbString})",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = onSwatch.copy(alpha = 0.9f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CodeValueCard(
  title: String,
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Icon(
          imageVector = Icons.Filled.ContentCopy,
          contentDescription = "کپی $title",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(14.dp),
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
          text = value,
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ContrastPreviewCard(
  bgColor: Color,
  textColor: Color,
  label: String,
  ratio: Double,
  modifier: Modifier = Modifier,
) {
  val statusText =
    when {
      ratio >= 7.0 -> "عالی AAA"
      ratio >= 4.5 -> "مناسب AA"
      ratio >= 3.0 -> "تیتر بزرگ"
      else -> "ضعیف"
    }
  val ratioLabel = String.format(Locale.US, "%.1f : 1", ratio)

  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = bgColor,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "نمونه متن خوانا",
        style = MaterialTheme.typography.titleMedium,
        color = textColor,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$label ($statusText)",
          style = MaterialTheme.typography.bodySmall,
          color = textColor.copy(alpha = 0.88f),
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Text(
            text = ratioLabel,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
          )
        }
      }
    }
  }
}

@Composable
private fun HarmonyRow(
  title: String,
  hexes: List<String>,
  currentColorId: String,
  onCopyHex: (String) -> Unit,
  onOpenClosest: (AtlasColor) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      hexes.forEach { hex ->
        val swatchColor = parseHexToColor(hex)
        val isLight = relativeLuminance(swatchColor) > 0.34
        val fg = if (isLight) Color(0xFF17191F) else Color.White
        val closest = AtlasColorsRepository.findClosestAtlasColor(hex, excludeId = currentColorId)

        Surface(
          onClick = { onCopyHex(hex) },
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp),
          color = swatchColor,
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = hex,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
              onClick = { onOpenClosest(closest) },
              shape = RoundedCornerShape(8.dp),
              color = fg.copy(alpha = 0.16f),
            ) {
              Text(
                text = "نزدیک‌ترین: ${closest.persianName}",
                style = MaterialTheme.typography.bodySmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }
  }
}
