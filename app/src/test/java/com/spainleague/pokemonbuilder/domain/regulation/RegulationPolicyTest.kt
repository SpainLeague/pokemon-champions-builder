package com.spainleague.pokemonbuilder.domain.regulation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegulationPolicyTest {
    @Test
    fun laterRegulationsKeepEarlierFormsAvailable() {
        val forms = mapOf(
            "example-mc" to RegulationId.MC,
            "heatran" to RegulationId.MD
        )
        assertTrue("example-mc" in RegulationPolicy.availableFormIds(forms, RegulationId.MD))
        assertFalse("heatran" in RegulationPolicy.availableFormIds(forms, RegulationId.MC))
        assertTrue("heatran" in RegulationPolicy.availableFormIds(forms, RegulationId.MD))
    }

    @Test
    fun requestedMdFormsAreTrackedAsSeparateSelectableForms() {
        val ids = RegulationPolicy.confirmedMdAdditions.map { it.formId }.toSet()
        assertTrue("heatran" in ids)
        assertTrue("mega-heatran" in ids)
        assertTrue("dondozo" in ids)
        assertTrue("tatsugiri-curly" in ids)
        assertTrue("tatsugiri-droopy" in ids)
        assertTrue("tatsugiri-stretchy" in ids)
        assertTrue("mega-tatsugiri-curly" in ids)
        assertTrue("mega-tatsugiri-droopy" in ids)
        assertTrue("mega-tatsugiri-stretchy" in ids)
        assertTrue(ids.size == 9)
    }
}
