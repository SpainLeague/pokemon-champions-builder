package com.spainleague.pokemonbuilder.domain.team

import org.junit.Assert.assertTrue
import org.junit.Test

class ShowdownExporterTest {
    @Test
    fun exportsEnglishNamesAndLevelFifty() {
        val text = ShowdownExporter.export(
            listOf(
                ShowdownPokemonSet(
                    speciesEnglishName = "Chandelure",
                    nickname = "Lumiere",
                    itemEnglishName = "Chandelurite",
                    abilityEnglishName = "Flash Fire",
                    natureEnglishName = "Modest",
                    movesEnglish = listOf("Heat Wave", "Shadow Ball", "Energy Ball", "Trick Room")
                )
            )
        )
        assertTrue(text.contains("Lumiere (Chandelure) @ Chandelurite"))
        assertTrue(text.contains("Ability: Flash Fire"))
        assertTrue(text.contains("Level: 50"))
        assertTrue(text.contains("- Heat Wave"))
        assertTrue(!text.contains("Nature"))
    }
}
