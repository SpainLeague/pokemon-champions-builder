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
    val isIndirectDamage: Boolean = false,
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
    val immune: List<String>,
    val redirects: List<String>
)

object DefensiveAnalysis {
    fun typeMultiplier(profile: DefensiveProfile, attackType: PokemonType): Double {
        val ability = DefensiveAbilityCatalog.effectFor(profile.abilityId)
        if (attackType in ability.immuneTo) return 0.0
        var result = TypeChart.multiplier(attackType, profile.types)
        if (result == 0.0) return 0.0
        result *= ability.typeDamageMultipliers[attackType] ?: 1.0
        if (ability.wonderGuard && result <= 1.0) return 0.0
        if (result > 1.0) result *= ability.superEffectiveDamageMultiplier
        return result
    }

    fun multiplier(profile: DefensiveProfile, move: IncomingMove): Double {
        val ability = DefensiveAbilityCatalog.effectFor(profile.abilityId)
        if (move.isSound && ability.soundMoveImmunity) return 0.0
        if (move.isBullet && ability.bulletMoveImmunity) return 0.0
        if (move.isPowder && ability.powderMoveImmunity) return 0.0
        if (move.isWeatherDamage && ability.weatherDamageImmunity) return 0.0
        if (move.isIndirectDamage && ability.indirectDamageImmunity) return 0.0

        var result = typeMultiplier(profile, move.type)
        if (result == 0.0) return 0.0

        when (move.category) {
            DamageCategory.PHYSICAL -> result *= ability.physicalDamageMultiplier
            DamageCategory.SPECIAL -> result *= ability.specialDamageMultiplier
            DamageCategory.STATUS -> return 0.0
        }
        if (move.isContact) result *= ability.contactDamageMultiplier
        if (move.isSound) result *= ability.soundDamageMultiplier

        // Full-HP reductions depend on battle state and are only applied when requested.
        if (move.targetAtFullHp) result *= ability.fullHpDamageMultiplier
        return result
    }

    fun analyzeTeam(team: List<DefensiveProfile>): List<TeamTypeSummary> =
        PokemonType.entries.map { attackType ->
            val matchups = team.map { profile ->
                profile.displayName to typeMultiplier(profile, attackType)
            }
            TeamTypeSummary(
                attackType = attackType,
                weakTo = matchups.filter { it.second > 1.0 }.map { it.first },
                // Las inmunidades también cuentan como cobertura defensiva del equipo.
                resist = matchups.filter { it.second <= 0.5 }.map { it.first },
                immune = matchups.filter { it.second == 0.0 }.map { it.first },
                redirects = team.filter { profile ->
                    attackType in DefensiveAbilityCatalog.effectFor(profile.abilityId).redirectsTypes
                }.map { it.displayName }
            )
        }
}
