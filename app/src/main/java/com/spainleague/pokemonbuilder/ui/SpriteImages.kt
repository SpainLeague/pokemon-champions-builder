package com.spainleague.pokemonbuilder.ui

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.spainleague.pokemonbuilder.data.local.PokemonFormEntity
import com.spainleague.pokemonbuilder.data.local.PokemonItemEntity
import org.json.JSONObject
import java.text.Normalizer

/**
 * Resolves artwork using the same sprite sources curated for the tournament site.
 * The catalogue is local; image files are fetched from their source URLs when online.
 */
object SpriteUrlResolver {
    @Volatile private var cachedManifest: JSONObject? = null

    private fun manifest(context: Context): JSONObject {
        cachedManifest?.let { return it }
        return synchronized(this) {
            cachedManifest ?: context.assets.open("sprites/sprite-manifest.json")
                .bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
                .also { cachedManifest = it }
        }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase()
            .replace("[^a-z0-9]+".toRegex(), "")

    private fun slug(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase()
            .replace("[^a-z0-9]+".toRegex(), "-")
            .trim('-')

    fun pokemonUrls(context: Context, form: PokemonFormEntity): List<String> {
        val sprites = manifest(context).optJSONObject("pokemon") ?: JSONObject()
        val keys = buildList {
            add(form.nameEs)
            add(form.nameEn)
            form.formLabelEs?.let(::add)
            add(form.spriteKey)
            add(form.formId)
            if (form.isMega) {
                add("Mega " + form.nameEn.removePrefix("Mega ").removePrefix("mega "))
                add("Mega " + form.nameEs.removePrefix("Mega ").removePrefix("mega "))
            }
        }
        val mapped = keys.firstNotNullOfOrNull { key ->
            val wanted = normalize(key)
            sprites.keys().asSequence().firstOrNull { normalize(it) == wanted }
                ?.let { sprites.optString(it).takeIf(String::isNotBlank) }
        }
        // Stable catalog IDs preserve unusual form ordering such as Mega Absol Z.
        // Building the slug from a translated display name can produce a nonexistent asset.
        val fallbackName = form.spriteKey.ifBlank { form.formId.ifBlank { form.nameEn } }
        val fallback = "https://play.pokemonshowdown.com/sprites/dex/${slug(fallbackName)}.png"
        return listOfNotNull(mapped, fallback).distinct()
    }

    /**
     * Resolves tournament-result item names through the same curated manifest used
     * by the Pokédex and team builder. Results data stores display names rather
     * than catalogue item IDs, so normalize the name to the manifest key.
     */
    fun itemUrls(context: Context, itemName: String): List<String> {
        val root = manifest(context)
        val stones = root.optJSONObject("megaStones") ?: JSONObject()
        val regularItems = root.optJSONObject("items") ?: JSONObject()
        val itemSlug = slug(itemName)
        val mapped = stones.optString(itemSlug, "").takeIf(String::isNotBlank)
            ?: regularItems.optString(itemSlug, "").takeIf(String::isNotBlank)
        val isMegaStone = itemSlug != "eviolite" &&
            (itemSlug.endsWith("ite") || itemSlug.endsWith("inite"))
        return if (isMegaStone) {
            listOfNotNull(
                mapped,
                "https://raw.githubusercontent.com/msikma/pokesprite/master/items/mega-stone/$itemSlug.png",
                "https://play.pokemonshowdown.com/sprites/itemicons/$itemSlug.png"
            ).distinct()
        } else {
            listOfNotNull(
                mapped,
                "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/$itemSlug.png",
                "https://play.pokemonshowdown.com/sprites/itemicons/$itemSlug.png"
            ).distinct()
        }
    }

    fun itemUrls(context: Context, item: PokemonItemEntity): List<String> {
        val root = manifest(context)
        val regularItems = root.optJSONObject("items") ?: JSONObject()
        val stones = root.optJSONObject("megaStones") ?: JSONObject()
        // Mega stones are keyed by their stable catalog ID, not by localized labels.
        // Check the exact ID first, then normalized English/Spanish display names.
        val keys = listOf(item.itemId, item.nameEn, item.nameEs)
            .filter(String::isNotBlank)
        val mapped = keys.firstNotNullOfOrNull { key ->
            val canonical = slug(key)
            stones.optString(canonical, "").takeIf(String::isNotBlank)
                ?: regularItems.optString(key, "").takeIf(String::isNotBlank)
        }
        val itemSlug = slug(item.itemId.ifBlank { item.nameEn.ifBlank { item.nameEs } })
        val isMegaStone = item.itemId != "eviolite" &&
            (item.itemId.endsWith("ite") || item.itemId.endsWith("inite"))
        val urls = if (isMegaStone) {
            listOfNotNull(
                mapped,
                "https://raw.githubusercontent.com/msikma/pokesprite/master/items/mega-stone/$itemSlug.png",
                "https://play.pokemonshowdown.com/sprites/itemicons/$itemSlug.png"
            )
        } else {
            listOfNotNull(
                mapped,
                "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/$itemSlug.png",
                "https://play.pokemonshowdown.com/sprites/itemicons/$itemSlug.png"
            )
        }
        return urls.distinct()
    }
}

@Composable
fun RemoteSprite(
    urls: List<String>,
    contentDescription: String?,
    modifier: Modifier = Modifier.size(52.dp)
) {
    var sourceIndex by remember(urls) { mutableIntStateOf(0) }
    val url = urls.getOrNull(sourceIndex) ?: return
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        onError = {
            if (sourceIndex < urls.lastIndex) sourceIndex += 1
        }
    )
}

@Composable
fun PokemonSprite(form: PokemonFormEntity, modifier: Modifier = Modifier.size(52.dp)) {
    val context = LocalContext.current
    RemoteSprite(
        urls = remember(form.formId, form.spriteKey, form.nameEn) {
            SpriteUrlResolver.pokemonUrls(context, form)
        },
        contentDescription = form.nameEs,
        modifier = modifier
    )
}

@Composable
fun ItemSprite(item: PokemonItemEntity, modifier: Modifier = Modifier.size(28.dp)) {
    val context = LocalContext.current
    RemoteSprite(
        urls = remember(item.itemId, item.nameEn) {
            SpriteUrlResolver.itemUrls(context, item)
        },
        contentDescription = item.nameEs,
        modifier = modifier
    )
}
