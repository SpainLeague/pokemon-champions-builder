package com.spainleague.pokemonbuilder.domain.team

import java.text.Normalizer
import java.util.Locale

data class PokemonNature(
    val id: String,
    val nameEn: String,
    val nameEs: String,
    val increasedStat: String?,
    val decreasedStat: String?
)

object NatureCatalog {
    val all: List<PokemonNature> = listOf(
        PokemonNature("hardy", "Hardy", "Fuerte", null, null),
        PokemonNature("lonely", "Lonely", "Huraña", "atk", "def"),
        PokemonNature("brave", "Brave", "Audaz", "atk", "spe"),
        PokemonNature("adamant", "Adamant", "Firme", "atk", "spa"),
        PokemonNature("naughty", "Naughty", "Pícara", "atk", "spd"),
        PokemonNature("bold", "Bold", "Osada", "def", "atk"),
        PokemonNature("docile", "Docile", "Dócil", null, null),
        PokemonNature("relaxed", "Relaxed", "Plácida", "def", "spe"),
        PokemonNature("impish", "Impish", "Agitada", "def", "spa"),
        PokemonNature("lax", "Lax", "Floja", "def", "spd"),
        PokemonNature("timid", "Timid", "Miedosa", "spe", "atk"),
        PokemonNature("hasty", "Hasty", "Activa", "spe", "def"),
        PokemonNature("serious", "Serious", "Seria", null, null),
        PokemonNature("jolly", "Jolly", "Alegre", "spe", "spa"),
        PokemonNature("naive", "Naive", "Ingenua", "spe", "spd"),
        PokemonNature("modest", "Modest", "Modesta", "spa", "atk"),
        PokemonNature("mild", "Mild", "Afable", "spa", "def"),
        PokemonNature("quiet", "Quiet", "Mansa", "spa", "spe"),
        PokemonNature("bashful", "Bashful", "Tímida", null, null),
        PokemonNature("rash", "Rash", "Alocada", "spa", "spd"),
        PokemonNature("calm", "Calm", "Serena", "spd", "atk"),
        PokemonNature("gentle", "Gentle", "Amable", "spd", "def"),
        PokemonNature("sassy", "Sassy", "Grosera", "spd", "spe"),
        PokemonNature("careful", "Careful", "Cauta", "spd", "spa"),
        PokemonNature("quirky", "Quirky", "Rara", null, null)
    )

    fun find(id: String?): PokemonNature? =
        id?.let { value -> all.firstOrNull { it.id.equals(value, ignoreCase = true) } }

    fun search(query: String): List<PokemonNature> {
        val normalized = normalize(query)
        if (normalized.isBlank()) return all
        return all.filter { nature ->
            normalize(nature.id).contains(normalized) ||
                normalize(nature.nameEn).contains(normalized) ||
                normalize(nature.nameEs).contains(normalized)
        }
    }

    fun statLabel(stat: String, languageMode: String): String {
        val labels = if (languageMode == "en") {
            mapOf("atk" to "Atk", "def" to "Def", "spa" to "SpA", "spd" to "SpD", "spe" to "Spe")
        } else {
            mapOf("atk" to "Atq", "def" to "Def", "spa" to "At.Esp", "spd" to "Def.Esp", "spe" to "Vel")
        }
        return labels[stat] ?: stat
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .trim()
}
