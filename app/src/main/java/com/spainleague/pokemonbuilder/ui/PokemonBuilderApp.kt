package com.spainleague.pokemonbuilder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.spainleague.pokemonbuilder.data.local.DatabaseProvider
import com.spainleague.pokemonbuilder.data.local.RegulationSettingsRepository
import com.spainleague.pokemonbuilder.data.local.TeamEntity
import com.spainleague.pokemonbuilder.data.local.TeamSlotEntity
import kotlinx.coroutines.launch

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
    var showCreateDialog by remember { mutableStateOf(false) }
    var teamName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tus equipos", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Equipos guardados en este dispositivo.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = { showCreateDialog = true }, modifier = Modifier.fillMaxWidth()) {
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

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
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
                        showCreateDialog = false
                    }
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun AdviceScreen(padding: PaddingValues) {
    PlaceholderScreen(
        title = "Recomendaciones",
        message = "El motor inicial de sinergias ya contempla debilidades, resistencias, inmunidades y habilidades defensivas. La pantalla se conectará al catálogo y a tus equipos.",
        padding = padding
    )
}

@Composable
private fun PokedexScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val settings = remember { RegulationSettingsRepository(context) }
    val scope = rememberCoroutineScope()
    val regulation by settings.activeRegulation.collectAsState(initial = "M-C")
    var search by remember { mutableStateOf("") }
    val forms by database.pokemonCatalogDao().observeForms(
        regulation = regulation,
        search = search.trim().takeIf { it.isNotEmpty() },
        type = null
    ).collectAsState(initial = emptyList())

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pokédex", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Pokémon, habilidad o movimiento") },
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("M-C", "M-D").forEach { option ->
                FilterChip(
                    selected = regulation == option,
                    onClick = { scope.launch { settings.setActiveRegulation(option) } },
                    label = { Text(option) }
                )
            }
        }
        Text(
            "Regulación activa: $regulation",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (forms.isEmpty()) {
            Text(
                if (search.isBlank()) {
                    "El catálogo verificado todavía no se ha importado. No se muestran Pokémon incompletos o inventados."
                } else {
                    "No hay coincidencias en los datos de catálogo cargados."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(forms, key = { it.formId }) { form ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text(form.nameEs, style = MaterialTheme.typography.titleMedium)
                            Text(
                                listOfNotNull(form.primaryType, form.secondaryType).joinToString(" / "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "PS ${form.hp} · Atq ${form.attack} · Def ${form.defense} · At. Esp. ${form.specialAttack} · Def. Esp. ${form.specialDefense} · Vel ${form.speed}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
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
