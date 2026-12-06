package com.spainleague.pokemonbuilder.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SpriteUrlResolverTest {
    @Test
    fun compactCatalogIdsResolveToCanonicalPokeApiSlugs() {
        assertEquals("silk-scarf", SpriteUrlResolver.itemSpriteSlug("silkscarf", "Silk Scarf"))
        assertEquals("air-balloon", SpriteUrlResolver.itemSpriteSlug("airballoon", "Air Balloon"))
        assertEquals("absolite-z", SpriteUrlResolver.itemSpriteSlug("absolitez", "Absolite Z"))
        assertEquals("garchompite-z", SpriteUrlResolver.itemSpriteSlug("garchompitez", "Garchompite Z"))
    }

    @Test
    fun exceptionalItemNamesUseKnownSpriteAliases() {
        assertEquals("kings-rock", SpriteUrlResolver.itemSpriteSlug("kingsrock", "King's Rock"))
        assertEquals("stick", SpriteUrlResolver.itemSpriteSlug("leek", "Leek"))
        assertEquals("latiasite", SpriteUrlResolver.itemSpriteSlug("latiasite", "Latiasita"))
        assertEquals("latiosite", SpriteUrlResolver.itemSpriteSlug("latiosite", "Latiosita"))
    }
    @Test
    fun megaSpritesUseShowdownSpeciesMegaOrder() {
        assertEquals(listOf("blastoise-mega", "mega-blastoise"), SpriteUrlResolver.pokemonSpriteSlugCandidates("Mega Blastoise"))
        assertEquals(listOf("swampert-mega", "mega-swampert"), SpriteUrlResolver.pokemonSpriteSlugCandidates("Mega Swampert"))
        assertEquals(listOf("absol-mega-z", "mega-absol-z", "absol-z-mega"), SpriteUrlResolver.pokemonSpriteSlugCandidates("Mega Absol Z"))
    }

    @Test
    fun kommoOUsesShowdownCanonicalSpriteSlug() {
        assertEquals(listOf("kommoo"), SpriteUrlResolver.pokemonSpriteSlugCandidates("Kommo-o"))
    }

    @Test
    fun maleDisplayMarkersDoNotBecomePartOfSpriteSlug() {
        assertEquals(listOf("basculegion"), SpriteUrlResolver.pokemonSpriteSlugCandidates("Basculegion (M)"))
        assertEquals(listOf("gallade"), SpriteUrlResolver.pokemonSpriteSlugCandidates("Gallade (M)"))
    }

}
