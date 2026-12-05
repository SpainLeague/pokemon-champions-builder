package com.spainleague.pokemonbuilder.domain.team

import com.spainleague.pokemonbuilder.domain.regulation.RegulationId
import com.spainleague.pokemonbuilder.domain.regulation.RegulationPolicy

data class TeamMemberSelection(
    val formId: String,
    val heldItemId: String? = null,
    val abilityId: String? = null,
    val moveIds: List<String> = emptyList()
)

enum class TeamIssueCode {
    EMPTY_TEAM,
    TOO_MANY_POKEMON,
    DUPLICATE_HELD_ITEM,
    DUPLICATE_POKEDEX_NUMBER,
    FORM_NOT_AVAILABLE,
    MEGA_STONE_REQUIRED,
    MEGA_STONE_MISMATCH,
    MISSING_ABILITY,
    INVALID_ABILITY,
    INVALID_MOVE,
    DUPLICATE_MOVE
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
        introductionByFormId: Map<String, RegulationId>,
        abilityIdsByForm: Map<String, Set<String>> = emptyMap(),
        moveIdsByForm: Map<String, Set<String>> = emptyMap(),
        nationalDexByFormId: Map<String, Int> = emptyMap()
    ): List<TeamLegalityIssue> {
        val issues = mutableListOf<TeamLegalityIssue>()

        if (team.isEmpty()) {
            issues += TeamLegalityIssue(
                code = TeamIssueCode.EMPTY_TEAM,
                affectedFormIds = emptyList(),
                detail = "Añade al menos un Pokémon antes de exportar el equipo."
            )
        }

        if (team.size > 6) {
            issues += TeamLegalityIssue(
                code = TeamIssueCode.TOO_MANY_POKEMON,
                affectedFormIds = team.map { it.formId },
                detail = "Un equipo no puede superar los seis Pokémon."
            )
        }

        team.mapNotNull { member -> nationalDexByFormId[member.formId]?.let { it to member.formId } }
            .groupBy({ it.first }, { it.second })
            .filterValues { it.size > 1 }
            .forEach { (nationalDex, forms) ->
                issues += TeamLegalityIssue(
                    code = TeamIssueCode.DUPLICATE_POKEDEX_NUMBER,
                    affectedFormIds = forms,
                    detail = "No puedes repetir el número de Pokédex #$nationalDex en un mismo equipo, aunque sean formas distintas."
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

        team.forEach { member ->
            abilityIdsByForm[member.formId]?.let { allowed ->
                when {
                    member.abilityId == null -> issues += TeamLegalityIssue(
                        TeamIssueCode.MISSING_ABILITY, listOf(member.formId),
                        "Selecciona una habilidad para ${member.formId}."
                    )
                    member.abilityId !in allowed -> issues += TeamLegalityIssue(
                        TeamIssueCode.INVALID_ABILITY, listOf(member.formId),
                        "La habilidad seleccionada no está disponible para ${member.formId}."
                    )
                }
            }
            if (member.moveIds.distinct().size != member.moveIds.size) {
                issues += TeamLegalityIssue(
                    TeamIssueCode.DUPLICATE_MOVE, listOf(member.formId),
                    "${member.formId} tiene movimientos repetidos."
                )
            }
            moveIdsByForm[member.formId]?.let { allowed ->
                member.moveIds.filterNot { it in allowed }.forEach { moveId ->
                    issues += TeamLegalityIssue(
                        TeamIssueCode.INVALID_MOVE, listOf(member.formId),
                        "El movimiento $moveId no está disponible para ${member.formId}."
                    )
                }
            }
        }

        team.forEach { member ->
            val requiredStone = MegaStoneResolver.itemIdFor(member.formId) ?: return@forEach
            when {
                member.heldItemId == null -> issues += TeamLegalityIssue(
                    code = TeamIssueCode.MEGA_STONE_REQUIRED,
                    affectedFormIds = listOf(member.formId),
                    detail = "${member.formId} necesita el objeto $requiredStone para usar su forma Mega."
                )
                member.heldItemId != requiredStone -> issues += TeamLegalityIssue(
                    code = TeamIssueCode.MEGA_STONE_MISMATCH,
                    affectedFormIds = listOf(member.formId),
                    detail = "${member.formId} necesita $requiredStone, no ${member.heldItemId}."
                )
            }
        }

        return issues
    }
}
