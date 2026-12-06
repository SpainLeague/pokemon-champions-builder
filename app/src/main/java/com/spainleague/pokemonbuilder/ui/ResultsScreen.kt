package com.spainleague.pokemonbuilder.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import java.text.Normalizer

private data class TournamentPlayer(val position:Int,val name:String,val record:String,val paste:String,val team:List<String>,val itemNames:List<String>)
private data class UsageMember(val name:String,val item:String="",val ability:String="",val nature:String="",val moves:List<String> = emptyList())
private data class UsageTeam(val name:String,val members:List<UsageMember>,val trackNatures:Boolean=true)
private data class UsageRank(val name:String,val teams:Int,val sample:Int)
private data class AnnualStanding(val position:Int,val name:String,val points:Int,val finishes:IntArray)
private data class MutableAnnualStanding(val name:String,var points:Int,val finishes:IntArray = IntArray(4))
private fun resultSlug(value:String)=Normalizer.normalize(value,Normalizer.Form.NFD).replace("\\p{Mn}+".toRegex(),"").lowercase().replace("[^a-z0-9]+".toRegex(),"-").trim('-')

@Composable
fun ResultsScreen(padding:PaddingValues) {
 val context= LocalContext.current
 var selectedYear by remember { mutableStateOf<Int?>(null) }
 var selectedTournament by remember { mutableStateOf<String?>(null) }
 var selectedTournamentTab by remember(selectedTournament) { mutableIntStateOf(0) }
 BackHandler(enabled = selectedTournament != null || selectedYear != null) {
  if (selectedTournament != null) selectedTournament = null else selectedYear = null
 }
 val raw=remember { context.assets.open("results-2026.json").bufferedReader(Charsets.UTF_8).use { it.readText() } }
 val data=remember { JSONObject(raw) }
 val sprites=remember { data.optJSONObject("sprites") ?: JSONObject() }
 fun readUsageTeams(assetName:String):List<UsageTeam> = runCatching {
  val stats=JSONObject(context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use { it.readText() })
  val source=stats.getJSONArray("teams")
  (0 until source.length()).map { i ->
   val team=source.getJSONObject(i); val members=team.getJSONArray("members")
   UsageTeam(team.optString("name","Equipo ${i+1}"),(0 until members.length()).map { m ->
    val member=members.getJSONObject(m); val moves=member.optJSONArray("moves")
    UsageMember(member.optString("name"),member.optString("item"),member.optString("ability"),member.optString("nature"),if(moves==null) emptyList() else (0 until moves.length()).map { moves.getString(it) })
   },team.optBoolean("trackNatures",true))
  }
 }.getOrDefault(emptyList())
 val detailedUsageByTournament=remember {
  mapOf(
   "offmeta-0-mc" to readUsageTeams("usage-stats-offmeta.json"),
   "reg-mc" to readUsageTeams("usage-stats-reg-mc.json"),
   "i-reg-mb" to readUsageTeams("usage-stats-i-reg-mb.json"),
   "ii-reg-mb" to readUsageTeams("usage-stats-ii-reg-mb.json"),
   "aniversario-oscar" to readUsageTeams("usage-stats-aniversario-oscar.json"),
   "reg-ma" to readUsageTeams("usage-stats-reg-ma.json")
  )
 }
 fun readPlayers(key:String)=run {
  val a=data.getJSONArray(key)
  (0 until a.length()).map { i ->
   val p=a.getJSONObject(i); val t=p.getJSONArray("team"); val itemArray=p.optJSONArray("items")
   TournamentPlayer(p.getInt("position"),p.getString("name"),p.getString("record"),p.getString("paste"),
    (0 until t.length()).map { t.getString(it) },if(itemArray==null) emptyList() else (0 until itemArray.length()).map { itemIndex -> itemArray.getString(itemIndex) })
  }
 }
 val players=remember { readPlayers("participants") }
 val regMcPlayers=remember { readPlayers("regMcParticipants") }
 val iiRegMbPlayers=remember { readPlayers("iiRegMbParticipants") }
 val anniversaryOscarPlayers=remember { readPlayers("anniversaryOscarParticipants") }
 val iRegMbPlayers=remember { readPlayers("iRegMbParticipants") }
 val regMaPlayers=remember { readPlayers("regMaParticipants") }
 val annualStandings=remember(players,regMcPlayers,iiRegMbPlayers,anniversaryOscarPlayers,iRegMbPlayers,regMaPlayers) {
  val totals=linkedMapOf<String,MutableAnnualStanding>()
  listOf(players,regMcPlayers,iiRegMbPlayers,anniversaryOscarPlayers,iRegMbPlayers,regMaPlayers).forEach { tournament ->
   tournament.forEach { player ->
    if(player.position in 1..8) {
     val key=Normalizer.normalize(player.name,Normalizer.Form.NFD).replace("\\p{Mn}+".toRegex(),"").lowercase().trim()
     val standing=totals.getOrPut(key) { MutableAnnualStanding(player.name,0) }
     when(player.position) {
      1 -> { standing.points += 12; standing.finishes[0]++ }
      2 -> { standing.points += 8; standing.finishes[1]++ }
      3,4 -> { standing.points += 5; standing.finishes[2]++ }
      5,6,7,8 -> { standing.points += 2; standing.finishes[3]++ }
     }
    }
   }
  }
  val sorted=totals.values.sortedWith(
   compareByDescending<MutableAnnualStanding>{it.points}
    .thenByDescending{it.finishes[0]}
    .thenByDescending{it.finishes[1]}
    .thenByDescending{it.finishes[2]}
    .thenByDescending{it.finishes[3]}
    .thenBy{it.name.lowercase()}
  )
  var lastPosition=0
  sorted.mapIndexed { index, standing ->
   val previous=sorted.getOrNull(index-1)
   val tied=previous!=null &&
    standing.points==previous.points &&
    standing.finishes.contentEquals(previous.finishes)
   val position=if(tied) lastPosition else index+1
   lastPosition=position
   AnnualStanding(position,standing.name,standing.points,standing.finishes.copyOf())
  }
 }
 Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp,vertical=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
  Row(verticalAlignment=Alignment.CenterVertically) {
   if(selectedYear!=null) TextButton(onClick={selectedTournament=null;selectedYear=null}) { Text("‹ Años") }
   else if(selectedTournament!=null) TextButton(onClick={selectedTournament=null}) { Text("‹ Torneos") }
   Text("Resultados",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onBackground)
  }
  when {
   selectedYear==null -> {
    Text("Consulta las clasificaciones de cada temporada.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    Card(Modifier.fillMaxWidth().clickable { selectedYear=2026 }) {
     Box(Modifier.fillMaxWidth()) {
      Icon(Icons.Filled.CalendarMonth,contentDescription=null,
       modifier=Modifier.align(Alignment.CenterEnd).padding(end=18.dp).size(104.dp).rotate(-9f).alpha(0.13f),
       tint=MaterialTheme.colorScheme.primary)
      Icon(Icons.Filled.CalendarMonth,contentDescription=null,
       modifier=Modifier.align(Alignment.CenterEnd).padding(end=34.dp).size(82.dp).rotate(8f).alpha(0.07f),
       tint=MaterialTheme.colorScheme.tertiary)
      Row(Modifier.padding(20.dp),verticalAlignment=Alignment.CenterVertically) {
       Text("2026",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold)
       Spacer(Modifier.weight(1f)); Text("Ver torneos  ›",color=MaterialTheme.colorScheme.primary)
      }
     }
    }
   }
   selectedTournament==null -> {
    LazyColumn(
     Modifier.weight(1f).fillMaxWidth(),
     verticalArrangement=Arrangement.spacedBy(12.dp),
     contentPadding=PaddingValues(bottom=20.dp)
    ) {
     item {
      Text("Temporada $selectedYear",style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.onBackground)
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="annual-general" },
       colors=CardDefaults.cardColors(containerColor=Color(0xFF9B7625),contentColor=Color(0xFFFFF4D1))) {
       Row(Modifier.fillMaxWidth().padding(20.dp),verticalAlignment=Alignment.CenterVertically) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,tint=Color(0xFFFFE6A0),modifier=Modifier.size(34.dp))
        Spacer(Modifier.width(14.dp))
        Text("Clasificación General $selectedYear",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,color=Color(0xFFFFF4D1))
       }
      }
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="reg-md" }) {
       Box(Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,
         modifier=Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 14.dp).size(112.dp).rotate(-8f).alpha(0.11f),
         tint=MaterialTheme.colorScheme.tertiary)
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("🏆  REG. MD",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("Primer Torneo Regulación MD",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Consultar torneo  ›",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold)
        }
       }
      }
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="offmeta-0-mc" }) {
       Box(Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,
         modifier=Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 14.dp).size(112.dp).rotate(-8f).alpha(0.11f),
         tint=MaterialTheme.colorScheme.tertiary)
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("🏆  OFFMETA 0% MC",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("Clasificación final · 17 participantes",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Ver clasificación  ›",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold)
        }
       }
      }
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="reg-mc" }) {
       Box(Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,
         modifier=Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 14.dp).size(112.dp).rotate(-8f).alpha(0.11f),
         tint=MaterialTheme.colorScheme.tertiary)
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("🏆  REG. MC",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("Clasificación final · 8 participantes",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Ver clasificación  ›",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold)
        }
       }
      }
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="ii-reg-mb" }) {
       Box(Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,
         modifier=Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 14.dp).size(112.dp).rotate(-8f).alpha(0.11f),
         tint=MaterialTheme.colorScheme.tertiary)
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("🏆  II REG. MB",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("Clasificación final · ${iiRegMbPlayers.size} participantes",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Ver clasificación  ›",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold)
        }
       }
      }
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="aniversario-oscar" }) {
       Box(Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,
         modifier=Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 14.dp).size(112.dp).rotate(-8f).alpha(0.11f),
         tint=MaterialTheme.colorScheme.tertiary)
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("🏆  ANIVERSARIO ÓSCAR",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("Clasificación final · 13 participantes",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Ver clasificación  ›",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold)
        }
       }
      }
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="i-reg-mb" }) {
       Box(Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,
         modifier=Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 14.dp).size(112.dp).rotate(-8f).alpha(0.11f),
         tint=MaterialTheme.colorScheme.tertiary)
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("🏆  I REG. MB",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("Clasificación final · 8 participantes",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Ver clasificación  ›",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold)
        }
       }
      }
     }
     item {
      Card(Modifier.fillMaxWidth().clickable { selectedTournament="reg-ma" }) {
       Box(Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.EmojiEvents,contentDescription=null,
         modifier=Modifier.align(Alignment.TopEnd).offset(x = (-18).dp, y = 14.dp).size(112.dp).rotate(-8f).alpha(0.11f),
         tint=MaterialTheme.colorScheme.tertiary)
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("🏆  REG. MA",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("Clasificación final · 8 participantes",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Ver clasificación  ›",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold)
        }
       }
      }
     }
    }
   }
   else -> {
    val tournamentPlayers=when(selectedTournament) { "reg-mc" -> regMcPlayers; "ii-reg-mb" -> iiRegMbPlayers; "aniversario-oscar" -> anniversaryOscarPlayers; "i-reg-mb" -> iRegMbPlayers; "reg-ma" -> regMaPlayers; else -> players }
    val tournamentTitle=when(selectedTournament) { "reg-mc" -> "REG. MC"; "ii-reg-mb" -> "II REG. MB"; "aniversario-oscar" -> "Aniversario Óscar"; "i-reg-mb" -> "I REG. MB"; "reg-ma" -> "REG. MA"; else -> "Offmeta 0% MC" }
    if(selectedTournament!="annual-general") {
     TabRow(selectedTabIndex=selectedTournamentTab) {
      Tab(selected=selectedTournamentTab==0,onClick={selectedTournamentTab=0},text={Text("Resultados")})
      Tab(selected=selectedTournamentTab==1,onClick={selectedTournamentTab=1},text={Text("Estadísticas de uso")})
     }
    }
    if(selectedTournament=="annual-general") {
     AnnualStandingsScreen(annualStandings)
    } else if(selectedTournament=="reg-md") {
     if(selectedTournamentTab==0) {
      Text("Reg. MD · Clasificación",style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.onBackground)
      Card(Modifier.fillMaxWidth()) {
       Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Primer Torneo Regulación MD",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        Text("La clasificación y los resultados se mostrarán aquí cuando estén disponibles.",color=MaterialTheme.colorScheme.onSurfaceVariant)
       }
      }
     } else {
      TournamentUsageScreen(emptyList())
     }
    } else if(selectedTournamentTab==1) {
     TournamentUsageScreen(tournamentPlayers, selectedTournament?.let { detailedUsageByTournament[it] }.orEmpty())
    } else {
     Text("$tournamentTitle · Clasificación final",style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.onBackground)
     LazyColumn(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(9.dp),contentPadding=PaddingValues(bottom=20.dp)) {
      item {
       Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
        tournamentPlayers.take(2).forEach { PlayerCard(it,true,sprites) }
        Text("Resto de la clasificación",style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(top=8.dp))
       }
      }
      items(tournamentPlayers.drop(2),key={it.position}) { PlayerCard(it,false,sprites) }
     }
    }
   }
  }
 }
}

@Composable
private fun AnnualStandingsScreen(standings:List<AnnualStanding>) {
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Text("Clasificación General 2026",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onBackground)
  Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
   Text("POS.",Modifier.width(54.dp),style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant,fontWeight=FontWeight.Bold)
   Text("JUGADOR",Modifier.weight(1f),style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant,fontWeight=FontWeight.Bold)
   Text("PUNTOS",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant,fontWeight=FontWeight.Bold)
  }
  LazyColumn(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(7.dp),contentPadding=PaddingValues(bottom=20.dp)) {
   items(standings,key={it.name}) { standing ->
    Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
     Row(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically) {
      Text("${standing.position}.",Modifier.width(54.dp),fontWeight=FontWeight.Bold,color=when(standing.position){1->Color(0xFFC49A35);2->MaterialTheme.colorScheme.secondary;3->Color(0xFFB87948);else->MaterialTheme.colorScheme.onSurfaceVariant})
      Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
       Text(standing.name,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onSurface)
       Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        listOf("🥇" to standing.finishes[0],"🥈" to standing.finishes[1],"🥉" to standing.finishes[2],"🎖️" to standing.finishes[3]).forEach { (medal,count) ->
         Text("$medal $count",Modifier.weight(1f),style=MaterialTheme.typography.labelSmall,
          color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=TextAlign.Center,maxLines=1)
        }
       }
      }
      Text(standing.points.toString(),fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.primary)
     }
    }
   }
  }
 }
}

@Composable
private fun PlayerCard(player:TournamentPlayer,finalist:Boolean,sprites:JSONObject) {
 val context=LocalContext.current
 val accent=when(player.position){1->MaterialTheme.colorScheme.tertiary;2->MaterialTheme.colorScheme.secondary;else->MaterialTheme.colorScheme.outline}
 Card(Modifier.fillMaxWidth().then(if(player.paste.isNotBlank()) Modifier.clickable { context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(player.paste))) } else Modifier),
  shape=RoundedCornerShape(15.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
  Column(Modifier.padding(if(finalist)15.dp else 11.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
   Row(verticalAlignment=Alignment.CenterVertically) {
    Text(when(player.position){1->"1.º 🏆";2->"2.º 🥈";else->player.position.toString()+"."},color=accent,fontWeight=FontWeight.ExtraBold,style=if(finalist)MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium)
    Spacer(Modifier.width(9.dp))
    Text(player.name,Modifier.weight(1f),fontWeight=FontWeight.Bold,style=if(finalist)MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium)
    Surface(shape=RoundedCornerShape(20.dp),color=MaterialTheme.colorScheme.surface) {
     Text(player.record,Modifier.padding(horizontal=10.dp,vertical=5.dp),fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
    }
   }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
    player.team.forEachIndexed { index,pokemon ->
     Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
      RemoteSprite(
       urls = remember(pokemon, sprites) {
         val resultUrl = sprites.optString(pokemon).takeIf { it.startsWith("http") }
         (listOfNotNull(resultUrl) + SpriteUrlResolver.pokemonUrls(context, pokemon)).distinct()
        },
       contentDescription = pokemon,
       modifier = Modifier.size(if(finalist)53.dp else 45.dp)
      )
      val item=player.itemNames.getOrNull(index).orEmpty()
      if(item.isNotBlank()) {
       RemoteSprite(
        urls = remember(item) { SpriteUrlResolver.itemUrls(context, item) },
        contentDescription = item,
        modifier = Modifier.size(20.dp)
       )
      } else Spacer(Modifier.height(20.dp))
     }
    }
   }
   if(player.paste.isNotBlank()) Text("Toca para abrir el equipo en VRPaste ↗",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
  }
 }
}



private data class UsagePokemonRow(val name:String,val usage:Int)
private data class UsageDistributionRow(val name:String,val count:Int)

@Composable
private fun TournamentUsageScreen(players:List<TournamentPlayer>, detailedTeams:List<UsageTeam> = emptyList()) {
 val context=LocalContext.current
 val teams=remember(players,detailedTeams) {
  if(detailedTeams.isNotEmpty()) detailedTeams else players.map { p ->
   UsageTeam(p.name,p.team.mapIndexed { i,n -> UsageMember(n,p.itemNames.getOrNull(i).orEmpty()) })
  }
 }
 val pool=remember {
  runCatching { JSONObject(context.assets.open("usage-stats-pool.json").bufferedReader(Charsets.UTF_8).use { it.readText() }) }
   .getOrElse { JSONObject() }
 }
 val aliases=remember(pool) { pool.optJSONObject("aliases") ?: JSONObject() }
 val poolSprites=remember(pool) { pool.optJSONObject("sprites") ?: JSONObject() }
 fun canonical(name:String):String {
  val withoutMaleMarker=name.replace(Regex("\\s*\\(M\\)$",RegexOption.IGNORE_CASE),"").trim()
  return aliases.optString(withoutMaleMarker,withoutMaleMarker)
 }
 val totalPokemon=teams.sumOf { it.members.size }
 val pokemonRows=remember(teams,aliases) {
  teams.flatMap { team -> team.members.map { canonical(it.name) } }.distinct().map { name ->
   val count=teams.count { team -> team.members.any { canonical(it.name)==name } }
   UsagePokemonRow(name,count)
  }
 }
 var search by remember(teams) { mutableStateOf("") }
 var filter by remember(teams) { mutableStateOf("Todas las formas") }
 var sort by remember(teams) { mutableStateOf("Mayor uso") }
 var selectedPokemon by remember(teams) { mutableStateOf<String?>(null) }
 var filterExpanded by remember { mutableStateOf(false) }
 var sortExpanded by remember { mutableStateOf(false) }
 BackHandler(enabled=selectedPokemon!=null) { selectedPokemon=null }

 if(teams.isEmpty()) {
  Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
   Text("Todavía no hay equipos registrados para calcular estadísticas.",Modifier.padding(18.dp),color=MaterialTheme.colorScheme.onSurface)
  }
  return
 }

 val selected=selectedPokemon
 if(selected!=null) {
  val members=teams.flatMap { team -> team.members.filter { canonical(it.name)==selected } }
  val usage=teams.count { team -> team.members.any { canonical(it.name)==selected } }
  val spriteUrl=poolSprites.optString(selected).takeIf { it.startsWith("http") }
  LazyColumn(
   Modifier.fillMaxSize(),
   verticalArrangement=Arrangement.spacedBy(12.dp),
   contentPadding=PaddingValues(bottom=20.dp)
  ) {
   item {
    Row(verticalAlignment=Alignment.CenterVertically) {
     TextButton(onClick={selectedPokemon=null},contentPadding=PaddingValues(horizontal=0.dp,vertical=4.dp)) {
      Text("← Volver a estadísticas",color=MaterialTheme.colorScheme.primary)
     }
    }
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
     RemoteSprite(
      urls=remember(selected,spriteUrl) {
       (listOfNotNull(spriteUrl)+SpriteUrlResolver.pokemonUrls(context,selected)).distinct()
      },
      contentDescription=selected,
      modifier=Modifier.size(88.dp)
     )
     Text(selected,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
    }
    Surface(shape=RoundedCornerShape(50),color=MaterialTheme.colorScheme.secondaryContainer) {
     Text("${formatUsagePercent(usage,teams.size)} de uso",Modifier.padding(horizontal=12.dp,vertical=7.dp),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSecondaryContainer)
    }
   }
   item { UsageDetailSection("Movimientos",members,"moves") }
   item { UsageDetailSection("Objetos",members,"item",context) }
   item { UsageDetailSection("Habilidades",members,"ability") }
   if(teams.all { it.trackNatures }) item { UsageDetailSection("Naturalezas",members,"nature") }
   item { UsageCompanionsSection(teams,selected,usage,aliases,poolSprites,context,onSelect={ selectedPokemon=it }) }
  }
  return
 }

 val query=search.trim()
 val visible=pokemonRows.filter { row ->
  row.name.contains(query,true) &&
   (filter=="Todas las formas" ||
    (filter=="Solo Megas" && row.name.startsWith("Mega ")) ||
    (filter=="Solo formas base" && !row.name.startsWith("Mega ")))
 }.let { rows ->
  if(sort=="Nombre") rows.sortedBy { it.name.lowercase(java.util.Locale("es","ES")) }
  else rows.sortedWith(compareByDescending<UsagePokemonRow>{it.usage}.thenBy{it.name})
 }
 val allMembers=teams.flatMap { it.members }
 val unknownNature=if(teams.all { it.trackNatures }) allMembers.count { it.nature.isBlank() } else 0
 val unknownItem=allMembers.count { it.item.isBlank() }
 val unknownAbility=allMembers.count { it.ability.isBlank() }
 val unknownMoves=allMembers.count { it.moves.size < 4 }
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text("Pokémon participantes",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
  Text("Selecciona un Pokémon para consultar sus estadísticas individuales.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
  OutlinedTextField(
   value=search,onValueChange={search=it},modifier=Modifier.fillMaxWidth(),
   singleLine=true,placeholder={Text("Buscar Pokémon…")},
   colors=OutlinedTextFieldDefaults.colors(
    focusedTextColor=MaterialTheme.colorScheme.onSurface,unfocusedTextColor=MaterialTheme.colorScheme.onSurface,
    focusedBorderColor=MaterialTheme.colorScheme.primary,unfocusedBorderColor=MaterialTheme.colorScheme.outline,
    cursorColor=MaterialTheme.colorScheme.primary,focusedPlaceholderColor=MaterialTheme.colorScheme.onSurfaceVariant,unfocusedPlaceholderColor=MaterialTheme.colorScheme.onSurfaceVariant
   )
  )
  Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
   Box(Modifier.weight(1f)) {
    OutlinedButton(onClick={filterExpanded=true},modifier=Modifier.fillMaxWidth()) { Text(filter,maxLines=1) }
    DropdownMenu(expanded=filterExpanded,onDismissRequest={filterExpanded=false}) {
     listOf("Todas las formas","Solo Megas","Solo formas base").forEach { value ->
      DropdownMenuItem(text={Text(value)},onClick={filter=value;filterExpanded=false})
     }
    }
   }
   Box(Modifier.weight(1f)) {
    OutlinedButton(onClick={sortExpanded=true},modifier=Modifier.fillMaxWidth()) { Text(sort,maxLines=1) }
    DropdownMenu(expanded=sortExpanded,onDismissRequest={sortExpanded=false}) {
     listOf("Mayor uso","Nombre").forEach { value ->
      DropdownMenuItem(text={Text(value)},onClick={sort=value;sortExpanded=false})
     }
    }
   }
  }
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=10.dp)) {
   if(visible.isEmpty()) {
    item {
     Box(Modifier.fillMaxWidth().padding(24.dp),contentAlignment=Alignment.Center) {
      Text("No hay Pokémon que coincidan con la búsqueda.",color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=TextAlign.Center)
     }
    }
   }
   items(visible,key={it.name}) { row ->
    Card(
     Modifier.fillMaxWidth().clickable { selectedPokemon=row.name },
     shape=RoundedCornerShape(16.dp),
     colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)
    ) {
     Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
      val sprite=poolSprites.optString(row.name).takeIf { it.startsWith("http") }
      RemoteSprite(
       urls=remember(row.name,sprite) {
        (listOfNotNull(sprite)+SpriteUrlResolver.pokemonUrls(context,row.name)).distinct()
       },
       contentDescription=row.name,
       modifier=Modifier.size(42.dp)
      )
      Text(row.name,Modifier.weight(1f),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface,maxLines=2)
      Surface(shape=RoundedCornerShape(50),color=MaterialTheme.colorScheme.secondaryContainer) {
       Text(formatUsagePercent(row.usage,teams.size),Modifier.padding(horizontal=10.dp,vertical=5.dp),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSecondaryContainer)
      }
     }
    }
   }
   item {
    val pendingNatureText=if(teams.all { it.trackNatures }) ", ${unknownNature} naturalezas" else ""
  Text(
     "Datos de ${teams.size} equipos. Pendientes de confirmar: ${unknownItem} objetos, ${unknownAbility} habilidades${pendingNatureText} y ${unknownMoves} listas de movimientos.",
     style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(top=10.dp)
    )
   }
  }
 }
}

private fun formatUsagePercent(count:Int,total:Int):String {
 val value=if(total==0) 0.0 else count*100.0/total
 return String.format(java.util.Locale("es","ES"),"%.1f%%",value)
}

@Composable
private fun UsageDetailSection(title:String,members:List<UsageMember>,key:String,context:android.content.Context?=null) {
 val isMoves=key=="moves"
 val known=members.filter { member ->
  if(isMoves) member.moves.any { it.isNotBlank() }
  else when(key) {
   "item" -> member.item.isNotBlank()
   "ability" -> member.ability.isNotBlank()
   "nature" -> member.nature.isNotBlank()
   else -> false
  }
 }
 val counts=linkedMapOf<String,Int>()
 known.forEach { member ->
  val values=if(isMoves) member.moves.filter { it.isNotBlank() }.distinct()
   else listOf(when(key){"item"->member.item;"ability"->member.ability;else->member.nature}.trim()).filter { it.isNotBlank() }
  values.forEach { value -> counts[value]=(counts[value]?:0)+1 }
 }
 Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
  Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
   Text(title,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
   Text("muestra ${known.size}/${members.size}",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   if(counts.isEmpty()) {
    Text(if(members.isEmpty()) "Sin datos registrados todavía" else "Pendiente de comunicar",color=MaterialTheme.colorScheme.onSurfaceVariant)
   } else {
    counts.entries.sortedWith(compareByDescending<Map.Entry<String,Int>>{it.value}.thenBy{it.key}).forEach { entry ->
     Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
      if(key=="item" && context!=null) {
       RemoteSprite(urls=remember(entry.key){SpriteUrlResolver.itemUrls(context,entry.key)},contentDescription=entry.key,modifier=Modifier.size(30.dp))
      }
      Column(Modifier.weight(1f)) {
       if(key=="nature") {
        Text(natureDisplay(entry.key),color=MaterialTheme.colorScheme.onSurface)
       } else Text(entry.key,color=MaterialTheme.colorScheme.onSurface)
       Text("${entry.value}/${known.size} Pokémon",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Text(formatUsagePercent(entry.value,known.size),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
     }
    }
   }
  }
 }
}

private fun natureDisplay(name:String):String {
 val changes=mapOf(
  "Lonely" to ("Atk" to "Def"),"Brave" to ("Atk" to "Spe"),"Adamant" to ("Atk" to "SpA"),"Naughty" to ("Atk" to "SpD"),
  "Bold" to ("Def" to "Atk"),"Relaxed" to ("Def" to "Spe"),"Impish" to ("Def" to "SpA"),"Lax" to ("Def" to "SpD"),
  "Timid" to ("Spe" to "Atk"),"Hasty" to ("Spe" to "Def"),"Jolly" to ("Spe" to "SpA"),"Naive" to ("Spe" to "SpD"),
  "Modest" to ("SpA" to "Atk"),"Mild" to ("SpA" to "Def"),"Quiet" to ("SpA" to "Spe"),"Rash" to ("SpA" to "SpD"),
  "Calm" to ("SpD" to "Atk"),"Gentle" to ("SpD" to "Def"),"Sassy" to ("SpD" to "Spe"),"Careful" to ("SpD" to "SpA")
 )
 return changes[name]?.let { "$name (+${it.first}, -${it.second})" } ?: name
}

@Composable
private fun UsageCompanionsSection(
 teams:List<UsageTeam>,requested:String,usage:Int,aliases:JSONObject,sprites:JSONObject,context:android.content.Context,onSelect:(String)->Unit
) {
 val counts=linkedMapOf<String,Int>()
 teams.forEach { team ->
  val names=team.members.map { member ->
   val withoutMaleMarker=member.name.replace(Regex("\\s*\\(M\\)$",RegexOption.IGNORE_CASE),"").trim()
   aliases.optString(withoutMaleMarker,withoutMaleMarker)
  }
  if(names.contains(requested)) names.distinct().filter { it!=requested }.forEach { name -> counts[name]=(counts[name]?:0)+1 }
 }
 Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
  Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
   Text("Acompañantes",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
   if(counts.isEmpty()) Text("No hay acompañantes registrados todavía.",color=MaterialTheme.colorScheme.onSurfaceVariant)
   counts.entries.sortedWith(compareByDescending<Map.Entry<String,Int>>{it.value}.thenBy{it.key}).forEach { entry ->
    Row(Modifier.fillMaxWidth().clickable { onSelect(entry.key) },verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     val sprite=sprites.optString(entry.key).takeIf { it.startsWith("http") }
     RemoteSprite(
      urls=remember(entry.key,sprite){(listOfNotNull(sprite)+SpriteUrlResolver.pokemonUrls(context,entry.key)).distinct()},
      contentDescription=entry.key,modifier=Modifier.size(32.dp)
     )
     Text(entry.key,Modifier.weight(1f),color=MaterialTheme.colorScheme.onSurface)
     Text(formatUsagePercent(entry.value,usage),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
    }
   }
  }
 }
}
