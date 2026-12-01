package com.spainleague.pokemonbuilder.domain.defense

data class AbilityEffect(
    val immuneTo: Set<PokemonType> = emptySet(),
    val typeDamageMultipliers: Map<PokemonType, Double> = emptyMap(),
    val superEffectiveDamageMultiplier: Double = 1.0,
    val physicalDamageMultiplier: Double = 1.0,
    val specialDamageMultiplier: Double = 1.0,
    val contactDamageMultiplier: Double = 1.0,
    val soundDamageMultiplier: Double = 1.0,
    val soundMoveImmunity: Boolean = false,
    val bulletMoveImmunity: Boolean = false,
    val powderMoveImmunity: Boolean = false,
    val weatherDamageImmunity: Boolean = false,
    val indirectDamageImmunity: Boolean = false,
    val fullHpDamageMultiplier: Double = 1.0,
    val redirectsTypes: Set<PokemonType> = emptySet(),
    val wonderGuard: Boolean = false
)

object DefensiveAbilityCatalog {
    private val effects = mapOf(
        "levitate" to AbilityEffect(immuneTo = setOf(PokemonType.GROUND)),
        "flash-fire" to AbilityEffect(immuneTo = setOf(PokemonType.FIRE)),
        "water-absorb" to AbilityEffect(immuneTo = setOf(PokemonType.WATER)),
        "volt-absorb" to AbilityEffect(immuneTo = setOf(PokemonType.ELECTRIC)),
        "motor-drive" to AbilityEffect(immuneTo = setOf(PokemonType.ELECTRIC)),
        "lightning-rod" to AbilityEffect(immuneTo = setOf(PokemonType.ELECTRIC), redirectsTypes = setOf(PokemonType.ELECTRIC)),
        "storm-drain" to AbilityEffect(immuneTo = setOf(PokemonType.WATER), redirectsTypes = setOf(PokemonType.WATER)),
        "sap-sipper" to AbilityEffect(immuneTo = setOf(PokemonType.GRASS)),
        "dry-skin" to AbilityEffect(
            immuneTo = setOf(PokemonType.WATER),
            typeDamageMultipliers = mapOf(PokemonType.FIRE to 1.25)
        ),
        "well-baked-body" to AbilityEffect(immuneTo = setOf(PokemonType.FIRE)),
        "earth-eater" to AbilityEffect(immuneTo = setOf(PokemonType.GROUND)),
        "thick-fat" to AbilityEffect(
            typeDamageMultipliers = mapOf(PokemonType.FIRE to 0.5, PokemonType.ICE to 0.5)
        ),
        "heatproof" to AbilityEffect(typeDamageMultipliers = mapOf(PokemonType.FIRE to 0.5)),
        "water-bubble" to AbilityEffect(typeDamageMultipliers = mapOf(PokemonType.FIRE to 0.5)),
        "filter" to AbilityEffect(superEffectiveDamageMultiplier = 0.75),
        "solid-rock" to AbilityEffect(superEffectiveDamageMultiplier = 0.75),
        "prism-armor" to AbilityEffect(superEffectiveDamageMultiplier = 0.75),
        "purifying-salt" to AbilityEffect(typeDamageMultipliers = mapOf(PokemonType.GHOST to 0.5)),
        "fluffy" to AbilityEffect(
            typeDamageMultipliers = mapOf(PokemonType.FIRE to 2.0),
            contactDamageMultiplier = 0.5
        ),
        "fur-coat" to AbilityEffect(physicalDamageMultiplier = 0.5),
        "ice-scales" to AbilityEffect(specialDamageMultiplier = 0.5),
        "punk-rock" to AbilityEffect(soundDamageMultiplier = 0.5),
        "soundproof" to AbilityEffect(soundMoveImmunity = true),
        "bulletproof" to AbilityEffect(bulletMoveImmunity = true),
        "overcoat" to AbilityEffect(powderMoveImmunity = true, weatherDamageImmunity = true),
        "magicguard" to AbilityEffect(indirectDamageImmunity = true),
        "multiscale" to AbilityEffect(fullHpDamageMultiplier = 0.5),
        "shadow-shield" to AbilityEffect(fullHpDamageMultiplier = 0.5),
        "wonder-guard" to AbilityEffect(wonderGuard = true)
    )

    private val aliases = mapOf(
        "flashfire" to "flash-fire",
        "waterabsorb" to "water-absorb",
        "voltabsorb" to "volt-absorb",
        "motordrive" to "motor-drive",
        "lightningrod" to "lightning-rod",
        "stormdrain" to "storm-drain",
        "sapsipper" to "sap-sipper",
        "dryskin" to "dry-skin",
        "wellbakedbody" to "well-baked-body",
        "eartheater" to "earth-eater",
        "thickfat" to "thick-fat",
        "waterbubble" to "water-bubble",
        "solidrock" to "solid-rock",
        "prismarmor" to "prism-armor",
        "purifyingsalt" to "purifying-salt",
        "furcoat" to "fur-coat",
        "icescales" to "ice-scales",
        "punkrock" to "punk-rock",
        "shadowshield" to "shadow-shield",
        "wonderguard" to "wonder-guard",
        "levitación" to "levitate",
        "absorbe fuego" to "flash-fire",
        "absorbe agua" to "water-absorb",
        "absorbe electricidad" to "volt-absorb",
        "electromotor" to "motor-drive",
        "pararrayos" to "lightning-rod",
        "colector" to "storm-drain",
        "herbívoro" to "sap-sipper",
        "geofagia" to "earth-eater",
        "ignífugo" to "heatproof",
        "piel seca" to "dry-skin",
        "cuerpo horneado" to "well-baked-body",
        "tragatierra" to "earth-eater",
        "sebo" to "thick-fat",
        "filtro" to "filter",
        "roca sólida" to "solid-rock",
        "armadura prisma" to "prism-armor",
        "sal purificadora" to "purifying-salt",
        "peluche" to "fluffy",
        "escama de hielo" to "ice-scales",
        "pelaje recio" to "fur-coat",
        "compensación" to "multiscale",
        "guardia espectro" to "shadow-shield",
        "insonorizar" to "soundproof",
        "antibalas" to "bulletproof",
        "funda" to "overcoat",
        "superguarda" to "wonder-guard"
    )

    private fun canonicalId(abilityIdOrName: String?): String? {
        if (abilityIdOrName.isNullOrBlank()) return null
        val key = abilityIdOrName.trim().lowercase()
            .replace(" ", "-")
            .replace("_", "-")
        return aliases[abilityIdOrName.trim().lowercase()]
            ?: aliases[key]
            ?: key
    }

    fun effectFor(abilityIdOrName: String?): AbilityEffect =
        canonicalId(abilityIdOrName)?.let { effects[it] } ?: AbilityEffect()

    /** True when the ability has a modeled defensive effect or a conditional defensive note. */
    fun isDefensive(abilityIdOrName: String?): Boolean {
        if (abilityIdOrName.isNullOrBlank()) return false
        return effectFor(abilityIdOrName) != AbilityEffect() ||
            defensiveNoteEsFor(abilityIdOrName) != null
    }

    /**
     * Describes defensive effects that are conditional or do not fit a static
     * type multiplier (physical/special reduction, sound moves, residual damage,
     * full-HP effects and status protection).
     */
    fun defensiveNoteEsFor(abilityIdOrName: String?): String? =
        when (canonicalId(abilityIdOrName)) {
            "fur-coat" -> "Reduce a la mitad el daño de movimientos físicos."
            "ice-scales" -> "Reduce a la mitad el daño de movimientos especiales."
            "fluffy" -> "Reduce a la mitad el daño de los movimientos de contacto y recibe el doble de daño de Fuego."
            "punk-rock" -> "Reduce a la mitad el daño de los movimientos de sonido."
            "soundproof" -> "Es inmune a los movimientos de sonido."
            "bulletproof" -> "Es inmune a los movimientos de proyectil."
            "overcoat" -> "Es inmune a movimientos de polvo y al daño del clima."
            "magicguard" -> "Evita el daño indirecto."
            "multiscale", "shadow-shield" -> "Reduce a la mitad el daño recibido mientras tiene los PS al máximo."
            "watercompaction" -> "Al recibir daño de un movimiento de Agua, aumenta dos niveles la Defensa; el golpe inicial sí causa daño."
            "waterveil" -> "Impide que el Pokémon sea quemado."
            "sturdy" -> "Con los PS al máximo, puede resistir un golpe que lo debilitaría y quedarse con 1 PS."
            "iceface" -> "La forma Ice Face puede anular el primer movimiento físico recibido."
            "disguise" -> "Disguise puede proteger del primer golpe recibido; su efecto depende del estado de la forma."
            else -> null
        }
}
