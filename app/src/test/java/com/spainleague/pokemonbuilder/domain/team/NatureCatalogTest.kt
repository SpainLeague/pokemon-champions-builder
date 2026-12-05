package com.spainleague.pokemonbuilder.domain.team

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NatureCatalogTest {
    @Test
    fun catalogContainsAllTwentyFiveNatures() {
        assertEquals(25, NatureCatalog.all.size)
    }

    @Test
    fun searchesInEnglishAndSpanishIncludingAccents() {
        assertEquals("adamant", NatureCatalog.search("Adamant").single().id)
        assertEquals("adamant", NatureCatalog.search("Firme").single().id)
        assertEquals("bashful", NatureCatalog.search("timida").single().id)
        assertTrue(NatureCatalog.search("alegre").any { it.id == "jolly" })
    }

    @Test
    fun adamantRaisesAttackAndLowersSpecialAttack() {
        val nature = NatureCatalog.find("adamant")!!
        assertEquals("atk", nature.increasedStat)
        assertEquals("spa", nature.decreasedStat)
        assertEquals("Atq", NatureCatalog.statLabel("atk", "es"))
        assertEquals("SpA", NatureCatalog.statLabel("spa", "en"))
    }
}
