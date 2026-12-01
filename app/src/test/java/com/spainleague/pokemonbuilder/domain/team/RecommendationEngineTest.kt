package com.spainleague.pokemonbuilder.domain.team

import com.spainleague.pokemonbuilder.domain.defense.DefensiveProfile
import com.spainleague.pokemonbuilder.domain.defense.PokemonType
import org.junit.Assert.assertEquals
import org.junit.Test

class RecommendationEngineTest {
    @Test
    fun evaluatesDefensiveAbilityOptionsWhenRankingCandidates() {
        val currentTeam = listOf(
            DefensiveProfile(
                formId = "water-member",
                displayName = "Water member",
                types = setOf(PokemonType.WATER)
            )
        )
        val candidate = RecommendationCandidate(
            profile = DefensiveProfile(
                formId = "normal-member",
                displayName = "Normal member",
                types = setOf(PokemonType.NORMAL)
            ),
            availableAbilityIds = listOf("lightning-rod")
        )

        val recommendation = RecommendationEngine.rankCandidates(
            currentTeam = currentTeam,
            candidates = listOf(candidate)
        ).single()

        assertEquals("lightning-rod", recommendation.candidate.profile.abilityId)
        assertEquals(6, recommendation.score)
    }

    @Test
    fun rewardsLearnableMoveTypesNotAlreadyCoveredBySelectedMoves() {
        val candidate = RecommendationCandidate(
            profile = DefensiveProfile(
                formId = "candidate",
                displayName = "Candidate",
                types = setOf(PokemonType.NORMAL)
            ),
            learnableMoveTypes = setOf(PokemonType.FIRE, PokemonType.GROUND)
        )

        val recommendation = RecommendationEngine.rankCandidates(
            currentTeam = emptyList(),
            candidates = listOf(candidate),
            currentCoverageMoveTypes = setOf(PokemonType.FIRE)
        ).single()

        assertEquals(1, recommendation.score)
        assertEquals(
            listOf("Aporta cobertura ofensiva de Tierra"),
            recommendation.reasons
        )
    }
    @Test
    fun ranksReplacementsThatReduceTeamWeaknesses() {
        val fireMember = DefensiveProfile(
            formId = "fire-member",
            displayName = "Fire member",
            types = setOf(PokemonType.FIRE)
        )
        val waterCandidate = RecommendationCandidate(
            profile = DefensiveProfile(
                formId = "water-candidate",
                displayName = "Water candidate",
                types = setOf(PokemonType.WATER)
            )
        )

        val recommendation = RecommendationEngine.rankReplacements(
            currentTeam = listOf(fireMember),
            candidates = listOf(waterCandidate)
        ).single()

        assertEquals("fire-member", recommendation.replaced.formId)
        assertEquals("water-candidate", recommendation.candidate.profile.formId)
        org.junit.Assert.assertTrue(recommendation.score > 0)
        org.junit.Assert.assertTrue(recommendation.reasons.any { it.contains("Reduce las debilidades") })
    }
}

