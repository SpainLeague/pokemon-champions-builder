package com.spainleague.pokemonbuilder.domain.team

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShowdownExporterTest {
    private fun exportSpecies(name: String, id: String, mega: Boolean = false): String =
        ShowdownExporter.export(
            listOf(
                ShowdownPokemonSet(
                    speciesEnglishName = name,
                    abilityEnglishName = "Test Ability",
                    movesEnglish = emptyList(),
                    isMega = mega,
                    formId = id
                )
            )
        ).substringBefore("\n")

    @Test
    fun exportsEnglishNamesAndLevelFifty() {
        val text = ShowdownExporter.export(
            listOf(
                ShowdownPokemonSet(
                    speciesEnglishName = "Chandelure",
                    nickname = "Lumiere",
                    itemEnglishName = "Chandelurite",
                    abilityEnglishName = "Flash Fire",
                    natureEnglishName = null,
                    movesEnglish = listOf("Heat Wave", "Shadow Ball", "Energy Ball", "Trick Room")
                )
            )
        )
        assertTrue(text.contains("Lumiere (Chandelure) @ Chandelurite"))
        assertTrue(text.contains("Ability: Flash Fire"))
        assertTrue(text.contains("Level: 50"))
        assertTrue(text.contains("- Heat Wave"))
        assertFalse(text.contains("Nature"))
    }

    @Test
    fun preservesMegaXyzVariants() {
        assertTrue(exportSpecies("Mega Charizard X", "charizard-mega-x", true) == "Charizard-Mega-X")
        assertTrue(exportSpecies("Mega Charizard Y", "charizard-mega-y", true) == "Charizard-Mega-Y")
        assertTrue(exportSpecies("Mega Absol Z", "absol-mega-z", true) == "Absol-Mega-Z")
        assertTrue(exportSpecies("Mega Garchomp Z", "garchomp-mega-z", true) == "Garchomp-Mega-Z")
        assertTrue(exportSpecies("Mega Lucario Z", "lucario-mega-z", true) == "Lucario-Mega-Z")
    }

    @Test
    fun exportsBaseAbilityForMegaPokemonWhenProvided() {
        val text = ShowdownExporter.export(
            listOf(
                ShowdownPokemonSet(
                    speciesEnglishName = "Mega Charizard Y",
                    itemEnglishName = "Charizardite Y",
                    abilityEnglishName = "Drought",
                    baseAbilityEnglishName = "Blaze",
                    movesEnglish = emptyList(),
                    isMega = true,
                    formId = "charizard-mega-y"
                )
            )
        )
        assertTrue(text.contains("Charizard-Mega-Y @ Charizardite Y"))
        assertTrue(text.contains("Ability: Blaze"))
        assertFalse(text.contains("Ability: Drought"))
    }

    @Test
    fun mapsRegionalAndBreedFormsToShowdownIds() {
        assertTrue(exportSpecies("Tauros (Paldean Form (Combat Breed))", "tauros-paldea") == "Tauros-Paldea-Combat")
        assertTrue(exportSpecies("Tauros (Paldean Form (Blaze Breed))", "tauros-paldea-fire") == "Tauros-Paldea-Blaze")
        assertTrue(exportSpecies("Tauros (Paldean Form (Aqua Breed))", "tauros-paldea-water") == "Tauros-Paldea-Aqua")
        assertTrue(exportSpecies("Raichu (Alolan Form)", "raichu-alola") == "Raichu-Alola")
        assertTrue(exportSpecies("Arcanine (Hisuian Form)", "arcanine-hisui") == "Arcanine-Hisui")
        assertTrue(exportSpecies("Slowbro (Galarian Form)", "slowbro-galar") == "Slowbro-Galar")
    }

    @Test
    fun mapsAlternateFormsAndMegaForms() {
        assertTrue(exportSpecies("Fan Rotom", "rotom-fan") == "Rotom-Fan")
        assertTrue(exportSpecies("Meowstic (Female)", "meowstic-f") == "Meowstic-F")
        assertTrue(exportSpecies("Tatsugiri (Droopy Form)", "tatsugiri-droopy") == "Tatsugiri-Droopy")
        assertTrue(exportSpecies("Tatsugiri (Stretchy Form)", "tatsugiri-stretchy") == "Tatsugiri-Stretchy")
        assertTrue(exportSpecies("Mega Tatsugiri (Droopy Form)", "tatsugiri-droopy-mega", true) == "Tatsugiri-Droopy-Mega")
        assertTrue(exportSpecies("Mega Tatsugiri (Curly Form)", "tatsugiri-mega", true) == "Tatsugiri-Mega")
        assertFalse(exportSpecies("Wooper", "wooper").contains("Paldea"))
        assertFalse(exportSpecies("Meowth", "meowth").contains("Alola"))
    }
}
