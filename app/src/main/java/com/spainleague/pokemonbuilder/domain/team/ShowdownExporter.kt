package com.spainleague.pokemonbuilder.domain.team

data class ShowdownPokemonSet(
    val speciesEnglishName: String,
    val nickname: String? = null,
    val itemEnglishName: String? = null,
    val abilityEnglishName: String,
    val natureEnglishName: String? = null,
    val hpEv: Int = 0,
    val attackEv: Int = 0,
    val defenseEv: Int = 0,
    val specialAttackEv: Int = 0,
    val specialDefenseEv: Int = 0,
    val speedEv: Int = 0,
    val movesEnglish: List<String>,
    val isMega: Boolean = false,
    val formId: String? = null,
    val baseAbilityEnglishName: String? = null
)

object ShowdownExporter {
    fun export(team: List<ShowdownPokemonSet>): String =
        team.filter { it.speciesEnglishName.isNotBlank() }
            .take(6)
            .joinToString("\n\n") { set -> format(set) }

    private fun showdownSpeciesName(set: ShowdownPokemonSet): String {
        // El ID estable del catálogo evita depender de etiquetas traducidas o nombres descriptivos.
        val id = set.formId?.trim()?.lowercase().orEmpty()
        if (id.isNotEmpty()) {
            if (set.isMega) {
                // Las variantes X/Y/Z forman parte del identificador y no deben perderse.
                val xyz = Regex("^(.+)-mega-([xyz])$").matchEntire(id)
                if (xyz != null) {
                    return "${toShowdownSpecies(xyz.groupValues[1])}-Mega-${xyz.groupValues[2].uppercase()}"
                }
                val base = id.removeSuffix("-mega")
                return "${toShowdownSpecies(base)}-Mega"
            }

            val knownAliases = mapOf(
                "tauros-paldea" to "Tauros-Paldea-Combat",
                "tauros-paldea-fire" to "Tauros-Paldea-Blaze",
                "tauros-paldea-water" to "Tauros-Paldea-Aqua",
                "rotom-fan" to "Rotom-Fan",
                "rotom-frost" to "Rotom-Frost",
                "rotom-heat" to "Rotom-Heat",
                "rotom-mow" to "Rotom-Mow",
                "rotom-wash" to "Rotom-Wash",
                "floette-eternal" to "Floette-Eternal",
                "meowstic-f" to "Meowstic-F",
                "indeedee-f" to "Indeedee-F",
                "basculegion-f" to "Basculegion-F"
            )
            knownAliases[id]?.let { return it }

            // Los IDs de formas del catálogo siguen el formato de Showdown:
            // raichu-alola, arcanine-hisui, lycanroc-dusk, tatsugiri-droopy, etc.
            if (id.contains('-')) return toShowdownSpecies(id)
        }

        val raw = set.speciesEnglishName.trim()
        if (!set.isMega) return raw
        val normalized = raw.replace(Regex("^Mega\\s+", RegexOption.IGNORE_CASE), "")
        val xyz = Regex("^(.+?)\\s+([XYZ])$", RegexOption.IGNORE_CASE).matchEntire(normalized)
        return if (xyz != null) "${xyz.groupValues[1]}-Mega-${xyz.groupValues[2].uppercase()}"
        else "${normalized.replace(Regex("\\s+Mega$", RegexOption.IGNORE_CASE), "")}-Mega"
    }

    private fun toShowdownSpecies(id: String): String =
        id.split('-').joinToString("-") { part ->
            when (part) {
                "x", "y", "z", "f" -> part.uppercase()
                else -> part.replaceFirstChar { it.uppercase() }
            }
        }

    private fun format(set: ShowdownPokemonSet): String = buildString {
        val species = showdownSpeciesName(set)
        val displayName = set.nickname
            ?.takeIf { it.isNotBlank() }
            ?.let { "$it ($species)" }
            ?: species

        append(displayName)
        set.itemEnglishName?.takeIf { it.isNotBlank() }?.let { append(" @ ").append(it) }
        val exportAbility = if (set.isMega) set.baseAbilityEnglishName?.takeIf { it.isNotBlank() } ?: set.abilityEnglishName else set.abilityEnglishName
        append("\nAbility: ").append(exportAbility)
        append("\nLevel: 50")

        val evs = listOf(
            "HP" to set.hpEv,
            "Atk" to set.attackEv,
            "Def" to set.defenseEv,
            "SpA" to set.specialAttackEv,
            "SpD" to set.specialDefenseEv,
            "Spe" to set.speedEv
        ).filter { it.second > 0 }
        if (evs.isNotEmpty()) {
            append("\nEVs: ")
            append(evs.joinToString(" / ") { (stat, value) -> "$value $stat" })
        }

        set.natureEnglishName?.takeIf { it.isNotBlank() }?.let { append("\n").append(it).append(" Nature") }
        set.movesEnglish.filter { it.isNotBlank() }.take(4).forEach { move ->
            append("\n- ").append(move)
        }
    }
}
