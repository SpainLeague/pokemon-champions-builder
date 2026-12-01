package com.spainleague.pokemonbuilder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private enum class MainTab(val label: String) {
    Teams("Equipos"),
    Advice("Consejos"),
    Pokedex("Pokédex")
}

@Composable
fun PokemonBuilderApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = MainTab.entries

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            val image = when (tab) {
                                MainTab.Teams -> Icons.Filled.Groups
                                MainTab.Advice -> Icons.Filled.Lightbulb
                                MainTab.Pokedex -> Icons.Filled.MenuBook
                            }
                            Icon(imageVector = image, contentDescription = tab.label)
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        when (tabs[selectedTab]) {
            MainTab.Teams -> TeamsScreen(padding)
            MainTab.Advice -> AdviceScreen(padding)
            MainTab.Pokedex -> PokedexScreen(padding)
        }
    }
}

@Composable
private fun TeamsScreen(padding: PaddingValues) {
    PlaceholderScreen(
        title = "Tus equipos",
        message = "Crea y guarda equipos de seis Pokémon en este dispositivo.",
        padding = padding
    )
}

@Composable
private fun AdviceScreen(padding: PaddingValues) {
    PlaceholderScreen(
        title = "Recomendaciones",
        message = "Análisis de debilidades, resistencias, habilidades defensivas y sinergias.",
        padding = padding
    )
}

@Composable
private fun PokedexScreen(padding: PaddingValues) {
    PlaceholderScreen(
        title = "Pokédex",
        message = "Consulta Pokémon, formas, tipos, estadísticas, habilidades y movimientos.",
        padding = padding
    )
}

@Composable
private fun PlaceholderScreen(title: String, message: String, padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = message,
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
