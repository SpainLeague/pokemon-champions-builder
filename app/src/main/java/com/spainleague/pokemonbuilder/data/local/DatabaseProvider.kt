package com.spainleague.pokemonbuilder.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE teams ADD COLUMN regulationId TEXT NOT NULL DEFAULT 'M-C'")
        }
    }

    @Volatile
    private var instance: PokemonBuilderDatabase? = null

    fun get(context: Context): PokemonBuilderDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                PokemonBuilderDatabase::class.java,
                "pokemon-champions-builder.db"
            ).addMigrations(MIGRATION_1_2)
                .build()
                .also { instance = it }
        }
}
