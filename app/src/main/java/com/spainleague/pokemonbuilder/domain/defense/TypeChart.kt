package com.spainleague.pokemonbuilder.domain.defense

object TypeChart {
    private data class Row(
        val superEffective: Set<PokemonType> = emptySet(),
        val resisted: Set<PokemonType> = emptySet(),
        val immune: Set<PokemonType> = emptySet()
    )

    private val rows = mapOf(
        PokemonType.NORMAL to Row(resisted = setOf(PokemonType.ROCK, PokemonType.STEEL), immune = setOf(PokemonType.GHOST)),
        PokemonType.FIRE to Row(
            superEffective = setOf(PokemonType.GRASS, PokemonType.ICE, PokemonType.BUG, PokemonType.STEEL),
            resisted = setOf(PokemonType.FIRE, PokemonType.WATER, PokemonType.ROCK, PokemonType.DRAGON)
        ),
        PokemonType.WATER to Row(
            superEffective = setOf(PokemonType.FIRE, PokemonType.GROUND, PokemonType.ROCK),
            resisted = setOf(PokemonType.WATER, PokemonType.GRASS, PokemonType.DRAGON)
        ),
        PokemonType.ELECTRIC to Row(
            superEffective = setOf(PokemonType.WATER, PokemonType.FLYING),
            resisted = setOf(PokemonType.ELECTRIC, PokemonType.GRASS, PokemonType.DRAGON),
            immune = setOf(PokemonType.GROUND)
        ),
        PokemonType.GRASS to Row(
            superEffective = setOf(PokemonType.WATER, PokemonType.GROUND, PokemonType.ROCK),
            resisted = setOf(PokemonType.FIRE, PokemonType.GRASS, PokemonType.POISON, PokemonType.FLYING, PokemonType.BUG, PokemonType.DRAGON, PokemonType.STEEL)
        ),
        PokemonType.ICE to Row(
            superEffective = setOf(PokemonType.GRASS, PokemonType.GROUND, PokemonType.FLYING, PokemonType.DRAGON),
            resisted = setOf(PokemonType.FIRE, PokemonType.WATER, PokemonType.ICE, PokemonType.STEEL)
        ),
        PokemonType.FIGHTING to Row(
            superEffective = setOf(PokemonType.NORMAL, PokemonType.ICE, PokemonType.ROCK, PokemonType.DARK, PokemonType.STEEL),
            resisted = setOf(PokemonType.POISON, PokemonType.FLYING, PokemonType.PSYCHIC, PokemonType.BUG, PokemonType.FAIRY),
            immune = setOf(PokemonType.GHOST)
        ),
        PokemonType.POISON to Row(
            superEffective = setOf(PokemonType.GRASS, PokemonType.FAIRY),
            resisted = setOf(PokemonType.POISON, PokemonType.GROUND, PokemonType.ROCK, PokemonType.GHOST),
            immune = setOf(PokemonType.STEEL)
        ),
        PokemonType.GROUND to Row(
            superEffective = setOf(PokemonType.FIRE, PokemonType.ELECTRIC, PokemonType.POISON, PokemonType.ROCK, PokemonType.STEEL),
            resisted = setOf(PokemonType.GRASS, PokemonType.BUG),
            immune = setOf(PokemonType.FLYING)
        ),
        PokemonType.FLYING to Row(
            superEffective = setOf(PokemonType.GRASS, PokemonType.FIGHTING, PokemonType.BUG),
            resisted = setOf(PokemonType.ELECTRIC, PokemonType.ROCK, PokemonType.STEEL)
        ),
        PokemonType.PSYCHIC to Row(
            superEffective = setOf(PokemonType.FIGHTING, PokemonType.POISON),
            resisted = setOf(PokemonType.PSYCHIC, PokemonType.STEEL),
            immune = setOf(PokemonType.DARK)
        ),
        PokemonType.BUG to Row(
            superEffective = setOf(PokemonType.GRASS, PokemonType.PSYCHIC, PokemonType.DARK),
            resisted = setOf(PokemonType.FIRE, PokemonType.FIGHTING, PokemonType.POISON, PokemonType.FLYING, PokemonType.GHOST, PokemonType.STEEL, PokemonType.FAIRY)
        ),
        PokemonType.ROCK to Row(
            superEffective = setOf(PokemonType.FIRE, PokemonType.ICE, PokemonType.FLYING, PokemonType.BUG),
            resisted = setOf(PokemonType.FIGHTING, PokemonType.GROUND, PokemonType.STEEL)
        ),
        PokemonType.GHOST to Row(
            superEffective = setOf(PokemonType.PSYCHIC, PokemonType.GHOST),
            resisted = setOf(PokemonType.DARK),
            immune = setOf(PokemonType.NORMAL)
        ),
        PokemonType.DRAGON to Row(
            superEffective = setOf(PokemonType.DRAGON),
            resisted = setOf(PokemonType.STEEL),
            immune = setOf(PokemonType.FAIRY)
        ),
        PokemonType.DARK to Row(
            superEffective = setOf(PokemonType.PSYCHIC, PokemonType.GHOST),
            resisted = setOf(PokemonType.FIGHTING, PokemonType.DARK, PokemonType.FAIRY)
        ),
        PokemonType.STEEL to Row(
            superEffective = setOf(PokemonType.ICE, PokemonType.ROCK, PokemonType.FAIRY),
            resisted = setOf(
                PokemonType.FIRE, PokemonType.WATER, PokemonType.ELECTRIC, PokemonType.STEEL
            )
        ),
        PokemonType.FAIRY to Row(
            superEffective = setOf(PokemonType.FIGHTING, PokemonType.DRAGON, PokemonType.DARK),
            resisted = setOf(PokemonType.FIRE, PokemonType.POISON, PokemonType.STEEL)
        )
    )

    fun singleTypeMultiplier(attack: PokemonType, defense: PokemonType): Double {
        val row = rows.getValue(attack)
        return when (defense) {
            in row.immune -> 0.0
            in row.superEffective -> 2.0
            in row.resisted -> 0.5
            else -> 1.0
        }
    }

    fun multiplier(attack: PokemonType, defendingTypes: Set<PokemonType>): Double {
        if (defendingTypes.isEmpty()) return 1.0
        return defendingTypes.fold(1.0) { total, type ->
            total * singleTypeMultiplier(attack, type)
        }
    }
}
