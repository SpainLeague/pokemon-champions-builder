package com.spainleague.pokemonbuilder.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_forms", indices = [Index("speciesId"), Index("introducedIn")])
data class PokemonFormEntity(
    @PrimaryKey val formId: String,
    val speciesId: Int,
    val nationalDex: Int,
    val nameEs: String,
    val nameEn: String,
    val formLabelEs: String? = null,
    val primaryType: String,
    val secondaryType: String? = null,
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val specialAttack: Int,
    val specialDefense: Int,
    val speed: Int,
    val introducedIn: String,
    val isMega: Boolean = false,
    val spriteKey: String
)

@Entity(tableName = "pokemon_abilities")
data class PokemonAbilityEntity(
    @PrimaryKey val abilityId: String,
    val nameEs: String,
    val nameEn: String,
    val descriptionEs: String? = null
)

@Entity(tableName = "pokemon_moves", indices = [Index("nameEs"), Index("nameEn")])
data class PokemonMoveEntity(
    @PrimaryKey val moveId: String,
    val nameEs: String,
    val nameEn: String,
    val type: String,
    val category: String,
    val power: Int?,
    val accuracy: Int?,
    val descriptionEs: String? = null
)

@Entity(tableName = "pokemon_items")
data class PokemonItemEntity(
    @PrimaryKey val itemId: String,
    val nameEs: String,
    val nameEn: String,
    val descriptionEs: String? = null,
    val spriteKey: String? = null
)

@Entity(tableName = "regulations")
data class RegulationEntity(
    @PrimaryKey val regulationId: String,
    val displayName: String,
    val startsAtEpochMs: Long?,
    val endsAtEpochMs: Long?
)

@Entity(
    tableName = "form_regulation",
    primaryKeys = ["formId", "regulationId"],
    indices = [Index("regulationId")]
)
data class FormRegulationEntity(
    val formId: String,
    val regulationId: String
)

@Entity(
    tableName = "form_abilities",
    primaryKeys = ["formId", "abilityId"],
    indices = [Index("abilityId")]
)
data class FormAbilityEntity(
    val formId: String,
    val abilityId: String,
    val slot: Int
)

@Entity(
    tableName = "form_moves",
    primaryKeys = ["formId", "moveId"],
    indices = [Index("moveId")]
)
data class FormMoveEntity(
    val formId: String,
    val moveId: String,
    val isTransferOnly: Boolean = false
)
