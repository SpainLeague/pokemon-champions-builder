package com.spainleague.pokemonbuilder.domain.team

import com.spainleague.pokemonbuilder.domain.regulation.RegulationId
import com.spainleague.pokemonbuilder.domain.regulation.RegulationPolicy

data class TeamMemberSelection(
    val formId: String,
    val heldItemId: String? = null
)

enum class TeamIssueCode {
    TOO_MANY_POKEMON,
    DUPLICATE_HELD_ITEM,
    FORM_NOT_AVAILABLE
}

data class TeamLegalityIssue(
    val code: TeamIssueCode,
    val affectedFormIds: List<String>,
    val detail: String
)

object TeamLegalityValidator {
    fun validate(
        team: List<TeamMemberSelection>,
        regulation: RegulationId,
        introductionByFormId: Map<String, RegulationId>
    ): List<TeamLegalityIssue> {
        val issues = mutableListOf<TeamLegalityIssue>()

        if (team.size > 6) {
            issues += TeamLegalityIssue(
                code = TeamIssueCode.TOO_MANY_POKEMON,
                affectedFormIds = team.map { it.formId },
                detail = "Un equipo no puede superar los seis Pokémon."
            )
        }

        team.mapNotNull { member -> member.heldItemId?.let { it to member.formId } }
            .groupBy({ it.first }, { it.second })
            .filterValues { it.size > 1 }
            .forEach { (itemId, forms) ->
                issues += TeamLegalityIssue(
                    code = TeamIssueCode.DUPLICATE_HELD_ITEM,
                    affectedFormIds = forms,
                    detail = "El objeto $itemId está repetido."
                )
            }

        team.filter { member ->
            val introducedIn = introductionByFormId[member.formId]
            introducedIn == null || !RegulationPolicy.isAvailable(introducedIn, regulation)
        }.forEach { member ->
            issues += TeamLegalityIssue(
                code = TeamIssueCode.FORM_NOT_AVAILABLE,
                affectedFormIds = listOf(member.formId),
                detail = "La forma ${member.formId} no está disponible en ${regulation.label}."
            )
        }

        return issues
    }
}
