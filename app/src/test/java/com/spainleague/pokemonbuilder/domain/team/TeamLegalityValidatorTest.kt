package com.spainleague.pokemonbuilder.domain.team

import com.spainleague.pokemonbuilder.domain.regulation.RegulationId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamLegalityValidatorTest {
    @Test
    fun duplicateHeldItemsAreReported() {
        val issues = TeamLegalityValidator.validate(
            team = listOf(
                TeamMemberSelection("pikachu", "focus-sash"),
                TeamMemberSelection("meowscarada", "focus-sash")
            ),
            regulation = RegulationId.MC,
            introductionByFormId = mapOf(
                "pikachu" to RegulationId.MA,
                "meowscarada" to RegulationId.MB
            )
        )
        assertTrue(issues.any { it.code == TeamIssueCode.DUPLICATE_HELD_ITEM })
    }

    @Test
    fun mDIncludesEarlierFormsAndNewForms() {
        val issues = TeamLegalityValidator.validate(
            team = listOf(
                TeamMemberSelection("pikachu", "light-ball"),
                TeamMemberSelection("heatran", "air-balloon")
            ),
            regulation = RegulationId.MD,
            introductionByFormId = mapOf(
                "pikachu" to RegulationId.MA,
                "heatran" to RegulationId.MD
            )
        )
        assertEquals(0, issues.size)
    }

    @Test
    fun teamCannotExceedSixPokemon() {
        val team = (1..7).map { TeamMemberSelection("form-$it") }
        val issues = TeamLegalityValidator.validate(
            team = team,
            regulation = RegulationId.MD,
            introductionByFormId = team.associate { it.formId to RegulationId.MA }
        )
        assertTrue(issues.any { it.code == TeamIssueCode.TOO_MANY_POKEMON })
    }
}
