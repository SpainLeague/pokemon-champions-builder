package com.spainleague.pokemonbuilder.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var instance: PokemonBuilderDatabase? = null

    fun get(context: Context): PokemonBuilderDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                PokemonBuilderDatabase::class.java,
                "pokemon-champions-builder.db"
            ).build().also { instance = it }
        }
}
