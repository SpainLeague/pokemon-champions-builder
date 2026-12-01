package com.spainleague.pokemonbuilder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.spainleague.pokemonbuilder.ui.PokemonBuilderApp
import com.spainleague.pokemonbuilder.ui.theme.PokemonBuilderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PokemonBuilderTheme {
                PokemonBuilderApp()
            }
        }
    }
}
