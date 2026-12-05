package com.spainleague.pokemonbuilder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class FormMoveTypeRow(
    val formId: String,
    val moveId: String,
    val type: String,
    val category: String
)

@Dao
interface PokemonCatalogDao {
    @Query("SELECT COUNT(*) FROM pokemon_forms")
    suspend fun countForms(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForms(rows: List<PokemonFormEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAbilities(rows: List<PokemonAbilityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoves(rows: List<PokemonMoveEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(rows: List<PokemonItemEntity>)

    @Query("DELETE FROM pokemon_forms")
    suspend fun clearForms()

    @Query("DELETE FROM pokemon_abilities")
    suspend fun clearAbilities()

    @Query("DELETE FROM pokemon_moves")
    suspend fun clearMoves()

    @Query("DELETE FROM pokemon_items")
    suspend fun clearItems()

    @Query("DELETE FROM regulations")
    suspend fun clearRegulations()

    @Query("DELETE FROM form_abilities")
    suspend fun clearFormAbilities()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormAbilities(rows: List<FormAbilityEntity>)

    @Query("DELETE FROM form_moves")
    suspend fun clearFormMoves()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormMoves(rows: List<FormMoveEntity>)

    @Query("DELETE FROM form_regulation")
    suspend fun clearFormRegulations()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormRegulations(rows: List<FormRegulationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegulations(rows: List<RegulationEntity>)

    @Query("""
        SELECT DISTINCT p.* FROM pokemon_forms p
        LEFT JOIN form_abilities fa ON fa.formId = p.formId
        LEFT JOIN pokemon_abilities a ON a.abilityId = fa.abilityId
        LEFT JOIN form_moves fm ON fm.formId = p.formId
        LEFT JOIN pokemon_moves m ON m.moveId = fm.moveId
        WHERE p.introducedIn <= :regulation
          AND (
            :search IS NULL
            OR (
              :searchMode = 'pokemon'
              AND (
                p.nameEs LIKE '%' || :search || '%'
                OR p.nameEn LIKE '%' || :search || '%'
                OR p.formLabelEs LIKE '%' || :search || '%'
              )
            )
            OR (
              :searchMode = 'ability'
              AND (a.nameEs LIKE '%' || :search || '%' OR a.nameEn LIKE '%' || :search || '%')
            )
            OR (
              :searchMode = 'move'
              AND (m.nameEs LIKE '%' || :search || '%' OR m.nameEn LIKE '%' || :search || '%')
            )
          )
          AND (
            :type IS NULL
            OR p.primaryType = :type
            OR p.secondaryType = :type
          )
        ORDER BY p.nationalDex, p.formId
    """)
    fun observeForms(
        regulation: String,
        search: String?,
        type: String?,
        searchMode: String = "pokemon"
    ): Flow<List<PokemonFormEntity>>

    @Query("SELECT * FROM pokemon_forms WHERE formId = :formId LIMIT 1")
    fun observeForm(formId: String): Flow<PokemonFormEntity?>

    @Query("""
        SELECT a.* FROM pokemon_abilities a
        INNER JOIN form_abilities fa ON fa.abilityId = a.abilityId
        WHERE fa.formId = :formId
        ORDER BY fa.slot
    """)
    fun observeAbilitiesForForm(formId: String): Flow<List<PokemonAbilityEntity>>

    @Query("""
        SELECT m.* FROM pokemon_moves m
        INNER JOIN form_moves fm ON fm.moveId = m.moveId
        WHERE fm.formId = :formId
        ORDER BY m.nameEs
    """)
    fun observeMovesForForm(formId: String): Flow<List<PokemonMoveEntity>>

    @Query("SELECT * FROM pokemon_items ORDER BY nameEs")
    fun observeItems(): Flow<List<PokemonItemEntity>>

    @Query("SELECT * FROM form_abilities")
    fun observeAllFormAbilities(): Flow<List<FormAbilityEntity>>

    @Query("SELECT * FROM form_moves")
    fun observeAllFormMoves(): Flow<List<FormMoveEntity>>

    @Query("SELECT * FROM pokemon_abilities ORDER BY nameEs")
    fun observeAllAbilities(): Flow<List<PokemonAbilityEntity>>

    @Query("SELECT * FROM pokemon_moves ORDER BY nameEs")
    fun observeAllMoves(): Flow<List<PokemonMoveEntity>>

    @Query("""
        SELECT fm.formId AS formId, fm.moveId AS moveId, m.type AS type, m.category AS category
        FROM form_moves fm
        INNER JOIN pokemon_moves m ON m.moveId = fm.moveId
        WHERE lower(m.category) != 'status'
    """)
    fun observeAllFormMoveTypes(): Flow<List<FormMoveTypeRow>>
}
