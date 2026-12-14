package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.LocalCosmicPalette
import com.example.ui.theme.isAppDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProxyScreen(
    viewModel: ProxyViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dark = isAppDarkTheme()
    val accent = LocalCosmicPalette.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val displayProxies by viewModel.displayProxies.collectAsStateWithLifecycle()
    val fastestProxy by viewModel.fastestProxy.collectAsStateWithLifecycle()
    val isOfflineNoticeVisible by viewModel.isOfflineNoticeVisible.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val savedLinks by viewModel.savedLinks.collectAsStateWithLifecycle()
    val bannerItems by viewModel.bannerItems.collectAsStateWithLifecycle()
    val bannerSliderEnabled by viewModel.bannerSliderEnabled.collectAsStateWithLifecycle()
    val compactMode by viewModel.compactMode.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()

    val isFa = selectedLanguage == "fa"
    val listState = rememberLazyListState()
    val aliveCount = displayProxies.count { it.isAlive }

    Scaffold(
        containerColor = if (dark) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                color = if (dark) Color(0xFF040C18).copy(alpha = 0.72f) else MaterialTheme.colorScheme.background
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Oryx Proxy", fontWeight = FontWeight.Black, fontSize = 23.sp, letterSpacing = (-0.5).sp, color = accent.primary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(modifier = Modifier.size(8.dp), shape = RoundedCornerShape(4.dp), color = Color(0xFF4CAF50)) {}
                            Text(
                                text = stringResource(R.string.system_ready_with_count, aliveCount),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                            )
                        }
                    }

                    // Clean 3-button Top Bar: YouTube (@OryxCloud), Telegram (@Oryxpln), Settings
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TopCircleBtn(
                            bg = if (dark) Color(0xFFFF0033).copy(alpha = 0.18f) else Color(0xFFFFEBEE),
                            border = Color(0xFFFF0033).copy(alpha = 0.45f),
                            onClick = { TelegramLauncher.openExternalUrl(context, TelegramLauncher.YOUTUBE_CHANNEL_URL) }
                        ) { Icon(painterResource(id = R.drawable.ic_youtube), "YouTube", tint = Color.Unspecified, modifier = Modifier.size(20.dp)) }

                        TopCircleBtn(
                            bg = if (dark) Color(0xFF27C8FF).copy(alpha = 0.18f) else Color(0xFFE3F2FD),
                            border = Color(0xFF27C8FF).copy(alpha = 0.45f),
                            onClick = { TelegramLauncher.launchChannel(context) }
                        ) { Icon(painterResource(id = R.drawable.ic_telegram), "Telegram", tint = Color.Unspecified, modifier = Modifier.size(20.dp)) }

                        TopCircleBtn(
                            bg = if (dark) Color(0xFF0C1A2E).copy(alpha = 0.85f) else Color(0xFFF3F4F9),
                            border = if (dark) accent.primary.copy(alpha = 0.40f) else Color.Transparent,
                            onClick = onNavigateToSettings
                        ) { Icon(Icons.Default.Settings, stringResource(R.string.settings), tint = accent.primary, modifier = Modifier.size(21.dp)) }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = if (dark) Color(0xFF061020).copy(alpha = 0.86f) else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                border = BorderStroke(1.dp, if (dark) accent.primary.copy(alpha = 0.25f) else Color(0xFFE1E2EC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp)) {
                    Button(
                        onClick = { viewModel.fetchAndScanProxies() },
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Bolt, null, tint = if (dark) Color.Black else Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isScanning) (if (isFa) "در حال اسکن..." else "SCANNING...") else stringResource(R.string.scan_proxies_caps),
                            fontWeight = FontWeight.Black, fontSize = 14.sp,
                            color = if (dark) Color.Black else Color.White
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            when (val state = uiState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = accent.primary)
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(24.dp)) {
                        Text("🔴 ${state.message}", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        Button(onClick = { viewModel.fetchAndScanProxies() }) { Text(stringResource(R.string.retry)) }
                    }
                }
                is UiState.Success -> {
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp)) {
                        if (isOfflineNoticeVisible) {
                            item(key = "offline") {
                                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f))) {
                                    Text(stringResource(R.string.offline_notice), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                        if (bannerSliderEnabled && bannerItems.isNotEmpty()) {
                            item(key = "banner") { AdBannerSlideshow(banners = bannerItems) }
                        }

                        // Spotlight Fastest Proxy Card (Smart Connect + Next)
                        fastestProxy?.let { best ->
                            item(key = "spotlight") {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF081D32).copy(alpha = 0.88f) else Color(0xFFE3F2FD), contentColor = if (dark) Color(0xFFEAF4FF) else Color(0xFF101828)),
                                    border = BorderStroke(1.4.dp, Brush.linearGradient(listOf(accent.secondary, accent.primary)))
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(if (isFa) "⚡ سریع‌ترین سرور الان" else "⚡ FASTEST RIGHT NOW", fontSize = 11.sp, fontWeight = FontWeight.Black, color = accent.secondary)
                                            Text("${best.ping} ms", fontSize = 21.sp, fontWeight = FontWeight.Black, color = Color(0xFF00E676))
                                            Text("${best.server}:${best.port}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f), maxLines = 1)
                                        }
                                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(
                                                onClick = { TelegramLauncher.launchProxy(context, best.link) },
                                                shape = RoundedCornerShape(13.dp),
                                                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = accent.secondary)
                                            ) { Text(if (isFa) "اتصال سریع" else "SMART CONNECT", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color.Black) }

                                            OutlinedButton(
                                                onClick = { viewModel.nextQuickSwitchProxy()?.let { TelegramLauncher.launchProxy(context, it.link) } },
                                                shape = RoundedCornerShape(11.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.6f)),
                                                modifier = Modifier.height(26.dp)
                                            ) { Text(if (isFa) "بعدی ⏭" else "Next ⏭", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent.primary) }
                                        }
                                    }
                                }
                            }
                        }

                        if (displayProxies.isEmpty()) {
                            item(key = "empty") {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(40.dp)) {
                                    Text("🔍", fontSize = 44.sp)
                                    Text(stringResource(R.string.no_proxies_found), fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            items(items = displayProxies, key = { it.link }, contentType = { if (compactMode) "compact" else "full" }) { proxy ->
                                ProxyCard(
                                    proxy = proxy,
                                    isSaved = savedLinks.contains(proxy.link),
                                    compactMode = compactMode,
                                    onToggleSave = { viewModel.toggleSave(proxy.link) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCircleBtn(bg: Color, border: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.size(38.dp).clickable { onClick() },
        shape = RoundedCornerShape(19.dp),
        color = bg,
        border = if (border != Color.Transparent) BorderStroke(1.dp, border) else null
    ) { Box(contentAlignment = Alignment.Center) { content() } }
}
