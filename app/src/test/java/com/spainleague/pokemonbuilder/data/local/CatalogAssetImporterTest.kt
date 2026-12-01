package com.spainleague.pokemonbuilder.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogAssetImporterTest {
    @Test
    fun cosmeticAndBattleOnlyFormsMigrateToSelectableBaseForms() {
        assertEquals("venusaur", CatalogAssetImporter.canonicalSelectableFormId("venusaur-f"))
        assertEquals("castform", CatalogAssetImporter.canonicalSelectableFormId("castform-rainy"))
        assertEquals("alcremie", CatalogAssetImporter.canonicalSelectableFormId("alcremie-ruby-swirl-star"))
        assertEquals("aegislash", CatalogAssetImporter.canonicalSelectableFormId("aegislash-blade"))
        assertEquals("maushold", CatalogAssetImporter.canonicalSelectableFormId("maushold-three"))
    }

    @Test
    fun genuinelySelectableGenderFormsRemainDistinct() {
        assertEquals("meowstic-f", CatalogAssetImporter.canonicalSelectableFormId("meowstic-f"))
        assertEquals("indeedee-f", CatalogAssetImporter.canonicalSelectableFormId("indeedee-f"))
        assertEquals("basculegion-f", CatalogAssetImporter.canonicalSelectableFormId("basculegion-f"))
    }

    @Test
    fun alreadySelectableFormsRemainUnchanged() {
        assertEquals("tauros-paldea-water", CatalogAssetImporter.canonicalSelectableFormId("tauros-paldea-water"))
        assertEquals("rotom-wash", CatalogAssetImporter.canonicalSelectableFormId("rotom-wash"))
        assertEquals("tatsugiri-droopy", CatalogAssetImporter.canonicalSelectableFormId("tatsugiri-droopy"))
    }
}
