package io.github.oryxcloudio.oryxomni.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.oryxcloudio.oryxomni.R

/**
 * Oryx Omni theme: obsidian black surfaces paired with glowing crimson-ruby accents
 * matching the Oryx Omni emblem.
 */
object OryxPalette {
    val background = Color(0xFF060506)
    val foreground = Color(0xFFFDF7F7)
    val card = Color(0xFF120B0D)
    val cardTop = Color(0xFF190F12)
    val popover = Color(0xFF180E11)
    val primary = Color(0xFFD90429)
    val primaryDeep = Color(0xFF8A0017)
    val primaryGlow = Color(0xFFFF1E38)
    val primaryForeground = Color(0xFFFFF5F6)
    val brand = Color(0xFFFF4D5E)
    val secondary = Color(0xFF251518)
    val muted = Color(0xFF1E1215)
    val mutedForeground = Color(0xFFA99498)
    val destructive = Color(0xFFFF5A5F)
    val success = Color(0xFF39D98A)
    val warning = Color(0xFFF5B73B)
    val info = Color(0xFFFF7A8A)

    /** Navigation dock surface and active container tint. */
    val sidebar = Color(0xFF0B0708)
    val sidebarAccent = Color(0xFF271317)

    /** Crimson-tinted hairline dividers and card frames. */
    val border = Color(0x2EFF2A3B)

    /** Inputs and interactive control borders. */
    val input = Color(0x40FF3B4E)

    /** Ambient connected indicator glow. */
    val lightOn = Color(0xFFFF243C)
}

private val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
)

/** Persian typography via Vazirmatn. */
private val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

val GeistMono = FontFamily(Font(R.font.geist_mono_regular, FontWeight.Normal))

private fun typography(family: FontFamily, persian: Boolean): Typography {
    fun tight(sp: Double) = if (persian) 0.sp else sp.sp
    val base = TextStyle(fontFamily = family, color = OryxPalette.foreground, letterSpacing = tight(-0.08))
    return Typography(
        headlineLarge = base.copy(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = tight(-0.6)),
        headlineMedium = base.copy(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = tight(-0.5)),
        titleLarge = base.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = base.copy(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
        titleSmall = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        bodyLarge = base.copy(fontSize = 15.sp, lineHeight = 22.sp),
        bodyMedium = base.copy(fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = base.copy(fontSize = 12.5.sp, lineHeight = 18.sp, color = OryxPalette.mutedForeground),
        labelLarge = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        labelMedium = base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
        labelSmall = base.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
fun OryxOmniTheme(content: @Composable () -> Unit) {
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val type = remember(persian) { typography(if (persian) Vazirmatn else Geist, persian) }
    val colors = darkColorScheme(
        primary = OryxPalette.primary,
        onPrimary = OryxPalette.primaryForeground,
        secondary = OryxPalette.secondary,
        onSecondary = OryxPalette.foreground,
        background = OryxPalette.background,
        onBackground = OryxPalette.foreground,
        surface = OryxPalette.card,
        onSurface = OryxPalette.foreground,
        surfaceVariant = OryxPalette.muted,
        onSurfaceVariant = OryxPalette.mutedForeground,
        surfaceContainer = OryxPalette.popover,
        surfaceContainerHigh = OryxPalette.popover,
        surfaceContainerLow = OryxPalette.card,
        outline = OryxPalette.input,
        outlineVariant = OryxPalette.border,
        error = OryxPalette.destructive,
        inverseSurface = OryxPalette.foreground,
        inverseOnSurface = OryxPalette.background,
    )
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
