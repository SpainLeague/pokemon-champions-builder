package com.spainleague.pokemonbuilder.domain.defense

enum class PokemonType(val displayNameEs: String) {
    NORMAL("Normal"), FIRE("Fuego"), WATER("Agua"), ELECTRIC("Eléctrico"),
    GRASS("Planta"), ICE("Hielo"), FIGHTING("Lucha"), POISON("Veneno"),
    GROUND("Tierra"), FLYING("Volador"), PSYCHIC("Psíquico"), BUG("Bicho"),
    ROCK("Roca"), GHOST("Fantasma"), DRAGON("Dragón"), DARK("Siniestro"),
    STEEL("Acero"), FAIRY("Hada")
}

enum class DamageCategory { PHYSICAL, SPECIAL, STATUS }
