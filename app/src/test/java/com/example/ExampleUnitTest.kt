package com.example

import com.example.data.AtlasColorsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun repository_containsSixtyUniqueValidColors() {
    val colors = AtlasColorsRepository.allColors
    assertEquals(60, colors.size)
    assertEquals(60, colors.map { it.id }.toSet().size)
    assertEquals(60, colors.map { it.hex }.toSet().size)
    assertEquals(60, colors.map { it.persianName }.toSet().size)

    val hexRegex = Regex("^#[0-9A-F]{6}$")
    colors.forEach { color ->
      assertTrue("Invalid hex ${color.hex}", hexRegex.matches(color.hex))
      assertTrue("Blank name for ${color.id}", color.persianName.isNotBlank())
      assertEquals(7, color.shadesAndTints().size)
      assertTrue(color.contrastOnWhite >= 1.0)
      assertTrue(color.contrastOnBlack >= 1.0)
    }
  }
}
