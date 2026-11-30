package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

@Immutable
data class TankFinderColors(
    val statusOpen: Color,
    val statusClosed: Color,
    val priceCheapest: Color,
    val fuelDiesel: Color,
    val fuelE5: Color,
    val fuelE10: Color,
    val oilAccent: Color,
    val oilText: Color,
    val savingsBg: Color,
    val savingsText: Color,
    val taxAccent: Color,
    val isHighContrast: Boolean,
    val reduceMotion: Boolean,
    val showDataTables: Boolean
)

val LocalTankColors = staticCompositionLocalOf {
    TankFinderColors(
        statusOpen = StatusOpen,
        statusClosed = StatusClosed,
        priceCheapest = PriceCheapest,
        fuelDiesel = FuelDiesel,
        fuelE5 = FuelE5,
        fuelE10 = FuelE10,
        oilAccent = Color(0xFFB45309),
        oilText = Color(0xFF92400E),
        savingsBg = Color(0xFFD1FAE5),
        savingsText = Color(0xFF065F46),
        taxAccent = Color(0xFF1D4ED8),
        isHighContrast = false,
        reduceMotion = false,
        showDataTables = false
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = Slate900,
    primaryContainer = Color(0xFF78350F),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = PetrolTealLight,
    onSecondary = Slate900,
    secondaryContainer = PetrolTealDark,
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = FuelE5Dark,
    background = Slate900,
    onBackground = Slate100,
    surface = Slate800,
    onSurface = Slate100,
    surfaceVariant = Slate700,
    onSurfaceVariant = Color(0xFFE2E8F0),
    outline = Color(0xFF64748B),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val LightColorScheme = lightColorScheme(
    primary = AmberDark,
    onPrimary = Color.White,
    primaryContainer = AmberLight,
    onPrimaryContainer = AmberOnLightContainer,
    secondary = PetrolTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = PetrolTealDark,
    tertiary = FuelE5,
    background = Color(0xFFF8FAFC),
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Slate700,
    outline = Color(0xFF94A3B8),
    error = StatusClosed,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val HighContrastLightColorScheme = lightColorScheme(
    primary = Color(0xFF003399),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF001B4D),
    secondary = Color(0xFF005A32),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF00331A),
    tertiary = Color(0xFF004D40),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color.Black,
    outline = Color.Black,
    error = Color(0xFF990000),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF450000)
)

private val HighContrastDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFACC15),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFFEF08A),
    secondary = Color(0xFF4ADE80),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFDCFCE7),
    tertiary = Color(0xFF38BDF8),
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0F172A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color.White,
    outline = Color.White,
    error = Color(0xFFFF6B6B),
    onError = Color.Black,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    accessibilitySettings: AccessibilitySettings = AccessibilitySettings(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        accessibilitySettings.highContrast && darkTheme -> HighContrastDarkColorScheme
        accessibilitySettings.highContrast && !darkTheme -> HighContrastLightColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val tankColors = when {
        accessibilitySettings.highContrast && darkTheme -> TankFinderColors(
            statusOpen = Color(0xFF4ADE80),
            statusClosed = Color(0xFFFF6B6B),
            priceCheapest = Color(0xFFFACC15),
            fuelDiesel = Color.White,
            fuelE5 = Color(0xFF4ADE80),
            fuelE10 = Color(0xFF38BDF8),
            oilAccent = Color(0xFFFACC15),
            oilText = Color(0xFFFEF08A),
            savingsBg = Color(0xFF064E3B),
            savingsText = Color(0xFFDCFCE7),
            taxAccent = Color(0xFF7DD3FC),
            isHighContrast = true,
            reduceMotion = accessibilitySettings.reduceMotion,
            showDataTables = accessibilitySettings.showDataTables
        )
        accessibilitySettings.highContrast && !darkTheme -> TankFinderColors(
            statusOpen = Color(0xFF005A32),
            statusClosed = Color(0xFF990000),
            priceCheapest = Color(0xFF003399),
            fuelDiesel = Color.Black,
            fuelE5 = Color(0xFF005A32),
            fuelE10 = Color(0xFF003399),
            oilAccent = Color(0xFF7C2D12),
            oilText = Color(0xFF431407),
            savingsBg = Color(0xFFD1FAE5),
            savingsText = Color(0xFF00331A),
            taxAccent = Color(0xFF003399),
            isHighContrast = true,
            reduceMotion = accessibilitySettings.reduceMotion,
            showDataTables = accessibilitySettings.showDataTables
        )
        darkTheme -> TankFinderColors(
            statusOpen = StatusOpenDark,
            statusClosed = StatusClosedDark,
            priceCheapest = PriceCheapestDark,
            fuelDiesel = FuelDieselDark,
            fuelE5 = FuelE5Dark,
            fuelE10 = FuelE10Dark,
            oilAccent = Color(0xFFFBBF24),
            oilText = Color(0xFFFDE68A),
            savingsBg = Color(0xFF064E3B).copy(alpha = 0.7f),
            savingsText = Color(0xFF6EE7B7),
            taxAccent = Color(0xFF60A5FA),
            isHighContrast = false,
            reduceMotion = accessibilitySettings.reduceMotion,
            showDataTables = accessibilitySettings.showDataTables
        )
        else -> TankFinderColors(
            statusOpen = StatusOpen,
            statusClosed = StatusClosed,
            priceCheapest = PriceCheapest,
            fuelDiesel = FuelDiesel,
            fuelE5 = FuelE5,
            fuelE10 = FuelE10,
            oilAccent = Color(0xFFB45309),
            oilText = Color(0xFF78350F),
            savingsBg = Color(0xFFD1FAE5),
            savingsText = Color(0xFF065F46),
            taxAccent = Color(0xFF1D4ED8),
            isHighContrast = false,
            reduceMotion = accessibilitySettings.reduceMotion,
            showDataTables = accessibilitySettings.showDataTables
        )
    }

    val currentDensity = LocalDensity.current
    val effectiveDensity = if (accessibilitySettings.largeText) {
        Density(
            density = currentDensity.density,
            fontScale = (currentDensity.fontScale * 1.25f).coerceAtMost(2.5f)
        )
    } else {
        currentDensity
    }

    CompositionLocalProvider(
        LocalTankColors provides tankColors,
        LocalDensity provides effectiveDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
