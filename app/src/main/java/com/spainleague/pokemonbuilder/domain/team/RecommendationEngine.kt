package com.spainleague.pokemonbuilder.domain.team

import com.spainleague.pokemonbuilder.domain.defense.DefensiveAnalysis
import com.spainleague.pokemonbuilder.domain.defense.DefensiveProfile
import com.spainleague.pokemonbuilder.domain.defense.PokemonType

data class RecommendationCandidate(
    val profile: DefensiveProfile,
    val learnableMoveTypes: Set<PokemonType> = emptySet(),
    val availableAbilityIds: List<String> = emptyList()
)

data class TeamRecommendation(
    val candidate: RecommendationCandidate,
    val score: Int,
    val reasons: List<String>
)

object RecommendationEngine {
    fun rankCandidates(
        currentTeam: List<DefensiveProfile>,
        candidates: List<RecommendationCandidate>,
        limit: Int = 3,
        currentCoverageMoveTypes: Set<PokemonType> = emptySet()
    ): List<TeamRecommendation> {
        val existingIds = currentTeam.map { it.formId }.toSet()
        val baseline = DefensiveAnalysis.analyzeTeam(currentTeam)

        return candidates
            .filterNot { it.profile.formId in existingIds }
            .map { candidate ->
                // Evaluate each legal ability option: an ability such as Levitate or
                // Flash Fire can materially change the team's defensive coverage.
                val abilityVariants = (candidate.availableAbilityIds.map { abilityId ->
                    candidate.profile.copy(abilityId = abilityId)
                } + candidate.profile).distinctBy { it.abilityId }

                val evaluations = abilityVariants.map { profile ->
                    val reasons = mutableListOf<String>()
                    var score = 0

                    baseline.forEach { before ->
                        val candidateMultiplier = DefensiveAnalysis.typeMultiplier(
                            profile,
                            before.attackType
                        )
                        if (before.weakTo.isNotEmpty() && candidateMultiplier in 0.0..0.5) {
                            score += before.weakTo.size * 4
                            reasons += "Aporta resistencia frente a ataques de tipo ${before.attackType.displayNameEs}"
                            if (candidateMultiplier == 0.0) {
                                score += 2
                                reasons += "Aporta inmunidad al tipo ${before.attackType.displayNameEs}"
                            }
                        } else if (before.weakTo.isNotEmpty() && candidateMultiplier > 1.0) {
                            score -= before.weakTo.size * 2
                        }
                    }

                    val uncoveredTypes = candidate.learnableMoveTypes
                        .filter { moveType -> moveType !in currentCoverageMoveTypes }
                    if (uncoveredTypes.isNotEmpty()) {
                        score += uncoveredTypes.size
                        reasons += "Aporta cobertura ofensiva de ${uncoveredTypes.joinToString { it.displayNameEs }}"
                    }

                    Triple(profile, score, reasons.distinct())
                }

                val best = evaluations.maxWithOrNull(
                    compareBy<Triple<DefensiveProfile, Int, List<String>>> { it.second }
                        .thenBy { it.first.abilityId ?: "" }
                ) ?: Triple(candidate.profile, 0, emptyList())

                val abilityAwareCandidate = candidate.copy(profile = best.first)
                TeamRecommendation(
                    candidate = abilityAwareCandidate,
                    score = best.second,
                    reasons = best.third.ifEmpty {
                        listOf("Amplía las opciones de tipos y combinaciones del equipo")
                    }
                )
            }
            .sortedWith(
                compareByDescending<TeamRecommendation> { it.score }
                    .thenBy { it.candidate.profile.displayName }
            )
            .take(limit.coerceAtLeast(0))
    }
}
