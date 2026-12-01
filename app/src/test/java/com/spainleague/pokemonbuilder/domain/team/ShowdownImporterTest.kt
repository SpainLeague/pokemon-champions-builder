package com.spainleague.pokemonbuilder.domain.team

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShowdownImporterTest {
    @Test
    fun parsesNicknameItemAbilityAndMoves() {
        val parsed = ShowdownImporter.parse(
            """
            Lumière (Chandelure) @ Chandelurite
            Ability: Flash Fire
            Level: 50
            - Heat Wave
            - Shadow Ball
            - Protect

            Osborne (Tauros-Paldea-Aqua) @ Choice Scarf
            Ability: Intimidate
            - Wave Crash
            - Close Combat
            """.trimIndent()
        )

        assertEquals(2, parsed.size)
        assertEquals("Lumière (Chandelure)", parsed[0].headerName)
        assertEquals("Chandelurite", parsed[0].itemName)
        assertEquals("Flash Fire", parsed[0].abilityName)
        assertEquals(listOf("Heat Wave", "Shadow Ball", "Protect"), parsed[0].moves)
        assertEquals("Osborne (Tauros-Paldea-Aqua)", parsed[1].headerName)
    }

    @Test
    fun ignoresBlankTextAndCapsMovesAtFour() {
        assertEquals(emptyList<ParsedShowdownSet>(), ShowdownImporter.parse("  \n  "))
        val parsed = ShowdownImporter.parse(
            "Pikachu\n- Thunderbolt\n- Protect\n- Volt Switch\n- Quick Attack\n- Iron Tail"
        ).single()
        assertNull(parsed.itemName)
        assertEquals(4, parsed.moves.size)
    }
}
