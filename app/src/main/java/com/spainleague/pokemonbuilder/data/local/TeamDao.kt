package com.spainleague.pokemonbuilder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class TeamWithSlots(
    @androidx.room.Embedded val team: TeamEntity,
    @Relation(parentColumn = "id", entityColumn = "teamId")
    val slots: List<TeamSlotEntity>
)

@Dao
interface TeamDao {
    @Transaction
    @Query("SELECT * FROM teams ORDER BY updatedAtEpochMs DESC")
    fun observeTeams(): Flow<List<TeamWithSlots>>

    @Transaction
    @Query("SELECT * FROM teams WHERE id = :teamId")
    fun observeTeam(teamId: Long): Flow<TeamWithSlots?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeam(team: TeamEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlots(slots: List<TeamSlotEntity>)

    @Query("SELECT * FROM team_slots")
    suspend fun getAllSlots(): List<TeamSlotEntity>

    @Query("DELETE FROM team_slots WHERE teamId = :teamId")
    suspend fun deleteSlots(teamId: Long)

    @Query("DELETE FROM teams WHERE id = :teamId")
    suspend fun deleteTeam(teamId: Long)

    @Transaction
    suspend fun saveTeam(team: TeamEntity, slots: List<TeamSlotEntity>): Long {
        val savedId = upsertTeam(team)
        deleteSlots(savedId)
        upsertSlots(slots.take(6).mapIndexed { index, slot ->
            slot.copy(teamId = savedId, slotIndex = index)
        })
        return savedId
    }
}
