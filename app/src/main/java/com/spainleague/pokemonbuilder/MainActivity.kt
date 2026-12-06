package com.spainleague.pokemonbuilder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.lifecycleScope
import com.spainleague.pokemonbuilder.data.local.CatalogAssetImporter
import com.spainleague.pokemonbuilder.data.local.DatabaseProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.spainleague.pokemonbuilder.ui.PokemonBuilderApp
import com.spainleague.pokemonbuilder.ui.theme.PokemonBuilderTheme

private const val SPLASH_DURATION_MS = 1_600L
private val SplashBackground = Color(0xFF07385A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        lifecycleScope.launch {
            CatalogAssetImporter.importCatalog(this@MainActivity, DatabaseProvider.get(this@MainActivity))
        }
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(SPLASH_DURATION_MS)
                showSplash = false
            }

            val preferences = remember { getSharedPreferences("app_preferences", MODE_PRIVATE) }
            var themeMode by remember { mutableStateOf(preferences.getString("theme_mode", "system") ?: "system") }
            var visualTheme by remember { mutableStateOf(preferences.getString("visual_theme", "classic") ?: "classic") }
            var languageMode by remember { mutableStateOf(preferences.getString("ability_move_language", "es") ?: "es") }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }
            PokemonBuilderTheme(darkTheme = darkTheme, visualTheme = visualTheme) {
                SideEffect {
                    val systemBarColor = MaterialTheme.colorScheme.background.toArgb()
                    window.statusBarColor = android.graphics.Color.TRANSPARENT
                    window.navigationBarColor = systemBarColor
                    WindowInsetsControllerCompat(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }
                if (showSplash) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SplashBackground)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.spainleague_splash),
                            contentDescription = "Spain League",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    PokemonBuilderApp(
                        themeMode = themeMode,
                        visualTheme = visualTheme,
                        languageMode = languageMode,
                        onThemeModeChange = { mode ->
                            themeMode = mode
                            preferences.edit().putString("theme_mode", mode).apply()
                        },
                        onVisualThemeChange = { selected ->
                            visualTheme = selected
                            preferences.edit().putString("visual_theme", selected).apply()
                        },
                        onLanguageModeChange = { language ->
                            languageMode = language
                            preferences.edit().putString("ability_move_language", language).apply()
                        }
                    )
                }
            }
        }
    }
}
