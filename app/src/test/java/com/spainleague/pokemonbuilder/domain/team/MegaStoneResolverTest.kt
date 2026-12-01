package com.spainleague.pokemonbuilder.domain.team

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MegaStoneResolverTest {
    @Test
    fun everySelectableMegaFormHasOneStoneMapping() {
        assertEquals(85, MegaStoneResolver.supportedMegaFormIds().size)
        assertEquals("venusaurite", MegaStoneResolver.itemIdFor("venusaur-mega"))
        assertEquals("charizarditex", MegaStoneResolver.itemIdFor("charizard-mega-x"))
        assertEquals("charizarditey", MegaStoneResolver.itemIdFor("charizard-mega-y"))
        assertEquals("raichunitex", MegaStoneResolver.itemIdFor("raichu-mega-x"))
        assertEquals("absolitez", MegaStoneResolver.itemIdFor("absol-mega-z"))
        assertEquals("garchompitez", MegaStoneResolver.itemIdFor("garchomp-mega-z"))
        assertEquals("lucarionitez", MegaStoneResolver.itemIdFor("lucario-mega-z"))
        assertEquals("heatranite", MegaStoneResolver.itemIdFor("heatran-mega"))
        assertEquals("tatsugirinite", MegaStoneResolver.itemIdFor("tatsugiri-droopy-mega"))
    }

    @Test
    fun nonMegaFormsDoNotReceiveMegaStones() {
        assertNull(MegaStoneResolver.itemIdFor("venusaur"))
        assertNull(MegaStoneResolver.itemIdFor("tatsugiri-droopy"))
    }
}
