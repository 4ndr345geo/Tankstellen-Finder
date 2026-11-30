package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.model.FederalState
import com.example.data.model.FuelType
import com.example.data.repository.FuelRepository
import com.example.ui.theme.AccessibilitySettings
import com.example.ui.theme.AmberDark
import com.example.ui.theme.FuelDiesel
import com.example.ui.theme.FuelE10
import com.example.ui.theme.FuelE5
import com.example.ui.theme.PetrolTeal
import com.example.ui.theme.PriceCheapest
import com.example.ui.theme.Slate900
import com.example.ui.theme.StatusClosed
import com.example.ui.theme.StatusOpen
import com.example.ui.theme.StatusOpenDark
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ExampleUnitTest {
  private fun relativeLuminance(color: Color): Double {
    fun linearize(channel: Float): Double {
      val c = channel.toDouble()
      return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    val r = linearize(color.red)
    val g = linearize(color.green)
    val b = linearize(color.blue)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
  }

  private fun contrastRatio(fg: Color, bg: Color): Double {
    val l1 = relativeLuminance(fg)
    val l2 = relativeLuminance(bg)
    return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
  }

  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testAccessibilityColorsMeetWcagAA() {
    val white = Color.White
    assertTrue("AmberDark on white >= 4.5", contrastRatio(AmberDark, white) >= 4.5)
    assertTrue("PetrolTeal on white >= 4.5", contrastRatio(PetrolTeal, white) >= 4.5)
    assertTrue("StatusOpen on white >= 4.5", contrastRatio(StatusOpen, white) >= 4.5)
    assertTrue("StatusClosed on white >= 4.5", contrastRatio(StatusClosed, white) >= 4.5)
    assertTrue("PriceCheapest on white >= 4.5", contrastRatio(PriceCheapest, white) >= 4.5)
    assertTrue("FuelE5 on white >= 4.5", contrastRatio(FuelE5, white) >= 4.5)
    assertTrue("FuelE10 on white >= 4.5", contrastRatio(FuelE10, white) >= 4.5)
    assertTrue("FuelDiesel on white >= 4.5", contrastRatio(FuelDiesel, white) >= 4.5)
    assertTrue("StatusOpenDark on Slate900 >= 4.5", contrastRatio(StatusOpenDark, Slate900) >= 4.5)
  }

  @Test
  fun testAccessibilitySettingsDefaults() {
    val defaults = AccessibilitySettings()
    assertFalse(defaults.highContrast)
    assertFalse(defaults.largeText)
    assertFalse(defaults.reduceMotion)
    assertFalse(defaults.showDataTables)
  }

  @Test
  fun testTwelveMonthStatistics_includesBrentCrudeOilData() {
    val stats = FuelRepository.getTwelveMonthStatistics(
      state = FederalState.BY,
      fuelType = FuelType.E5
    )

    assertEquals(12, stats.monthlyStats.size)
    assertTrue("Current oil price should be realistic", stats.currentOilPriceUsd in 50.0..120.0)
    assertTrue("Min oil price should be <= max oil price", stats.minOilPriceUsd <= stats.maxOilPriceUsd)
    assertTrue("Oil correlation should be positive", stats.oilCorrelationPercentage > 50)

    stats.monthlyStats.forEach { month ->
      assertTrue("Brent USD price should be > 0", month.brentOilUsd > 0)
      assertTrue("Brent EUR per liter should be > 0", month.brentOilEurPerLiter > 0)
      assertTrue("Fuel price should be > 0", month.avgPrice > 0)
    }
  }
}

