package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCosmicPalette
import com.example.ui.theme.isAppDarkTheme

fun computeHealthGrade(ping: Long): Pair<String, Color> = when {
    ping in 1..100 -> "A+" to Color(0xFF00E676)
    ping in 101..180 -> "A" to Color(0xFF34D399)
    ping in 181..300 -> "B" to Color(0xFFFFD600)
    else -> "C" to Color(0xFFFF9100)
}

@Composable
fun ProxyCard(
    proxy: ProxyItem,
    isSaved: Boolean = false,
    compactMode: Boolean = false,
    onToggleSave: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dark = isAppDarkTheme()
    val accent = LocalCosmicPalette.current
    var showQr by remember { mutableStateOf(false) }

    val latencyColor = when {
        proxy.ping in 0..150 -> Color(0xFF00E676)
        proxy.ping in 151..300 -> Color(0xFFFFD600)
        else -> Color(0xFFFF1744)
    }

    if (showQr) ProxyQrDialog(proxy = proxy, onDismiss = { showQr = false })

    if (compactMode) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 3.dp)
                .clickable { TelegramLauncher.launchProxy(context, proxy.link) },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF0A1628).copy(alpha = 0.84f) else Color(0xFFF6F8FC), contentColor = if (dark) Color(0xFFEAF4FF) else Color(0xFF101828)),
            border = BorderStroke(1.dp, if (dark) accent.primary.copy(alpha = 0.25f) else Color(0xFFE1E2EC))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Text("${proxy.server}:${proxy.port}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    if (proxy.secretType == SecretType.FAKE_TLS) StatusChip("TLS", Color(0xFF19E6D2).copy(alpha = 0.18f), Color(0xFF19E6D2))
                }
                Text(if (proxy.isAlive && proxy.ping > 0) "${proxy.ping} ms" else "--", fontWeight = FontWeight.Black, fontSize = 13.sp, color = latencyColor, modifier = Modifier.padding(horizontal = 8.dp))
                Icon(Icons.Default.Send, "Connect", tint = accent.primary, modifier = Modifier.size(17.dp))
            }
        }
        return
    }

    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF0A1628).copy(alpha = 0.84f) else Color(0xFFF6F8FC), contentColor = if (dark) Color(0xFFEAF4FF) else Color(0xFF101828)),
        border = BorderStroke(1.dp, if (dark) accent.primary.copy(alpha = 0.26f) else Color(0xFFE1E2EC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Proxy ${proxy.id}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        if (!proxy.isScanned) {
                            StatusChip(stringResource(R.string.scanning_status), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary)
                        } else if (proxy.isAlive && proxy.ping > 0) {
                            val (g, gc) = computeHealthGrade(proxy.ping)
                            StatusChip(g, gc.copy(alpha = 0.18f), gc)
                        }
                        if (proxy.secretType == SecretType.FAKE_TLS) {
                            StatusChip("🛡️ Fake-TLS", Color(0xFF19E6D2).copy(alpha = 0.18f), Color(0xFF19E6D2))
                        }
                        if (proxy.isForDownload) {
                            StatusChip("DL ⭐", Color(0xFF27C8FF).copy(alpha = 0.18f), Color(0xFF27C8FF))
                        }
                    }
                    Text("${proxy.server}:${proxy.port}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.76f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (!proxy.isScanned) Text("...", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    else if (proxy.isAlive && proxy.ping > 0) {
                        Text("${proxy.ping} ms", fontSize = 18.sp, fontWeight = FontWeight.Black, color = latencyColor)
                        Text("PING", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
                    } else Text("--", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 9.dp), color = if (dark) accent.primary.copy(alpha = 0.14f) else Color(0xFFE1E2EC))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = {
                        (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("Oryx Proxy", proxy.link))
                        Toast.makeText(context, context.getString(R.string.copied), Toast.LENGTH_SHORT).show()
                    }, modifier = Modifier.size(34.dp)) { Icon(Icons.Default.ContentCopy, "Copy", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) }

                    if (onToggleSave != null) {
                        IconButton(onClick = { onToggleSave() }, modifier = Modifier.size(34.dp)) {
                            Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "Save", tint = if (isSaved) accent.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                        }
                    }
                    IconButton(onClick = { showQr = true }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.QrCode2, "QR", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                    }
                }

                Button(
                    onClick = { TelegramLauncher.launchProxy(context, proxy.link) },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent.primary),
                    modifier = Modifier.height(35.dp)
                ) {
                    Text(stringResource(R.string.connect), fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (dark) Color.Black else Color.White)
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.Send, null, tint = if (dark) Color.Black else Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun StatusChip(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(text, color = fg, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
    }
}
