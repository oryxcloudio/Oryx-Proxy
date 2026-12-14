package com.example

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.isAppDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    viewModel: ProxyViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val dark = isAppDarkTheme()

    val lang = selectedLanguage ?: "fa"
    val isFa = lang == "fa"
    val isRu = lang == "ru"

    val titleText = when {
        isFa -> "حمایت از ما"
        isRu -> "Поддержать нас"
        else -> "Support Us"
    }

    val bannerText = when {
        isFa -> "تمام امکانات Oryx Proxy رایگان بوده، رایگان هست و رایگان خواهد ماند."
        isRu -> "Все функции Oryx Proxy были, есть и всегда будут бесплатными."
        else -> "All features of Oryx Proxy are free, always have been, and always will be."
    }

    val cryptoHeader = when {
        isFa -> "💰 حمایت مالی با ارز دیجیتال"
        isRu -> "💰 Поддержка криптовалютой"
        else -> "💰 Support with Cryptocurrency"
    }

    val networkWarning = when {
        isFa -> "⚠️ لطفاً هنگام انتقال، شبکه را دقیقاً مطابق موارد بالا انتخاب کنید."
        isRu -> "⚠️ Пожалуйста, выбирайте сеть точно в соответствии с указанной выше при переводе."
        else -> "⚠️ Please ensure you select the exact network specified above when transferring."
    }

    val communityHeader = when {
        isFa -> "⭐ ارتباط با ما و حمایت از پروژه"
        isRu -> "⭐ Сообщество и поддержка проекта"
        else -> "⭐ Community & Project Links"
    }

    val youtubeLabel = when {
        isFa -> "کانال یوتیوب (@OryxCloud)"
        isRu -> "YouTube-канал (@OryxCloud)"
        else -> "YouTube (@OryxCloud)"
    }

    val telegramLabel = when {
        isFa -> "کانال تلگرام (@Oryxpln)"
        isRu -> "Telegram-канал (@Oryxpln)"
        else -> "Telegram (@Oryxpln)"
    }

    val githubLabel = when {
        isFa -> "گیت‌هاب (Oryx Cloud)"
        isRu -> "GitHub (Oryx Cloud)"
        else -> "GitHub (Oryx Cloud)"
    }

    val thankYouText = when {
        isFa -> "ممنون که از Oryx Proxy حمایت میکنید. ❤️"
        isRu -> "Спасибо за поддержку Oryx Proxy! ❤️"
        else -> "Thank you for supporting Oryx Proxy! ❤️"
    }

    val copyToastFormat = when {
        isFa -> "آدرس %s کپی شد"
        isRu -> "Адрес %s скопирован"
        else -> "%s address copied"
    }

    val copyToClipboard: (String, String) -> Unit = { label, text ->
        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, String.format(copyToastFormat, label), Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        containerColor = if (dark) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFE91E63)
                        )
                        Text(
                            text = titleText,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = if (dark) Color(0xFF040C18).copy(alpha = 0.65f) else MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Intro banner card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (dark) Color(0xFF071B2C).copy(alpha = 0.78f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                border = if (dark) BorderStroke(1.dp, Color(0xFF27C8FF).copy(alpha = 0.35f)) else null,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = bannerText,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (dark) Color(0xFF27C8FF) else MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }

            // 1. Crypto Donation Section Header
            Text(
                text = cryptoHeader,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Official Oryx Crypto Wallets
            CryptoWalletCard(
                currency = "TRX (TRON / TRC20)",
                address = "TRHTMgUp35azwYKB3HUfYSpUUWUZMeutgf",
                accentColor = Color(0xFF19E6D2),
                onCopy = { copyToClipboard("TRX (TRC20)", "TRHTMgUp35azwYKB3HUfYSpUUWUZMeutgf") }
            )

            CryptoWalletCard(
                currency = "TON (GRAM)",
                address = "UQA-cwhNE5ErWmnctjCF0ktdtZMM1PmK5m4v8fehWAkmgjkR",
                accentColor = Color(0xFF27C8FF),
                onCopy = { copyToClipboard("TON (GRAM)", "UQA-cwhNE5ErWmnctjCF0ktdtZMM1PmK5m4v8fehWAkmgjkR") }
            )

            // Network Warning Notice
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = networkWarning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(14.dp)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = if (dark) Color(0xFF27C8FF).copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant
            )

            // 2. Community Links Header
            Text(
                text = communityHeader,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // YouTube Official Link Card
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { TelegramLauncher.openExternalUrl(context, TelegramLauncher.YOUTUBE_CHANNEL_URL) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (dark) Color(0xFF1B0912).copy(alpha = 0.78f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, Color(0xFFFF0033).copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_youtube),
                            contentDescription = "YouTube",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = youtubeLabel,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open YouTube",
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFFFF0033)
                    )
                }
            }

            // Telegram Official Link Card
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { TelegramLauncher.launchChannel(context) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (dark) Color(0xFF071A2B).copy(alpha = 0.78f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, Color(0xFF27C8FF).copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_telegram),
                            contentDescription = "Telegram",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = telegramLabel,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open Telegram",
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFF27C8FF)
                    )
                }
            }

            // GitHub Official Link Card
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { TelegramLauncher.openExternalUrl(context, TelegramLauncher.GITHUB_ORG_URL) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (dark) Color(0xFF0B1424).copy(alpha = 0.78f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_github),
                            contentDescription = "GitHub",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = githubLabel,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open GitHub",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = thankYouText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (dark) Color(0xFF19E6D2) else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CryptoWalletCard(
    currency: String,
    address: String,
    accentColor: Color,
    onCopy: () -> Unit
) {
    val dark = isAppDarkTheme()
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCopy() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (dark) Color(0xFF071324).copy(alpha = 0.78f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.40f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currency,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                FilledTonalIconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = accentColor.copy(alpha = 0.18f),
                        contentColor = accentColor
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy $currency",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = address,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
