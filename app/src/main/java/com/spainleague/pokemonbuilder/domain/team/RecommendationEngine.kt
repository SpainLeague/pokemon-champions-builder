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

data class TeamReplacementRecommendation(
    val replaced: DefensiveProfile,
    val candidate: RecommendationCandidate,
    val score: Int,
    val reasons: List<String>
)

object RecommendationEngine {
    fun rankReplacements(
        currentTeam: List<DefensiveProfile>,
        candidates: List<RecommendationCandidate>,
        currentCoverageMoveTypesByMember: Map<String, Set<PokemonType>> = emptyMap(),
        limit: Int = 3
    ): List<TeamReplacementRecommendation> {
        if (currentTeam.isEmpty()) return emptyList()
        val baseline = DefensiveAnalysis.analyzeTeam(currentTeam)
        val baselineScore = teamCoverageScore(baseline)
        val existingIds = currentTeam.map { it.formId }.toSet()

        return candidates
            .filterNot { it.profile.formId in existingIds }
            .flatMap { candidate ->
                val abilityVariants = (
                    candidate.availableAbilityIds.map { abilityId ->
                        candidate.profile.copy(abilityId = abilityId)
                    } + candidate.profile
                ).distinctBy { it.abilityId }

                currentTeam.mapNotNull { replaced ->
                    val remainingTeam = currentTeam.filterNot { it.formId == replaced.formId }
                    val remainingCoverage = currentCoverageMoveTypesByMember
                        .filterKeys { it != replaced.formId }
                        .values.flatten().toSet()
                    val removedCoverage = currentCoverageMoveTypesByMember[replaced.formId].orEmpty()
                    val evaluations = abilityVariants.map { profile ->
                        val after = DefensiveAnalysis.analyzeTeam(remainingTeam + profile)
                        val reasons = mutableListOf<String>()
                        var score = teamCoverageScore(after) - baselineScore

                        baseline.zip(after).forEach { (before, next) ->
                            val weaknessDelta = before.weakTo.size - next.weakTo.size
                            if (weaknessDelta > 0) {
                                reasons += "Reduce las debilidades a ${before.attackType.displayNameEs} (${before.weakTo.size} → ${next.weakTo.size})"
                            } else if (weaknessDelta < 0) {
                                reasons += "Aumenta las debilidades a ${before.attackType.displayNameEs} (${before.weakTo.size} → ${next.weakTo.size})"
                            }
                            val resistanceDelta = next.resist.size - before.resist.size
                            if (resistanceDelta > 0) {
                                reasons += "Añade resistencia a ${before.attackType.displayNameEs}"
                            } else if (resistanceDelta < 0) {
                                reasons += "Pierde resistencia a ${before.attackType.displayNameEs}"
                            }
                            val immunityDelta = next.immune.size - before.immune.size
                            if (immunityDelta > 0) {
                                reasons += "Añade inmunidad a ${before.attackType.displayNameEs}"
                            } else if (immunityDelta < 0) {
                                reasons += "Pierde inmunidad a ${before.attackType.displayNameEs}"
                            }
                        }

                        val gainedCoverage = candidate.learnableMoveTypes - remainingCoverage
                        val lostCoverage = removedCoverage - (remainingCoverage + candidate.learnableMoveTypes)
                        if (gainedCoverage.isNotEmpty()) {
                            score += gainedCoverage.size
                            reasons += "Aporta cobertura ofensiva de ${gainedCoverage.joinToString { it.displayNameEs }}"
                        }
                        if (lostCoverage.isNotEmpty()) {
                            score -= lostCoverage.size * 2
                            reasons += "Se pierde cobertura ofensiva de ${lostCoverage.joinToString { it.displayNameEs }}"
                        }
                        TeamReplacementRecommendation(
                            replaced = replaced,
                            candidate = candidate.copy(profile = profile),
                            score = score,
                            reasons = reasons.distinct()
                        )
                    }
                    evaluations.maxWithOrNull(
                        compareBy<TeamReplacementRecommendation> { it.score }
                            .thenBy { it.candidate.profile.abilityId ?: "" }
                    )
                }
            }
            .filter { it.score > 0 }
            .sortedWith(
                compareByDescending<TeamReplacementRecommendation> { it.score }
                    .thenBy { it.candidate.profile.displayName }
                    .thenBy { it.replaced.displayName }
            )
            .distinctBy { it.replaced.formId to it.candidate.profile.formId }
            .take(limit.coerceAtLeast(0))
    }

    private fun teamCoverageScore(
        summary: List<com.spainleague.pokemonbuilder.domain.defense.TeamTypeSummary>
    ): Int = summary.sumOf { matchup ->
        matchup.weakTo.size * -6 + matchup.resist.size * 2 + matchup.immune.size * 3
    }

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
