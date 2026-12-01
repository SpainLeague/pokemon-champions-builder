package com.spainleague.pokemonbuilder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.spainleague.pokemonbuilder.data.local.CatalogAssetImporter
import com.spainleague.pokemonbuilder.data.local.DatabaseProvider
import kotlinx.coroutines.launch
import com.spainleague.pokemonbuilder.ui.PokemonBuilderApp
import com.spainleague.pokemonbuilder.ui.theme.PokemonBuilderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            CatalogAssetImporter.importCatalog(this@MainActivity, DatabaseProvider.get(this@MainActivity))
        }
        setContent {
            val preferences = remember { getSharedPreferences("app_preferences", MODE_PRIVATE) }
            var themeMode by remember { mutableStateOf(preferences.getString("theme_mode", "system") ?: "system") }
            var languageMode by remember { mutableStateOf(preferences.getString("ability_move_language", "es") ?: "es") }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }
            PokemonBuilderTheme(darkTheme = darkTheme) {
                PokemonBuilderApp(
                    themeMode = themeMode,
                    languageMode = languageMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        preferences.edit().putString("theme_mode", mode).apply()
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
