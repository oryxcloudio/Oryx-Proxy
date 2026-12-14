package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CosmicPalettes
import com.example.ui.theme.LocalCosmicPalette
import com.example.ui.theme.isAppDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ProxyViewModel,
    onBackClick: () -> Unit,
    onNavigateToSavedProxies: () -> Unit,
    onNavigateToSpeedTest: () -> Unit,
    onNavigateToSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dark = isAppDarkTheme()
    val accent = LocalCosmicPalette.current

    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val cosmicAccent by viewModel.cosmicAccent.collectAsStateWithLifecycle()
    val galaxyBgEnabled by viewModel.galaxyBgEnabled.collectAsStateWithLifecycle()
    val compactMode by viewModel.compactMode.collectAsStateWithLifecycle()
    val turboScan by viewModel.turboScan.collectAsStateWithLifecycle()
    val autoScanEnabled by viewModel.autoScanEnabled.collectAsStateWithLifecycle()
    val autoScanInterval by viewModel.autoScanInterval.collectAsStateWithLifecycle()
    val bannerSliderEnabled by viewModel.bannerSliderEnabled.collectAsStateWithLifecycle()

    val isFa = selectedLanguage == "fa"
    val cardBg = if (dark) Color(0xFF0A1628).copy(alpha = 0.84f) else Color(0xFFF6F8FC)
    val cardBorder = if (dark) BorderStroke(1.dp, accent.primary.copy(alpha = 0.22f)) else BorderStroke(1.dp, Color(0xFFE3E7F0))
    val textPrimary = if (dark) Color(0xFFEAF4FF) else Color(0xFF101828)
    val textSecondary = if (dark) Color(0xFF9EB4CC) else Color(0xFF526075)

    Scaffold(
        containerColor = if (dark) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings),
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = if (dark) Color(0xFF040C18).copy(alpha = 0.78f) else MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "nav_saved") {
                NavSettingCard(stringResource(R.string.saved_proxies), Icons.Default.Bookmark, accent.primary, onNavigateToSavedProxies)
            }
            item(key = "nav_speed") {
                NavSettingCard(stringResource(R.string.proxy_speed_test), Icons.Default.Speed, Color(0xFF00D2B8), onNavigateToSpeedTest)
            }
            item(key = "nav_support") {
                NavSettingCard(if (isFa) "حمایت از ما (TRX / TON)" else "Support Us (TRX / TON)", Icons.Default.Favorite, Color(0xFFFF4D7D), onNavigateToSupport)
            }

            item(key = "sec_appearance") {
                SectionLabel(if (isFa) "ظاهر و بهینه‌سازی" else "Appearance & Performance", accent.primary)
            }
            item(key = "card_appearance") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg, contentColor = textPrimary),
                    border = cardBorder
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "dark" to (if (isFa) "تیره" else "Dark"),
                                "light" to (if (isFa) "روشن" else "Light"),
                                "system" to (if (isFa) "سیستم" else "System")
                            ).forEach { (c, l) ->
                                val selected = themeMode == c
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setThemeMode(c) },
                                    label = {
                                        Text(
                                            text = l,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) (if (dark) Color(0xFF02101A) else Color.White) else textPrimary
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accent.primary,
                                        containerColor = if (dark) Color(0xFF102038) else Color(0xFFEAF0F8)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = if (dark) accent.primary.copy(alpha = 0.28f) else Color(0xFFD0D9E6),
                                        selectedBorderColor = accent.primary
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(
                                CosmicPalettes.Cyan to "Cyan",
                                CosmicPalettes.Violet to "Violet",
                                CosmicPalettes.Emerald to "Emerald",
                                CosmicPalettes.Crimson to "Crimson"
                            ).forEach { (pal, name) ->
                                val isSel = cosmicAccent == pal.id
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { viewModel.setCosmicAccent(pal.id) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(pal.primary)
                                            .then(
                                                if (isSel) Modifier.border(2.5.dp, Color.White, CircleShape)
                                                else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSel) Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color.White))
                                    }
                                    Text(
                                        text = name,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) pal.primary else textSecondary,
                                        modifier = Modifier.padding(top = 5.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = if (dark) Color.White.copy(alpha = 0.08f) else Color(0xFFE3E7F0))

                        ToggleRow(if (isFa) "انیمیشن کهکشانی پس‌زمینه" else "Animated Galaxy Background", galaxyBgEnabled, textPrimary, accent.primary, dark) { viewModel.setGalaxyBgEnabled(it) }
                        ToggleRow(if (isFa) "اسکن توربو (توقف سریع و کم‌مصرف)" else "Turbo Scan (Fast & Low Battery)", turboScan, textPrimary, accent.primary, dark) { viewModel.setTurboScan(it) }
                        ToggleRow(if (isFa) "نمای فشرده لیست" else "Compact Mode", compactMode, textPrimary, accent.primary, dark) { viewModel.setCompactMode(it) }
                        ToggleRow(if (isFa) "اسلایدر بنر" else "Promo Banner Slider", bannerSliderEnabled, textPrimary, accent.primary, dark) { viewModel.setBannerSliderEnabled(it) }
                    }
                }
            }

            item(key = "sec_lang") {
                SectionLabel(stringResource(R.string.language), accent.primary)
            }
            items(LanguageManager.supportedLanguages, key = { "lang_${it.code}" }) { opt ->
                val sel = selectedLanguage == opt.code
                Card(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { viewModel.setLanguage(opt.code) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg, contentColor = textPrimary),
                    border = if (sel) BorderStroke(1.5.dp, accent.primary) else cardBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LanguageFlag(opt.code, opt.emoji, 24.dp)
                            Text(
                                text = opt.displayName,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                color = if (sel) accent.primary else textPrimary
                            )
                        }
                        if (sel) {
                            RadioButton(
                                selected = true,
                                onClick = { viewModel.setLanguage(opt.code) },
                                colors = RadioButtonDefaults.colors(selectedColor = accent.primary)
                            )
                        }
                    }
                }
            }

            item(key = "sec_autoscan") {
                SectionLabel(stringResource(R.string.auto_scan_settings_title), accent.primary)
            }
            item(key = "card_autoscan") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg, contentColor = textPrimary),
                    border = cardBorder
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleRow(stringResource(R.string.auto_scan_enable_toggle), autoScanEnabled, textPrimary, accent.primary, dark) { viewModel.setAutoScanEnabled(it) }
                        if (autoScanEnabled) {
                            Text(
                                text = stringResource(R.string.auto_scan_interval_text, autoScanInterval),
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                            Slider(
                                value = autoScanInterval.toFloat(),
                                onValueChange = { viewModel.setAutoScanInterval(it.toInt()) },
                                valueRange = 10f..240f,
                                colors = SliderDefaults.colors(thumbColor = accent.primary, activeTrackColor = accent.primary)
                            )
                        }
                    }
                }
            }

            item(key = "sec_vpn") {
                SectionLabel(if (isFa) "دانلود Oryx VPN" else "Oryx VPN Official", Color(0xFF27C8FF))
            }
            item(key = "vpn_android") {
                Card(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { TelegramLauncher.openExternalUrl(context, TelegramLauncher.ORYX_VPN_ANDROID_URL) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (dark) Color(0xFF071E2E).copy(alpha = 0.86f) else Color(0xFFE3F2FD),
                        contentColor = textPrimary
                    ),
                    border = BorderStroke(1.dp, Color(0xFF19E6D2).copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.PhoneAndroid, null, tint = Color(0xFF19E6D2))
                            Text(
                                text = if (isFa) "Oryx VPN نسخه اندروید" else "Oryx VPN (Android)",
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        Icon(Icons.Default.OpenInNew, null, tint = Color(0xFF19E6D2), modifier = Modifier.size(18.dp))
                    }
                }
            }
            item(key = "vpn_pc") {
                Card(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { TelegramLauncher.openExternalUrl(context, TelegramLauncher.ORYX_VPN_PC_URL) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (dark) Color(0xFF101836).copy(alpha = 0.86f) else Color(0xFFEDE7F6),
                        contentColor = textPrimary
                    ),
                    border = BorderStroke(1.dp, Color(0xFF8B72FF).copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Computer, null, tint = Color(0xFF8B72FF))
                            Text(
                                text = if (isFa) "Oryx VPN نسخه کامپیوتر (PC)" else "Oryx VPN (PC)",
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        Icon(Icons.Default.OpenInNew, null, tint = Color(0xFF8B72FF), modifier = Modifier.size(18.dp))
                    }
                }
            }
            item(key = "app_version") {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Oryx Proxy v${BuildConfig.VERSION_NAME}",
                        fontSize = 12.sp,
                        color = textSecondary.copy(alpha = 0.72f)
                    )
                }
            }
            item(key = "bottom_spacer") { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier.padding(start = 6.dp, top = 6.dp)
    )
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    textColor: Color,
    accentColor: Color,
    dark: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = if (dark) Color(0xFF9EB4CC) else Color.White,
                uncheckedTrackColor = if (dark) Color(0xFF17273E) else Color(0xFFD0D9E6),
                uncheckedBorderColor = if (dark) Color(0xFF2B4160) else Color(0xFFB8C4D4)
            )
        )
    }
}

@Composable
private fun NavSettingCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    val dark = isAppDarkTheme()
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = tint.copy(alpha = if (dark) 0.16f else 0.11f),
            contentColor = tint
        ),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.40f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(21.dp))
                Text(title, fontWeight = FontWeight.Bold, color = tint, fontSize = 14.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = tint)
        }
    }
}
