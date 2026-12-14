package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.theme.CosmicPalettes
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.Cache
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dataStoreManager = DataStoreManager(applicationContext)
        val okHttpClient = AppRuntimeCache.getHttpClient(applicationContext)
        val viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProxyViewModel(ProxyRepository(okHttpClient), dataStoreManager, BannerRepository(okHttpClient)) as T
        })[ProxyViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val cosmicAccent by viewModel.cosmicAccent.collectAsStateWithLifecycle()
            val galaxyBgEnabled by viewModel.galaxyBgEnabled.collectAsStateWithLifecycle()
            val context = LocalContext.current

            val localizedContext = remember(selectedLanguage) { LanguageManager.wrapContext(context, selectedLanguage) }
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            val layoutDirection = remember(selectedLanguage) {
                if (selectedLanguage == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr
            }
            val curD = LocalDensity.current
            val clampedDensity = remember(curD) {
                Density(curD.density, curD.fontScale.coerceIn(0.85f, 1.15f))
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalLayoutDirection provides layoutDirection,
                LocalDensity provides clampedDensity
            ) {
                MyApplicationTheme(darkTheme = darkTheme, accentId = cosmicAccent, oledMode = false) {
                    val navController = rememberNavController()
                    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: "splash"

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (darkTheme || currentRoute == "splash") {
                            GalaxyBackground(
                                accentId = cosmicAccent,
                                enabled = galaxyBgEnabled || currentRoute == "splash",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        NavHost(
                            navController = navController,
                            startDestination = "splash",
                            enterTransition = { fadeIn(animationSpec = tween(220)) },
                            exitTransition = { fadeOut(animationSpec = tween(180)) },
                            popEnterTransition = { fadeIn(animationSpec = tween(200)) },
                            popExitTransition = { fadeOut(animationSpec = tween(180)) },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable("splash") {
                                OryxSplashScreen(
                                    accentId = cosmicAccent,
                                    onFinished = {
                                        val l = kotlinx.coroutines.withTimeoutOrNull(1800L) {
                                            viewModel.dataStoreManager.selectedLanguageFlow.first()
                                        }
                                        navController.navigate(if (l.isNullOrBlank()) "language_selection" else "home") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("language_selection") {
                                LanguageSelectionScreen(
                                    viewModel = viewModel,
                                    onLanguageSelected = {
                                        navController.navigate("home") {
                                            popUpTo("language_selection") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("home") {
                                ProxyScreen(
                                    viewModel = viewModel,
                                    onNavigateToSettings = { navController.navigate("settings") }
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() },
                                    onNavigateToSavedProxies = { navController.navigate("saved_proxies") },
                                    onNavigateToSpeedTest = { navController.navigate("proxy_speed_test") },
                                    onNavigateToSupport = { navController.navigate("support") }
                                )
                            }
                            composable("saved_proxies") {
                                SavedProxiesScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                            composable("proxy_speed_test") {
                                ProxySpeedTestScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                            composable("support") {
                                SupportScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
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
private fun OryxSplashScreen(accentId: String, onFinished: suspend () -> Unit) {
    val accent = CosmicPalettes.byId(accentId)
    val logoScale = remember { Animatable(0.65f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(28f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(420)) }
        launch { logoScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
        delay(200)
        launch { titleAlpha.animateTo(1f, tween(380)) }
        launch { titleOffsetY.animateTo(0f, tween(400)) }
        delay(850)
        exitAlpha.animateTo(0f, tween(220))
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize().alpha(exitAlpha.value), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value * 0.55f)
                        .background(
                            Brush.radialGradient(listOf(accent.primary.copy(alpha = 0.45f), Color.Transparent)),
                            CircleShape
                        )
                )
                Surface(
                    modifier = Modifier.size(140.dp).scale(logoScale.value).alpha(logoAlpha.value),
                    shape = RoundedCornerShape(32.dp),
                    color = Color.Black,
                    border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(accent.secondary, accent.primary))),
                    shadowElevation = 16.dp
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_app_icon_oryx),
                        contentDescription = "Oryx",
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(32.dp))
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Oryx Proxy",
                style = TextStyle(
                    brush = Brush.linearGradient(listOf(accent.secondary, accent.primary, Color(0xFFCFEFFF))),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.graphicsLayer {
                    translationY = titleOffsetY.value
                    alpha = titleAlpha.value
                }
            )
            Spacer(Modifier.height(26.dp))
            LinearProgressIndicator(
                modifier = Modifier.width(136.dp).height(3.5.dp).clip(RoundedCornerShape(4.dp)).alpha(titleAlpha.value),
                color = accent.primary,
                trackColor = accent.secondary.copy(alpha = 0.18f)
            )
        }
    }
}
