package com.spainleague.pokemonbuilder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.spainleague.pokemonbuilder.data.local.DatabaseProvider
import com.spainleague.pokemonbuilder.data.local.TeamEntity
import com.spainleague.pokemonbuilder.data.local.TeamSlotEntity
import com.spainleague.pokemonbuilder.data.local.RegulationSettingsRepository
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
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
    val context = LocalContext.current
    val dao = remember { DatabaseProvider.get(context).teamDao() }
    val teams by dao.observeTeams().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableIntStateOf(0) }
    var teamName by remember { androidx.compose.runtime.mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tus equipos", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Equipos guardados en este dispositivo.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = { showCreateDialog = 1 }, modifier = Modifier.fillMaxWidth()) {
            Text("Crear equipo")
        }
        if (teams.isEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text("Todavía no tienes equipos. Crea uno para empezar a montar tu plantilla.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(teams, key = { it.team.id }) { team ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(team.team.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${team.slots.count { it.formId != null }} de 6 Pokémon añadidos",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog == 1) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = 0 },
            title = { Text("Nuevo equipo") },
            text = {
                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    label = { Text("Nombre del equipo") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = teamName.isNotBlank(),
                    onClick = {
                        val now = System.currentTimeMillis()
                        val name = teamName.trim()
                        scope.launch {
                            dao.saveTeam(
                                TeamEntity(name = name, createdAtEpochMs = now, updatedAtEpochMs = now),
                                List(6) { index -> TeamSlotEntity(teamId = 0, slotIndex = index) }
                            )
                        }
                        teamName = ""
                        showCreateDialog = 0
                    }
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = 0 }) { Text("Cancelar") }
            }
        )
    }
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
