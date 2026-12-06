package com.spainleague.pokemonbuilder.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.spainleague.pokemonbuilder.data.local.DatabaseProvider
import com.spainleague.pokemonbuilder.data.local.PokemonAbilityEntity
import com.spainleague.pokemonbuilder.data.local.PokemonFormEntity
import com.spainleague.pokemonbuilder.data.local.PokemonItemEntity
import com.spainleague.pokemonbuilder.data.local.RegulationSettingsRepository
import com.spainleague.pokemonbuilder.data.local.TeamEntity
import com.spainleague.pokemonbuilder.data.local.TeamSlotEntity
import com.spainleague.pokemonbuilder.data.local.TeamWithSlots
import com.spainleague.pokemonbuilder.domain.defense.DefensiveAnalysis
import com.spainleague.pokemonbuilder.domain.defense.DefensiveAbilityCatalog
import com.spainleague.pokemonbuilder.domain.defense.DefensiveProfile
import com.spainleague.pokemonbuilder.domain.defense.PokemonType
import com.spainleague.pokemonbuilder.domain.team.RecommendationCandidate
import com.spainleague.pokemonbuilder.domain.team.TeamReplacementRecommendation
import com.spainleague.pokemonbuilder.domain.team.RecommendationEngine
import com.spainleague.pokemonbuilder.domain.team.ShowdownExporter
import com.spainleague.pokemonbuilder.domain.team.ShowdownImporter
import com.spainleague.pokemonbuilder.domain.team.ShowdownPokemonSet
import com.spainleague.pokemonbuilder.domain.team.TeamLegalityValidator
import com.spainleague.pokemonbuilder.domain.team.MegaStoneResolver
import com.spainleague.pokemonbuilder.domain.team.NatureCatalog
import com.spainleague.pokemonbuilder.domain.team.PokemonNature
import com.spainleague.pokemonbuilder.domain.team.TeamMemberSelection
import com.spainleague.pokemonbuilder.domain.regulation.RegulationId
import com.spainleague.pokemonbuilder.ui.theme.SpainLeagueBackdrop
import com.spainleague.pokemonbuilder.ui.ItemSprite
import com.spainleague.pokemonbuilder.ui.PokemonSprite
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

private enum class MainTab(val label: String) {
    Teams("Equipos"),
    Advice("Consejos"),
    Pokedex("Pokédex"),
    Results("Resultados"),
    Battlefy("Battlefy"),
    Settings("Ajustes")
}

@Composable
fun PokemonBuilderApp(themeMode: String, visualTheme: String, languageMode: String, onThemeModeChange: (String) -> Unit, onVisualThemeChange: (String) -> Unit, onLanguageModeChange: (String) -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingTeamId by remember { mutableLongStateOf(0L) }
    var showExitDialog by remember { mutableStateOf(false) }
    val activity = LocalContext.current as? Activity
    // Consejos se conserva implementado, pero queda oculto temporalmente de la navegación.
    val tabs = listOf(MainTab.Teams, MainTab.Pokedex, MainTab.Battlefy, MainTab.Results, MainTab.Settings)

    BackHandler(enabled = !showExitDialog) {
        if (editingTeamId != 0L) {
            editingTeamId = 0L
        } else {
            // Cambiar de pestaña no crea historial: en la raíz de cualquier
            // apartado, Atrás siempre ofrece salir de la aplicación.
            showExitDialog = true
        }
    }

    // Mantiene toda la interfaz dentro del área segura del sistema:
    // barra de estado, navegación de tres botones, gestos y recortes de pantalla.
    Box(modifier = Modifier.fillMaxSize()) {
        SpainLeagueBackdrop(visualTheme)
        Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        if (editingTeamId != 0L) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
                TeamEditorScreen(
                    teamId = editingTeamId,
                    languageMode = languageMode,
                    onBack = { editingTeamId = 0L }
                )
            }
        } else {
            Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 0.dp
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            if (tab == MainTab.Battlefy) {
                                BattlefyWordmark()
                            } else {
                                val image = when (tab) {
                                    MainTab.Teams -> Icons.Filled.Groups
                                    MainTab.Advice -> Icons.Filled.Lightbulb
                                    MainTab.Pokedex -> Icons.Filled.MenuBook
                                    MainTab.Results -> Icons.Filled.EmojiEvents
                                    MainTab.Battlefy -> Icons.Filled.EmojiEvents
                                    MainTab.Settings -> Icons.Filled.Settings
                                }
                                Icon(imageVector = image, contentDescription = tab.label)
                            }
                        },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        val isBattlefyTab = tabs[selectedTab] == MainTab.Battlefy
        val pagePadding = if (isBattlefyTab) padding else PaddingValues(0.dp)
        val pageContent: @Composable () -> Unit = {
            when (tabs[selectedTab]) {
                MainTab.Teams -> TeamsScreen(pagePadding, onOpenTeam = { editingTeamId = it })
                MainTab.Advice -> AdviceScreen(pagePadding)
                MainTab.Pokedex -> PokedexScreen(pagePadding, languageMode)
                MainTab.Results -> ResultsScreen(pagePadding)
                MainTab.Battlefy -> BattlefyScreen(pagePadding)
                MainTab.Settings -> SettingsScreen(pagePadding, themeMode, visualTheme, languageMode, onThemeModeChange, onVisualThemeChange, onLanguageModeChange)
            }
        }
        if (!isBattlefyTab) {
            Surface(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 10.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.40f),
                tonalElevation = 0.dp
            ) {
                pageContent()
            }
        } else {
            pageContent()
        }
            }
        }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Salir") },
            text = { Text("¿Quieres salir de la aplicación?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        activity?.finish()
                    }
                ) { Text("Salir") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun BattlefyWordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "BATTLE",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp
        )
        Text(
            "FY",
            color = Color(0xFFE53945),
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp
        )
    }
}

private const val BATTLEFY_TOURNAMENT_URL =
    "https://battlefy.com/spain-league-vgc/primer-torneo-regulaci%C3%B3n-md/6b128d5b44bbb5001a52a766/info?infoTab=details"

@Composable
private fun BattlefyScreen(padding: PaddingValues) {
    var tournamentWebView by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = tournamentWebView?.canGoBack() == true) {
        tournamentWebView?.goBack()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Primer Torneo Regulación MD",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1
            )
            TextButton(onClick = { tournamentWebView?.reload() }) {
                Text("Recargar")
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { context ->
                WebView(context).apply {
                    tournamentWebView = this
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.databaseEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    settings.setSupportMultipleWindows(false)
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    loadUrl(BATTLEFY_TOURNAMENT_URL)
                }
            },
            update = { view ->
                if (tournamentWebView !== view) tournamentWebView = view
            }
        )
    }
}

@Composable
private fun SettingsScreen(
    padding: PaddingValues,
    themeMode: String,
    visualTheme: String,
    languageMode: String,
    onThemeModeChange: (String) -> Unit,
    onVisualThemeChange: (String) -> Unit,
    onLanguageModeChange: (String) -> Unit
) {
    val themeOptions = listOf(
        Triple("classic", "Clásico", listOf(Color(0xFF0B4F86), Color(0xFF087F83), Color(0xFFE9F0F7))),
        Triple("minimal", "Minimalista", listOf(Color(0xFF394553), Color(0xFF89919A), Color(0xFFF4F5F6))),
        Triple("gaming", "Gaming", listOf(Color(0xFF6235A0), Color(0xFF087F83), Color(0xFFB52D70))),
        Triple("pastel", "Pastel", listOf(Color(0xFF9B5D82), Color(0xFF527F9F), Color(0xFF64865A))),
        Triple("neon", "Neon", listOf(Color(0xFFFF1744), Color(0xFF00B8FF), Color(0xFF090E19))),
        Triple("pikachu", "Pikachu", listOf(Color(0xFFFFD928), Color(0xFFE94B4B), Color(0xFF302A19))),
        Triple("safari", "Zona Safari", listOf(Color(0xFF54783A), Color(0xFF91663A), Color(0xFF3E806D)))
    )
    var themeMenuExpanded by remember { mutableStateOf(false) }
    val selectedTheme = themeOptions.firstOrNull { it.first == visualTheme } ?: themeOptions.first()
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tema", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Personaliza los colores y el aspecto general. La distribución y las funciones serán las mismas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { themeMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                selectedTheme.third.forEach { color ->
                                    Box(Modifier.size(13.dp).background(color, RoundedCornerShape(50)))
                                }
                                Text(selectedTheme.second, style = MaterialTheme.typography.titleSmall)
                            }
                            Text("▾", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    DropdownMenu(
                        expanded = themeMenuExpanded,
                        onDismissRequest = { themeMenuExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.92f)
                    ) {
                        themeOptions.forEach { (value, label, swatches) ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            swatches.forEach { color ->
                                                Box(Modifier.size(13.dp).background(color, RoundedCornerShape(50)))
                                            }
                                            Text(label)
                                        }
                                        if (visualTheme == value) Text("✓", color = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                onClick = {
                                    onVisualThemeChange(value)
                                    themeMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Modo de color", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Elige si quieres usar la versión clara u oscura del tema.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                listOf("light" to "Claro", "dark" to "Oscuro", "system" to "Automático (según el móvil)").forEach { (value, label) ->
                    Row(Modifier.fillMaxWidth().clickable { onThemeModeChange(value) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = themeMode == value, onClick = { onThemeModeChange(value) })
                        Text(label)
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Idioma de habilidades y movimientos", style = MaterialTheme.typography.titleMedium)
                listOf("es" to "Español", "en" to "English").forEach { (value, label) ->
                    Row(Modifier.fillMaxWidth().clickable { onLanguageModeChange(value) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = languageMode == value, onClick = { onLanguageModeChange(value) })
                        Text(label)
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamsScreen(padding: PaddingValues, onOpenTeam: (Long) -> Unit) {
    val context = LocalContext.current
    val dao = remember { DatabaseProvider.get(context).teamDao() }
    val catalog = remember { DatabaseProvider.get(context).pokemonCatalogDao() }
    val allForms by catalog.observeForms("M-D", null, null).collectAsState(initial = emptyList())
    val formsById = remember(allForms) { allForms.associateBy { it.formId } }
    val teams by dao.observeTeams().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }
    var teamName by remember { mutableStateOf("") }
    var teamToDelete by remember { mutableStateOf<TeamWithSlots?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tus equipos", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(
            "Cada equipo conserva su propia regulación. Pulsa uno para editar sus seis puestos.",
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
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenTeam(team.team.id) }
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(team.team.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Regulación ${team.team.regulationId} · ${team.slots.count { it.formId != null }} de 6 Pokémon",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (team.slots.any { it.formId != null }) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    team.slots.sortedBy { it.slotIndex }.forEach { slot ->
                                        slot.formId?.let { formId ->
                                            formsById[formId]?.let { form ->
                                                PokemonSprite(form, Modifier.size(40.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            Text("Abrir constructor", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    val now = System.currentTimeMillis()
                                    scope.launch {
                                        dao.saveTeam(
                                            TeamEntity(
                                                name = "${team.team.name} (copia)",
                                                createdAtEpochMs = now,
                                                updatedAtEpochMs = now,
                                                regulationId = team.team.regulationId
                                            ),
                                            team.slots.sortedBy { it.slotIndex }.mapIndexed { index, slot ->
                                                slot.copy(teamId = 0L, slotIndex = index)
                                            }
                                        )
                                    }
                                }) { Text("Duplicar") }
                                TextButton(onClick = { teamToDelete = team }) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    teamToDelete?.let { deleting ->
        AlertDialog(
            onDismissRequest = { teamToDelete = null },
            title = { Text("Eliminar equipo") },
            text = { Text("¿Quieres eliminar «${deleting.team.name}»? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { dao.deleteTeam(deleting.team.id) }
                    teamToDelete = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { teamToDelete = null }) { Text("Cancelar") }
            }
        )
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
                            val id = dao.saveTeam(
                                TeamEntity(name = name, createdAtEpochMs = now, updatedAtEpochMs = now),
                                List(6) { index -> TeamSlotEntity(teamId = 0, slotIndex = index) }
                            )
                            onOpenTeam(id)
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
private fun TeamEditorScreen(teamId: Long, languageMode: String, onBack: () -> Unit) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val dao = database.teamDao()
    val catalog = database.pokemonCatalogDao()
    val teamWithSlots by dao.observeTeam(teamId).collectAsState(initial = null)
    val allForms by catalog.observeForms("M-D", null, null).collectAsState(initial = emptyList())
    val allItems by catalog.observeItems().collectAsState(initial = emptyList())
    val allFormAbilities by catalog.observeAllFormAbilities().collectAsState(initial = emptyList())
    val allFormMoves by catalog.observeAllFormMoves().collectAsState(initial = emptyList())
    val abilityIdsByForm = remember(allFormAbilities) { allFormAbilities.groupBy({ it.formId }, { it.abilityId }).mapValues { it.value.toSet() } }
    val moveIdsByForm = remember(allFormMoves) { allFormMoves.groupBy({ it.formId }, { it.moveId }).mapValues { it.value.toSet() } }
    val itemsById = remember(allItems) { allItems.associateBy { it.itemId } }
    val scope = rememberCoroutineScope()
    var search by remember { mutableStateOf("") }
    var searchMode by remember { mutableStateOf("pokemon") }
    var selectingType by remember { mutableStateOf<String?>(null) }
    var sortMode by remember { mutableStateOf("dex") }
    var selectingSlot by remember { mutableIntStateOf(-1) }
    var baseAbilityPicker by remember { mutableStateOf<Triple<Int, String, String>?>(null) }
    var abilitySlot by remember { mutableIntStateOf(-1) }
    var moveSlot by remember { mutableIntStateOf(-1) }
    var itemSlot by remember { mutableIntStateOf(-1) }
    var natureSlot by remember { mutableIntStateOf(-1) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showVrPastesDialog by remember { mutableStateOf(false) }
    var exportText by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var importMessage by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current
    var nameDraft by remember(teamWithSlots?.team?.id) {
        mutableStateOf(teamWithSlots?.team?.name.orEmpty())
    }

    val team = teamWithSlots?.team
    val eligibleForms by catalog.observeForms(
        regulation = team?.regulationId ?: "M-D",
        search = search.trim().takeIf { it.isNotEmpty() },
        type = selectingType,
        searchMode = searchMode
    ).collectAsState(initial = emptyList())
    val sortedEligibleForms = remember(eligibleForms, sortMode) {
        when (sortMode) {
            "name" -> eligibleForms.sortedBy { it.nameEs }
            "hp" -> eligibleForms.sortedByDescending { it.hp }
            "speed" -> eligibleForms.sortedByDescending { it.speed }
            else -> eligibleForms
        }
    }
    val formsById = allForms.associateBy { it.formId }

    fun persist(updatedTeam: TeamEntity, updatedSlots: List<TeamSlotEntity>) {
        scope.launch {
            dao.saveTeam(
                updatedTeam.copy(updatedAtEpochMs = System.currentTimeMillis()),
                updatedSlots
            )
        }
    }

    if (team == null || teamWithSlots == null) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            TextButton(onClick = onBack) { Text("← Volver") }
            Text("Cargando equipo…")
        }
        return
    }

    val slots = teamWithSlots!!.slots.sortedBy { it.slotIndex }
    // Los resultados nunca se ocultan por repetir número de Pokédex:
    // se muestran, pero las formas que duplican otra posición quedan deshabilitadas.
    val selectableForms = sortedEligibleForms

    // Completa también equipos ya guardados o importados: si una forma solo
    // tiene una habilidad disponible, esa habilidad queda asignada de forma fija.
    LaunchedEffect(teamWithSlots?.slots) {
        val current = teamWithSlots?.slots ?: return@LaunchedEffect
        val normalized = current.map { slot ->
            val formId = slot.formId
            if (formId != null) {
                val onlyAbility = catalog.observeAbilitiesForForm(formId).first().singleOrNull()
                val requiredMegaStone = MegaStoneResolver.itemIdFor(formId)
                slot.copy(
                    abilityId = onlyAbility?.abilityId ?: slot.abilityId,
                    itemId = requiredMegaStone ?: slot.itemId
                )
            } else {
                slot
            }
        }
        if (normalized != current) {
            dao.saveTeam(
                team.copy(updatedAtEpochMs = System.currentTimeMillis()),
                normalized
            )
        }
    }

    // Mantiene los seis puestos en el mismo orden para que la matriz no cambie
    // de estructura mientras se va completando el equipo.
    val slotProfiles: List<DefensiveProfile?> = slots.map { slot ->
        val form = slot.formId?.let { formsById[it] }
        form?.let {
            DefensiveProfile(
                formId = it.formId,
                displayName = it.nameEs,
                types = formTypes(it),
                abilityId = slot.abilityId
            )
        }
    }
    val profiles = slotProfiles.filterNotNull()
    val defensiveSummary = DefensiveAnalysis.analyzeTeam(profiles)
    val uncovered = defensiveSummary.filter { it.weakTo.isNotEmpty() }
    val selectedRegulation = when (team.regulationId) {
        "M-A" -> RegulationId.MA
        "M-B" -> RegulationId.MB
        "M-D" -> RegulationId.MD
        else -> RegulationId.MC
    }
    val introductionByFormId = formsById.mapValues { (_, form) ->
        when (form.introducedIn) {
            "M-A" -> RegulationId.MA
            "M-B" -> RegulationId.MB
            "M-D" -> RegulationId.MD
            else -> RegulationId.MC
        }
    }
    val legalityIssues = TeamLegalityValidator.validate(
        team = slots.mapNotNull { slot ->
            slot.formId?.let {
                TeamMemberSelection(
                    formId = it,
                    heldItemId = slot.itemId,
                    abilityId = slot.abilityId,
                    moveIds = listOfNotNull(slot.move1Id, slot.move2Id, slot.move3Id, slot.move4Id)
                )
            }
        },
        regulation = selectedRegulation,
        introductionByFormId = introductionByFormId,
        abilityIdsByForm = abilityIdsByForm,
        moveIdsByForm = moveIdsByForm,
        nationalDexByFormId = formsById.mapValues { (_, form) -> form.nationalDex }
    )

    if (showVrPastesDialog) {
        VrPastesGeneratorScreen(
            teamText = exportText,
            onDismiss = { showVrPastesDialog = false }
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Volver a equipos") }
        OutlinedTextField(
            value = nameDraft,
            onValueChange = { nameDraft = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre del equipo") },
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("M-A", "M-B", "M-C", "M-D").forEach { option ->
                FilterChip(
                    selected = team.regulationId == option,
                    onClick = { persist(team.copy(regulationId = option), slots) },
                    label = { Text(option) }
                )
            }
        }
        Text(
            "La regulación se guarda en este equipo. Los equipos restantes no cambian.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { persist(team.copy(name = nameDraft.trim().ifBlank { team.name }), slots) },
                modifier = Modifier.weight(1f).heightIn(min = 36.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) { Text("Guardar nombre", style = MaterialTheme.typography.labelMedium, maxLines = 1) }
            OutlinedButton(
                enabled = legalityIssues.isEmpty() && slots.none { slot ->
                    slot.formId?.let { formsById[it]?.isMega } == true && slot.baseAbilityId == null
                },
                onClick = {
                    scope.launch {
                        val itemById = catalog.observeItems().first().associateBy { it.itemId }
                        val sets = slots.mapNotNull { slot ->
                            val form = slot.formId?.let { formsById[it] } ?: return@mapNotNull null
                            val abilities = catalog.observeAbilitiesForForm(form.formId).first()
                            val moves = catalog.observeMovesForForm(form.formId).first().associateBy { it.moveId }
                            val selectedAbility = abilities.firstOrNull { it.abilityId == slot.abilityId }
                                ?: abilities.firstOrNull()
                            // Esta habilidad se guarda al elegir la mega y solo se usa en VRPastes.
                            val baseAbility = slot.baseAbilityId?.let { baseAbilityId ->
                                val baseForm = formsById.values.firstOrNull {
                                    it.nationalDex == form.nationalDex && !it.isMega
                                }
                                baseForm?.let { base ->
                                    catalog.observeAbilitiesForForm(base.formId).first()
                                        .firstOrNull { it.abilityId == baseAbilityId }?.nameEn
                                }
                            }
                            val selectedMoves = listOfNotNull(slot.move1Id, slot.move2Id, slot.move3Id, slot.move4Id)
                                .mapNotNull { moves[it]?.nameEn }
                            ShowdownPokemonSet(
                                speciesEnglishName = form.nameEn,
                                isMega = form.isMega,
                                formId = form.formId,
                                nickname = slot.nickname,
                                itemEnglishName = slot.itemId?.let { itemById[it]?.nameEn },
                                abilityEnglishName = selectedAbility?.nameEn ?: "Unknown",
                                baseAbilityEnglishName = baseAbility,
                                natureEnglishName = NatureCatalog.find(slot.natureId)?.nameEn,
                                hpEv = slot.evHp,
                                attackEv = slot.evAtk,
                                defenseEv = slot.evDef,
                                specialAttackEv = slot.evSpA,
                                specialDefenseEv = slot.evSpD,
                                speedEv = slot.evSpe,
                                movesEnglish = selectedMoves
                            )
                        }
                        exportText = ShowdownExporter.export(sets)
                        showVrPastesDialog = true
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 36.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Generar", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    Spacer(Modifier.width(6.dp))
                    AsyncImage(
                        model = "https://www.vrpastes.com/logo_paste.png",
                        contentDescription = "VRPastes",
                        modifier = Modifier.width(76.dp).height(28.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Legalidad del equipo", style = MaterialTheme.typography.titleMedium)
                if (legalityIssues.isEmpty()) {
                    Text("Sin conflictos detectados en los datos cargados.")
                } else {
                    legalityIssues.forEach { issue ->
                        Text("• ${issue.detail}", color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(
                    "Se comprueban la disponibilidad por regulación, números de Pokédex repetidos, objetos repetidos, megapiedras, habilidades y movimientos. " +
                        "No sustituye la comprobación final dentro de Pokémon Champions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Tu equipo", style = MaterialTheme.typography.titleLarge)
            Text(
                "${slots.count { it.formId != null }}/6",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { rowIndex ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(2) { columnIndex ->
                        val index = rowIndex * 2 + columnIndex
                        val slot = slots.firstOrNull { it.slotIndex == index }
                            ?: TeamSlotEntity(teamId = teamId, slotIndex = index)
                        val form = slot.formId?.let { formsById[it] }
                        val isLegal = form != null && form.introducedIn <= team.regulationId
                        TeamPickCard(
                            index = index,
                            form = form,
                            isLegal = isLegal,
                            regulationId = team.regulationId,
                            onClick = {
                                selectingSlot = index
                                search = ""
                                selectingType = null
                            },
                            onRemove = {
                                val updated = slots.map {
                                    if (it.slotIndex == index) it.copy(
                                        formId = null, abilityId = null, itemId = null, natureId = null,
                                        move1Id = null, move2Id = null, move3Id = null, move4Id = null
                                    ) else it
                                }
                                persist(team, updated)
                            },
                            onAbility = { abilitySlot = index },
                            onMoves = { moveSlot = index },
                            onItem = { if (form?.isMega != true) itemSlot = index },
                            onNature = { natureSlot = index },
                            selectedAbilityId = slot.abilityId,
                            selectedNatureId = slot.natureId,
                            selectedItem = slot.itemId?.let { itemsById[it] },
                            languageMode = languageMode,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        run {
            val abilityNotes = profiles.mapNotNull { profile ->
                DefensiveAbilityCatalog.defensiveNoteEsFor(profile.abilityId)
                    ?.let { "${profile.displayName}: $it" }
            }
            if (abilityNotes.isNotEmpty()) {
                Text("Efectos defensivos adicionales", style = MaterialTheme.typography.titleMedium)
                abilityNotes.forEach { note ->
                    Text("• $note", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text("Tabla de resistencias y debilidades", style = MaterialTheme.typography.titleMedium)
            Text(
                "Multiplicador recibido por cada Pokémon. Se tienen en cuenta sus tipos y habilidades defensivas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                // Distribuye las 8 columnas fijas y las seis columnas de Pokémon
                // dentro del ancho disponible, sin desplazamiento horizontal.
                val typeColumnWidth = 56.dp
                val summaryColumnWidth = 38.dp
                val pokemonColumnWidth = ((maxWidth - typeColumnWidth - summaryColumnWidth * 2) / 6)
                    .coerceIn(25.dp, 54.dp)
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Tipo",
                            modifier = Modifier.width(typeColumnWidth),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        slots.forEach { slot ->
                            val form = slot.formId?.let { formsById[it] }
                            if (form != null) {
                                PokemonSprite(form, Modifier.width(pokemonColumnWidth).height(36.dp).padding(horizontal = 1.dp))
                            } else {
                                Spacer(Modifier.width(pokemonColumnWidth).height(36.dp))
                            }
                        }
                        Text(
                            "Deb.",
                            modifier = Modifier.width(summaryColumnWidth),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            "Res.",
                            modifier = Modifier.width(summaryColumnWidth),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1
                        )
                    }
                    PokemonType.entries.forEach { attackType ->
                        Row(
                            modifier = Modifier,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(typeColumnWidth), contentAlignment = Alignment.CenterStart) {
                                PokemonTypeBadge(attackType.displayNameEs, uniformSize = true)
                            }
                            slotProfiles.forEach { profile ->
                                if (profile == null) {
                                    Spacer(Modifier.width(pokemonColumnWidth).height(28.dp))
                                } else {
                                    val multiplier = DefensiveAnalysis.typeMultiplier(profile, attackType)
                                    val isWeakness = multiplier > 1.0
                                    val isStrongWeakness = multiplier >= 3.0
                                    val isQuarterResistance = multiplier == 0.25
                                    val cellColor = when {
                                        multiplier == 0.0 -> if (isDarkTheme) Color(0xFF496B91) else Color(0xFF789BC2)
                                        isStrongWeakness -> if (isDarkTheme) Color(0xFFC94A62) else Color(0xFFE05A6D)
                                        isWeakness -> if (isDarkTheme) Color(0xFF482B32) else Color(0xFFFFE0E0)
                                        isQuarterResistance -> if (isDarkTheme) Color(0xFF2F8655) else Color(0xFF329B57)
                                        multiplier <= 0.5 -> if (isDarkTheme) Color(0xFF263D32) else Color(0xFFE2F2E5)
                                        else -> MaterialTheme.colorScheme.background
                                    }
                                    val labelColor = when {
                                        multiplier == 0.0 -> Color.White
                                        isStrongWeakness || isQuarterResistance -> Color.White
                                        isWeakness -> if (isDarkTheme) Color(0xFFFFD6DD) else Color(0xFF9B1C1C)
                                        multiplier <= 0.5 -> if (isDarkTheme) Color(0xFFC5E8D0) else Color(0xFF286B3B)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Surface(
                                        modifier = Modifier.width(pokemonColumnWidth).then(
                                            when {
                                                isStrongWeakness -> Modifier.border(2.dp, if (isDarkTheme) Color(0xFFEF9BAC) else Color(0xFFF5B0BB), androidx.compose.ui.graphics.RectangleShape)
                                                isQuarterResistance -> Modifier.border(2.dp, if (isDarkTheme) Color(0xFF79C99B) else Color(0xFF95D5AA), androidx.compose.ui.graphics.RectangleShape)
                                                else -> Modifier
                                            }
                                        ),
                                        color = cellColor,
                                        shape = androidx.compose.ui.graphics.RectangleShape
                                    ) {
                                        Text(
                                            when (multiplier) {
                                                0.0 -> "×0"
                                                0.25 -> "×¼"
                                                0.5 -> "×½"
                                                1.0 -> "—"
                                                1.5 -> "×1.5"
                                                2.0 -> "×2"
                                                2.5 -> "×2.5"
                                                3.5 -> "×3.5"
                                                4.0 -> "×4"
                                                else -> "×${multiplier}"
                                            },
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                            color = labelColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            val teamSummary = defensiveSummary.first { it.attackType == attackType }
                            Surface(
                                modifier = Modifier.width(summaryColumnWidth).then(
                                    if (teamSummary.weakTo.size >= 3) Modifier.border(2.dp, if (isDarkTheme) Color(0xFFEF9BAC) else Color(0xFFFB7185), androidx.compose.ui.graphics.RectangleShape) else Modifier
                                ),
                                color = when {
                                    teamSummary.weakTo.isEmpty() -> MaterialTheme.colorScheme.background
                                    teamSummary.weakTo.size >= 3 -> if (isDarkTheme) Color(0xFFC94A62) else Color(0xFFE11D48)
                                    else -> if (isDarkTheme) Color(0xFF482B32) else Color(0xFFFFE0E0)
                                },
                                shape = androidx.compose.ui.graphics.RectangleShape
                            ) {
                                Text(
                                    teamSummary.weakTo.size.toString(),
                                    modifier = Modifier.padding(vertical = 5.dp),
                                    color = when {
                                        teamSummary.weakTo.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant
                                        teamSummary.weakTo.size >= 3 -> Color.White
                                        else -> if (isDarkTheme) Color(0xFFFFD6DD) else Color(0xFF9B1C1C)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                            Surface(
                                modifier = Modifier.width(summaryColumnWidth).then(
                                    if (teamSummary.resist.size >= 3) Modifier.border(2.dp, if (isDarkTheme) Color(0xFF79C99B) else Color(0xFF4ADE80), androidx.compose.ui.graphics.RectangleShape) else Modifier
                                ),
                                color = when {
                                    teamSummary.resist.isEmpty() -> MaterialTheme.colorScheme.background
                                    teamSummary.resist.size >= 3 -> if (isDarkTheme) Color(0xFF2F8655) else Color(0xFF16A34A)
                                    else -> if (isDarkTheme) Color(0xFF263D32) else Color(0xFFE2F2E5)
                                },
                                shape = androidx.compose.ui.graphics.RectangleShape
                            ) {
                                Text(
                                    teamSummary.resist.size.toString(),
                                    modifier = Modifier.padding(vertical = 5.dp),
                                    color = when {
                                        teamSummary.resist.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant
                                        teamSummary.resist.size >= 3 -> Color.White
                                        else -> if (isDarkTheme) Color(0xFFC5E8D0) else Color(0xFF286B3B)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Importar equipo de Showdown") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pega el equipo en formato Showdown. Se importan Pokémon, habilidad, objeto y movimientos; no se importan EV ni naturaleza.")
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 420.dp),
                        label = { Text("Equipo Showdown") }
                    )
                    importMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = ShowdownImporter.parse(importText)
                    if (parsed.isEmpty()) {
                        importMessage = "No se han encontrado Pokémon en el texto."
                    } else if (parsed.size > 6) {
                        importMessage = "El equipo contiene ${parsed.size} Pokémon; el máximo es seis."
                    } else {
                        scope.launch {
                            val allItems = catalog.observeItems().first()
                            val allFormsForImport = catalog.observeForms("M-D", null, null).first()
                            fun normalize(value: String): String = java.text.Normalizer
                                .normalize(value, java.text.Normalizer.Form.NFD)
                                .replace("\\p{Mn}+".toRegex(), "")
                                .lowercase()
                                .replace("[^a-z0-9]+".toRegex(), "")
                            val importedSlots = mutableListOf<TeamSlotEntity>()
                            val errors = mutableListOf<String>()
                            parsed.forEach { set ->
                                val exactForm = allFormsForImport.firstOrNull { form ->
                                    normalize(form.nameEn) == normalize(set.headerName) ||
                                        normalize(form.nameEs) == normalize(set.headerName) ||
                                        normalize(form.formId) == normalize(set.headerName)
                                }
                                val nicknameMatch = Regex("^(.*?)\\s+\\((.+)\\)$").matchEntire(set.headerName)
                                val speciesName = nicknameMatch?.groupValues?.get(2) ?: set.headerName
                                val form = exactForm ?: allFormsForImport.firstOrNull { candidate ->
                                    normalize(candidate.nameEn) == normalize(speciesName) ||
                                        normalize(candidate.nameEs) == normalize(speciesName) ||
                                        normalize(candidate.formId) == normalize(speciesName)
                                }
                                if (form == null) {
                                    errors += "No se reconoce el Pokémon: ${set.headerName}"
                                } else {
                                    val abilities = catalog.observeAbilitiesForForm(form.formId).first()
                                    val ability = if (set.abilityName != null) {
                                        abilities.firstOrNull { requested ->
                                            normalize(requested.nameEn) == normalize(set.abilityName) ||
                                                normalize(requested.nameEs) == normalize(set.abilityName) ||
                                                normalize(requested.abilityId) == normalize(set.abilityName)
                                        }
                                    } else {
                                        abilities.firstOrNull()
                                    }
                                    if (set.abilityName != null && ability == null) {
                                        errors += "Habilidad no reconocida para ${form.nameEs}: ${set.abilityName}"
                                    }
                                    val item = set.itemName?.let { requested ->
                                        allItems.firstOrNull {
                                            normalize(it.nameEn) == normalize(requested) ||
                                                normalize(it.nameEs) == normalize(requested) ||
                                                normalize(it.itemId) == normalize(requested)
                                        }
                                    }
                                    if (set.itemName != null && item == null) {
                                        errors += "Objeto no reconocido: ${set.itemName}"
                                    }
                                    val availableMoves = catalog.observeMovesForForm(form.formId).first()
                                    val selectedMoves = set.moves.mapNotNull { requested ->
                                        availableMoves.firstOrNull {
                                            normalize(it.nameEn) == normalize(requested) ||
                                                normalize(it.nameEs) == normalize(requested) ||
                                                normalize(it.moveId) == normalize(requested)
                                        }?.moveId
                                    }.take(4)
                                    set.moves.filter { requested ->
                                        availableMoves.none {
                                            normalize(it.nameEn) == normalize(requested) ||
                                                normalize(it.nameEs) == normalize(requested) ||
                                                normalize(it.moveId) == normalize(requested)
                                        }
                                    }.forEach { errors += "Movimiento no reconocido para ${form.nameEs}: $it" }
                                    val index = importedSlots.size
                                    importedSlots += TeamSlotEntity(
                                        teamId = teamId,
                                        slotIndex = index,
                                        formId = form.formId,
                                        nickname = if (exactForm == null) nicknameMatch?.groupValues?.get(1) else null,
                                        abilityId = ability?.abilityId,
                                        itemId = item?.itemId,
                                        move1Id = selectedMoves.getOrNull(0),
                                        move2Id = selectedMoves.getOrNull(1),
                                        move3Id = selectedMoves.getOrNull(2),
                                        move4Id = selectedMoves.getOrNull(3)
                                    )
                                }
                            }
                            val uniqueImportedSlots = importedSlots.distinctBy { slot ->
                                allFormsForImport.firstOrNull { it.formId == slot.formId }?.nationalDex ?: -1
                            }
                            if (uniqueImportedSlots.size != importedSlots.size) {
                                val duplicateDexNumbers = importedSlots.groupBy { slot ->
                                    allFormsForImport.firstOrNull { it.formId == slot.formId }?.nationalDex ?: -1
                                }.filterValues { it.size > 1 }.keys
                                errors += "El equipo repite números de Pokédex: " + duplicateDexNumbers.joinToString(", ") { "#$it" } + ". Se conserva solo la primera forma de cada número."
                            }
                            if (uniqueImportedSlots.isNotEmpty()) {
                                val completeSlots = (0 until 6).map { index ->
                                    uniqueImportedSlots.getOrNull(index)?.copy(slotIndex = index)
                                        ?: TeamSlotEntity(teamId = teamId, slotIndex = index)
                                }
                                dao.saveTeam(team.copy(updatedAtEpochMs = System.currentTimeMillis()), completeSlots)
                            }
                            if (errors.isEmpty()) {
                                importText = ""
                                showImportDialog = false
                            } else {
                                importMessage = errors.take(8).joinToString("\\n")
                            }
                        }
                    }
                }) { Text("Importar") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (selectingSlot >= 0) {
        AlertDialog(
            onDismissRequest = { selectingSlot = -1 },
            title = { Text("Elegir Pokémon · ${team.regulationId}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("pokemon" to "Pokémon", "ability" to "Habilidad", "move" to "Movimiento")) { option ->
                            FilterChip(
                                selected = searchMode == option.first,
                                onClick = { searchMode = option.first },
                                label = { Text(option.second) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Buscar " + when (searchMode) { "ability" -> "habilidad"; "move" -> "movimiento"; else -> "Pokémon" }) },
                        singleLine = true
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectingType == null,
                                onClick = { selectingType = null },
                                label = { Text("Todos") }
                            )
                        }
                        items(PokemonType.entries, key = { it.name }) { type ->
                            FilterChip(
                                selected = selectingType == type.name.lowercase(),
                                onClick = { selectingType = type.name.lowercase() },
                                label = { Text(type.displayNameEs) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item { Text("Ordenar:", modifier = Modifier.padding(vertical = 8.dp)) }
                        items(listOf("dex" to "N.º", "name" to "Nombre", "hp" to "PS", "speed" to "Velocidad")) { option ->
                            FilterChip(
                                selected = sortMode == option.first,
                                onClick = { sortMode = option.first },
                                label = { Text(option.second) }
                            )
                        }
                    }
                    LazyColumn(Modifier.heightIn(max = 420.dp)) {
                        items(selectableForms, key = { it.formId }) { form ->
                            val duplicateDex = slots.any { slot ->
                                slot.slotIndex != selectingSlot &&
                                    slot.formId?.let { formsById[it]?.nationalDex } == form.nationalDex
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable(enabled = !duplicateDex) {
                                    scope.launch {
                                        // Load the form's actual ability list before deciding whether
                                        // a single defensive ability can be selected automatically.
                                        val targetSlot = selectingSlot
                                        val availableAbilities = catalog.observeAbilitiesForForm(form.formId).first()
                                        val automaticAbilityId = availableAbilities.singleOrNull()?.abilityId
                                        val baseForm = if (form.isMega) formsById.values.firstOrNull {
                                            it.nationalDex == form.nationalDex && !it.isMega
                                        } else null
                                        val baseAbilities = baseForm?.let {
                                            catalog.observeAbilitiesForForm(it.formId).first()
                                        }.orEmpty()
                                        if (form.isMega && baseForm != null && baseAbilities.size > 1) {
                                            // Primero se elige la habilidad de la forma base; no cambia
                                            // la habilidad propia de la mega en el constructor.
                                            baseAbilityPicker = Triple(targetSlot, form.formId, baseForm.formId)
                                            selectingSlot = -1
                                        } else {
                                            val selectedBaseAbilityId = baseAbilities.singleOrNull()?.abilityId
                                            val updated = slots.map { slot ->
                                                if (slot.slotIndex == targetSlot) slot.copy(
                                                    formId = form.formId,
                                                    abilityId = automaticAbilityId,
                                                    baseAbilityId = selectedBaseAbilityId,
                                                    itemId = MegaStoneResolver.itemIdFor(form.formId),
                                                    move1Id = null,
                                                    move2Id = null,
                                                    move3Id = null,
                                                    move4Id = null
                                                ) else slot
                                            }
                                            dao.saveTeam(
                                                team.copy(updatedAtEpochMs = System.currentTimeMillis()),
                                                updated
                                            )
                                            selectingSlot = -1
                                        }
                                    }
                                }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PokemonSprite(form, Modifier.size(48.dp))
                                Column {
                                    Text(
                                        form.nameEs,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (duplicateDex) MaterialTheme.colorScheme.onSurfaceVariant
                                            else MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOfNotNull(form.primaryType, form.secondaryType).forEach { type ->
                                            PokemonTypeBadge(type)
                                        }
                                    }
                                    if (duplicateDex) {
                                        Text(
                                            "Ya hay un Pokémon con este número de Pokédex en el equipo",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (selectableForms.isEmpty()) {
                        Text("No hay datos cargados para esta búsqueda. El catálogo debe importarse antes de mostrar resultados.")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectingSlot = -1 }) { Text("Cerrar") }
            }
        )
    }

    baseAbilityPicker?.let { (targetSlot, megaFormId, baseFormId) ->
        BaseAbilityPickerDialog(
            baseFormId = baseFormId,
            languageMode = languageMode,
            onDismiss = { baseAbilityPicker = null },
            onSelect = { ability ->
                val selectedMega = formsById[megaFormId]
                if (selectedMega != null) {
                    val updated = slots.map { slot ->
                        if (slot.slotIndex == targetSlot) slot.copy(
                            formId = megaFormId,
                            // La habilidad propia de la mega sigue siendo independiente.
                            // Si solo tiene una, la normalización existente la asigna automáticamente.
                            abilityId = null,
                            baseAbilityId = ability.abilityId,
                            itemId = MegaStoneResolver.itemIdFor(megaFormId),
                            move1Id = null,
                            move2Id = null,
                            move3Id = null,
                            move4Id = null
                        ) else slot
                    }
                    persist(team, updated)
                }
                baseAbilityPicker = null
            }
        )
    }

    if (moveSlot >= 0) {
        val slot = slots.firstOrNull { it.slotIndex == moveSlot }
        val formId = slot?.formId
        val form = formId?.let { formsById[it] }
        if (slot != null && form != null) {
            MovePickerDialog(
                form = form,
                selectedMoveIds = listOfNotNull(slot.move1Id, slot.move2Id, slot.move3Id, slot.move4Id),
                languageMode = languageMode,
                onDismiss = { moveSlot = -1 },
                onSave = { selected ->
                    val updated = slots.map {
                        if (it.slotIndex == moveSlot) it.copy(
                            move1Id = selected.getOrNull(0),
                            move2Id = selected.getOrNull(1),
                            move3Id = selected.getOrNull(2),
                            move4Id = selected.getOrNull(3)
                        ) else it
                    }
                    persist(team, updated)
                    moveSlot = -1
                }
            )
        } else {
            moveSlot = -1
        }
    }

    if (itemSlot >= 0) {
        val slot = slots.firstOrNull { it.slotIndex == itemSlot }
        val form = slot?.formId?.let { formsById[it] }
        if (slot != null && form != null && !form.isMega) {
            ItemPickerDialog(
                selectedItemId = slot.itemId,
                languageMode = languageMode,
                onDismiss = { itemSlot = -1 },
                onSelect = { selected ->
                    val updated = slots.map {
                        if (it.slotIndex == itemSlot) it.copy(itemId = selected) else it
                    }
                    persist(team, updated)
                    itemSlot = -1
                }
            )
        } else {
            itemSlot = -1
        }
    }

    if (natureSlot >= 0) {
        val slot = slots.firstOrNull { it.slotIndex == natureSlot }
        if (slot != null && slot.formId != null) {
            NaturePickerDialog(
                selectedNatureId = slot.natureId,
                languageMode = languageMode,
                onDismiss = { natureSlot = -1 },
                onSelect = { nature ->
                    val updated = slots.map {
                        if (it.slotIndex == natureSlot) it.copy(natureId = nature.id) else it
                    }
                    persist(team, updated)
                    natureSlot = -1
                }
            )
        } else {
            natureSlot = -1
        }
    }

    if (abilitySlot >= 0) {
        val slot = slots.firstOrNull { it.slotIndex == abilitySlot }
        val formId = slot?.formId
        if (slot != null && formId != null) {
            AbilityPickerDialog(
                formId = formId,
                selectedAbilityId = slot.abilityId,
                languageMode = languageMode,
                onDismiss = { abilitySlot = -1 },
                onSelect = { ability ->
                    val updated = slots.map {
                        if (it.slotIndex == abilitySlot) it.copy(abilityId = ability.abilityId) else it
                    }
                    persist(team, updated)
                    abilitySlot = -1
                }
            )
        } else {
            abilitySlot = -1
        }
    }


}

@Composable
private fun TeamPickCard(
    index: Int,
    form: PokemonFormEntity?,
    isLegal: Boolean,
    regulationId: String,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    onAbility: () -> Unit,
    onNature: () -> Unit,
    onMoves: () -> Unit,
    onItem: () -> Unit,
    selectedAbilityId: String?,
    selectedNatureId: String?,
    selectedItem: PokemonItemEntity?,
    languageMode: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val abilities by remember(form?.formId) {
        if (form == null) kotlinx.coroutines.flow.flowOf(emptyList())
        else DatabaseProvider.get(context).pokemonCatalogDao().observeAbilitiesForForm(form.formId)
    }.collectAsState(initial = emptyList())
    val selectedAbility = abilities.firstOrNull { it.abilityId == selectedAbilityId }
        ?: abilities.singleOrNull()

    // Cada forma tiene su propia animación: al cambiar un Pokémon por otro,
    // la Poké Ball vuelve a cerrarse y se abre de nuevo.
    val reveal = remember(form?.formId) { Animatable(0f) }
    LaunchedEffect(form?.formId) {
        if (form != null) {
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820)
            )
        }
    }
    Card(
        modifier = modifier.height(198.dp).clickable(enabled = form == null, onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            if (form == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    PokeballReveal(progress = 0f, modifier = Modifier.size(62.dp))
                    Text(
                        "Elegir Pokémon",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        "Puesto ${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        PokeballReveal(
                            progress = reveal.value,
                            modifier = Modifier.size(62.dp).graphicsLayer {
                                alpha = 1f - reveal.value
                            }
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 2.dp)
                                .size(36.dp).clickable(enabled = !form.isMega, onClick = onItem),
                            shape = androidx.compose.foundation.shape.CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (selectedItem != null) ItemSprite(selectedItem, Modifier.size(28.dp))
                                else Text(if (form.isMega) "M" else "+", style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        PokemonSprite(
                            form,
                            Modifier.size(76.dp).clickable(onClick = onMoves).graphicsLayer {
                                alpha = reveal.value
                                val scale = 0.72f + 0.28f * reveal.value
                                scaleX = scale
                                scaleY = scale
                                translationY = (1f - reveal.value) * 12.dp.toPx()
                            }
                        )
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.align(Alignment.TopEnd).size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Quitar ${form.nameEs}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        form.nameEs,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOfNotNull(form.primaryType, form.secondaryType).forEach {
                            PokemonTypeBadge(it, uniformSize = true)
                        }
                    }
                    selectedItem?.let { item ->
                        Text(
                            if (languageMode == "en") item.nameEn else item.nameEs,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    TextButton(
                        onClick = onAbility,
                        enabled = abilities.size > 1,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(
                            selectedAbility?.let { if (languageMode == "en") it.nameEn else it.nameEs }
                                ?: "Selecciona hab.",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                    TextButton(
                        onClick = onNature,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(
                            NatureCatalog.find(selectedNatureId)?.let { natureAnnotatedLabel(it, languageMode) }
                                ?: AnnotatedString(if (languageMode == "en") "Select nature" else "Selecciona naturaleza"),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                    if (!isLegal) {
                        Text(
                            "No disponible en $regulationId",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PokeballReveal(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val diameter = size.minDimension * 0.82f
        val left = (size.width - diameter) / 2f
        val top = (size.height - diameter) / 2f
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val separation = diameter * 0.24f * progress

        if (progress > 0f) {
            drawCircle(
                color = Color(0xFF75B9FF).copy(alpha = 0.24f * progress),
                radius = diameter * (0.48f + 0.24f * progress),
                center = Offset(centerX, centerY)
            )
        }

        // Mitad superior roja: se desplaza hacia arriba al abrirse.
        drawContext.transform.translate(top = -separation)
        drawArc(
            color = Color(0xFFE53945),
            startAngle = -180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(left, top),
            size = Size(diameter, diameter)
        )
        drawContext.transform.translate(top = separation)

        // Mitad inferior blanca: se separa hacia abajo.
        drawContext.transform.translate(top = separation)
        drawArc(
            color = Color(0xFFF4F6FA),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(left, top),
            size = Size(diameter, diameter)
        )
        drawContext.transform.translate(top = -separation)

        // Contorno, banda y botón central desaparecen durante la apertura.
        val closedAlpha = 1f - progress
        if (closedAlpha > 0f) {
            drawCircle(
                color = Color(0xFF18243B).copy(alpha = closedAlpha),
                radius = diameter / 2f,
                center = Offset(centerX, centerY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = diameter * 0.055f)
            )
            drawLine(
                color = Color(0xFF18243B).copy(alpha = closedAlpha),
                start = Offset(left, centerY),
                end = Offset(left + diameter, centerY),
                strokeWidth = diameter * 0.12f
            )
            drawCircle(
                color = Color(0xFFF4F6FA).copy(alpha = closedAlpha),
                radius = diameter * 0.19f,
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = Color(0xFF18243B).copy(alpha = closedAlpha),
                radius = diameter * 0.13f,
                center = Offset(centerX, centerY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = diameter * 0.045f)
            )
            drawCircle(
                color = Color(0xFF75B9FF).copy(alpha = closedAlpha),
                radius = diameter * 0.085f,
                center = Offset(centerX, centerY)
            )
        }
    }
}

@Composable
private fun MovePickerDialog(
    form: PokemonFormEntity,
    selectedMoveIds: List<String>,
    languageMode: String,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val formId = form.formId
    val availableMoves by remember(formId) {
        DatabaseProvider.get(context).pokemonCatalogDao().observeMovesForForm(formId)
    }.collectAsState(initial = emptyList())
    var selected by remember(formId, selectedMoveIds) { mutableStateOf(selectedMoveIds.take(4)) }
    var search by remember(formId) { mutableStateOf("") }
    val collator = remember(languageMode) {
        Collator.getInstance(if (languageMode == "en") Locale.ENGLISH else Locale("es", "ES"))
    }
    val sortedMoves = remember(availableMoves, languageMode) {
        availableMoves.sortedWith { first, second ->
            val firstType = PokemonType.entries.indexOfFirst { it.name.equals(first.type, ignoreCase = true) }
                .let { if (it < 0) Int.MAX_VALUE else it }
            val secondType = PokemonType.entries.indexOfFirst { it.name.equals(second.type, ignoreCase = true) }
                .let { if (it < 0) Int.MAX_VALUE else it }
            if (firstType != secondType) firstType.compareTo(secondType)
            else {
                val firstName = if (languageMode == "en") first.nameEn else first.nameEs
                val secondName = if (languageMode == "en") second.nameEn else second.nameEs
                val byName = collator.compare(firstName, secondName)
                if (byName != 0) byName else first.moveId.compareTo(second.moveId)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PokemonSprite(form, Modifier.size(52.dp))
                Column {
                    Text(if (languageMode == "en") form.nameEn else form.nameEs, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Seleccionar movimientos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Buscar movimiento") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
                )
                Text(
                    "Seleccionados: ${selected.size}/4",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (availableMoves.isEmpty()) {
                    Text("No hay movimientos registrados para este Pokémon.")
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 460.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(sortedMoves.filter { move ->
                            search.isBlank() || move.nameEs.contains(search, true) || move.nameEn.contains(search, true)
                        }, key = { it.moveId }) { move ->
                            val checked = move.moveId in selected
                            val canSelect = checked || selected.size < 4
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable(enabled = canSelect) {
                                        selected = if (checked) selected.filterNot { it == move.moveId }
                                        else selected + move.moveId
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    enabled = canSelect,
                                    onCheckedChange = { isChecked ->
                                        selected = if (isChecked) selected + move.moveId
                                        else selected.filterNot { it == move.moveId }
                                    }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        if (languageMode == "en") move.nameEn else move.nameEs,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    val category = when (move.category.lowercase()) {
                                        "physical", "físico", "fisico" -> "Físico"
                                        "special", "especial" -> "Especial"
                                        else -> "Estado"
                                    }
                                    val details = buildList {
                                        add(category)
                                        move.power?.takeIf { it > 0 }?.let { add("Pot. $it") }
                                        move.accuracy?.takeIf { it in 1..100 }?.let { add("Prec. $it%") }
                                    }.joinToString(" · ")
                                    Text(
                                        details,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                PokemonTypeBadge(move.type)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selected) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun BaseAbilityPickerDialog(
    baseFormId: String,
    languageMode: String,
    onDismiss: () -> Unit,
    onSelect: (PokemonAbilityEntity) -> Unit
) {
    val context = LocalContext.current
    val abilities by remember(baseFormId) {
        DatabaseProvider.get(context).pokemonCatalogDao().observeAbilitiesForForm(baseFormId)
    }.collectAsState(initial = emptyList())
    val baseForm by remember(baseFormId) {
        DatabaseProvider.get(context).pokemonCatalogDao().observeForm(baseFormId)
    }.collectAsState(initial = null)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Habilidad de ${baseForm?.nameEs ?: "la forma base"}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Esta elección solo se utilizará al generar el VRpaste.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                abilities.forEach { ability ->
                    TextButton(onClick = { onSelect(ability) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (languageMode == "en") ability.nameEn else ability.nameEs)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun AbilityPickerDialog(
    formId: String,
    selectedAbilityId: String?,
    languageMode: String,
    onDismiss: () -> Unit,
    onSelect: (PokemonAbilityEntity) -> Unit
) {
    val context = LocalContext.current
    val abilities by remember(formId) {
        DatabaseProvider.get(context).pokemonCatalogDao().observeAbilitiesForForm(formId)
    }.collectAsState(initial = emptyList())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar habilidad") },
        text = {
            if (abilities.isEmpty()) {
                Text("No hay habilidades importadas para esta forma.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    abilities.forEach { ability ->
                        TextButton(
                            onClick = { onSelect(ability) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                (if (ability.abilityId == selectedAbilityId) "✓ " else "") +
                                    if (languageMode == "en") ability.nameEn else ability.nameEs
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}


private fun normalizeCatalogSearch(value: String): String =
    Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .trim()

private fun natureAnnotatedLabel(nature: PokemonNature, languageMode: String): AnnotatedString =
    buildAnnotatedString {
        append(if (languageMode == "en") nature.nameEn else nature.nameEs)
        if (nature.increasedStat != null && nature.decreasedStat != null) {
            append("(")
            withStyle(SpanStyle(color = Color(0xFFE53935), fontWeight = FontWeight.SemiBold)) {
                append("+${NatureCatalog.statLabel(nature.increasedStat, languageMode)}")
            }
            append(", ")
            withStyle(SpanStyle(color = Color(0xFF2878D0), fontWeight = FontWeight.SemiBold)) {
                append("-${NatureCatalog.statLabel(nature.decreasedStat, languageMode)}")
            }
            append(")")
        }
    }

@Composable
private fun NaturePickerDialog(
    selectedNatureId: String?,
    languageMode: String,
    onDismiss: () -> Unit,
    onSelect: (PokemonNature) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val collator = remember(languageMode) {
        Collator.getInstance(if (languageMode == "en") Locale.ENGLISH else Locale("es", "ES"))
    }
    val natures = remember(search, languageMode) {
        NatureCatalog.search(search).sortedWith { first, second ->
            collator.compare(
                if (languageMode == "en") first.nameEn else first.nameEs,
                if (languageMode == "en") second.nameEn else second.nameEs
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (languageMode == "en") "Select nature" else "Seleccionar naturaleza") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(if (languageMode == "en") "Search nature" else "Buscar naturaleza") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
                )
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(natures, key = { it.id }) { nature ->
                        TextButton(
                            onClick = { onSelect(nature) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                                if (nature.id == selectedNatureId) {
                                    Text("✓ ", color = MaterialTheme.colorScheme.primary)
                                }
                                Text(natureAnnotatedLabel(nature, languageMode))
                            }
                        }
                    }
                    if (natures.isEmpty()) {
                        item {
                            Text(if (languageMode == "en") "No natures match this search." else "No hay naturalezas que coincidan.")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (languageMode == "en") "Close" else "Cerrar") } }
    )
}

@Composable
private fun ItemPickerDialog(
    selectedItemId: String?,
    languageMode: String,
    onDismiss: () -> Unit,
    onSelect: (String?) -> Unit
) {
    val context = LocalContext.current
    val availableItems by remember {
        DatabaseProvider.get(context).pokemonCatalogDao().observeItems()
    }.collectAsState(initial = emptyList())
    var search by remember { mutableStateOf("") }
    val filteredItems = remember(availableItems, search, languageMode) {
        availableItems.filter { item ->
            search.isBlank() || listOf(item.nameEs, item.nameEn, item.itemId).any { normalizeCatalogSearch(it).contains(normalizeCatalogSearch(search)) }
        }.sortedBy { if (languageMode == "en") it.nameEn else it.nameEs }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar objeto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Buscar objeto") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
                )
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    item {
                        TextButton(onClick = { onSelect(null) }) { Text("Sin objeto") }
                    }
                    items(filteredItems, key = { it.itemId }) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ItemSprite(item)
                        TextButton(
                            onClick = { onSelect(item.itemId) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                (if (item.itemId == selectedItemId) "✓ " else "") +
                                    (if (languageMode == "en") item.nameEn else item.nameEs)
                            )
                        }
                    }
                }
                    if (filteredItems.isEmpty()) {
                        item { Text(if (availableItems.isEmpty()) "El catálogo de objetos aún no está importado." else "No hay objetos que coincidan con la búsqueda.") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
private fun AdviceScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val teamDao = database.teamDao()
    val scope = rememberCoroutineScope()
    val teams by teamDao.observeTeams().collectAsState(initial = emptyList())
    var selectedTeamId by remember { mutableLongStateOf(0L) }
    var addedPokemonMessage by remember { mutableStateOf<String?>(null) }
    var showFullTeamDialog by remember { mutableStateOf(false) }
    var pendingReplacement by remember { mutableStateOf<TeamReplacementRecommendation?>(null) }
    val selectedTeam = teams.firstOrNull { it.team.id == selectedTeamId } ?: teams.firstOrNull()
    val regulation = selectedTeam?.team?.regulationId ?: "M-D"
    val catalog = database.pokemonCatalogDao()
    val forms by catalog.observeForms("M-D", null, null).collectAsState(initial = emptyList())
    val allFormAbilities by catalog.observeAllFormAbilities().collectAsState(initial = emptyList())
    val formMoveTypes by catalog.observeAllFormMoveTypes().collectAsState(initial = emptyList())
    val byId = forms.associateBy { it.formId }
    val currentMoveIds = selectedTeam?.slots.orEmpty().flatMap { slot ->
        listOfNotNull(slot.move1Id, slot.move2Id, slot.move3Id, slot.move4Id)
    }
    val moveTypesById = formMoveTypes.associate { it.moveId to parsePokemonType(it.type) }
    val currentCoverageMoveTypes = currentMoveIds.mapNotNull { moveTypesById[it] }.toSet()
    val currentCoverageMoveTypesByMember = selectedTeam?.slots.orEmpty()
        .filter { it.formId != null }
        .associate { slot ->
            slot.formId!! to listOfNotNull(
                slot.move1Id, slot.move2Id, slot.move3Id, slot.move4Id
            ).mapNotNull { moveTypesById[it] }.toSet()
        }
    val currentProfiles = selectedTeam?.slots.orEmpty().mapNotNull { slot ->
        val form = slot.formId?.let { byId[it] } ?: return@mapNotNull null
        DefensiveProfile(form.formId, form.nameEs, formTypes(form), slot.abilityId)
    }
    val candidates = forms.filter { it.introducedIn <= regulation }.map { form ->
        RecommendationCandidate(
            profile = DefensiveProfile(form.formId, form.nameEs, formTypes(form)),
            learnableMoveTypes = formMoveTypes.asSequence()
                .filter { it.formId == form.formId }
                .mapNotNull { parsePokemonType(it.type) }
                .toSet(),
            availableAbilityIds = allFormAbilities.asSequence()
                .filter { it.formId == form.formId }
                .sortedBy { it.slot }
                .map { it.abilityId }
                .toList()
        )
    }
    val recommendations = RecommendationEngine.rankCandidates(
        currentProfiles,
        candidates,
        limit = 3,
        currentCoverageMoveTypes = currentCoverageMoveTypes
    )
    val teamIsFull = selectedTeam?.slots?.none { it.formId == null } ?: true
    val replacementRecommendations = RecommendationEngine.rankReplacements(
        currentTeam = currentProfiles,
        candidates = candidates,
        currentCoverageMoveTypesByMember = currentCoverageMoveTypesByMember,
        limit = 3
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Recomendaciones", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Las sugerencias se calculan con las debilidades, resistencias e inmunidades del equipo y respetan su regulación.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (teams.isEmpty()) {
            Text("Crea un equipo y añade Pokémon para recibir recomendaciones.")
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teams.forEach { entry ->
                    FilterChip(
                        selected = selectedTeam?.team?.id == entry.team.id,
                        onClick = {
                            selectedTeamId = entry.team.id
                            addedPokemonMessage = null
                        },
                        label = { Text(entry.team.name) }
                    )
                }
            }
            Text("Regulación ${selectedTeam?.team?.regulationId ?: regulation}")
            addedPokemonMessage?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.primary)
            }
            if (currentProfiles.isEmpty()) {
                Text("Añade al menos un Pokémon al equipo para recibir recomendaciones.")
            } else if (forms.isEmpty()) {
                Text("El catálogo todavía no está importado; no se pueden calcular candidatos.")
            } else {
                if (teamIsFull) {
                    Text("Cambios recomendados", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "El equipo está completo. Estas propuestas sustituyen un Pokémon por otro sin modificar nada hasta que confirmes el cambio.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (replacementRecommendations.isEmpty()) {
                        Text("No se han encontrado sustituciones que mejoren la cobertura actual del equipo.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f, fill = true),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                replacementRecommendations,
                                key = { "${it.replaced.formId}-${it.candidate.profile.formId}" }
                            ) { recommendation ->
                                val outgoingForm = byId[recommendation.replaced.formId]
                                val incomingForm = byId[recommendation.candidate.profile.formId]
                                Card(Modifier.fillMaxWidth()) {
                                    Column(
                                        Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            outgoingForm?.let { PokemonSprite(it, Modifier.size(48.dp)) }
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    "Sale: ${recommendation.replaced.displayName}",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                Text(
                                                    "Entra: ${recommendation.candidate.profile.displayName}",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text("Mejora estimada: +${recommendation.score}")
                                            }
                                            incomingForm?.let { PokemonSprite(it, Modifier.size(48.dp)) }
                                        }
                                        recommendation.candidate.profile.abilityId?.let { abilityId ->
                                            Text(
                                                "Habilidad: ${abilityId.replace('-', ' ')}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        recommendation.reasons.forEach { reason ->
                                            Text("• $reason", style = MaterialTheme.typography.bodySmall)
                                        }
                                        OutlinedButton(
                                            onClick = { pendingReplacement = recommendation },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Proponer sustitución")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text("Tres sugerencias principales", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Pulsa «Añadir al equipo» para colocar el Pokémon recomendado en el primer puesto libre.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = true),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recommendations, key = { it.candidate.profile.formId }) { recommendation ->
                            val recommendedForm = byId[recommendation.candidate.profile.formId]
                            Card(Modifier.fillMaxWidth()) {
                                Column(
                                    Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        recommendedForm?.let { PokemonSprite(it, Modifier.size(56.dp)) }
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                recommendation.candidate.profile.displayName,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text("Puntuación: ${recommendation.score}")
                                            recommendation.candidate.profile.abilityId?.let { abilityId ->
                                                Text(
                                                    "Habilidad considerada: ${abilityId.replace('-', ' ')}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                    recommendation.reasons.forEach { reason ->
                                        Text("• $reason", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(
                                        onClick = {
                                            val targetTeamId = selectedTeam?.team?.id ?: return@Button
                                            val formId = recommendation.candidate.profile.formId
                                            val abilityId = recommendation.candidate.profile.abilityId
                                            scope.launch {
                                                val latestTeam = teamDao.observeTeam(targetTeamId).first()
                                                if (latestTeam == null) return@launch
                                                val freeSlot = latestTeam.slots.firstOrNull { it.formId == null }
                                                if (freeSlot == null) {
                                                    showFullTeamDialog = true
                                                    return@launch
                                                }
                                                val updatedSlots = latestTeam.slots.map { slot ->
                                                    if (slot.slotIndex == freeSlot.slotIndex) {
                                                        slot.copy(
                                                            formId = formId,
                                                            abilityId = abilityId,
                                                            itemId = MegaStoneResolver.itemIdFor(formId),
                                                            move1Id = null,
                                                            move2Id = null,
                                                            move3Id = null,
                                                            move4Id = null
                                                        )
                                                    } else slot
                                                }
                                                teamDao.saveTeam(
                                                    latestTeam.team.copy(updatedAtEpochMs = System.currentTimeMillis()),
                                                    updatedSlots
                                                )
                                                addedPokemonMessage = "${recommendation.candidate.profile.displayName} añadido a ${latestTeam.team.name}."
                                            }
                                        },
                                        enabled = !teamIsFull,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Añadir al equipo")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    pendingReplacement?.let { replacement ->
        AlertDialog(
            onDismissRequest = { pendingReplacement = null },
            title = { Text("Confirmar sustitución") },
            text = {
                Text(
                    "¿Quieres sustituir a ${replacement.replaced.displayName} por ${replacement.candidate.profile.displayName}? " +
                        "Se conservará el puesto, pero tendrás que configurar de nuevo sus movimientos, naturaleza y EVs."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val targetTeamId = selectedTeam?.team?.id
                        if (targetTeamId != null) {
                            scope.launch {
                                val latestTeam = teamDao.observeTeam(targetTeamId).first()
                                val targetSlot = latestTeam?.slots?.firstOrNull {
                                    it.formId == replacement.replaced.formId
                                }
                                if (latestTeam != null && targetSlot != null) {
                                    val newFormId = replacement.candidate.profile.formId
                                    val updatedSlots = latestTeam.slots.map { slot ->
                                        if (slot.slotIndex == targetSlot.slotIndex) {
                                            slot.copy(
                                                formId = newFormId,
                                                nickname = null,
                                                abilityId = replacement.candidate.profile.abilityId,
                                                itemId = MegaStoneResolver.itemIdFor(newFormId),
                                                natureId = null,
                                                move1Id = null,
                                                move2Id = null,
                                                move3Id = null,
                                                move4Id = null,
                                                evHp = 0,
                                                evAtk = 0,
                                                evDef = 0,
                                                evSpA = 0,
                                                evSpD = 0,
                                                evSpe = 0
                                            )
                                        } else slot
                                    }
                                    teamDao.saveTeam(
                                        latestTeam.team.copy(updatedAtEpochMs = System.currentTimeMillis()),
                                        updatedSlots
                                    )
                                    addedPokemonMessage = "${replacement.replaced.displayName} sustituido por ${replacement.candidate.profile.displayName}."
                                } else {
                                    addedPokemonMessage = "No se ha podido aplicar el cambio: el equipo ha cambiado."
                                }
                            }
                        }
                        pendingReplacement = null
                    }
                ) { Text("Sustituir") }
            },
            dismissButton = {
                TextButton(onClick = { pendingReplacement = null }) { Text("Cancelar") }
            }
        )
    }

    if (showFullTeamDialog) {
        AlertDialog(
            onDismissRequest = { showFullTeamDialog = false },
            title = { Text("Equipo completo") },
            text = { Text("No quedan puestos libres. Abre el equipo y libera un puesto antes de añadir otro Pokémon.") },
            confirmButton = {
                TextButton(onClick = { showFullTeamDialog = false }) { Text("Aceptar") }
            }
        )
    }
}

@Composable
private fun PokedexScreen(padding: PaddingValues, languageMode: String) {
    var detailFormId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val settings = remember { RegulationSettingsRepository(context) }
    val scope = rememberCoroutineScope()
    val regulation by settings.activeRegulation.collectAsState(initial = "M-D")
    var search by remember { mutableStateOf("") }
    var searchMode by remember { mutableStateOf("pokemon") }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var sortMode by remember { mutableStateOf("dex") }
    var sortAscending by remember { mutableStateOf<Boolean?>(null) }
    var showFilters by remember { mutableStateOf(false) }
    val forms by database.pokemonCatalogDao().observeForms(
        regulation = regulation,
        search = search.trim().takeIf { it.isNotEmpty() },
        type = selectedType,
        searchMode = searchMode
    ).collectAsState(initial = emptyList())
    val sortedForms = remember(forms, sortMode, sortAscending) {
        val ascending = sortAscending ?: (sortMode == "dex" || sortMode == "name")
        when (sortMode) {
            "dex" -> if (ascending) forms.sortedBy { it.nationalDex } else forms.sortedByDescending { it.nationalDex }
            "name" -> if (ascending) forms.sortedBy { it.nameEs.lowercase() } else forms.sortedByDescending { it.nameEs.lowercase() }
            "hp" -> if (ascending) forms.sortedBy { it.hp } else forms.sortedByDescending { it.hp }
            "attack" -> if (ascending) forms.sortedBy { it.attack } else forms.sortedByDescending { it.attack }
            "defense" -> if (ascending) forms.sortedBy { it.defense } else forms.sortedByDescending { it.defense }
            "specialAttack" -> if (ascending) forms.sortedBy { it.specialAttack } else forms.sortedByDescending { it.specialAttack }
            "specialDefense" -> if (ascending) forms.sortedBy { it.specialDefense } else forms.sortedByDescending { it.specialDefense }
            "speed" -> if (ascending) forms.sortedBy { it.speed } else forms.sortedByDescending { it.speed }
            else -> forms
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pokédex", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        TextButton(
            onClick = { showFilters = !showFilters },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (showFilters) "Ocultar filtros ▲" else "Mostrar filtros ▼"
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("pokemon" to "Pokémon", "ability" to "Habilidad", "move" to "Movimiento").forEach { option ->
                FilterChip(
                    selected = searchMode == option.first,
                    onClick = { searchMode = option.first },
                    label = { Text(option.second) }
                )
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar " + when (searchMode) { "ability" -> "habilidad"; "move" -> "movimiento"; else -> "Pokémon" }) },
            singleLine = true
        )
        if (showFilters) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("M-A", "M-B", "M-C", "M-D").forEach { option ->
                        FilterChip(
                            selected = regulation == option,
                            onClick = { scope.launch { settings.setActiveRegulation(option) } },
                            label = { Text(option) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text("Todos los tipos") }
                        )
                    }
                    items(PokemonType.entries, key = { it.name }) { type ->
                        FilterChip(
                            selected = selectedType == type.name.lowercase(),
                            onClick = { selectedType = type.name.lowercase() },
                            label = { Text(type.displayNameEs) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { Text("Ordenar:", modifier = Modifier.padding(vertical = 8.dp)) }
                    items(
                        listOf(
                            "dex" to "N.º",
                            "name" to "Nombre",
                            "hp" to "PS",
                            "attack" to "Ataque",
                            "defense" to "Defensa",
                            "specialAttack" to "At. Esp.",
                            "specialDefense" to "Def. Esp.",
                            "speed" to "Velocidad"
                        )
                    ) { option ->
                        FilterChip(
                            selected = sortMode == option.first,
                            onClick = { sortMode = option.first },
                            label = { Text(option.second) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = (sortAscending ?: (sortMode == "dex" || sortMode == "name")),
                        onClick = { sortAscending = true },
                        label = { Text("Ascendente ↑") }
                    )
                    FilterChip(
                        selected = !(sortAscending ?: (sortMode == "dex" || sortMode == "name")),
                        onClick = { sortAscending = false },
                        label = { Text("Descendente ↓") }
                    )
                }
            }
        }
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
                items(sortedForms, key = { it.formId }) { form ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { detailFormId = form.formId }) {
                        Row(
                            Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PokemonSprite(form, Modifier.size(64.dp))
                            Column {
                                Text(form.nameEs, style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOfNotNull(form.primaryType, form.secondaryType).forEach { PokemonTypeBadge(it) }
                                }
                                BaseStatCells(
                                    hp = form.hp,
                                    attack = form.attack,
                                    defense = form.defense,
                                    specialAttack = form.specialAttack,
                                    specialDefense = form.specialDefense,
                                    speed = form.speed
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    detailFormId?.let { formId ->
        PokemonDetailDialog(
            formId = formId,
            languageMode = languageMode,
            onDismiss = { detailFormId = null }
        )
    }
}


@Composable
private fun BaseStatCells(
    hp: Int, attack: Int, defense: Int,
    specialAttack: Int, specialDefense: Int, speed: Int
) {
    val stats = listOf(
        "PS" to hp,
        "Atq" to attack,
        "Def" to defense,
        "At. Esp." to specialAttack,
        "Def. Esp." to specialDefense,
        "Vel" to speed
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        stats.chunked(3).forEach { rowStats ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowStats.forEach { (label, value) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(7.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            value.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BaseStatsPanel(
    hp: Int, attack: Int, defense: Int,
    specialAttack: Int, specialDefense: Int, speed: Int
) {
    val stats = listOf(
        "PS" to hp,
        "Ataque" to attack,
        "Defensa" to defense,
        "At. Esp." to specialAttack,
        "Def. Esp." to specialDefense,
        "Velocidad" to speed
    )
    val total = stats.sumOf { it.second }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            stats.forEach { (label, value) ->
                val color = baseStatColor(value)
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(label, modifier = Modifier.width(76.dp), style = MaterialTheme.typography.bodySmall)
                    Text(value.toString(), modifier = Modifier.width(34.dp),
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Box(
                        Modifier.weight(1f).height(9.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
                    ) {
                        Box(
                            Modifier.fillMaxWidth(value.coerceIn(0, 255) / 255f).height(9.dp)
                                .background(color, RoundedCornerShape(50))
                        )
                    }
                }
            }
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Total", style = MaterialTheme.typography.titleSmall)
                Text(total.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun baseStatColor(value: Int): Color {
    // Adelanta las transiciones: los valores habituales alcanzan antes los tonos
    // naranja, amarillo y verde; el turquesa queda reservado para valores muy altos.
    val stops = listOf(
        0 to Color(0xFFE53935),
        45 to Color(0xFFFB8C00),
        95 to Color(0xFFFDD835),
        145 to Color(0xFF43A047),
        200 to Color(0xFF00BFA5)
    )
    val stat = value.coerceIn(0, 255)
    val upperIndex = stops.indexOfFirst { it.first >= stat }.let {
        if (it == -1) stops.lastIndex else it
    }
    if (upperIndex == 0) return stops.first().second
    val (lowerValue, lowerColor) = stops[upperIndex - 1]
    val (upperValue, upperColor) = stops[upperIndex]
    val fraction = (stat - lowerValue).toFloat() / (upperValue - lowerValue)
    return Color(
        red = lowerColor.red + (upperColor.red - lowerColor.red) * fraction,
        green = lowerColor.green + (upperColor.green - lowerColor.green) * fraction,
        blue = lowerColor.blue + (upperColor.blue - lowerColor.blue) * fraction,
        alpha = 1f
    )
}

@Composable
private fun PokemonDetailDialog(formId: String, languageMode: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DatabaseProvider.get(context).pokemonCatalogDao() }
    val form by remember(formId) { dao.observeForm(formId) }.collectAsState(initial = null)
    val abilities by remember(formId) { dao.observeAbilitiesForForm(formId) }
        .collectAsState(initial = emptyList())
    val moves by remember(formId) { dao.observeMovesForForm(formId) }
        .collectAsState(initial = emptyList())
    val movesByType = remember(moves, languageMode) {
        val collator = Collator.getInstance(if (languageMode == "en") Locale.ENGLISH else Locale("es", "ES"))
        moves.groupBy { it.type }
            .entries
            .sortedWith(
                compareBy<Map.Entry<String, List<com.spainleague.pokemonbuilder.data.local.PokemonMoveEntity>>> {
                    val index = PokemonType.entries.indexOfFirst { type -> type.name.equals(it.key, ignoreCase = true) }
                    if (index < 0) Int.MAX_VALUE else index
                }.thenBy { it.key }
            )
            .map { entry ->
                entry.key to entry.value.sortedWith { first, second ->
                    val firstName = if (languageMode == "en") first.nameEn else first.nameEs
                    val secondName = if (languageMode == "en") second.nameEn else second.nameEs
                    val byName = collator.compare(firstName, secondName)
                    if (byName != 0) byName else first.moveId.compareTo(second.moveId)
                }
            }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(form?.nameEs ?: "Ficha Pokémon") },
        text = {
            if (form == null) {
                Text("Cargando ficha…")
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PokemonSprite(form!!, Modifier.size(88.dp))
                            Column {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOfNotNull(form!!.primaryType, form!!.secondaryType).forEach { PokemonTypeBadge(it) }
                                }
                                Text("Regulación inicial: ${form!!.introducedIn}")
                                Text(if (form!!.isMega) "Megaevolución" else "Forma base / alternativa")
                            }
                        }
                    }
                    item {
                        Text("Estadísticas base", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        BaseStatsPanel(
                            hp = form!!.hp,
                            attack = form!!.attack,
                            defense = form!!.defense,
                            specialAttack = form!!.specialAttack,
                            specialDefense = form!!.specialDefense,
                            speed = form!!.speed
                        )
                    }
                    item { Text("Habilidades", style = MaterialTheme.typography.titleMedium) }
                    if (abilities.isEmpty()) {
                        item { Text("No hay habilidades registradas para esta forma.") }
                    } else {
                        items(abilities, key = { it.abilityId }) { ability ->
                            Column {
                                Text(if (languageMode == "en") ability.nameEn else ability.nameEs, style = MaterialTheme.typography.bodyLarge)
                                ability.descriptionEs
                                    ?.takeIf { it.isNotBlank() && !it.equals(ability.nameEs, ignoreCase = true) && !it.equals(ability.nameEn, ignoreCase = true) }
                                    ?.let { description ->
                                        Text(
                                            description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                            }
                        }
                    }
                    item { Text("Movimientos disponibles", style = MaterialTheme.typography.titleMedium) }
                    if (moves.isEmpty()) {
                        item { Text("El catálogo aún no contiene movimientos verificados para esta forma.") }
                    } else {
                        items(movesByType, key = { it.first }) { (type, typedMoves) ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                PokemonTypeBadge(type)
                                typedMoves.forEach { move ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Row(
                                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(if (languageMode == "en") move.nameEn else move.nameEs, style = MaterialTheme.typography.bodyMedium)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    if (move.power != null && move.power > 0) {
                                                        Text("Potencia ${move.power}", style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    if (move.accuracy != null && move.accuracy in 1..100) {
                                                        Text("Prec. ${move.accuracy}%", style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                            MoveCategoryIcon(move.category)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

private class VrPastesJsBridge(
    private val onStatus: (String) -> Unit,
    private val onGenerated: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun status(message: String) {
        mainHandler.post { onStatus(message) }
    }

    @JavascriptInterface
    fun generated(url: String) {
        mainHandler.post { onGenerated(url) }
    }
}

@Composable
private fun VrPastesGeneratorScreen(
    teamText: String,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var status by remember { mutableStateOf("Abriendo VRPastes y preparando el equipo…") }
    var generatedUrl by remember { mutableStateOf<String?>(null) }
    var showReturnToBuilder by remember { mutableStateOf(false) }

    BackHandler(onBack = onDismiss)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Surface(shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Volver")
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Generar VRpaste", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Open Team List activado",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (status.isNotBlank()) {
                        Text(
                            status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    generatedUrl?.let { url ->
                        Text(
                            url,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2
                        )
                    }
                    if (generatedUrl != null || showReturnToBuilder) {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (generatedUrl != null) "Listo" else "Volver al constructor")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AndroidView(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    addJavascriptInterface(
                        VrPastesJsBridge(
                            onStatus = { message ->
                                if (message.startsWith("No he podido") || message.startsWith("No he encontrado")) {
                                    status = ""
                                    showReturnToBuilder = true
                                } else {
                                    status = message
                                }
                            },
                            onGenerated = { url ->
                                generatedUrl = url
                                clipboardManager.setText(AnnotatedString(url))
                                status = "¡VRpaste generado! Enlace copiado al portapapeles."
                            }
                        ),
                        "SpainLeagueBridge"
                    )
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) {
                            super.onPageFinished(view, url)
                            // Si VRPastes navega a la página del paste, buscar allí el campo Share Link.
                            val quotedTeam = JSONObject.quote(teamText)
                            val script = """
                                (function () {
                                  const bridge = window.SpainLeagueBridge;
                                  const say = (m) => { if (bridge) bridge.status(m); };
                                  const visible = (el) => !!(el && (el.offsetWidth || el.offsetHeight || el.getClientRects().length));
                                  const extractShareLink = () => {
                                    const candidates = Array.from(document.querySelectorAll('input,textarea,a,[contenteditable="true"]')).filter(visible);
                                    for (const el of candidates) {
                                      const labels = el.labels ? Array.from(el.labels).map(label => label.innerText || label.textContent || '').join(' ') : '';
                                      const nearby = [el.id, el.name, el.getAttribute('placeholder'), el.getAttribute('aria-label'), el.getAttribute('title'), labels,
                                        el.closest('div')?.innerText || '', el.parentElement?.innerText || ''].join(' ');
                                      if (!/share\s*link/i.test(nearby)) continue;
                                      const raw = el.value || el.href || el.innerText || el.textContent || '';
                                      const match = raw.match(/https?:\/\/[^\s"'<>]+/i);
                                      if (match) return match[0];
                                    }
                                    const shareLabel = Array.from(document.querySelectorAll('label,span,div,p')).find(el =>
                                      visible(el) && (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase() === 'share link');
                                    const field = shareLabel?.parentElement?.querySelector('input,textarea,a');
                                    const raw = field?.value || field?.href || field?.innerText || field?.textContent || '';
                                    return raw.match(/https?:\/\/[^\s"'<>]+/i)?.[0] || null;
                                  };
                                  if (window.location.pathname !== '/' && !/create|new/i.test(window.location.pathname)) {
                                    let linkAttempts = 0;
                                    const linkTimer = setInterval(() => {
                                      const link = extractShareLink();
                                      if (link) {
                                        clearInterval(linkTimer);
                                        if (bridge) bridge.generated(link);
                                      } else if (++linkAttempts >= 80) {
                                        clearInterval(linkTimer);
                                        say('No he podido leer la URL del campo Share Link.');
                                      }
                                    }, 500);
                                    return;
                                  }
                                  if (window.__spainLeaguePasteAutomation) return;
                                  window.__spainLeaguePasteAutomation = true;
                                  const team = $quotedTeam;
                                  let attempts = 0;
                                  let createClicked = false;
                                  const timer = setInterval(() => {
                                    attempts++;
                                    const visible = (el) => !!(el && (el.offsetWidth || el.offsetHeight || el.getClientRects().length));
                                    const areas = Array.from(document.querySelectorAll('textarea')).filter(visible);
                                    if (!areas.length) {
                                      if (!createClicked) {
                                        const createLink = Array.from(document.querySelectorAll('a,button,[role="button"]'))
                                          .find(el => visible(el) && /create paste|create/i.test((el.innerText || el.textContent || '').trim()));
                                        if (createLink) {
                                          createClicked = true;
                                          say('Abriendo el formulario de creación…');
                                          createLink.click();
                                        } else {
                                          say('Esperando al formulario de creación de VRPastes…');
                                        }
                                      }
                                      if (attempts > 60) {
                                        clearInterval(timer);
                                        say('No he podido localizar el campo del equipo en VRPastes.');
                                      }
                                      return;
                                    }
                                    const area = areas.find(el => !el.disabled && !el.readOnly) || areas[0];
                                    const setter = Object.getOwnPropertyDescriptor(HTMLTextAreaElement.prototype, 'value')?.set;
                                    if (setter) setter.call(area, team); else area.value = team;
                                    area.dispatchEvent(new Event('input', { bubbles: true }));
                                    area.dispatchEvent(new Event('change', { bubbles: true }));
                                    area.dispatchEvent(new Event('blur', { bubbles: true }));
                                    if (area.value !== team) {
                                      say('VRPastes no ha aceptado el contenido del equipo; reintentando…');
                                      return;
                                    }
                                    clearInterval(timer);
                                    say('Paste del equipo introducido automáticamente.');
                                    const inputs = Array.from(document.querySelectorAll('input[type="checkbox"],input[type="radio"]'));
                                    const optionText = (input) => [
                                      input.labels ? Array.from(input.labels).map(label => label.innerText || label.textContent || '').join(' ') : '',
                                      input.closest('label')?.innerText || input.closest('label')?.textContent || '',
                                      input.parentElement?.innerText || input.parentElement?.textContent || ''
                                    ].join(' ').replace(/\s+/g, ' ').trim().toLowerCase();
                                    const pasteTypeInputs = inputs.map(input => ({ input, text: optionText(input) }));
                                    const openTeamList = pasteTypeInputs.find(({ text }) =>
                                      /(^|\b)open team list(\b|$)/i.test(text) && !text.includes('password')
                                    )?.input;
                                    const closedTeamList = pasteTypeInputs.find(({ text }) =>
                                      /(^|\b)closed team list(\b|$)/i.test(text) && !text.includes('password')
                                    )?.input;
                                    if (!openTeamList || !closedTeamList) {
                                      say('No he podido localizar Open Team List y Closed Team List en Paste types.');
                                      return;
                                    }
                                    if (closedTeamList.checked && closedTeamList.type === 'checkbox') closedTeamList.click();
                                    if (!openTeamList.checked) openTeamList.click();
                                    if (!openTeamList.checked || (closedTeamList.type === 'checkbox' && closedTeamList.checked)) {
                                      say('No he podido confirmar la selección de Open Team List. Revísala en Paste types.');
                                      return;
                                    }
                                    const createPastes = Array.from(document.querySelectorAll('button,input[type="submit"],input[type="button"],[role="button"]'))
                                      .find(el => visible(el) &&
                                        (el.innerText || el.value || el.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase() === 'create pastes');
                                    if (!createPastes) {
                                      say('No he podido encontrar el botón Create Pastes.');
                                      return;
                                    }
                                    say('Open Team List activado. Pulsando Create Pastes…');
                                    createPastes.click();
                                    let shareAttempts = 0;
                                    const shareTimer = setInterval(() => {
                                      shareAttempts++;
                                      const candidates = Array.from(document.querySelectorAll('input,textarea,a,[contenteditable="true"]')).filter(visible);
                                      let shareUrl = null;
                                      for (const el of candidates) {
                                        const labels = el.labels ? Array.from(el.labels).map(label => label.innerText || label.textContent || '').join(' ') : '';
                                        const nearby = [el.id, el.name, el.getAttribute('placeholder'), el.getAttribute('aria-label'), el.getAttribute('title'), labels,
                                          el.closest('div')?.innerText || '', el.parentElement?.innerText || ''].join(' ');
                                        if (!/share\s*link/i.test(nearby)) continue;
                                        const raw = el.value || el.href || el.innerText || el.textContent || '';
                                        const match = raw.match(/https?:\/\/[^\s"'<>]+/i);
                                        if (match) { shareUrl = match[0]; break; }
                                      }
                                      if (!shareUrl) {
                                        const shareLabel = Array.from(document.querySelectorAll('label,span,div,p')).find(el =>
                                          visible(el) && (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase() === 'share link');
                                        const container = shareLabel?.parentElement;
                                        const field = container?.querySelector('input,textarea,a');
                                        const raw = field?.value || field?.href || field?.innerText || field?.textContent || '';
                                        const match = raw.match(/https?:\/\/[^\s"'<>]+/i);
                                        if (match) shareUrl = match[0];
                                      }
                                      if (shareUrl && /^https?:\/\//i.test(shareUrl)) {
                                        clearInterval(shareTimer);
                                        if (bridge) bridge.generated(shareUrl);
                                        return;
                                      }
                                      if (shareAttempts >= 80) {
                                        clearInterval(shareTimer);
                                        say('VRPastes creó el paste, pero no he podido leer la URL de Share Link.');
                                      }
                                    }, 500);
                                  }, 500);
                                })();
                            """.trimIndent()
                            view.evaluateJavascript(script, null)
                        }
                    }
                    loadUrl("https://www.vrpastes.com/")
                }
            }
        )
    }
}

@Composable
private fun PokemonTypeBadge(type: String, uniformSize: Boolean = false) {
    val parsed = parsePokemonType(type)
    val color = when (parsed) {
        PokemonType.NORMAL -> Color(0xFF9A9A78)
        PokemonType.FIRE -> Color(0xFFE66B3D)
        PokemonType.WATER -> Color(0xFF6390F0)
        PokemonType.ELECTRIC -> Color(0xFFF2C94C)
        PokemonType.GRASS -> Color(0xFF7AC74C)
        PokemonType.ICE -> Color(0xFF96D9D6)
        PokemonType.FIGHTING -> Color(0xFFC22E28)
        PokemonType.POISON -> Color(0xFFA33EA1)
        PokemonType.GROUND -> Color(0xFFE2BF65)
        PokemonType.FLYING -> Color(0xFFA98FF3)
        PokemonType.PSYCHIC -> Color(0xFFF95587)
        PokemonType.BUG -> Color(0xFFA6B91A)
        PokemonType.ROCK -> Color(0xFFB6A136)
        PokemonType.GHOST -> Color(0xFF735797)
        PokemonType.DRAGON -> Color(0xFF5060E1)
        PokemonType.DARK -> Color(0xFF705746)
        PokemonType.STEEL -> Color(0xFFB7B7CE)
        PokemonType.FAIRY -> Color(0xFFD685AD)
        null -> Color(0xFF777777)
    }
    val label = parsed?.displayNameEs ?: type.replaceFirstChar { it.uppercase() }
    Surface(color = color, contentColor = Color.White, shape = RoundedCornerShape(50)) {
        if (uniformSize) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(56.dp).height(24.dp).padding(horizontal = 2.dp)
            ) {
                Text(
                    label,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1
                )
            }
        } else {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
@Composable
private fun MoveCategoryIcon(category: String) {
    val normalized = category.lowercase()
    val physical = normalized.contains("physical") || normalized.contains("fis")
    val special = normalized.contains("special") || normalized.contains("esp")
    val tile = when {
        physical -> Color(0xFFE45A35)
        special -> Color(0xFF547DAA)
        else -> Color(0xFFAAA69A)
    }
    val description = when {
        physical -> "Movimiento físico"
        special -> "Movimiento especial"
        else -> "Movimiento de estado"
    }

    Canvas(Modifier.size(width = 38.dp, height = 30.dp)) {
        drawRoundRect(
            color = tile,
            cornerRadius = CornerRadius(size.height * 0.12f),
        )
        val white = Color.White
        val cx = size.width / 2f
        val cy = size.height / 2f
        if (physical) {
            // Estallido dentado usado por la categoría física en los juegos.
            val path = Path()
            val outer = size.height * 0.39f
            val inner = size.height * 0.23f
            for (i in 0 until 24) {
                val angle = -Math.PI / 2.0 + i * Math.PI / 12.0
                val radius = if (i % 2 == 0) outer else inner
                val x = cx + kotlin.math.cos(angle).toFloat() * radius
                val y = cy + kotlin.math.sin(angle).toFloat() * radius
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, white)
        } else if (special) {
            // Diana de anillos concéntricos.
            val radius = size.height * 0.34f
            drawCircle(white, radius = radius, center = Offset(cx, cy), style = Stroke(width = size.height * 0.075f))
            drawCircle(white, radius = radius * 0.62f, center = Offset(cx, cy), style = Stroke(width = size.height * 0.07f))
            drawCircle(white, radius = radius * 0.20f, center = Offset(cx, cy))
        } else {
            // Media luna: disco blanco con el recorte desplazado hacia la derecha.
            val radius = size.height * 0.34f
            drawCircle(white, radius = radius, center = Offset(cx - radius * 0.08f, cy))
            drawCircle(tile, radius = radius * 0.88f, center = Offset(cx + radius * 0.43f, cy - radius * 0.08f))
        }
    }
}

private fun parsePokemonType(value: String): PokemonType? = when (
    value.uppercase().replace("É", "E").replace("Á", "A").replace("Í", "I").replace("Í", "I")
) {
    "NORMAL" -> PokemonType.NORMAL
    "FUEGO", "FIRE" -> PokemonType.FIRE
    "AGUA", "WATER" -> PokemonType.WATER
    "ELECTRICO", "ELECTRIC" -> PokemonType.ELECTRIC
    "PLANTA", "GRASS" -> PokemonType.GRASS
    "HIELO", "ICE" -> PokemonType.ICE
    "LUCHA", "FIGHTING" -> PokemonType.FIGHTING
    "VENENO", "POISON" -> PokemonType.POISON
    "TIERRA", "GROUND" -> PokemonType.GROUND
    "VOLADOR", "FLYING" -> PokemonType.FLYING
    "PSIQUICO", "PSYCHIC" -> PokemonType.PSYCHIC
    "BICHO", "BUG" -> PokemonType.BUG
    "ROCA", "ROCK" -> PokemonType.ROCK
    "FANTASMA", "GHOST" -> PokemonType.GHOST
    "DRAGON" -> PokemonType.DRAGON
    "SINIESTRO", "DARK" -> PokemonType.DARK
    "ACERO", "STEEL" -> PokemonType.STEEL
    "HADA", "FAIRY" -> PokemonType.FAIRY
    else -> null
}

private fun formTypes(form: PokemonFormEntity): Set<PokemonType> {
    val aliases = mapOf(
        "NORMAL" to PokemonType.NORMAL,
        "FUEGO" to PokemonType.FIRE, "FIRE" to PokemonType.FIRE,
        "AGUA" to PokemonType.WATER, "WATER" to PokemonType.WATER,
        "ELECTRICO" to PokemonType.ELECTRIC, "ELECTRIC" to PokemonType.ELECTRIC,
        "PLANTA" to PokemonType.GRASS, "GRASS" to PokemonType.GRASS,
        "HIELO" to PokemonType.ICE, "ICE" to PokemonType.ICE,
        "LUCHA" to PokemonType.FIGHTING, "FIGHTING" to PokemonType.FIGHTING,
        "VENENO" to PokemonType.POISON, "POISON" to PokemonType.POISON,
        "TIERRA" to PokemonType.GROUND, "GROUND" to PokemonType.GROUND,
        "VOLADOR" to PokemonType.FLYING, "FLYING" to PokemonType.FLYING,
        "PSIQUICO" to PokemonType.PSYCHIC, "PSYCHIC" to PokemonType.PSYCHIC,
        "BICHO" to PokemonType.BUG, "BUG" to PokemonType.BUG,
        "ROCA" to PokemonType.ROCK, "ROCK" to PokemonType.ROCK,
        "FANTASMA" to PokemonType.GHOST, "GHOST" to PokemonType.GHOST,
        "DRAGON" to PokemonType.DRAGON,
        "SINIESTRO" to PokemonType.DARK, "DARK" to PokemonType.DARK,
        "ACERO" to PokemonType.STEEL, "STEEL" to PokemonType.STEEL,
        "HADA" to PokemonType.FAIRY, "FAIRY" to PokemonType.FAIRY
    )
    return listOfNotNull(form.primaryType, form.secondaryType).mapNotNull { value ->
        aliases[value.uppercase().replace("É", "E").replace("Á", "A")]
    }.toSet()
}