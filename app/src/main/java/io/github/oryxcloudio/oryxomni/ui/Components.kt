package io.github.oryxcloudio.oryxomni.ui

import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oryxcloudio.oryxomni.R

// Shapes, as in the Windows app: surfaces (cards) 16, things inside them 12, controls 10, badges and chips round.
val CardShape = RoundedCornerShape(20.dp)
val ItemShape = RoundedCornerShape(14.dp)
val ControlShape = RoundedCornerShape(12.dp)

/** A surface: the card color with a thin light border. */
@Composable
fun OryxCard(modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(16.dp), onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    OryxPalette.brand.copy(alpha = 0.34f),
                    OryxPalette.border,
                    OryxPalette.primaryDeep.copy(alpha = 0.18f),
                ),
            ),
        ),
    ) {
        Column(
            Modifier
                .background(Brush.verticalGradient(listOf(OryxPalette.cardTop, OryxPalette.card)))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(padding),
            content = content,
        )
    }
}

/** Every page's header, in the same place: a blue tile with the page's icon, its title, and its actions. */
@Composable
fun AppHeader(title: String, tile: @Composable () -> Unit, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
        tile()
        Spacer(Modifier.width(10.dp))
        Text(title, style = HeaderTitle, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        // The last icon's own padding lines its glyph up with the edge of the cards.
        Row(Modifier.offset(x = headerEdge()), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

private val HeaderTitle @Composable get() = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp)

@Composable
private fun headerEdge(): Dp = if (LocalLayoutDirection.current == LayoutDirection.Rtl) (-10).dp else 10.dp

/** The tile at the start of a header. */
@Composable
fun HeaderTile(icon: ImageVector) {
    Box(
        Modifier
            .size(38.dp)
            .clip(ControlShape)
            .background(Brush.linearGradient(listOf(OryxPalette.primary, OryxPalette.primaryDeep)))
            .border(1.dp, OryxPalette.brand.copy(alpha = 0.55f), ControlShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, Modifier.size(22.dp), tint = OryxPalette.primaryForeground)
    }
}

/** An icon in a header: always the same size and color. */
@Composable
fun HeaderAction(icon: ImageVector, contentDescription: String, onClick: () -> Unit, enabled: Boolean = true) =
    IconAction(icon, contentDescription, onClick, tint = OryxPalette.foreground, enabled = enabled)

/** A filter or source above a list: a pill in a row tall enough for a finger. */
@Composable
fun ChipTab(label: String, count: Int?, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(52.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .height(38.dp)
                .clip(CircleShape)
                .background(if (on) OryxPalette.primary.copy(alpha = 0.2f) else OryxPalette.card)
                .border(1.dp, if (on) OryxPalette.brand.copy(alpha = 0.45f) else OryxPalette.border, CircleShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val ink = if (on) OryxPalette.brand else OryxPalette.mutedForeground
            Text(label, style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 1)
            if (count != null) {
                Spacer(Modifier.width(6.dp))
                Text(count.toString(), style = MaterialTheme.typography.labelMedium, color = ink.copy(alpha = 0.75f))
            }
        }
    }
}

/** The moving light of a skeleton, while a list or a ping is being loaded. */
@Composable
fun shimmer(base: Color = OryxPalette.muted, light: Color = Color(0xFF341A1E)): Brush {
    val x = rememberInfiniteTransition(label = "shimmer").animateFloat(-400f, 800f, infiniteRepeatable(tween(1100, easing = androidx.compose.animation.core.LinearEasing)), label = "shimmer").value
    return Brush.linearGradient(listOf(base, light, base), start = Offset(x, 0f), end = Offset(x + 400f, 0f))
}

/** A small button filled with the muted color, or the logo blue for the page's main action. */
@Composable
fun FillButton(text: String, icon: ImageVector?, onClick: () -> Unit, modifier: Modifier = Modifier, primary: Boolean = false, enabled: Boolean = true) =
    ButtonBase(text, icon, onClick, modifier, enabled, if (primary) OryxPalette.primary else OryxPalette.muted, if (primary) OryxPalette.primaryForeground else OryxPalette.foreground, null, 48.dp, ItemShape)

/** Mirrors a drawing left to right. */
fun Modifier.mirrored(): Modifier = this.scale(scaleX = -1f, scaleY = 1f)

/** An icon that points somewhere (arrows, chevrons): mirrored when the screen reads right to left. */
@Composable
fun DirectionalIcon(icon: ImageVector, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = OryxPalette.mutedForeground) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Icon(icon, contentDescription, modifier.scale(scaleX = if (rtl) -1f else 1f, scaleY = 1f), tint = tint)
}

enum class Tone(val text: Color, val fill: Color, val line: Color) {
    Neutral(OryxPalette.mutedForeground, Color(0x0DFFFFFF), OryxPalette.input),
    Success(OryxPalette.success, OryxPalette.success.copy(alpha = 0.1f), OryxPalette.success.copy(alpha = 0.3f)),
    Warning(OryxPalette.warning, OryxPalette.warning.copy(alpha = 0.1f), OryxPalette.warning.copy(alpha = 0.3f)),
    Danger(OryxPalette.destructive, OryxPalette.destructive.copy(alpha = 0.1f), OryxPalette.destructive.copy(alpha = 0.3f)),
    Brand(OryxPalette.brand, OryxPalette.brand.copy(alpha = 0.1f), OryxPalette.brand.copy(alpha = 0.3f)),
}

/** A small rounded label: a protocol, "Xray", a delay. */
@Composable
fun Badge(text: String, tone: Tone = Tone.Neutral, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier
            .clip(CircleShape)
            .background(tone.fill)
            .border(1.dp, tone.line, CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall,
        color = tone.text,
        maxLines = 1,
    )
}

/** How a delay reads: green when quick, yellow when slow, red when it didn't answer. */
@Composable
fun DelayBadge(delay: Int?) {
    when {
        delay == null -> Unit
        delay <= 0 -> Badge(stringResource(R.string.delay_failed), Tone.Danger)
        delay >= 800 -> Badge(stringResource(R.string.delay_ms, delay), Tone.Danger)
        delay >= 300 -> Badge(stringResource(R.string.delay_ms, delay), Tone.Warning)
        else -> Badge(stringResource(R.string.delay_ms, delay), Tone.Success)
    }
}

@Composable
private fun ButtonBase(
    text: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    fill: Color,
    ink: Color,
    border: Color?,
    height: Dp,
    shape: androidx.compose.ui.graphics.Shape = ControlShape,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier
            .height(height)
            .scale(if (pressed) 0.98f else 1f)
            .clip(shape)
            .background(fill)
            .then(if (border != null) Modifier.border(1.dp, border, shape) else Modifier)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp), tint = ink)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = ink, maxLines = 1)
    }
}

/** The main action: the logo blue. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true, height: Dp = 40.dp) =
    ButtonBase(text, icon, onClick, modifier, enabled, OryxPalette.primary, OryxPalette.primaryForeground, null, height)

/** A second action: a dark button with a frame. */
@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true, height: Dp = 40.dp) =
    ButtonBase(text, icon, onClick, modifier, enabled, Color(0x08FFFFFF), OryxPalette.foreground, OryxPalette.input, height)

/** An icon on its own: 48 dp to touch, whatever it looks like. */
@Composable
fun IconAction(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = OryxPalette.mutedForeground, enabled: Boolean = true) {
    Box(
        modifier
            .size(48.dp)
            .clip(ItemShape)
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, Modifier.size(22.dp), tint = tint)
    }
}

@Composable
fun OryxSwitch(checked: Boolean, onChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = OryxPalette.primaryForeground,
            checkedTrackColor = OryxPalette.primary,
            checkedBorderColor = OryxPalette.primary,
            uncheckedThumbColor = OryxPalette.mutedForeground,
            uncheckedTrackColor = OryxPalette.muted,
            uncheckedBorderColor = OryxPalette.input,
        ),
    )
}

/** Choices side by side, the chosen one raised. */
@Composable
fun <T> Segmented(options: List<Triple<T, String, ImageVector>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(ItemShape)
            .background(OryxPalette.muted)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for ((value, label, icon) in options) {
            val on = value == selected
            val ink = if (on) OryxPalette.foreground else OryxPalette.mutedForeground
            Row(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(ControlShape)
                    .background(if (on) OryxPalette.sidebarAccent else Color.Transparent)
                    .clickable { onSelect(value) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = ink)
                Spacer(Modifier.width(7.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** A round marker for a list where one thing is chosen. */
@Composable
fun RadioMark(on: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(1.5.dp, if (on) OryxPalette.brand else OryxPalette.input, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (on) Box(Modifier.size(10.dp).clip(CircleShape).background(OryxPalette.brand))
    }
}

/** A small round light: green connected, blue connecting, gray off. */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier, pulse: Boolean = false) {
    val alpha = if (pulse) {
        val t = rememberInfiniteTransition(label = "dot")
        t.animateFloat(0.35f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "dot").value
    } else {
        1f
    }
    Box(modifier.size(8.dp).alpha(alpha).clip(CircleShape).background(color))
}

/** A row inside a card: an icon, a title with a line under it, and something on the other side. */
@Composable
fun SettingRow(icon: ImageVector?, title: String, subtitle: String?, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, trailing: (@Composable RowScope.() -> Unit)? = null) {
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(ItemShape).clickable(onClick = onClick) else Modifier)
            .heightIn(min = 56.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp), tint = OryxPalette.mutedForeground)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

enum class KeyState { Off, Busy, On }

/**
 * The connect button in the Windows app's Classic style, sized for a phone: a bezel ring with a
 * small gap, and the button, a disc lit from above. Connecting: a thin arc runs around the
 * bezel. On: the disc turns the logo blue with a soft light slowly turning inside it, and a
 * still blue light behind it all.
 */
@Composable
fun ConnectKey(
    state: KeyState,
    label: String,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    side: Dp = 224.dp,
    icon: ImageVector = Icons.Power,
    note: (@Composable () -> String)? = null,
) {
    val k = side.value / 224f
    val on = state == KeyState.On
    val busy = state == KeyState.Busy
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lit by androidx.compose.animation.core.animateFloatAsState(if (on) 1f else 0f, tween(500), label = "lit")
    val glow by androidx.compose.animation.core.animateFloatAsState(if (on) 1f else 0f, tween(700), label = "glow")
    val outerShape = RoundedCornerShape((54 * k).dp)
    val innerShape = RoundedCornerShape((42 * k).dp)

    Box(
        modifier
            .size(side)
            .drawBehind {
                val auraAlpha = if (on) 0.44f * glow else 0.16f
                drawCircle(
                    Brush.radialGradient(
                        listOf(OryxPalette.primaryGlow.copy(alpha = auraAlpha), Color.Transparent),
                        radius = size.minDimension / 2,
                    ),
                    radius = size.minDimension / 2,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Outer squircle bezel inspired by the Oryx Omni emblem
        Box(
            Modifier
                .size(200.dp * k)
                .clip(outerShape)
                .background(
                    if (on) OryxPalette.primary.copy(alpha = 0.15f)
                    else Color(0xCC12080A),
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            OryxPalette.brand.copy(alpha = if (on) 0.90f else 0.42f),
                            OryxPalette.primaryDeep.copy(alpha = if (on) 0.55f else 0.18f),
                            OryxPalette.brand.copy(alpha = if (on) 0.78f else 0.30f),
                        ),
                    ),
                    shape = outerShape,
                ),
        )
        if (busy) {
            val arc by rememberInfiniteTransition(label = "key").animateFloat(
                0f,
                360f,
                infiniteRepeatable(tween(1200, easing = androidx.compose.animation.core.LinearEasing)),
                label = "arc",
            )
            androidx.compose.foundation.Canvas(Modifier.size(200.dp * k)) {
                val w = 2.5.dp.toPx()
                drawArc(
                    OryxPalette.brand,
                    startAngle = arc,
                    sweepAngle = 82f,
                    useCenter = false,
                    topLeft = Offset(w / 2, w / 2),
                    size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = w, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                )
            }
        }
        Column(
            Modifier
                .size(162.dp * k)
                .scale(if (pressed) 0.96f else 1f)
                .shadow(
                    elevation = if (on) 24.dp else 12.dp,
                    shape = innerShape,
                    ambientColor = OryxPalette.primary,
                    spotColor = OryxPalette.primaryGlow,
                )
                .clip(innerShape)
                .drawBehind {
                    // Obsidian glossy core when off
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF1F1013), Color(0xFF0A0506))))
                    if (lit > 0f) {
                        // Vivid ruby-crimson gradient when connected
                        drawRect(
                            Brush.verticalGradient(
                                0f to Color(0xFFFF2A42),
                                0.45f to OryxPalette.primary,
                                1f to OryxPalette.primaryDeep,
                            ),
                            alpha = lit,
                        )
                        rotate(35f) {
                            drawCircle(
                                Brush.sweepGradient(
                                    0f to Color.Transparent,
                                    0.20f to Color(0x88FF9AA5),
                                    0.45f to Color.Transparent,
                                    0.75f to Color(0x809E001C),
                                    1f to Color.Transparent,
                                ),
                                radius = size.minDimension * 0.78f,
                                alpha = 0.52f * lit,
                            )
                        }
                    }
                    // Top glass reflection highlight
                    drawRect(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = if (on) 0.25f else 0.11f), Color.Transparent),
                            center = Offset(size.width / 2, 0f),
                            radius = size.width * 0.52f,
                        ),
                    )
                }
                .border(
                    width = 1.2.dp,
                    color = if (on) Color(0x70FF8F9B) else OryxPalette.brand.copy(alpha = 0.28f),
                    shape = innerShape,
                )
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
                .alpha(if (enabled) 1f else 0.5f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val ink = when {
                on -> Color.White
                busy -> OryxPalette.brand
                else -> OryxPalette.foreground
            }
            Icon(icon, contentDescription, Modifier.size(44.dp * k), tint = ink)
            Spacer(Modifier.height(6.dp * k))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (15 * k).sp,
                    lineHeight = (19 * k).sp,
                ),
                color = ink,
                maxLines = 1,
            )
            if (note != null) {
                Spacer(Modifier.height(3.dp * k))
                KeyNote(note, k, ink.copy(alpha = 0.88f))
            }
        }
    }
}

/** The clock under the button's label: it changes every second, and only this is composed again for it. */
@Composable
private fun KeyNote(note: @Composable () -> String, k: Float, color: Color) {
    Text(note(), style = MaterialTheme.typography.bodySmall.copy(fontFamily = GeistMono, fontSize = (13 * k).sp, lineHeight = (16 * k).sp), color = color, maxLines = 1)
}

/** A thin line of progress under the top of a page while something runs. */
@Composable
fun BusyBar(text: String, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "busy").animateFloat(0f, 1f, infiniteRepeatable(tween(1100)), label = "busy").value
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .clip(CircleShape)
                .background(OryxPalette.muted)
                .drawBehind {
                    val w = size.width * 0.3f
                    drawRect(OryxPalette.brand, topLeft = Offset((size.width + w) * t - w, 0f), size = Size(w, size.height))
                },
        )
        Text(text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
    }
}
