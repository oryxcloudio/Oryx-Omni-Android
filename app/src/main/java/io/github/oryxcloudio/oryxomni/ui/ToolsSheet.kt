package io.github.oryxcloudio.oryxomni.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oryxcloudio.oryxomni.AppModel
import io.github.oryxcloudio.oryxomni.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsSheet(model: AppModel, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = OryxPalette.popover,
        dragHandle = null,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar: Title + Close pill
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    stringResource(R.string.tools_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                )
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(OryxPalette.card)
                        .border(1.dp, OryxPalette.input, CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(stringResource(R.string.close), style = MaterialTheme.typography.labelLarge, color = OryxPalette.foreground)
                }
            }

            // 1. Color Theme
            ToolsSection(stringResource(R.string.tools_color_theme)) {
                val themes = listOf(
                    AppTheme.Ruby to stringResource(R.string.theme_ruby),
                    AppTheme.Oryx to stringResource(R.string.theme_oryx),
                    AppTheme.Cyberpunk to stringResource(R.string.theme_cyberpunk),
                    AppTheme.Amoled to stringResource(R.string.theme_amoled),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((theme, label) in themes) {
                        SelectPill(
                            label = label,
                            selected = model.appTheme == theme,
                            dot = theme.dot,
                            modifier = Modifier.weight(1f),
                            onClick = { model.changeAppTheme(theme) },
                        )
                    }
                }
            }

            // 2. Connect Button Shape
            ToolsSection(stringResource(R.string.tools_button_shape)) {
                val shapes = listOf(
                    ConnectShape.Circle to stringResource(R.string.shape_circle),
                    ConnectShape.Shield to stringResource(R.string.shape_shield),
                    ConnectShape.BlackHole to stringResource(R.string.shape_blackhole),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((shape, label) in shapes) {
                        SelectPill(
                            label = label,
                            selected = model.connectShape == shape,
                            modifier = Modifier.weight(1f),
                            onClick = { model.changeConnectShape(shape) },
                        )
                    }
                }
            }

            // 3. Fast DNS Server
            ToolsSection(stringResource(R.string.tools_fast_dns)) {
                val dnsList = listOf(
                    "default" to stringResource(R.string.dns_default),
                    "cloudflare" to "Cloudflare",
                    "google" to "Google",
                    "adguard" to "AdGuard",
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((id, label) in dnsList) {
                        SelectPill(
                            label = label,
                            selected = model.dnsMode == id,
                            modifier = Modifier.weight(1f),
                            onClick = { model.changeDnsMode(id) },
                        )
                    }
                }
            }

            // 4. Auto-Disconnect Sleep Timer
            ToolsSection(stringResource(R.string.tools_sleep_timer)) {
                val timers = listOf(
                    0 to stringResource(R.string.timer_off),
                    15 to stringResource(R.string.timer_15m),
                    30 to stringResource(R.string.timer_30m),
                    60 to stringResource(R.string.timer_1h),
                    120 to stringResource(R.string.timer_2h),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((mins, label) in timers) {
                        SelectPill(
                            label = label,
                            selected = model.sleepMinutes == mins,
                            modifier = Modifier.weight(1f),
                            onClick = { model.setSleepTimer(mins) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            // 5. Feature Toggles
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ToolToggleRow(
                    title = stringResource(R.string.tools_bypass_iran),
                    subtitle = stringResource(R.string.tools_bypass_iran_hint),
                    checked = model.bypassIran,
                    onChange = { model.changeBypassIran(it) },
                )
                ToolToggleRow(
                    title = stringResource(R.string.tools_adblock),
                    subtitle = stringResource(R.string.tools_adblock_hint),
                    checked = model.adBlock,
                    onChange = { model.changeAdBlock(it) },
                )
                ToolToggleRow(
                    title = stringResource(R.string.tools_autoconnect),
                    subtitle = stringResource(R.string.tools_autoconnect_hint),
                    checked = model.autoConnect,
                    onChange = { model.changeAutoConnect(it) },
                )
                ToolToggleRow(
                    title = stringResource(R.string.tools_shake),
                    subtitle = stringResource(R.string.tools_shake_hint),
                    checked = model.shakeConnect,
                    onChange = { model.changeShakeConnect(it) },
                )
                ToolToggleRow(
                    title = stringResource(R.string.tools_applock),
                    subtitle = stringResource(R.string.tools_applock_hint),
                    checked = model.appLock,
                    onChange = { model.changeAppLock(it) },
                )
            }
        }
    }
}

@Composable
private fun ToolsSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = OryxPalette.mutedForeground)
        content()
    }
}

@Composable
private fun SelectPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    dot: Color? = null,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .height(44.dp)
            .clip(shape)
            .background(if (selected) OryxPalette.primary.copy(alpha = 0.24f) else OryxPalette.card)
            .border(
                width = if (selected) 1.3.dp else 1.dp,
                color = if (selected) OryxPalette.brand else OryxPalette.border,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (dot != null) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(5.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.5.sp,
            ),
            color = if (selected) OryxPalette.foreground else OryxPalette.mutedForeground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ToolToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(ItemShape)
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(12.dp))
        OryxSwitch(checked, null)
    }
}
