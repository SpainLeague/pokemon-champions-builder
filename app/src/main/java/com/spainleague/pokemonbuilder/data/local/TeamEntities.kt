package com.spainleague.pokemonbuilder.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    // Regulation belongs to each team; changing one team never changes another.
    @ColumnInfo(defaultValue = "'M-C'") val regulationId: String = "M-D"
)

@Entity(
    tableName = "team_slots",
    primaryKeys = ["teamId", "slotIndex"],
    foreignKeys = [
        ForeignKey(
            entity = TeamEntity::class,
            parentColumns = ["id"],
            childColumns = ["teamId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("teamId")]
)
data class TeamSlotEntity(
    val teamId: Long,
    val slotIndex: Int,
    val formId: String? = null,
    val nickname: String? = null,
    val abilityId: String? = null,
    // Habilidad de la forma base: solo se utiliza al exportar una mega a VRPastes.
    val baseAbilityId: String? = null,
    val itemId: String? = null,
    val natureId: String? = null,
    val move1Id: String? = null,
    val move2Id: String? = null,
    val move3Id: String? = null,
    val move4Id: String? = null,
    val evHp: Int = 0,
    val evAtk: Int = 0,
    val evDef: Int = 0,
    val evSpA: Int = 0,
    val evSpD: Int = 0,
    val evSpe: Int = 0
)
