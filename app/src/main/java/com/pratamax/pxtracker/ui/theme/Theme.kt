package com.pratamax.pxtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class PxThemeMode(val code: String) {
    AMOLED("AMOLED"),
    DARK("DARK"),
    LIGHT("LIGHT"),
    SYSTEM("SYSTEM");

    companion object {
        fun fromCode(code: String?): PxThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AMOLED
    }
}

@Immutable
data class PxColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val border: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val primaryCta: Color,
    val onPrimaryCta: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val income: Color,
    val incomeSoft: Color,
    val expense: Color,
    val expenseSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val info: Color,
    val infoSoft: Color,
    val scrim: Color
)

val AmoledPxColors = PxColors(
    isDark = true,
    background = Color(0xFF000000),
    surface = Color(0xFF141414),
    elevated = Color(0xFF1F1F1F),
    border = Color(0xFF262626),
    glassSurface = Color(0xE818181B),
    glassBorder = Color(0x28FFFFFF),
    primaryCta = Color(0xFFFFFFFF),
    onPrimaryCta = Color(0xFF000000),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA1A1AA),
    textMuted = Color(0xFF71717A),
    income = Color(0xFF22C55E),
    incomeSoft = Color(0x2222C55E),
    expense = Color(0xFFEF4444),
    expenseSoft = Color(0x22EF4444),
    warning = Color(0xFFF59E0B),
    warningSoft = Color(0x26F59E0B),
    info = Color(0xFF38BDF8),
    infoSoft = Color(0x2438BDF8),
    scrim = Color(0xA6000000)
)

val DarkPxColors = PxColors(
    isDark = true,
    background = Color(0xFF0F1115),
    surface = Color(0xFF181B22),
    elevated = Color(0xFF232732),
    border = Color(0xFF2C313E),
    glassSurface = Color(0xEB1B1F29),
    glassBorder = Color(0x2BFFFFFF),
    primaryCta = Color(0xFFFFFFFF),
    onPrimaryCta = Color(0xFF0F1115),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    income = Color(0xFF22C55E),
    incomeSoft = Color(0x2222C55E),
    expense = Color(0xFFEF4444),
    expenseSoft = Color(0x22EF4444),
    warning = Color(0xFFF59E0B),
    warningSoft = Color(0x26F59E0B),
    info = Color(0xFF38BDF8),
    infoSoft = Color(0x2438BDF8),
    scrim = Color(0x99090B10)
)

val LightPxColors = PxColors(
    isDark = false,
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    elevated = Color(0xFFF1F5F9),
    border = Color(0xFFE2E8F0),
    glassSurface = Color(0xEBFFFFFF),
    glassBorder = Color(0x260F172A),
    primaryCta = Color(0xFF0F172A),
    onPrimaryCta = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF94A3B8),
    income = Color(0xFF16A34A),
    incomeSoft = Color(0x1F16A34A),
    expense = Color(0xFFDC2626),
    expenseSoft = Color(0x1FDC2626),
    warning = Color(0xFFD97706),
    warningSoft = Color(0x1FD97706),
    info = Color(0xFF0284C7),
    infoSoft = Color(0x1F0284C7),
    scrim = Color(0x800F172A)
)

val LocalPxColors = staticCompositionLocalOf { AmoledPxColors }

@Composable
fun PxTrackerTheme(
    mode: PxThemeMode,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val colors = when (mode) {
        PxThemeMode.AMOLED -> AmoledPxColors
        PxThemeMode.DARK -> DarkPxColors
        PxThemeMode.LIGHT -> LightPxColors
        PxThemeMode.SYSTEM -> if (systemDark) DarkPxColors else LightPxColors
    }

    val m3Scheme = if (colors.isDark) {
        darkColorScheme(
            primary = colors.primaryCta,
            onPrimary = colors.onPrimaryCta,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.elevated,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.border,
            error = colors.expense
        )
    } else {
        lightColorScheme(
            primary = colors.primaryCta,
            onPrimary = colors.onPrimaryCta,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.elevated,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.border,
            error = colors.expense
        )
    }

    CompositionLocalProvider(LocalPxColors provides colors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content
        )
    }
}
