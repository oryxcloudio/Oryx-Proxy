package com.example

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.widget.Toast

object TelegramLauncher {
    const val TELEGRAM_CHANNEL_DOMAIN = "Oryxpln"
    const val TELEGRAM_CHANNEL_URL = "https://t.me/Oryxpln"
    const val YOUTUBE_CHANNEL_URL = "https://www.youtube.com/@OryxCloud"
    const val ORYX_VPN_ANDROID_URL = "https://github.com/oryxcloudio/oryx-vpn-Android"
    const val ORYX_VPN_PC_URL = "https://github.com/oryxcloudio/oryx-vpn"
    const val GITHUB_ORG_URL = "https://github.com/oryxcloudio"

    val TELEGRAM_CLIENT_OPTIONS = listOf(
        "auto" to "Auto (Default)",
        "org.telegram.messenger" to "Telegram",
        "org.thunderdog.challegram" to "Telegram X",
        "org.telegram.plus" to "Plus Messenger",
        "com.radolyn.ayugram" to "AyuGram"
    )

    fun playSubtleBeep(enabled: Boolean) {
        if (!enabled) return
        try { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 35).startTone(ToneGenerator.TONE_PROP_BEEP, 55) } catch (_: Exception) {}
    }

    fun launchProxy(context: Context, link: String, preferredPackage: String = "auto") {
        val tgLink = when {
            link.startsWith("https://t.me/proxy", true) -> "tg://proxy" + link.substringAfter("t.me/proxy")
            link.startsWith("http://t.me/proxy", true) -> "tg://proxy" + link.substringAfter("t.me/proxy")
            link.startsWith("https://telegram.me/proxy", true) -> "tg://proxy" + link.substringAfter("telegram.me/proxy")
            else -> link
        }
        launchTelegramUri(context, tgLink, preferredPackage)
    }

    fun launchChannel(context: Context, preferredPackage: String = "auto") {
        val tgUri = Uri.parse("tg://resolve?domain=$TELEGRAM_CHANNEL_DOMAIN")
        for (pkg in buildPackageOrder(preferredPackage)) {
            try { context.startActivity(Intent(Intent.ACTION_VIEW, tgUri).apply { setPackage(pkg); flags = Intent.FLAG_ACTIVITY_NEW_TASK }); return } catch (_: Exception) {}
        }
        openExternalUrl(context, TELEGRAM_CHANNEL_URL)
    }

    fun openExternalUrl(context: Context, url: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }) } catch (_: Exception) {
            try { context.startActivity(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER).apply { data = Uri.parse(url); flags = Intent.FLAG_ACTIVITY_NEW_TASK }) } catch (_: Exception) {
                Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun buildPackageOrder(preferredPackage: String): List<String> {
        val base = listOf("org.telegram.messenger", "org.thunderdog.challegram", "org.telegram.plus", "com.radolyn.ayugram", "org.telegram.messenger.web", "org.telegram.BETA")
        return if (preferredPackage != "auto" && preferredPackage.isNotBlank()) listOf(preferredPackage) + base.filter { it != preferredPackage } else base
    }

    private fun launchTelegramUri(context: Context, uriString: String, preferredPackage: String) {
        for (pkg in buildPackageOrder(preferredPackage)) {
            try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply { setPackage(pkg); flags = Intent.FLAG_ACTIVITY_NEW_TASK }); return } catch (_: Exception) {}
        }
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }) } catch (_: Exception) {
            Toast.makeText(context, context.getString(R.string.telegram_not_installed), Toast.LENGTH_SHORT).show()
        }
    }
}
