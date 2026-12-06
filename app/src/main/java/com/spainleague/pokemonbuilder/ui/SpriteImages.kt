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

    /**
     * Showdown uses the base species name for gendered variants and puts the
     * Mega suffix after the species (e.g. blastoise-mega.png), not before it.
     * Keep the old prefix form as a final compatibility fallback.
     */
    internal fun pokemonSpriteSlugCandidates(pokemonName: String): List<String> {
        val cleanName = pokemonName.replace(Regex("\\s*\\([MF]\\)$", RegexOption.IGNORE_CASE), "").trim()
        val normalizedName = cleanName.removePrefix("Mega ").removePrefix("mega ")
        if (!cleanName.startsWith("Mega ", ignoreCase = true)) {
            // Showdown's dex uses "kommoo.png" rather than "kommo-o.png".
            val baseSlug = slug(cleanName)
            return listOf(if (baseSlug == "kommo-o") "kommoo" else baseSlug)
        }
        val zVariant = normalizedName.endsWith(" Z", ignoreCase = true)
        val base = if (zVariant) normalizedName.dropLast(2).trim() else normalizedName
        val baseSlug = slug(base)
        val megaSlug = if (zVariant) "${baseSlug}-mega-z" else "${baseSlug}-mega"
        return listOf(megaSlug, slug(cleanName))
            .plus(if (zVariant) listOf("${baseSlug}-z-mega") else emptyList())
            .distinct()
    }

    /** Resolve a result-card display name through the same curated sprite manifest. */
    fun pokemonUrls(context: Context, pokemonName: String): List<String> {
        val sprites = manifest(context).optJSONObject("pokemon") ?: JSONObject()
        val cleanName = pokemonName.replace(Regex("\\s*\\([MF]\\)$", RegexOption.IGNORE_CASE), "").trim()
        val wanted = normalize(cleanName)
        val mapped = sprites.keys().asSequence()
            .firstOrNull { normalize(it) == wanted }
            ?.let { sprites.optString(it).takeIf(String::isNotBlank) }
        val fallbacks = pokemonSpriteSlugCandidates(cleanName).map {
            "https://play.pokemonshowdown.com/sprites/dex/$it.png"
        }
        return (listOfNotNull(mapped) + fallbacks).distinct()
    }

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
    /** PokeAPI and PokéSprite use display-name slugs; the catalog uses compact Showdown IDs. */
    internal fun itemSpriteSlug(itemId: String, englishName: String): String = when (normalize(itemId)) {
        "kingsrock" -> "kings-rock"
        "leek" -> "stick"
        "latiasite", "latiasita" -> "latiasite"
        "latiosite", "latiosita" -> "latiosite"
        else -> slug(englishName).ifBlank { slug(itemId) }
    }

    private fun isMegaStone(itemId: String, itemSlug: String): Boolean =
        normalize(itemId) != "eviolite" && itemSlug.contains("ite")

    fun itemUrls(context: Context, itemName: String): List<String> {
        val root = manifest(context)
        val stones = root.optJSONObject("megaStones") ?: JSONObject()
        val regularItems = root.optJSONObject("items") ?: JSONObject()
        val itemSlug = itemSpriteSlug(itemName, itemName)
        val wantedItem = normalize(itemName)
        val mappedKey = (stones.keys().asSequence() + regularItems.keys().asSequence())
            .firstOrNull { normalize(it) == wantedItem }
        val mapped = mappedKey?.let { stones.optString(it, "").takeIf(String::isNotBlank)
            ?: regularItems.optString(it, "").takeIf(String::isNotBlank) }
            ?: stones.optString(itemSlug, "").takeIf(String::isNotBlank)
            ?: regularItems.optString(itemSlug, "").takeIf(String::isNotBlank)
        val mega = isMegaStone(itemName, itemSlug)
        val pokeApi = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/" + itemSlug + ".png"
        val pokeSpritePath = if (mega) "mega-stone" else "hold-item"
        val pokeSprite = "https://raw.githubusercontent.com/msikma/pokesprite/master/items/" + pokeSpritePath + "/" + itemSlug + ".png"
        val showdown = "https://play.pokemonshowdown.com/sprites/itemicons/" + normalize(itemName) + ".png"
        return listOfNotNull(if (mega) mapped else null, pokeApi, mapped, pokeSprite, showdown).distinct()
    }

    fun itemUrls(context: Context, item: PokemonItemEntity): List<String> {
        val root = manifest(context)
        val regularItems = root.optJSONObject("items") ?: JSONObject()
        val stones = root.optJSONObject("megaStones") ?: JSONObject()
        val keys = listOf(item.itemId, item.nameEn, item.nameEs).filter(String::isNotBlank)
        val mapped = keys.firstNotNullOfOrNull { key ->
            val canonical = slug(key)
            stones.optString(canonical, "").takeIf(String::isNotBlank)
                ?: regularItems.optString(canonical, "").takeIf(String::isNotBlank)
        }
        val itemSlug = itemSpriteSlug(item.itemId, item.nameEn.ifBlank { item.nameEs })
        val mega = isMegaStone(item.itemId, itemSlug)
        val pokeApi = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/" + itemSlug + ".png"
        val pokeSpritePath = if (mega) "mega-stone" else "hold-item"
        val pokeSprite = "https://raw.githubusercontent.com/msikma/pokesprite/master/items/" + pokeSpritePath + "/" + itemSlug + ".png"
        val showdown = "https://play.pokemonshowdown.com/sprites/itemicons/" + normalize(item.itemId) + ".png"
        return listOfNotNull(if (mega) mapped else null, pokeApi, mapped, pokeSprite, showdown).distinct()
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
