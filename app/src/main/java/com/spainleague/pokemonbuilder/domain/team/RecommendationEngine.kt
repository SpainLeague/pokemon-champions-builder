package com.spainleague.pokemonbuilder.domain.team

import com.spainleague.pokemonbuilder.domain.defense.DefensiveAnalysis
import com.spainleague.pokemonbuilder.domain.defense.DefensiveProfile
import com.spainleague.pokemonbuilder.domain.defense.PokemonType

data class RecommendationCandidate(
    val profile: DefensiveProfile,
    val learnableMoveTypes: Set<PokemonType> = emptySet()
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
                val reasons = mutableListOf<String>()
                var score = 0

                baseline.forEach { before ->
                    val candidateMultiplier = DefensiveAnalysis.typeMultiplier(
                        candidate.profile,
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

                TeamRecommendation(
                    candidate = candidate,
                    score = score,
                    reasons = reasons.distinct().ifEmpty {
                        listOf("Amplía las opciones de tipos y combinaciones del equipo")
                    }
                )
            }
            .sortedWith(compareByDescending<TeamRecommendation> { it.score }
                .thenBy { it.candidate.profile.displayName })
            .take(limit.coerceAtLeast(0))
    }
}
