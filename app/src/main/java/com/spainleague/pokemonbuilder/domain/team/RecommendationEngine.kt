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
        limit: Int = 3
    ): List<TeamRecommendation> {
        val existingIds = currentTeam.map { it.formId }.toSet()
        val baseline = DefensiveAnalysis.analyzeTeam(currentTeam)

        return candidates
            .filterNot { it.profile.formId in existingIds }
            .map { candidate ->
                val after = DefensiveAnalysis.analyzeTeam(currentTeam + candidate.profile)
                val reasons = mutableListOf<String>()
                var score = 0

                baseline.forEachIndexed { index, before ->
                    val afterRow = after[index]
                    val reducedWeaknesses = before.weakTo.size - afterRow.weakTo.size
                    if (reducedWeaknesses > 0) {
                        score += reducedWeaknesses * 4
                        reasons += "Ayuda frente a ataques de tipo ${before.attackType.displayNameEs}"
                    }
                }

                val uncoveredTypes = candidate.learnableMoveTypes
                    .filter { moveType ->
                        currentTeam.none { moveType in it.types }
                    }
                if (uncoveredTypes.isNotEmpty()) {
                    score += uncoveredTypes.size
                    reasons += "Aporta cobertura ofensiva de ${uncoveredTypes.joinToString { it.displayNameEs }}"
                }

                val newImmunities = after.sumOf { row ->
                    row.immune.size
                } - baseline.sumOf { row ->
                    row.immune.size
                }
                if (newImmunities > 0) {
                    score += newImmunities * 2
                    reasons += "Añade inmunidades útiles al equipo"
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
