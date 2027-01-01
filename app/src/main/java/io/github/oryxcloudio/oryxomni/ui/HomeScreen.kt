package io.github.oryxcloudio.oryxomni.ui

import android.text.format.Formatter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oryxcloudio.oryxomni.AppModel
import io.github.oryxcloudio.oryxomni.Health
import io.github.oryxcloudio.oryxomni.R
import io.github.oryxcloudio.oryxomni.Server
import io.github.oryxcloudio.oryxomni.UsageStats
import io.github.oryxcloudio.oryxomni.VpnState
import io.github.oryxcloudio.oryxomni.Warp
import io.github.oryxcloudio.oryxomni.Ways
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Oryx Omni Home Dashboard: clean obsidian layout with customizable connect core,
 * live status, GPU-cached world map with floating status pill, quick server controls,
 * and persistent Today / 7d / 30d usage analytics.
 */
@Composable
fun HomeScreen(
    model: AppModel,
    onConnect: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenFree: () -> Unit,
    onOpenTools: () -> Unit,
    onAdd: () -> Unit,
) {
    val status = model.status
    val context = LocalContext.current
    val canConnect = model.waySelected || model.servers.isNotEmpty()
    var pick by remember { mutableStateOf<WayPick?>(null) }
    val keyState = when (status) {
        VpnState.Status.Running -> KeyState.On
        VpnState.Status.Stopped -> KeyState.Off
        else -> KeyState.Busy
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        // Sleek Header
        AppHeader("Oryx Omni", { LogoTile() }) {
            HeaderAction(Icons.Sliders, stringResource(R.string.tools_title), onOpenTools)
            HeaderAction(Icons.Send, stringResource(R.string.telegram_channel), { openTelegram(context) })
            HeaderAction(Icons.Plus, stringResource(R.string.add_servers), onAdd)
        }

        Spacer(Modifier.height(10.dp))

        // Hero Connect Button + Status Headline & Selected Route Subtitle
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val adding = status == VpnState.Status.Stopped && !canConnect
            val label = stringResource(
                when {
                    adding -> R.string.add_servers
                    status == VpnState.Status.Stopped -> R.string.connect
                    status == VpnState.Status.Starting -> R.string.cancel
                    else -> R.string.disconnect
                },
            )
            ConnectKey(
                state = keyState,
                label = label,
                contentDescription = label,
                enabled = status != VpnState.Status.Stopping,
                onClick = if (adding) onAdd else onConnect,
                side = 210.dp,
                icon = if (adding) Icons.Plus else Icons.Power,
                note = when {
                    status == VpnState.Status.Running -> ({ elapsed(model.connectedAt) })
                    status == VpnState.Status.Starting -> model.usualConnectSeconds?.takeIf { it >= 3 }?.let { s -> { stringResource(R.string.usually_about, s) } }
                    else -> null
                },
                shape = model.connectShape,
            )

            Spacer(Modifier.height(8.dp))

            val statusHeadline = when (status) {
                VpnState.Status.Running -> stringResource(R.string.home_status_connected)
                VpnState.Status.Starting -> stringResource(R.string.status_starting)
                VpnState.Status.Stopping -> stringResource(R.string.status_stopping)
                VpnState.Status.Stopped -> stringResource(R.string.home_status_disconnected)
            }
            Text(
                statusHeadline,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp),
                color = if (status == VpnState.Status.Running) OryxPalette.ringAccent else OryxPalette.foreground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.home_selected_server, selectedRouteLabel(model)),
                style = MaterialTheme.typography.bodyMedium,
                color = OryxPalette.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )

            // Active Sleep Timer pill (when scheduled)
            model.sleepEndsAt?.let { endsAt ->
                Spacer(Modifier.height(8.dp))
                SleepCountdownPill(endsAt)
            }
        }

        Spacer(Modifier.height(16.dp))

        // World Map Card with floating status pill & error alert
        MapStatusCard(model, canConnect)

        Spacer(Modifier.height(16.dp))

        // Servers Header + Quick Action Pills (matching 17993.jpg)
        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(R.string.nav_servers),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickPill(stringResource(R.string.home_countries), onClick = onOpenFree)
                QuickPill(
                    text = stringResource(R.string.home_refresh),
                    onClick = {
                        if (model.subscriptions.isNotEmpty() || model.servers.isNotEmpty()) model.refreshAll()
                        else onOpenFree()
                    },
                )
            }
        }

        // Sleek Server Selector Box
        ServerBox(model, onOpenServers) { pick = it }

        Spacer(Modifier.height(14.dp))

        // Live Usage Stats Card (Today / 7 Days / 30 Days + Live Speeds)
        UsageStatsCard(model)

        Spacer(Modifier.height(14.dp))
    }

    WaySheet(model, pick) { pick = it }
}

@Composable
private fun selectedRouteLabel(model: AppModel): String {
    val server = model.servers.firstOrNull { it.id == model.selected }
    return when {
        model.foxSelected -> stringResource(R.string.fox_name)
        model.warpSelected -> stringResource(R.string.warp_name)
        model.waySelected -> wayTitle(model)
        model.autoSelected -> stringResource(R.string.auto_name)
        server != null -> displayName(server)
        else -> stringResource(R.string.empty_title)
    }
}

@Composable
private fun QuickPill(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(OryxPalette.card)
            .border(1.dp, OryxPalette.border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = OryxPalette.foreground, maxLines = 1)
    }
}

@Composable
private fun SleepCountdownPill(endsAt: Long) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(endsAt) {
        while (true) {
            now = System.currentTimeMillis()
            delay(10_000)
        }
    }
    val mins = ((endsAt - now) / 60_000L).coerceAtLeast(1L)
    Badge(stringResource(R.string.sleep_timer_left, mins.toInt()), Tone.Brand)
}

/**
 * Lightweight ambient top glow when connected — NO offscreen compositing layer,
 * NO BlendMode.DstIn, zero frame drops!
 */
@Composable
fun ConnectedLight(on: Boolean, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (on) 1f else 0f, tween(500), label = "light")
    if (alpha < 0.01f) return
    val primary = OryxPalette.primary
    val glow = OryxPalette.primaryGlow
    Box(
        modifier
            .fillMaxWidth()
            .fillMaxHeight(0.48f)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val b1 = Brush.radialGradient(
                    listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.5f, -h * 0.1f),
                    radius = w * 0.95f,
                )
                val b2 = Brush.radialGradient(
                    listOf(glow.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.08f),
                    radius = w * 0.65f,
                )
                onDrawBehind {
                    drawRect(b1, alpha = alpha)
                    drawRect(b2, alpha = alpha)
                }
            },
    )
}

@Composable
private fun LogoTile() {
    Box(
        Modifier
            .size(36.dp)
            .clip(ControlShape)
            .background(Color.Black)
            .border(1.dp, OryxPalette.border, ControlShape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_oryx_logo),
            contentDescription = "Oryx Omni",
            modifier = Modifier.size(34.dp),
        )
    }
}

/** "1:05" or "1:02:05", kept left to right in Persian text; ticks every second. */
@Composable
private fun elapsed(since: Long?): String {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(since) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val seconds = ((now - (since ?: now)) / 1000).coerceAtLeast(0)
    val text = if (seconds >= 3600) {
        String.format(Locale.US, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
    } else {
        String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60)
    }
    return "⁦$text⁩"
}

/** A country's name in the app's language. */
@Composable
fun countryName(code: String): String {
    val locale = LocalConfiguration.current.locales[0]
    return Locale("", code).getDisplayCountry(locale).ifEmpty { code }
}

/** Clean map card with floating status pill (like 17993.jpg) and optional error banner. */
@Composable
private fun MapStatusCard(model: AppModel, canConnect: Boolean) {
    val health = model.health
    val running = model.running
    val status = model.status
    val error = if (status == VpnState.Status.Stopped) model.vpnError ?: model.localError?.let { stringResource(it) } else null

    val pillColor = when {
        error != null -> OryxPalette.destructive
        running && health.state == Health.State.Failed -> OryxPalette.warning
        running -> OryxPalette.success
        status != VpnState.Status.Stopped -> OryxPalette.brand
        else -> OryxPalette.brand
    }

    val homeLabel = model.homeCountry?.let { countryName(it) }
    val exitLabel = health.country?.let { code ->
        val c = countryName(code)
        health.city?.takeIf { it.isNotBlank() && it != c }?.let { "$c · $it" } ?: c
    }

    val pillText = when {
        status == VpnState.Status.Starting -> stringResource(model.progress ?: R.string.status_starting_hint, *model.progressArgs.toTypedArray())
        status == VpnState.Status.Stopping -> stringResource(R.string.status_stopping)
        running && health.state == Health.State.Failed -> stringResource(R.string.not_answering)
        running && exitLabel != null -> if (health.delay > 0) "$exitLabel • ${stringResource(R.string.delay_ms, health.delay)}" else exitLabel
        running -> stringResource(R.string.exit_finding)
        homeLabel != null -> stringResource(R.string.home_map_ready_country, homeLabel)
        canConnect -> stringResource(R.string.home_map_ready)
        else -> stringResource(R.string.status_off_empty)
    }

    OryxCard(
        modifier = if (error != null) Modifier.border(1.dp, OryxPalette.destructive.copy(alpha = 0.55f), CardShape) else Modifier,
        padding = PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(152.dp)) {
            WorldMap(
                home = model.homeCountry,
                exitCountry = if (running && health.state != Health.State.Failed) health.country else null,
                exitAt = if (running && health.state != Health.State.Failed) health.at else null,
                height = 152.dp,
                showCornerLegend = false,
                modifier = Modifier.fillMaxWidth().padding(8.dp),
            )
            // Floating obsidian glass pill at bottom-center (exact 17993.jpg vibe)
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .clip(CircleShape)
                    .background(OryxPalette.background.copy(alpha = 0.88f))
                    .border(1.dp, OryxPalette.border, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusDot(pillColor, pulse = status == VpnState.Status.Starting)
                Spacer(Modifier.width(8.dp))
                Text(
                    pillText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium, fontSize = 12.5.sp),
                    color = OryxPalette.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (running && health.state == Health.State.Failed) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.RefreshCw,
                        stringResource(R.string.health_check_now),
                        Modifier.size(14.dp).clickable { model.checkNow() },
                        tint = OryxPalette.warning,
                    )
                }
            }
        }

        // Show connection error cleanly below map if one occurred
        if (error != null) {
            HorizontalDivider(color = OryxPalette.border)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Lead { Icon(Icons.CircleAlert, null, Modifier.size(20.dp), tint = OryxPalette.destructive) }
                val line = if (model.findingNames) "$error\n${stringResource(R.string.warp_finding_names)}" else error
                TitleAndLine(stringResource(R.string.could_not_connect), line, Modifier.weight(1f), lines = if (model.findingNames) 8 else 6)
                IconAction(Icons.X, stringResource(R.string.close), { model.clearError() })
            }
        } else if (running && health.ip != null) {
            // Compact exit IP row when connected
            HorizontalDivider(color = OryxPalette.border)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (model.throughWarp) WarpMark(health.country, OryxPalette.card) else FlagIcon(health.country, width = 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (model.throughWarp) "Cloudflare WARP" else (exitLabel ?: stringResource(R.string.exit_location)),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    health.ip ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = GeistMono),
                    color = OryxPalette.mutedForeground,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Live Usage Stats Card: Today / 7 Days / 30 Days + Live Down/Up speed (matching 17993.jpg). */
@Composable
private fun UsageStatsCard(model: AppModel) {
    val stats = model.usageStats
    val running = model.running
    val context = LocalContext.current

    OryxCard(padding = PaddingValues(14.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(if (running) OryxPalette.success else OryxPalette.foreground, Modifier.size(8.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.usage_stats_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
            LiveSpeedReadout(model, running)
        }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UsageTile(
                title = stringResource(R.string.usage_today),
                bytes = formatBytes(context, stats.todayBytes),
                duration = formatDuration(stats.todaySeconds),
                modifier = Modifier.weight(1f),
            )
            UsageTile(
                title = stringResource(R.string.usage_7d),
                bytes = formatBytes(context, stats.weekBytes),
                duration = formatDuration(stats.weekSeconds),
                modifier = Modifier.weight(1f),
            )
            UsageTile(
                title = stringResource(R.string.usage_30d),
                bytes = formatBytes(context, stats.monthBytes),
                duration = formatDuration(stats.monthSeconds),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Isolated leaf composable: traffic updates every second ONLY recompose this tiny row! */
@Composable
private fun LiveSpeedReadout(model: AppModel, running: Boolean) {
    if (!running) {
        Text(
            stringResource(R.string.usage_24h_label),
            style = MaterialTheme.typography.labelSmall,
            color = OryxPalette.mutedForeground,
        )
        return
    }
    val t = model.traffic
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "↓ ${rate(t.down)}",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = GeistMono, fontWeight = FontWeight.SemiBold),
            color = OryxPalette.ringAccent,
            maxLines = 1,
        )
        Text(
            "↑ ${rate(t.up)}",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = GeistMono),
            color = OryxPalette.mutedForeground,
            maxLines = 1,
        )
    }
}

@Composable
private fun UsageTile(title: String, bytes: String, duration: String, modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier
            .clip(shape)
            .background(OryxPalette.background.copy(alpha = 0.72f))
            .border(1.dp, OryxPalette.border, shape)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = OryxPalette.mutedForeground, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(
            bytes,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = GeistMono, fontWeight = FontWeight.Bold, fontSize = 13.sp),
            color = OryxPalette.ringAccent,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            duration,
            style = MaterialTheme.typography.labelSmall,
            color = OryxPalette.mutedForeground,
            maxLines = 1,
        )
    }
}

private fun formatBytes(context: android.content.Context, bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    return "⁦${Formatter.formatShortFileSize(context, bytes)}⁩"
}

@Composable
private fun formatDuration(totalSeconds: Long): String {
    val mins = (totalSeconds / 60L).coerceAtLeast(0L)
    val hrs = mins / 60L
    val remMins = mins % 60L
    return when {
        hrs > 0 -> stringResource(R.string.duration_hm, hrs.toInt(), remMins.toInt())
        else -> stringResource(R.string.duration_m, mins.toInt())
    }
}

@Composable
private fun Lead(content: @Composable () -> Unit) {
    Box(Modifier.width(30.dp), contentAlignment = Alignment.Center) { content() }
    Spacer(Modifier.width(10.dp))
}

@Composable
private fun TitleAndLine(title: String, line: String, modifier: Modifier = Modifier, lines: Int = 1) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(line, style = MaterialTheme.typography.bodySmall, maxLines = lines, overflow = TextOverflow.Ellipsis)
    }
}

/** The chosen server, and the way to change it. */
@Composable
private fun ServerBox(model: AppModel, onOpen: () -> Unit, onPick: (WayPick) -> Unit) {
    val server = model.servers.firstOrNull { it.id == model.selected }
    val auto = model.autoSelected
    val warp = model.warpSelected
    val fox = model.foxSelected
    val way = model.waySelected && !warp && !fox
    val shown = server ?: if (!model.waySelected && !auto) model.servers.firstOrNull() else null
    OryxCard(padding = PaddingValues(0.dp), onClick = onOpen) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Lead {
                when {
                    warp -> WarpMark(warpShownCode(model), OryxPalette.card)
                    fox -> FoxMark()
                    way -> Ways.kindOf(model.selected)?.let { WayMark(it, 24.dp) } ?: Icon(if (model.selected == Ways.AUTO_FREE) Icons.Sparkles else Icons.Waypoints, null, Modifier.size(22.dp), tint = OryxPalette.brand)
                    auto -> Icon(Icons.Zap, null, Modifier.size(20.dp), tint = OryxPalette.brand)
                    shown != null -> ServerFlag(shown)
                    else -> Icon(Icons.Globe, null, Modifier.size(20.dp), tint = OryxPalette.mutedForeground)
                }
            }
            when {
                fox -> TitleAndLine(stringResource(R.string.fox_name), foxLine(model), Modifier.weight(1f))
                way -> TitleAndLine(wayTitle(model), wayLine(model), Modifier.weight(1f))
                warp -> TitleAndLine(
                    stringResource(R.string.warp_name),
                    warpLocationName(model.warpLocation).let {
                        when {
                            Warp.usesPsiphon(model.warpLocation) -> "$it · ${stringResource(R.string.warp_through_psiphon)}"
                            Warp.fullSpeedRegion(model.warpLocation) != null -> "$it · ${stringResource(R.string.warp_full_speed_note)}"
                            else -> it
                        }
                    },
                    Modifier.weight(1f),
                )
                auto -> TitleAndLine(
                    stringResource(R.string.auto_name),
                    model.activeServer()?.takeIf { model.running }?.let { stringResource(R.string.auto_now, displayName(it)) } ?: stringResource(R.string.auto_hint_short, model.servers.size),
                    Modifier.weight(1f),
                )
                shown != null -> {
                    TitleAndLine(displayName(shown), sourceLine(model, shown), Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Ping(shown, model)
                }
                else -> TitleAndLine(stringResource(R.string.empty_title), stringResource(R.string.tap_to_add), Modifier.weight(1f))
            }
            Spacer(Modifier.width(6.dp))
            if (model.waySelected) ProSwitch(model)
            DirectionalIcon(Icons.ChevronRight, null, Modifier.size(22.dp))
        }
        if (model.waySelected) {
            HorizontalDivider(color = OryxPalette.border)
            ConnectionPath(model, onPick)
        }
    }
}

/** Pro: the path shows its relay too, and each part can be chosen. */
@Composable
private fun ProSwitch(model: AppModel) {
    Box(
        Modifier.heightIn(min = 48.dp).clip(CircleShape).toggleable(model.pro, role = androidx.compose.ui.semantics.Role.Switch, onValueChange = { model.changePro(it) }),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(R.string.way_pro),
            style = MaterialTheme.typography.labelMedium,
            color = if (model.pro) OryxPalette.brand else OryxPalette.mutedForeground,
            maxLines = 1,
            modifier = Modifier
                .clip(CircleShape)
                .background(if (model.pro) TileOn else Color.Transparent)
                .border(1.dp, if (model.pro) OryxPalette.brand.copy(alpha = 0.5f) else OryxPalette.input, CircleShape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun sourceLine(model: AppModel, server: Server): String {
    val subscription = model.subscriptions.firstOrNull { it.id == server.subscription } ?: return stringResource(R.string.manual_configs)
    val name = if (subscription.public) stringResource(R.string.public_sub_name) else subscription.name
    val summary = subscription.usage?.let { usageSummary(it) } ?: return name
    return "$name: $summary"
}

/** Cached dot list parsed once per process so WorldMap never re-parses hex rows. */
private val CachedWorldDots: List<Offset> by lazy {
    val list = ArrayList<Offset>(4096)
    for ((r, hex) in WorldData.LAND.withIndex()) {
        for ((i, ch) in hex.withIndex()) {
            val bits = ch.digitToInt(16)
            for (b in 0 until 4) if (bits and (8 shr b) != 0) list += Offset(i * 4 + b + 0.5f, r + 0.5f)
        }
    }
    list
}

/**
 * GPU-accelerated dot-matrix WorldMap: uses `withTransform` so ZERO per-frame Offset allocations
 * occur during zoom animations!
 */
@Composable
fun WorldMap(
    home: String?,
    exitCountry: String?,
    exitAt: Pair<Double, Double>?,
    modifier: Modifier = Modifier,
    height: Dp? = null,
    showCornerLegend: Boolean = true,
) {
    val from = home?.let { WorldData.PLACES[it] }
    val to = exitAt ?: exitCountry?.let { WorldData.PLACES[it] }
    val cols = WorldData.COLS.toFloat()
    val rows = WorldData.LAND.size.toFloat()
    val land = OryxPalette.mutedForeground.copy(alpha = 0.30f)
    val homeColor = OryxPalette.foreground
    val exitColor = OryxPalette.success
    val lineColor = OryxPalette.brand
    val hole = OryxPalette.card

    fun unit(at: Pair<Double, Double>) = Offset(
        ((at.second + 180) / WorldData.STEP).toFloat(),
        ((WorldData.TOP - at.first) / WorldData.STEP).toFloat().coerceIn(0f, rows),
    )

    val homePath = remember(home) { buildCountryPath(home, rows) }
    val exitPath = remember(exitCountry) { buildCountryPath(exitCountry, rows) }

    val target = remember(from, to) {
        val a = from?.let { unit(it) }
        val b = to?.let { unit(it) } ?: a ?: return@remember null
        val left = minOf(a?.x ?: b.x, b.x)
        val right = maxOf(a?.x ?: b.x, b.x)
        val top = minOf(a?.y ?: b.y, b.y)
        val bottom = maxOf(a?.y ?: b.y, b.y)
        val zoom = minOf(cols / maxOf((right - left) * 3.2f, 60f), rows / maxOf((bottom - top) * 4f, 24f)).coerceIn(1f, 2.1f)
        val halfW = cols / (2 * zoom)
        val halfH = rows / (2 * zoom)
        Triple(zoom, ((left + right) / 2).coerceIn(halfW, cols - halfW), ((top + bottom) / 2).coerceIn(halfH, rows - halfH))
    }
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(target) {
        if (target == null) progress.snapTo(0f) else progress.animateTo(1f, tween(800))
    }

    Box(modifier.clip(ItemShape)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .then(if (height != null) Modifier.height(height) else Modifier.aspectRatio(cols / rows)),
        ) {
            val t = progress.value
            val zoom = 1f + ((target?.first ?: 1f) - 1f) * t
            val cx = cols / 2 + ((target?.second ?: (cols / 2)) - cols / 2) * t
            val cy = rows / 2 + ((target?.third ?: (rows / 2)) - rows / 2) * t
            val cell = maxOf(size.width / cols, size.height / rows)
            val scale = cell * zoom
            val tx = size.width / 2f - cx * scale
            val ty = size.height / 2f - cy * scale

            // GPU transform: draws all cached dots & country vectors with ZERO per-frame allocations!
            withTransform({
                translate(left = tx, top = ty)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                drawPoints(
                    points = CachedWorldDots,
                    pointMode = PointMode.Points,
                    color = land,
                    strokeWidth = (0.64f * (0.6f + 0.4f * zoom)) / zoom,
                    cap = StrokeCap.Round,
                )
                if (home != exitCountry && homePath != null) {
                    drawPath(homePath, homeColor.copy(alpha = 0.20f))
                    drawPath(homePath, homeColor, style = Stroke(width = 1.2.dp.toPx() / scale, join = StrokeJoin.Round))
                }
                if (exitPath != null) {
                    drawPath(exitPath, exitColor.copy(alpha = 0.22f))
                    drawPath(exitPath, exitColor, style = Stroke(width = 1.2.dp.toPx() / scale, join = StrokeJoin.Round))
                }
            }

            fun screen(at: Pair<Double, Double>): Offset {
                val u = unit(at)
                return Offset(u.x * scale + tx, u.y * scale + ty)
            }

            val a = from?.let { screen(it) }
            val b = to?.let { screen(it) }
            if (a != null && b != null && (a - b).getDistance() > cell) {
                val mid = Offset((a.x + b.x) / 2, minOf(a.y, b.y) - (a - b).getDistance() * 0.28f)
                val arcPath = Path().apply {
                    moveTo(a.x, a.y)
                    quadraticTo(mid.x, mid.y, b.x, b.y)
                }
                drawPath(
                    arcPath,
                    lineColor,
                    style = Stroke(
                        width = cell * 0.35f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(cell * 0.9f, cell * 0.6f)),
                    ),
                )
            }
            a?.let {
                drawCircle(homeColor.copy(alpha = 0.22f), cell * 1.3f, it)
                drawCircle(homeColor, cell * 0.7f, it)
                drawCircle(hole, cell * 0.32f, it)
            }
            b?.let {
                drawCircle(exitColor.copy(alpha = 0.28f), cell * 1.7f, it)
                drawCircle(exitColor, cell * 0.8f, it)
            }
        }

        if (showCornerLegend) {
            Row(Modifier.align(Alignment.BottomStart).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (from != null) MapKey(homeColor, stringResource(R.string.map_you), home)
                if (to != null) MapKey(exitColor, stringResource(R.string.map_exit), exitCountry)
            }
        }
    }
}

private fun buildCountryPath(code: String?, rows: Float): Path? {
    val shape = code?.let { WorldData.SHAPES[it] } ?: return null
    val path = Path()
    for (ring in shape.split(';')) {
        ring.split(' ').forEachIndexed { i, pt ->
            val lon = pt.substringBefore(',').toDouble()
            val lat = pt.substringAfter(',').toDouble()
            val ux = ((lon + 180.0) / WorldData.STEP).toFloat()
            val uy = ((WorldData.TOP - lat) / WorldData.STEP).toFloat().coerceIn(0f, rows)
            if (i == 0) path.moveTo(ux, uy) else path.lineTo(ux, uy)
        }
        path.close()
    }
    return path
}

@Composable
private fun MapKey(color: Color, text: String, country: String?) {
    Row(
        Modifier.clip(ControlShape).background(OryxPalette.card.copy(alpha = 0.85f)).padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = OryxPalette.mutedForeground)
        if (country != null) {
            Spacer(Modifier.width(5.dp))
            FlagIcon(country, width = 14.dp)
        }
    }
}

/** "vless / ws / tls" reads as "VLESS". */
fun protocolOf(kind: String): String = kind.substringBefore(" / ").uppercase()

private const val IRAN_FLAG = "🇮🇷"

/** A server's name without the flag that is already shown beside it; Iran's is never shown. */
fun displayName(server: Server): String {
    val country = server.country
    return server.name.replace(IRAN_FLAG, "").let { name -> country?.let { name.replace(flag(it).ifEmpty { IRAN_FLAG }, "") } ?: name }.trim().ifEmpty { server.name }
}

@Composable
fun ServerFlag(server: Server) {
    val country = server.country
    if (country != null) FlagIcon(country, width = 24.dp) else Icon(Icons.Globe, null, Modifier.size(20.dp), tint = OryxPalette.mutedForeground)
}

/** How a delay reads: green when quick, yellow when slow, red when very slow. */
fun delayColor(delay: Int): Color = when {
    delay >= 800 -> OryxPalette.destructive
    delay >= 300 -> OryxPalette.warning
    else -> OryxPalette.success
}

/** A server's delay as a plain colored number; a moving placeholder while it is being measured. */
@Composable
fun Ping(server: Server, model: AppModel) {
    val delay = server.delay
    when {
        server.id in model.measuring -> Box(Modifier.size(width = 44.dp, height = 14.dp).clip(CircleShape).background(shimmer()))
        delay == null -> Unit
        delay <= 0 -> Text(stringResource(R.string.delay_failed), style = MaterialTheme.typography.labelMedium, color = OryxPalette.destructive, maxLines = 1)
        else -> Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(String.format(LocalConfiguration.current.locales[0], "%d", delay), style = MaterialTheme.typography.titleSmall, color = delayColor(delay), maxLines = 1)
            Text("ms", style = MaterialTheme.typography.labelSmall, color = OryxPalette.mutedForeground, maxLines = 1)
        }
    }
}

/** The small round mark: the logo. */
@Composable
fun LogoMark(modifier: Modifier = Modifier) {
    Box(modifier.size(32.dp).clip(ItemShape).background(Color.Black), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.ic_oryx_logo), null, Modifier.size(30.dp))
    }
}
