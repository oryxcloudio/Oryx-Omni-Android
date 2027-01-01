package io.github.oryxcloudio.oryxomni

import android.Manifest
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import io.github.oryxcloudio.oryxomni.ui.AddServersSheetContent
import io.github.oryxcloudio.oryxomni.ui.AppsPage
import io.github.oryxcloudio.oryxomni.ui.BackgroundPrompt
import io.github.oryxcloudio.oryxomni.ui.BusyBar
import io.github.oryxcloudio.oryxomni.ui.ConnectedLight
import io.github.oryxcloudio.oryxomni.ui.EnterLinkDialog
import io.github.oryxcloudio.oryxomni.ui.FreePage
import io.github.oryxcloudio.oryxomni.ui.HomeScreen
import io.github.oryxcloudio.oryxomni.ui.Icons
import io.github.oryxcloudio.oryxomni.ui.ItemShape
import io.github.oryxcloudio.oryxomni.ui.LogsPage
import io.github.oryxcloudio.oryxomni.ui.OryxOmniTheme
import io.github.oryxcloudio.oryxomni.ui.OryxPalette
import io.github.oryxcloudio.oryxomni.ui.PrimaryButton
import io.github.oryxcloudio.oryxomni.ui.PublicConfigsDialog
import io.github.oryxcloudio.oryxomni.ui.ServersPage
import io.github.oryxcloudio.oryxomni.ui.SettingsPage
import io.github.oryxcloudio.oryxomni.ui.TelegramInvite
import io.github.oryxcloudio.oryxomni.ui.ToolsSheet
import io.github.oryxcloudio.oryxomni.ui.UpdateSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

enum class Screen { Home, Free, Servers, Apps, Logs, Settings }

class MainActivity : AppCompatActivity() {
    private val model by lazy { App.model(this) }
    private var page by mutableStateOf(Screen.Home)
    private var locked by mutableStateOf(false)
    private var sensorManager: SensorManager? = null
    private var lastShakeAt = 0L

    /** The page on screen; the emulator test opens each one. */
    val shown get() = page

    fun show(screen: Screen) {
        page = screen
    }

    private val vpnPermission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        model.permissionResult(result.resultCode == RESULT_OK)
    }

    private val unlockRequest = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) locked = false
    }

    private val shakeListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (!model.shakeConnect || locked) return
            val gx = event.values[0] / SensorManager.GRAVITY_EARTH
            val gy = event.values[1] / SensorManager.GRAVITY_EARTH
            val gz = event.values[2] / SensorManager.GRAVITY_EARTH
            val gForce = sqrt((gx * gx + gy * gy + gz * gz).toDouble()).toFloat()
            val now = System.currentTimeMillis()
            if (gForce > 2.65f && now - lastShakeAt > 2_000L) {
                lastShakeAt = now
                model.toggle { vpnPermission.launch(it) }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    /** The camera, for a config's or subscription's QR code (ZXing's own screen asks for the camera). */
    private val scan = registerForActivityResult(ScanContract()) { result ->
        result.contents?.takeIf { it.isNotBlank() }?.let {
            page = Screen.Servers
            model.addText(it)
        }
    }

    private fun startScan() {
        scan.launch(
            ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt(getString(R.string.scan_prompt))
                .setBeepEnabled(false),
        )
    }

    private fun promptUnlock() {
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (km == null || !km.isDeviceSecure) {
            locked = false
            return
        }
        @Suppress("DEPRECATION")
        val intent = km.createConfirmDeviceCredentialIntent(
            getString(R.string.app_name),
            getString(R.string.applock_prompt),
        )
        if (intent != null) unlockRequest.launch(intent) else locked = false
    }

    // The app works without it; only the "connected" notification stays hidden.
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        savedInstanceState?.getString(PAGE)?.let { saved -> Screen.entries.firstOrNull { it.name == saved }?.let { page = it } }
        if (savedInstanceState == null && model.appLock) {
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            if (km?.isDeviceSecure == true) locked = true
        }
        setContent {
            OryxOmniTheme {
                if (locked) {
                    AppLockOverlay(onUnlock = { promptUnlock() })
                } else {
                    OryxOmniApp(
                        model = model,
                        page = page,
                        onPage = { page = it },
                        onConnect = { model.toggle { vpnPermission.launch(it) } },
                        onScan = { startScan() },
                    )
                }
            }
        }
        model.loadApps()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (savedInstanceState == null) {
            handleIncoming(intent)
            model.updateSubscriptions(onlyStale = true)
            model.checkForUpdate()
            model.offerBackground()
            model.offerTelegramSoon()
            if (locked) promptUnlock()
            if (model.autoConnect && model.status == VpnState.Status.Stopped && (model.waySelected || model.servers.isNotEmpty())) {
                model.toggle { vpnPermission.launch(it) }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        model.visible = true
    }

    override fun onResume() {
        super.onResume()
        model.readBackground()
        model.refreshUsageStats()
        if (model.shakeConnect) {
            val sm = sensorManager ?: (getSystemService(Context.SENSOR_SERVICE) as? SensorManager).also { sensorManager = it }
            sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { acc ->
                sm.registerListener(shakeListener, acc, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    override fun onPause() {
        sensorManager?.unregisterListener(shakeListener)
        super.onPause()
    }

    override fun onStop() {
        model.visible = false
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncoming(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(PAGE, page.name)
    }

    /** Links shared from another app, or opened from a browser. */
    private fun handleIncoming(intent: Intent?) {
        if (intent?.action == ACTION_CONNECT) {
            if (model.status == VpnState.Status.Stopped) model.toggle { vpnPermission.launch(it) }
            return
        }
        val text = when (intent?.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_VIEW -> intent.dataString
            else -> null
        } ?: return
        page = Screen.Servers
        model.addText(text)
    }

    companion object {
        private const val PAGE = "page"
        const val ACTION_CONNECT = "io.github.oryxcloudio.oryxomni.CONNECT"
    }
}

@Composable
private fun AppLockOverlay(onUnlock: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(OryxPalette.background).padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.ic_oryx_logo),
                contentDescription = "Oryx Omni",
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(22.dp)).border(1.dp, OryxPalette.border, RoundedCornerShape(22.dp)),
            )
            Spacer(Modifier.height(18.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.applock_prompt), style = MaterialTheme.typography.bodyMedium, color = OryxPalette.mutedForeground)
            Spacer(Modifier.height(24.dp))
            PrimaryButton(stringResource(R.string.applock_unlock), onClick = onUnlock, icon = Icons.Lock, height = 46.dp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OryxOmniApp(model: AppModel, page: Screen, onPage: (Screen) -> Unit, onConnect: () -> Unit, onScan: () -> Unit) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var addSheet by remember { mutableStateOf(false) }
    var toolsSheet by remember { mutableStateOf(false) }
    var enterDialog by remember { mutableStateOf(false) }
    var publicDialog by remember { mutableStateOf(false) }
    var appFilter by rememberSaveable { mutableStateOf("") }
    var log by remember { mutableStateOf("") }

    BackHandler(enabled = page != Screen.Home) { onPage(if (page == Screen.Apps) Screen.Settings else Screen.Home) }

    val message = model.message
    LaunchedEffect(message?.id) {
        val m = message ?: return@LaunchedEffect
        val text = context.getString(m.res, *m.args.toTypedArray())
        val action = when (m.action) {
            Message.Action.Reconnect -> context.getString(R.string.reconnect)
            Message.Action.AllowBackground -> context.getString(R.string.background_allow)
            null -> null
        }
        model.messageShown(m)
        val result = snackbar.showSnackbar(text, actionLabel = action, withDismissAction = m.action != Message.Action.Reconnect)
        if (result == SnackbarResult.ActionPerformed) {
            when (m.action) {
                Message.Action.Reconnect -> model.reconnect()
                Message.Action.AllowBackground -> KeepUp.ask(context)
                null -> Unit
            }
        }
    }

    LaunchedEffect(page) {
        while (page == Screen.Logs) {
            log = withContext(Dispatchers.IO) { model.readLog() }
            delay(2_000)
        }
    }

    Scaffold(
        containerColor = OryxPalette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                Snackbar(
                    data,
                    containerColor = OryxPalette.popover,
                    contentColor = OryxPalette.foreground,
                    actionColor = OryxPalette.brand,
                    dismissActionContentColor = OryxPalette.mutedForeground,
                    shape = ItemShape,
                )
            }
        },
        bottomBar = { NavBar(page, onPage) },
    ) { inner ->
        Box(Modifier.fillMaxSize()) {
            ConnectedLight(model.running && page == Screen.Home)
            Column(Modifier.fillMaxSize().padding(inner)) {
                Spacer(Modifier.statusBarsPadding().height(8.dp))
                model.busy?.takeIf { it == R.string.public_downloading || it == R.string.public_testing }?.let {
                    BusyBar(stringResource(it), Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                }
                when (page) {
                    Screen.Home -> HomeScreen(
                        model = model,
                        onConnect = onConnect,
                        onOpenServers = { onPage(if (model.waySelected) Screen.Free else Screen.Servers) },
                        onOpenFree = { onPage(Screen.Free) },
                        onOpenTools = { toolsSheet = true },
                        onAdd = { addSheet = true },
                    )
                    Screen.Free -> FreePage(model, onPublic = { publicDialog = true }, onPicked = { onPage(Screen.Home) })
                    Screen.Servers -> ServersPage(model, onAdd = { addSheet = true }, onPublic = { publicDialog = true }, onPicked = { onPage(Screen.Home) })
                    Screen.Apps -> AppsPage(model, appFilter, { appFilter = it }, onBack = { onPage(Screen.Settings) })
                    Screen.Logs -> LogsPage(log)
                    Screen.Settings -> SettingsPage(model, onOpenApps = { onPage(Screen.Apps) }, onOpenTools = { toolsSheet = true })
                }
            }
        }
    }

    if (toolsSheet) {
        ToolsSheet(model = model, onDismiss = { toolsSheet = false })
    }
    if (addSheet) {
        ModalBottomSheet(onDismissRequest = { addSheet = false }, sheetState = rememberModalBottomSheetState(), containerColor = OryxPalette.popover) {
            AddServersSheetContent(model, onDone = { addSheet = false }, onEnter = { enterDialog = true }, onPublic = { publicDialog = true }, onScan = onScan)
        }
    }
    if (model.updateSheet) UpdateSheet(model)
    BackgroundPrompt(model)
    TelegramInvite(model)
    if (enterDialog) {
        EnterLinkDialog(onAdd = {
            enterDialog = false
            onPage(Screen.Servers)
            model.addText(it)
        }, onDismiss = { enterDialog = false })
    }
    if (publicDialog) {
        PublicConfigsDialog(onConfirm = {
            publicDialog = false
            onPage(Screen.Free)
            model.findPublic()
        }, onDismiss = { publicDialog = false })
    }
}

/** Lightweight floating bottom navigation dock with smooth active pill. */
@Composable
private fun NavBar(page: Screen, onPage: (Screen) -> Unit) {
    val items: List<Triple<Screen, Int, Pair<ImageVector, ImageVector>>> = remember {
        listOf(
            Triple(Screen.Home, R.string.nav_home, Icons.SquaresFour to Icons.SquaresFourFill),
            Triple(Screen.Free, R.string.nav_free, Icons.Gift to Icons.GiftFill),
            Triple(Screen.Servers, R.string.nav_servers, Icons.GlobeHemisphereWest to Icons.GlobeHemisphereWestFill),
            Triple(Screen.Logs, R.string.nav_logs, Icons.Scroll to Icons.ScrollFill),
            Triple(Screen.Settings, R.string.nav_settings, Icons.GearSix to Icons.GearSixFill),
        )
    }
    val current = if (page == Screen.Apps) Screen.Settings else page
    val pill = RoundedCornerShape(32.dp)
    val config = LocalConfiguration.current
    val room = config.screenWidthDp / config.fontScale
    val iconWidth = if (room >= 440) 60.dp else if (room >= 390) 48.dp else 44.dp
    val showName = room >= 390

    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 12.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .clip(pill)
                .background(OryxPalette.sidebar)
                .border(1.dp, OryxPalette.border, pill)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for ((target, label, icons) in items) {
                val on = current == target
                Row(
                    Modifier
                        .height(50.dp)
                        .then(if (on) Modifier else Modifier.width(iconWidth))
                        .clip(RoundedCornerShape(25.dp))
                        .background(if (on) OryxPalette.primary.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onPage(target) }
                        .animateContentSize()
                        .padding(horizontal = if (on) 16.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(if (on) icons.second else icons.first, stringResource(label), Modifier.size(24.dp), tint = if (on) OryxPalette.brand else OryxPalette.mutedForeground)
                    if (on && showName) {
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(label), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = OryxPalette.brand, maxLines = 1)
                    }
                }
            }
        }
    }
}
