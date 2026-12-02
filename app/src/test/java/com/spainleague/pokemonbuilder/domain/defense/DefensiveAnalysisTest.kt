package com.spainleague.pokemonbuilder.domain.defense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefensiveAnalysisTest {
    @Test
    fun teamResistanceCoverageAlsoCountsImmunities() {
        val ghost = DefensiveProfile(
            formId = "ghost-test",
            displayName = "Ghost",
            types = setOf(PokemonType.GHOST)
        )
        val summary = DefensiveAnalysis.analyzeTeam(listOf(ghost))
            .first { it.attackType == PokemonType.NORMAL }

        assertTrue(summary.resist.contains("Ghost"))
        assertTrue(summary.immune.contains("Ghost"))
    }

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
        assertEquals(0.5, DefensiveAnalysis.typeMultiplier(mamoswine, PokemonType.ICE), 0.0)
    }

    @Test
    fun filterReducesSuperEffectiveDamageAfterTypeStacking() {
        val aggron = DefensiveProfile(
            formId = "aggron",
            displayName = "Aggron",
            types = setOf(PokemonType.ROCK, PokemonType.STEEL),
            abilityId = "filter"
        )
        assertEquals(1.0, DefensiveAnalysis.typeMultiplier(aggron, PokemonType.FIRE), 0.0)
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
            DefensiveAnalysis.multiplier(profile, IncomingMove(PokemonType.WATER, DamageCategory.PHYSICAL)),
            0.0
        )
        assertEquals(
            1.0,
            DefensiveAnalysis.multiplier(profile, IncomingMove(PokemonType.WATER, DamageCategory.SPECIAL)),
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
    fun compactChampionsAbilityIdsAreNormalized() {
        val chandelure = DefensiveProfile(
            formId = "chandelure", displayName = "Chandelure",
            types = setOf(PokemonType.GHOST, PokemonType.FIRE), abilityId = "flashfire"
        )
        assertEquals(0.0, DefensiveAnalysis.typeMultiplier(chandelure, PokemonType.FIRE), 0.0)
        val tatsugiri = DefensiveProfile(
            formId = "tatsugiri", displayName = "Tatsugiri",
            types = setOf(PokemonType.DRAGON, PokemonType.WATER), abilityId = "stormdrain"
        )
        assertEquals(0.0, DefensiveAnalysis.typeMultiplier(tatsugiri, PokemonType.WATER), 0.0)
    }

    @Test
    fun fluffyOnlyReducesPhysicalContactMoves() {
        val profile = DefensiveProfile(
            formId = "fluffy-test", displayName = "Fluffy test",
            types = setOf(PokemonType.NORMAL), abilityId = "fluffy"
        )
        assertEquals(0.5, DefensiveAnalysis.multiplier(profile,
            IncomingMove(PokemonType.NORMAL, DamageCategory.PHYSICAL, isContact = true)), 0.0)
        assertEquals(1.0, DefensiveAnalysis.multiplier(profile,
            IncomingMove(PokemonType.NORMAL, DamageCategory.SPECIAL)), 0.0)
        assertEquals(0.5, DefensiveAnalysis.multiplier(profile,
            IncomingMove(PokemonType.NORMAL, DamageCategory.SPECIAL, isContact = true)), 0.0)
        assertEquals(2.0, DefensiveAnalysis.multiplier(profile,
            IncomingMove(PokemonType.FIRE, DamageCategory.SPECIAL)), 0.0)
    }

    @Test
    fun magicGuardIgnoresIndirectDamageButNotDirectAttacks() {
        val profile = DefensiveProfile(
            formId = "magic-guard-test", displayName = "Magic Guard test",
            types = setOf(PokemonType.NORMAL), abilityId = "magicguard"
        )
        assertEquals(0.0, DefensiveAnalysis.multiplier(profile,
            IncomingMove(PokemonType.NORMAL, isIndirectDamage = true)), 0.0)
        assertEquals(1.0, DefensiveAnalysis.multiplier(profile,
            IncomingMove(PokemonType.NORMAL)), 0.0)
    }

    @Test
    fun reportsConditionalDefensiveAbilityEffectsSeparatelyFromTypeChart() {
        assertTrue(
            DefensiveAbilityCatalog.defensiveNoteEsFor("watercompaction")
                ?.contains("el golpe inicial sí causa daño") == true
        )
        assertTrue(
            DefensiveAbilityCatalog.defensiveNoteEsFor("furcoat")
                ?.contains("movimientos físicos") == true
        )
    }

    @Test
    fun identifiesDefensiveAbilitiesForAutomaticSelection() {
        assertTrue(DefensiveAbilityCatalog.isDefensive("filter"))
        assertTrue(DefensiveAbilityCatalog.isDefensive("Filter"))
        assertTrue(DefensiveAbilityCatalog.isDefensive("sturdy"))
        assertTrue(!DefensiveAbilityCatalog.isDefensive("blaze"))
        assertTrue(!DefensiveAbilityCatalog.isDefensive(null))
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
