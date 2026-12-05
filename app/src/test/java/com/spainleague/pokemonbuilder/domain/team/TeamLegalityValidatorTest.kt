package com.spainleague.pokemonbuilder.domain.team

import com.spainleague.pokemonbuilder.domain.regulation.RegulationId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamLegalityValidatorTest {
    @Test
    fun emptyTeamCannotBeExported() {
        val issues = TeamLegalityValidator.validate(
            team = emptyList(),
            regulation = RegulationId.MD,
            introductionByFormId = emptyMap()
        )
        assertTrue(issues.any { it.code == TeamIssueCode.EMPTY_TEAM })
    }

    @Test
    fun formsSharingNationalDexNumberCannotBeOnSameTeam() {
        val team = listOf(TeamMemberSelection("blastoise"), TeamMemberSelection("blastoise-mega"))
        val issues = TeamLegalityValidator.validate(
            team = team,
            regulation = RegulationId.MD,
            introductionByFormId = mapOf("blastoise" to RegulationId.MA, "blastoise-mega" to RegulationId.MA),
            nationalDexByFormId = mapOf("blastoise" to 9, "blastoise-mega" to 9)
        )
        val duplicate = issues.single { it.code == TeamIssueCode.DUPLICATE_POKEDEX_NUMBER }
        assertEquals(listOf("blastoise", "blastoise-mega"), duplicate.affectedFormIds)
        assertTrue(duplicate.detail.contains("#9"))
    }

    @Test
    fun differentNationalDexNumbersCanShareTeam() {
        val issues = TeamLegalityValidator.validate(
            team = listOf(TeamMemberSelection("blastoise"), TeamMemberSelection("venusaur-mega")),
            regulation = RegulationId.MD,
            introductionByFormId = mapOf("blastoise" to RegulationId.MA, "venusaur-mega" to RegulationId.MA),
            nationalDexByFormId = mapOf("blastoise" to 9, "venusaur-mega" to 3)
        )
        assertTrue(issues.none { it.code == TeamIssueCode.DUPLICATE_POKEDEX_NUMBER })
    }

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
    fun megaFormRequiresItsExactMegaStone() {
        val intro = mapOf("venusaur-mega" to RegulationId.MA)
        val missing = TeamLegalityValidator.validate(
            listOf(TeamMemberSelection("venusaur-mega")), RegulationId.MC, intro
        )
        assertTrue(missing.any { it.code == TeamIssueCode.MEGA_STONE_REQUIRED })

        val wrong = TeamLegalityValidator.validate(
            listOf(TeamMemberSelection("venusaur-mega", "charizarditex")), RegulationId.MC, intro
        )
        assertTrue(wrong.any { it.code == TeamIssueCode.MEGA_STONE_MISMATCH })

        val correct = TeamLegalityValidator.validate(
            listOf(TeamMemberSelection("venusaur-mega", "venusaurite")), RegulationId.MC, intro
        )
        assertTrue(correct.none {
            it.code == TeamIssueCode.MEGA_STONE_REQUIRED || it.code == TeamIssueCode.MEGA_STONE_MISMATCH
        })
    }

    @Test
    fun selectedAbilityAndMovesMustBelongToTheForm() {
        val issues = TeamLegalityValidator.validate(
            team = listOf(
                TeamMemberSelection(
                    formId = "pikachu",
                    heldItemId = "light-ball",
                    abilityId = "invalid-ability",
                    moveIds = listOf("thunderbolt", "not-a-move")
                )
            ),
            regulation = RegulationId.MD,
            introductionByFormId = mapOf("pikachu" to RegulationId.MA),
            abilityIdsByForm = mapOf("pikachu" to setOf("static")),
            moveIdsByForm = mapOf("pikachu" to setOf("thunderbolt"))
        )
        assertTrue(issues.any { it.code == TeamIssueCode.INVALID_ABILITY })
        assertTrue(issues.any { it.code == TeamIssueCode.INVALID_MOVE })
    }

    @Test
    fun missingAbilityAndRepeatedMovesAreReported() {
        val issues = TeamLegalityValidator.validate(
            team = listOf(
                TeamMemberSelection("pikachu", abilityId = null, moveIds = listOf("thunderbolt", "thunderbolt"))
            ),
            regulation = RegulationId.MD,
            introductionByFormId = mapOf("pikachu" to RegulationId.MA),
            abilityIdsByForm = mapOf("pikachu" to setOf("static", "lightning-rod")),
            moveIdsByForm = mapOf("pikachu" to setOf("thunderbolt"))
        )
        assertTrue(issues.any { it.code == TeamIssueCode.MISSING_ABILITY })
        assertTrue(issues.any { it.code == TeamIssueCode.DUPLICATE_MOVE })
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
