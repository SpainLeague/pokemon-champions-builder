package com.spainleague.pokemonbuilder.domain.defense

data class DefensiveProfile(
    val formId: String,
    val displayName: String,
    val types: Set<PokemonType>,
    val abilityId: String? = null
)

data class IncomingMove(
    val type: PokemonType,
    val category: DamageCategory = DamageCategory.PHYSICAL,
    val isContact: Boolean = false,
    val isSound: Boolean = false,
    val isBullet: Boolean = false,
    val isPowder: Boolean = false,
    val isWeatherDamage: Boolean = false,
    val targetAtFullHp: Boolean = false
)

data class DefensiveMatchup(
    val profile: DefensiveProfile,
    val multiplier: Double,
    val isImmune: Boolean
)

data class TeamTypeSummary(
    val attackType: PokemonType,
    val weakTo: List<String>,
    val resist: List<String>,
    val immune: List<String>
)

object DefensiveAnalysis {
    fun multiplier(profile: DefensiveProfile, move: IncomingMove): Double {
        val ability = DefensiveAbilityCatalog.effectFor(profile.abilityId)
        if (move.type in ability.immuneTo) return 0.0
        if (move.isSound && ability.soundMoveImmunity) return 0.0
        if (move.isBullet && ability.bulletMoveImmunity) return 0.0
        if (move.isPowder && ability.powderMoveImmunity) return 0.0
        if (move.isWeatherDamage && ability.weatherDamageImmunity) return 0.0

        var result = TypeChart.multiplier(move.type, profile.types)
        if (result == 0.0) return 0.0

        result *= ability.typeDamageMultipliers[move.type] ?: 1.0
        if (ability.wonderGuard && result <= 1.0) return 0.0
        if (result > 1.0) result *= ability.superEffectiveDamageMultiplier

        when (move.category) {
            DamageCategory.PHYSICAL -> result *= ability.physicalDamageMultiplier
            DamageCategory.SPECIAL -> result *= ability.specialDamageMultiplier
            DamageCategory.STATUS -> return 0.0
        }
        if (move.isContact) result *= ability.contactDamageMultiplier
        if (move.isSound) result *= ability.soundDamageMultiplier

        // Multiscale and Shadow Shield depend on current HP, so they are applied
        // only when the caller explicitly supplies that battle-state condition.
        if (move.targetAtFullHp && profile.abilityId in setOf("multiscale", "shadow-shield")) {
            result *= 0.5
        }
        return result
    }

    fun analyzeTeam(team: List<DefensiveProfile>): List<TeamTypeSummary> =
        PokemonType.entries.map { attackType ->
            val matchups = team.map { profile ->
                profile.displayName to multiplier(profile, IncomingMove(attackType))
            }
            TeamTypeSummary(
                attackType = attackType,
                weakTo = matchups.filter { it.second > 1.0 }.map { it.first },
                resist = matchups.filter { it.second in 0.0..0.5 }.map { it.first },
                immune = matchups.filter { it.second == 0.0 }.map { it.first }
            )
        }
}
