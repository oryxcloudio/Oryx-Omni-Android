package io.github.oryxcloudio.oryxomni.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.oryxcloudio.oryxomni.R

enum class AppTheme(val id: String, val dot: Color) {
    Ruby("ruby", Color(0xFFFF3B5C)),
    Oryx("oryx", Color(0xFF7C83FF)),
    Cyberpunk("cyberpunk", Color(0xFF34D399)),
    Amoled("amoled", Color(0xFFE4E4E7));

    companion object {
        fun of(id: String?): AppTheme = entries.firstOrNull { it.id == id } ?: Ruby
    }
}

enum class ConnectShape(val id: String) {
    Circle("circle"),
    Shield("shield"),
    BlackHole("blackhole");

    companion object {
        fun of(id: String?): ConnectShape = entries.firstOrNull { it.id == id } ?: Circle
    }
}

data class ThemeSpec(
    val background: Color,
    val foreground: Color,
    val card: Color,
    val popover: Color,
    val primary: Color,
    val primaryDeep: Color,
    val primaryGlow: Color,
    val primaryForeground: Color,
    val brand: Color,
    val ringAccent: Color,
    val secondary: Color,
    val muted: Color,
    val mutedForeground: Color,
    val sidebar: Color,
    val sidebarAccent: Color,
    val border: Color,
    val input: Color,
    val lightOn: Color,
)

private val RubySpec = ThemeSpec(
    background = Color(0xFF070709),
    foreground = Color(0xFFFAFAFA),
    card = Color(0xFF111115),
    popover = Color(0xFF17171C),
    primary = Color(0xFFE11D48),
    primaryDeep = Color(0xFF9F1239),
    primaryGlow = Color(0xFFFF2E55),
    primaryForeground = Color(0xFFFFFFFF),
    brand = Color(0xFFFF5A76),
    ringAccent = Color(0xFFFF3B5C),
    secondary = Color(0xFF202026),
    muted = Color(0xFF1B1B21),
    mutedForeground = Color(0xFF9E9EA8),
    sidebar = Color(0xFF0C0C0F),
    sidebarAccent = Color(0xFF1D1D24),
    border = Color(0x1AFFFFFF),
    input = Color(0x26FFFFFF),
    lightOn = Color(0xFFFF3B5C),
)

private val OryxSpec = ThemeSpec(
    background = Color(0xFF06070D),
    foreground = Color(0xFFF8FAFC),
    card = Color(0xFF10121C),
    popover = Color(0xFF161926),
    primary = Color(0xFF6366F1),
    primaryDeep = Color(0xFF4338CA),
    primaryGlow = Color(0xFF818CF8),
    primaryForeground = Color(0xFFFFFFFF),
    brand = Color(0xFF8B92FF),
    ringAccent = Color(0xFF2DD4BF),
    secondary = Color(0xFF1E2233),
    muted = Color(0xFF181B29),
    mutedForeground = Color(0xFF98A0B8),
    sidebar = Color(0xFF0B0D14),
    sidebarAccent = Color(0xFF1A1E2E),
    border = Color(0x1CFFFFFF),
    input = Color(0x28FFFFFF),
    lightOn = Color(0xFF2DD4BF),
)

private val CyberpunkSpec = ThemeSpec(
    background = Color(0xFF060908),
    foreground = Color(0xFFF4FBF7),
    card = Color(0xFF101614),
    popover = Color(0xFF151E1B),
    primary = Color(0xFF10B981),
    primaryDeep = Color(0xFF047857),
    primaryGlow = Color(0xFF34D399),
    primaryForeground = Color(0xFF04140D),
    brand = Color(0xFF34D399),
    ringAccent = Color(0xFFFACC15),
    secondary = Color(0xFF1B2723),
    muted = Color(0xFF16201D),
    mutedForeground = Color(0xFF94ABA2),
    sidebar = Color(0xFF0A0F0D),
    sidebarAccent = Color(0xFF182420),
    border = Color(0x1EFFFFFF),
    input = Color(0x2AFFFFFF),
    lightOn = Color(0xFF34D399),
)

private val AmoledSpec = ThemeSpec(
    background = Color(0xFF000000),
    foreground = Color(0xFFFAFAFA),
    card = Color(0xFF0B0B0D),
    popover = Color(0xFF121215),
    primary = Color(0xFFD90429),
    primaryDeep = Color(0xFF8A0017),
    primaryGlow = Color(0xFFFF2E4C),
    primaryForeground = Color(0xFFFFFFFF),
    brand = Color(0xFFE4E4E7),
    ringAccent = Color(0xFF39D98A),
    secondary = Color(0xFF18181B),
    muted = Color(0xFF141417),
    mutedForeground = Color(0xFF9A9AA2),
    sidebar = Color(0xFF050506),
    sidebarAccent = Color(0xFF18181C),
    border = Color(0x1EFFFFFF),
    input = Color(0x2BFFFFFF),
    lightOn = Color(0xFF39D98A),
)

/**
 * Reactive Oryx Omni theme palette. Changing `theme` re-themes every screen instantly
 * with zero heavy gradients or overdraw.
 */
object OryxPalette {
    var theme by mutableStateOf(AppTheme.Ruby)
    var connectShape by mutableStateOf(ConnectShape.Circle)

    val spec: ThemeSpec
        get() = when (theme) {
            AppTheme.Ruby -> RubySpec
            AppTheme.Oryx -> OryxSpec
            AppTheme.Cyberpunk -> CyberpunkSpec
            AppTheme.Amoled -> AmoledSpec
        }

    val background: Color get() = spec.background
    val foreground: Color get() = spec.foreground
    val card: Color get() = spec.card
    val popover: Color get() = spec.popover
    val primary: Color get() = spec.primary
    val primaryDeep: Color get() = spec.primaryDeep
    val primaryGlow: Color get() = spec.primaryGlow
    val primaryForeground: Color get() = spec.primaryForeground
    val brand: Color get() = spec.brand
    val ringAccent: Color get() = spec.ringAccent
    val secondary: Color get() = spec.secondary
    val muted: Color get() = spec.muted
    val mutedForeground: Color get() = spec.mutedForeground
    val destructive: Color = Color(0xFFEF4444)
    val success: Color = Color(0xFF2DD4BF)
    val warning: Color = Color(0xFFF5B73B)
    val info: Color = Color(0xFF38BDF8)

    val sidebar: Color get() = spec.sidebar
    val sidebarAccent: Color get() = spec.sidebarAccent
    val border: Color get() = spec.border
    val input: Color get() = spec.input
    val lightOn: Color get() = spec.lightOn
}

private val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
)

private val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

val GeistMono = FontFamily(Font(R.font.geist_mono_regular, FontWeight.Normal))

private fun typography(family: FontFamily, persian: Boolean, fg: Color, muted: Color): Typography {
    fun tight(sp: Double) = if (persian) 0.sp else sp.sp
    val base = TextStyle(fontFamily = family, color = fg, letterSpacing = tight(-0.08))
    return Typography(
        headlineLarge = base.copy(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = tight(-0.6)),
        headlineMedium = base.copy(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = tight(-0.5)),
        titleLarge = base.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = base.copy(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
        titleSmall = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        bodyLarge = base.copy(fontSize = 15.sp, lineHeight = 22.sp),
        bodyMedium = base.copy(fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = base.copy(fontSize = 12.5.sp, lineHeight = 18.sp, color = muted),
        labelLarge = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        labelMedium = base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
        labelSmall = base.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
fun OryxOmniTheme(content: @Composable () -> Unit) {
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val s = OryxPalette.spec
    val type = remember(persian, s.foreground, s.mutedForeground) {
        typography(if (persian) Vazirmatn else Geist, persian, s.foreground, s.mutedForeground)
    }
    val colors = remember(s) {
        darkColorScheme(
            primary = s.primary,
            onPrimary = s.primaryForeground,
            secondary = s.secondary,
            onSecondary = s.foreground,
            background = s.background,
            onBackground = s.foreground,
            surface = s.card,
            onSurface = s.foreground,
            surfaceVariant = s.muted,
            onSurfaceVariant = s.mutedForeground,
            surfaceContainer = s.popover,
            surfaceContainerHigh = s.popover,
            surfaceContainerLow = s.card,
            outline = s.input,
            outlineVariant = s.border,
            error = OryxPalette.destructive,
            inverseSurface = s.foreground,
            inverseOnSurface = s.background,
        )
    }
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
