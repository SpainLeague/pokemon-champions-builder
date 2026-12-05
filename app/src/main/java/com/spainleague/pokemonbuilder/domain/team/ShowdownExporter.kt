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
    val isMega: Boolean = false
)

object ShowdownExporter {
    fun export(team: List<ShowdownPokemonSet>): String =
        team.filter { it.speciesEnglishName.isNotBlank() }
            .take(6)
            .joinToString("\n\n") { set -> format(set) }

    private fun showdownSpeciesName(set: ShowdownPokemonSet): String {
        val raw = set.speciesEnglishName.trim()
        if (!set.isMega) return raw
        // Showdown identifica las megaevoluciones con el sufijo -Mega.
        val base = raw
            .replace(Regex("^Mega\\s+", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+Mega$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("-Mega$", RegexOption.IGNORE_CASE), "")
        return "${base}-Mega"
    }

    private fun format(set: ShowdownPokemonSet): String = buildString {
        val species = showdownSpeciesName(set)
        val displayName = set.nickname
            ?.takeIf { it.isNotBlank() }
            ?.let { "$it ($species)" }
            ?: species

        append(displayName)
        set.itemEnglishName?.takeIf { it.isNotBlank() }?.let { append(" @ ").append(it) }
        append("\nAbility: ").append(set.abilityEnglishName)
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
