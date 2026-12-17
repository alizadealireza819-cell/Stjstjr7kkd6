package com.example.data

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

enum class ColorCategory(val titleFa: String, val dotColor: Color) {
  REDS("قرمز و مرجانی", Color(0xFFD62839)),
  ORANGES("نارنجی و کهربایی", Color(0xFFEB6B2C)),
  YELLOWS("زرد و طلایی", Color(0xFFE6B31E)),
  GREENS("سبز و زمردی", Color(0xFF1B8A5A)),
  BLUES("فیروزه‌ای و آبی", Color(0xFF1CA9C9)),
  PURPLES("بنفش و ارغوانی", Color(0xFF7B3FA0)),
  PINKS("صورتی و گلبهی", Color(0xFFE35D8D)),
  NEUTRALS("خنثی و خاکی", Color(0xFF7D746D)),
}

data class ColorHarmonies(
  val complementaryHex: String,
  val analogousHexes: Pair<String, String>,
  val triadicHexes: Pair<String, String>,
)

data class ShadeStep(
  val label: String,
  val hex: String,
  val color: Color,
  val isLight: Boolean,
)

data class AtlasColor(
  val id: String,
  val number: Int,
  val persianName: String,
  val englishName: String,
  val hex: String,
  val category: ColorCategory,
  val moodTag: String,
  val description: String,
) {
  val composeColor: Color by lazy { parseHexToColor(hex) }

  val rgb: Triple<Int, Int, Int> by lazy {
    val clean = hex.removePrefix("#")
    val r = clean.substring(0, 2).toInt(16)
    val g = clean.substring(2, 4).toInt(16)
    val b = clean.substring(4, 6).toInt(16)
    Triple(r, g, b)
  }

  val hsl: Triple<Int, Int, Int> by lazy { rgbToHsl(rgb.first, rgb.second, rgb.third) }

  val cmyk: List<Int> by lazy {
    val r = rgb.first / 255.0
    val g = rgb.second / 255.0
    val b = rgb.third / 255.0
    val k = 1.0 - max(r, max(g, b))
    if (k >= 0.999) {
      listOf(0, 0, 0, 100)
    } else {
      val c = ((1.0 - r - k) / (1.0 - k) * 100).roundToInt()
      val m = ((1.0 - g - k) / (1.0 - k) * 100).roundToInt()
      val y = ((1.0 - b - k) / (1.0 - k) * 100).roundToInt()
      listOf(c, m, y, (k * 100).roundToInt())
    }
  }

  val isLightBackground: Boolean by lazy { relativeLuminance(composeColor) > 0.34 }

  val contrastOnWhite: Double by lazy { contrastRatio(composeColor, Color.White) }

  val contrastOnBlack: Double by lazy { contrastRatio(composeColor, Color.Black) }

  val formattedNumber: String by lazy { number.toString().padStart(2, '0') }

  val rgbString: String by lazy { "${rgb.first}, ${rgb.second}, ${rgb.third}" }

  val hslString: String by lazy { "${hsl.first}°, ${hsl.second}%, ${hsl.third}%" }

  val cmykString: String by lazy { "${cmyk[0]}%  ${cmyk[1]}%  ${cmyk[2]}%  ${cmyk[3]}%" }

  fun shadesAndTints(): List<ShadeStep> {
    val (r, g, b) = rgb
    val factors =
      listOf(
        "روشن‌ترین" to 0.72,
        "روشن" to 0.45,
        "ملایم" to 0.22,
        "اصلی" to 0.0,
        "عمیق" to -0.22,
        "تیره" to -0.44,
        "سایه" to -0.66,
      )
    return factors.map { (label, factor) ->
      val nr =
        if (factor >= 0) (r + (255 - r) * factor).roundToInt()
        else (r * (1.0 + factor)).roundToInt()
      val ng =
        if (factor >= 0) (g + (255 - g) * factor).roundToInt()
        else (g * (1.0 + factor)).roundToInt()
      val nb =
        if (factor >= 0) (b + (255 - b) * factor).roundToInt()
        else (b * (1.0 + factor)).roundToInt()
      val stepHex = rgbToHex(nr.coerceIn(0, 255), ng.coerceIn(0, 255), nb.coerceIn(0, 255))
      val c = parseHexToColor(stepHex)
      ShadeStep(
        label = label,
        hex = stepHex,
        color = c,
        isLight = relativeLuminance(c) > 0.34,
      )
    }
  }

  fun harmonies(): ColorHarmonies {
    val (h, s, l) = hsl
    val effectiveSat = if (s < 18) 28 else s
    val effectiveLight = l.coerceIn(28, 72)
    return ColorHarmonies(
      complementaryHex = hslToHex((h + 180) % 360, effectiveSat, effectiveLight),
      analogousHexes =
        hslToHex((h + 330) % 360, effectiveSat, effectiveLight) to
          hslToHex((h + 30) % 360, effectiveSat, effectiveLight),
      triadicHexes =
        hslToHex((h + 120) % 360, effectiveSat, effectiveLight) to
          hslToHex((h + 240) % 360, effectiveSat, effectiveLight),
    )
  }
}

fun parseHexToColor(hex: String): Color {
  val clean = hex.removePrefix("#")
  val value = clean.toLong(16) or 0xFF000000L
  return Color(value)
}

fun rgbToHex(r: Int, g: Int, b: Int): String =
  "#%02X%02X%02X".format(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))

fun rgbToHsl(rInt: Int, gInt: Int, bInt: Int): Triple<Int, Int, Int> {
  val r = rInt / 255.0
  val g = gInt / 255.0
  val b = bInt / 255.0
  val maxVal = max(r, max(g, b))
  val minVal = min(r, min(g, b))
  val l = (maxVal + minVal) / 2.0
  if (maxVal == minVal) {
    return Triple(0, 0, (l * 100).roundToInt())
  }
  val d = maxVal - minVal
  val s = if (l > 0.5) d / (2.0 - maxVal - minVal) else d / (maxVal + minVal)
  val hRaw =
    when (maxVal) {
      r -> (g - b) / d + (if (g < b) 6.0 else 0.0)
      g -> (b - r) / d + 2.0
      else -> (r - g) / d + 4.0
    }
  val h = ((hRaw / 6.0) * 360.0).roundToInt() % 360
  return Triple(h, (s * 100).roundToInt(), (l * 100).roundToInt())
}

fun hslToHex(hDeg: Int, sPct: Int, lPct: Int): String {
  val h = ((hDeg % 360) + 360) % 360 / 360.0
  val s = sPct.coerceIn(0, 100) / 100.0
  val l = lPct.coerceIn(0, 100) / 100.0

  if (s == 0.0) {
    val v = (l * 255).roundToInt()
    return rgbToHex(v, v, v)
  }

  fun hueToRgb(p: Double, q: Double, tIn: Double): Double {
    var t = tIn
    if (t < 0.0) t += 1.0
    if (t > 1.0) t -= 1.0
    return when {
      t < 1.0 / 6.0 -> p + (q - p) * 6.0 * t
      t < 1.0 / 2.0 -> q
      t < 2.0 / 3.0 -> p + (q - p) * (2.0 / 3.0 - t) * 6.0
      else -> p
    }
  }

  val q = if (l < 0.5) l * (1.0 + s) else l + s - l * s
  val p = 2.0 * l - q
  val r = (hueToRgb(p, q, h + 1.0 / 3.0) * 255.0).roundToInt()
  val g = (hueToRgb(p, q, h) * 255.0).roundToInt()
  val b = (hueToRgb(p, q, h - 1.0 / 3.0) * 255.0).roundToInt()
  return rgbToHex(r, g, b)
}

fun relativeLuminance(color: Color): Double {
  fun linearize(channel: Float): Double {
    val c = channel.toDouble()
    return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
  }
  return 0.2126 * linearize(color.red) +
    0.7152 * linearize(color.green) +
    0.0722 * linearize(color.blue)
}

fun contrastRatio(first: Color, second: Color): Double {
  val l1 = relativeLuminance(first)
  val l2 = relativeLuminance(second)
  val lighter = max(l1, l2)
  val darker = min(l1, l2)
  return (lighter + 0.05) / (darker + 0.05)
}

fun colorDistanceSquared(hexA: String, hexB: String): Int {
  val a = hexA.removePrefix("#")
  val b = hexB.removePrefix("#")
  val dr = a.substring(0, 2).toInt(16) - b.substring(0, 2).toInt(16)
  val dg = a.substring(2, 4).toInt(16) - b.substring(2, 4).toInt(16)
  val db = a.substring(4, 6).toInt(16) - b.substring(4, 6).toInt(16)
  return dr * dr + dg * dg + db * db
}

fun String.toPersianDigits(): String {
  val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
  return map { ch -> if (ch in '0'..'9') persianDigits[ch - '0'] else ch }.joinToString("")
}
