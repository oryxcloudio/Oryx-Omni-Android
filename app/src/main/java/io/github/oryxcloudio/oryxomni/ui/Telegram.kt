package io.github.oryxcloudio.oryxomni.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.oryxcloudio.oryxomni.AppModel
import io.github.oryxcloudio.oryxomni.R

/** Official Oryx Omni Telegram channel and GitHub repository. */
const val TELEGRAM_CHANNEL = "https://t.me/Oryxpln"
const val GITHUB_REPO = "https://github.com/oryxcloudio/Oryx-Omni-Android"

/** Opens the channel in the Telegram app, or the browser if Telegram isn't installed. */
fun openTelegram(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_CHANNEL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/** Opens the official Oryx Omni GitHub repository. */
fun openGitHub(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPO))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/**
 * Prompts the user to join the Oryx Omni Telegram channel shortly after opening the app.
 */
@Composable
fun TelegramInvite(model: AppModel) {
    if (!model.telegramInvite) return
    val context = LocalContext.current
    Dialog(onDismissRequest = { model.closeTelegramInvite() }) {
        val shape = RoundedCornerShape(24.dp)
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(OryxPalette.popover)
                .border(1.dp, OryxPalette.brand.copy(alpha = 0.45f), shape),
        ) {
            // Crimson ambient glow behind the Oryx Omni emblem
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                listOf(OryxPalette.primaryGlow.copy(alpha = 0.36f), Color.Transparent),
                                center = Offset(size.width / 2, 0f),
                                radius = size.width * 0.65f,
                            ),
                        )
                    },
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_oryx_logo),
                    contentDescription = "Oryx Omni",
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.2.dp, OryxPalette.brand.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    stringResource(R.string.telegram_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.telegram_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OryxPalette.mutedForeground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        "t.me/Oryxpln",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GeistMono,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = OryxPalette.brand,
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(onClick = { model.closeTelegramInvite() }) {
                        Text(stringResource(R.string.telegram_not_now), color = OryxPalette.mutedForeground)
                    }
                    Button(
                        onClick = {
                            openTelegram(context)
                            model.closeTelegramInvite()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OryxPalette.primary,
                            contentColor = OryxPalette.primaryForeground,
                        ),
                        shape = ItemShape,
                    ) {
                        Icon(Icons.Send, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.telegram_join))
                    }
                }
            }
        }
    }
}
