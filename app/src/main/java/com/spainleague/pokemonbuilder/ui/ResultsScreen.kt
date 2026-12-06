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
private data class UsageTeam(val name:String,val members:List<UsageMember>)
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
   })
  }
 }.getOrDefault(emptyList())
 val detailedUsageByTournament=remember {
  mapOf(
   "offmeta-0-mc" to readUsageTeams("usage-stats-offmeta.json"),
   "reg-mc" to readUsageTeams("usage-stats-reg-mc.json"),
   "i-reg-mb" to readUsageTeams("usage-stats-i-reg-mb.json"),
   "ii-reg-mb" to readUsageTeams("usage-stats-ii-reg-mb.json"),
   "aniversario-oscar" to readUsageTeams("usage-stats-aniversario-oscar.json")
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
        Text("Clasificación final · 4 participantes",color=MaterialTheme.colorScheme.onSurfaceVariant)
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


@Composable
private fun TournamentUsageScreen(players:List<TournamentPlayer>, detailedTeams:List<UsageTeam> = emptyList()) {
 val teams=remember(players,detailedTeams) {
  if(detailedTeams.isNotEmpty()) detailedTeams else players.map { p -> UsageTeam(p.name,p.team.mapIndexed { i,n -> UsageMember(n,p.itemNames.getOrNull(i).orEmpty()) }) }
 }
 var search by remember(teams) { mutableStateOf("") }
 var filter by remember(teams) { mutableStateOf("Todas") }
 var sort by remember(teams) { mutableStateOf("Uso") }
 var selected by remember(teams) { mutableStateOf<String?>(null) }
 if(teams.isEmpty()) {
  Card(Modifier.fillMaxWidth()) { Text("Todavía no hay equipos registrados para calcular estadísticas.",Modifier.padding(18.dp)) }
  return
 }
 val all=remember(teams) { teams.flatMap { it.members } }
 fun rank(selector:(UsageMember)->List<String>):List<UsageRank> {
  val counts=linkedMapOf<String,Int>(); var sample=0
  teams.forEach { team ->
   val values=team.members.flatMap(selector).filter{it.isNotBlank()}.distinct()
   if(values.isNotEmpty()) sample++
   values.forEach { counts[it]=(counts[it]?:0)+1 }
  }
  return counts.map { UsageRank(it.key,it.value,sample) }.sortedWith(compareByDescending<UsageRank>{it.teams}.thenBy{it.name})
 }
 val pokemon=remember(teams) { rank { listOf(it.name) } }
 val itemRanks=remember(teams) { rank { listOf(it.item) } }
 val abilities=remember(teams) { rank { listOf(it.ability) } }
 val natures=remember(teams) { rank { listOf(it.nature) } }
 val moves=remember(teams) { rank { it.moves } }
 val visible=pokemon.filter { it.name.contains(search,true) && (filter=="Todas" || (filter=="Megas" && it.name.startsWith("Mega ")) || (filter=="Base" && !it.name.startsWith("Mega "))) }
  .let { if(sort=="Nombre") it.sortedBy{r->r.name.lowercase()} else it }
 val detail=selected?.let { name -> all.filter { it.name==name } }.orEmpty()
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(9.dp)) {
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   UsageSummaryCard("Equipos",teams.size.toString(),Modifier.weight(1f))
   UsageSummaryCard("Pokémon",(all.size).toString(),Modifier.weight(1f))
  }
  Text("Pokémon participantes",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
  OutlinedTextField(search,{search=it},Modifier.fillMaxWidth(),singleLine=true,label={Text("Buscar Pokémon")})
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   var fOpen by remember { mutableStateOf(false) }
   Box(Modifier.weight(1f)) {
    OutlinedButton(onClick={fOpen=true},modifier=Modifier.fillMaxWidth()) { Text(filter) }
    DropdownMenu(expanded=fOpen,onDismissRequest={fOpen=false}) {
     listOf("Todas","Megas","Base").forEach { v -> DropdownMenuItem(text={Text(v)},onClick={filter=v;fOpen=false}) }
    }
   }
   var sOpen by remember { mutableStateOf(false) }
   Box(Modifier.weight(1f)) {
    OutlinedButton(onClick={sOpen=true},modifier=Modifier.fillMaxWidth()) { Text(sort) }
    DropdownMenu(expanded=sOpen,onDismissRequest={sOpen=false}) {
     listOf("Uso","Nombre").forEach { v -> DropdownMenuItem(text={Text(v)},onClick={sort=v;sOpen=false}) }
    }
   }
  }
  LazyColumn(Modifier.weight(1f,false),verticalArrangement=Arrangement.spacedBy(6.dp)) {
   items(visible,key={it.name}) { row ->
    Card(Modifier.fillMaxWidth().clickable { selected=if(selected==row.name)null else row.name },
     colors=CardDefaults.cardColors(containerColor=if(selected==row.name) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
     Row(Modifier.fillMaxWidth().padding(11.dp),verticalAlignment=Alignment.CenterVertically) {
      Column(Modifier.weight(1f)) {
       Text(row.name,fontWeight=FontWeight.SemiBold)
       Text("${row.teams} equipos",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Text(String.format(java.util.Locale("es","ES"),"%.1f%%",row.teams*100f/teams.size),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
     }
    }
   }
  }
  if(selected!=null) {
   Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
    Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      Text(selected!!,Modifier.weight(1f),fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
      TextButton(onClick={selected=null}) { Text("Cerrar") }
     }
     UsageDistribution("Objetos",detail.map{it.item})
     UsageDistribution("Habilidades",detail.map{it.ability})
     UsageDistribution("Naturalezas",detail.map{it.nature})
     UsageDistribution("Movimientos",detail.flatMap{it.moves})
    }
   }
  }
  Text("Estadísticas de uso generales",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
  LazyColumn(Modifier.weight(1f,false),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   item { UsageRankingSection("Objetos",itemRanks,teams.size) }
   item { UsageRankingSection("Habilidades",abilities,teams.size) }
   item { UsageRankingSection("Naturalezas",natures,teams.size) }
   item { UsageRankingSection("Movimientos",moves,teams.size) }
   item { UsageComboList(teams,2) }
   item { UsageComboList(teams,3) }
  }
  Text(if(detailedTeams.isEmpty()) "Este torneo tiene registrados Pokémon y objetos. Los demás datos se mostrarán cuando estén disponibles en los equipos." else "Datos importados de los equipos compartidos. Los campos que no aparecen en los pastes originales no se contabilizan.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
 }
}

@Composable
private fun UsageDistribution(title:String,values:List<String>) {
 val known=values.filter{it.isNotBlank()}
 val rows=known.groupingBy{it}.eachCount().entries.sortedWith(compareByDescending<Map.Entry<String,Int>>{it.value}.thenBy{it.key})
 Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
  Text("$title · ${known.size}/${values.size}",style=MaterialTheme.typography.labelMedium,fontWeight=FontWeight.Bold)
  if(rows.isEmpty()) Text("Sin datos",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
  rows.forEach { Text("${it.key}: ${it.value} (${String.format(java.util.Locale("es","ES"),"%.1f",it.value*100f/known.size.coerceAtLeast(1))}%)",style=MaterialTheme.typography.bodySmall) }
 }
}

@Composable
private fun UsageComboList(teams:List<UsageTeam>,size:Int) {
 val counts=linkedMapOf<String,Int>()
 teams.forEach { team ->
  val values=team.members.map{it.name}.distinct().sorted()
  fun choose(start:Int,picked:List<String>) {
   if(picked.size==size) { val key=picked.joinToString(" + "); counts[key]=(counts[key]?:0)+1; return }
   for(i in start until values.size) choose(i+1,picked+values[i])
  }
  choose(0,emptyList())
 }
 Card(Modifier.fillMaxWidth()) {
  Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
   Text(if(size==2) "Parejas de Pokémon" else "Tríos de Pokémon",fontWeight=FontWeight.Bold)
   counts.entries.sortedWith(compareByDescending<Map.Entry<String,Int>>{it.value}.thenBy{it.key}).take(10).forEachIndexed { i,e ->
    Text("${i+1}. ${e.key} · ${String.format(java.util.Locale("es","ES"),"%.1f",e.value*100f/teams.size)}% (${e.value}/${teams.size})",style=MaterialTheme.typography.bodySmall)
   }
  }
 }
}

@Composable
private fun UsageSummaryCard(title:String,value:String,modifier:Modifier=Modifier) {
 Card(modifier) {
  Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
   Text(value,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
   Text(title,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
  }
 }
}

@Composable
private fun UsageRankingSection(title:String,rows:List<UsageRank>,totalTeams:Int) {
 Card(Modifier.fillMaxWidth()) {
  Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
   Text(title,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
   rows.forEachIndexed { index,row ->
    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      Text("${index+1}. ${row.name}",Modifier.weight(1f),style=MaterialTheme.typography.bodyMedium,fontWeight=FontWeight.SemiBold)
      Text(String.format(java.util.Locale("es","ES"),"%.1f%% · %d/%d",row.teams*100f/row.sample.coerceAtLeast(1),row.teams,row.sample),style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
     }
     LinearProgressIndicator(progress={row.teams.toFloat()/row.sample.coerceAtLeast(1)},modifier=Modifier.fillMaxWidth().height(6.dp),color=MaterialTheme.colorScheme.primary,trackColor=MaterialTheme.colorScheme.surfaceVariant)
    }
   }
  }
 }
}
