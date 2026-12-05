package com.spainleague.pokemonbuilder.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        TeamEntity::class,
        TeamSlotEntity::class,
        PokemonFormEntity::class,
        PokemonAbilityEntity::class,
        PokemonMoveEntity::class,
        PokemonItemEntity::class,
        RegulationEntity::class,
        FormRegulationEntity::class,
        FormAbilityEntity::class,
        FormMoveEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PokemonBuilderDatabase : RoomDatabase() {
    abstract fun teamDao(): TeamDao
    abstract fun pokemonCatalogDao(): PokemonCatalogDao
}
