package com.spainleague.pokemonbuilder.domain.defense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefensiveAnalysisTest {
    @Test
    fun flashFireTurnsFireDamageIntoImmunity() {
        val chandelure = DefensiveProfile(
            formId = "chandelure",
            displayName = "Chandelure",
            types = setOf(PokemonType.GHOST, PokemonType.FIRE),
            abilityId = "flash-fire"
        )
        assertEquals(0.0, DefensiveAnalysis.typeMultiplier(chandelure, PokemonType.FIRE), 0.0)
    }

    @Test
    fun thickFatReducesFireAndIceDamage() {
        val mamoswine = DefensiveProfile(
            formId = "mamoswine",
            displayName = "Mamoswine",
            types = setOf(PokemonType.ICE, PokemonType.GROUND),
            abilityId = "thick-fat"
        )
        assertEquals(1.0, DefensiveAnalysis.typeMultiplier(mamoswine, PokemonType.FIRE), 0.0)
        assertEquals(0.25, DefensiveAnalysis.typeMultiplier(mamoswine, PokemonType.ICE), 0.0)
    }

    @Test
    fun filterReducesSuperEffectiveDamageAfterTypeStacking() {
        val aggron = DefensiveProfile(
            formId = "aggron",
            displayName = "Aggron",
            types = setOf(PokemonType.ROCK, PokemonType.STEEL),
            abilityId = "filter"
        )
        assertEquals(3.0, DefensiveAnalysis.typeMultiplier(aggron, PokemonType.FIRE), 0.0)
    }

    @Test
    fun lightningRodProvidesElectricImmunity() {
        val profile = DefensiveProfile(
            formId = "example",
            displayName = "Example",
            types = setOf(PokemonType.WATER),
            abilityId = "lightning-rod"
        )
        assertEquals(0.0, DefensiveAnalysis.typeMultiplier(profile, PokemonType.ELECTRIC), 0.0)
    }

    @Test
    fun furCoatOnlyReducesPhysicalMoves() {
        val profile = DefensiveProfile(
            formId = "test",
            displayName = "Test",
            types = setOf(PokemonType.NORMAL),
            abilityId = "fur-coat"
        )
        assertEquals(
            0.5,
            DefensiveAnalysis.multiplier(profile, IncomingMove(PokemonType.FIGHTING, DamageCategory.PHYSICAL)),
            0.0
        )
        assertEquals(
            1.0,
            DefensiveAnalysis.multiplier(profile, IncomingMove(PokemonType.FIGHTING, DamageCategory.SPECIAL)),
            0.0
        )
    }

    @Test
    fun wonderGuardBlocksNonSuperEffectiveDamage() {
        val profile = DefensiveProfile(
            formId = "shedinja",
            displayName = "Shedinja",
            types = setOf(PokemonType.BUG, PokemonType.GHOST),
            abilityId = "wonder-guard"
        )
        assertEquals(0.0, DefensiveAnalysis.typeMultiplier(profile, PokemonType.NORMAL), 0.0)
        assertTrue(DefensiveAnalysis.typeMultiplier(profile, PokemonType.FIRE) > 1.0)
    }

    @Test
    fun spanishAbilityNamesAreNormalized() {
        val profile = DefensiveProfile(
            formId = "chandelure",
            displayName = "Chandelure",
            types = setOf(PokemonType.GHOST, PokemonType.FIRE),
            abilityId = "Absorbe Fuego"
        )
        assertEquals(0.0, DefensiveAnalysis.typeMultiplier(profile, PokemonType.FIRE), 0.0)
    }
}
