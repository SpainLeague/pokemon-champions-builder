package com.spainleague.pokemonbuilder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
            PokemonBuilderTheme {
                PokemonBuilderApp()
            }
        }
    }
}
