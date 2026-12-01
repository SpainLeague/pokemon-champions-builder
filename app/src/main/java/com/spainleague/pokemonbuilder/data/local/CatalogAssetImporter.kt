package com.spainleague.pokemonbuilder.data.local

import android.content.Context
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

/** Refreshes the bundled catalog idempotently. The app does not contact the data source at runtime. */
object CatalogAssetImporter {
    private val preservedGenderForms = setOf("meowstic-f", "indeedee-f", "basculegion-f")
    private val retiredFormAliases = mapOf(
        "aegislash-blade" to "aegislash",
        "mimikyu-busted" to "mimikyu",
        "morpeko-hangry" to "morpeko",
        "palafin-hero" to "palafin",
        "polteageist-antique" to "polteageist",
        "maushold-three" to "maushold",
        "sinistcha-masterpiece" to "sinistcha"
    )

    internal fun canonicalSelectableFormId(formId: String): String {
        retiredFormAliases[formId]?.let { return it }
        if (formId.endsWith("-f") && formId !in preservedGenderForms) {
            return formId.removeSuffix("-f")
        }
        listOf("vivillon-", "furfrou-", "alcremie-", "florges-", "castform-").firstOrNull {
            formId.startsWith(it)
        }?.let { return it.removeSuffix("-") }
        return formId
    }

    suspend fun importCatalog(context: Context, database: PokemonBuilderDatabase) {
        val dao = database.pokemonCatalogDao()

        val source = context.assets.open("catalog/champions-catalog.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(source)

        val abilities = root.array("abilities").map { row ->
            PokemonAbilityEntity(
                abilityId = row.getString("abilityId"),
                nameEs = row.getString("nameEs"),
                nameEn = row.getString("nameEn"),
                descriptionEs = row.nullableString("descriptionEs")
            )
        }
        val moves = root.array("moves").map { row ->
            PokemonMoveEntity(
                moveId = row.getString("moveId"),
                nameEs = row.getString("nameEs"),
                nameEn = row.getString("nameEn"),
                type = row.optString("type", "normal"),
                category = row.optString("category", "status"),
                power = row.nullableInt("power"),
                accuracy = row.nullableInt("accuracy"),
                descriptionEs = row.nullableString("descriptionEs")
            )
        }
        val items = root.array("items").map { row ->
            PokemonItemEntity(
                itemId = row.getString("itemId"),
                nameEs = row.getString("nameEs"),
                nameEn = row.getString("nameEn"),
                descriptionEs = row.nullableString("descriptionEs"),
                spriteKey = row.nullableString("spriteKey")
            )
        }

        val forms = mutableListOf<PokemonFormEntity>()
        val formAbilities = mutableListOf<FormAbilityEntity>()
        val formMoves = mutableListOf<FormMoveEntity>()
        val formRegulations = mutableListOf<FormRegulationEntity>()
        root.array("pokemon").forEach { row ->
            val formId = row.getString("formId")
            val introducedIn = row.optString("introducedIn", "M-A")
            forms += PokemonFormEntity(
                formId = formId,
                speciesId = row.optInt("speciesId"),
                nationalDex = row.optInt("nationalDex"),
                nameEs = row.getString("nameEs"),
                nameEn = row.getString("nameEn"),
                formLabelEs = row.nullableString("formLabelEs"),
                primaryType = row.optString("primaryType", "normal"),
                secondaryType = row.nullableString("secondaryType"),
                hp = row.optInt("hp", 1),
                attack = row.optInt("attack", 1),
                defense = row.optInt("defense", 1),
                specialAttack = row.optInt("specialAttack", 1),
                specialDefense = row.optInt("specialDefense", 1),
                speed = row.optInt("speed", 1),
                introducedIn = introducedIn,
                isMega = row.optBoolean("isMega"),
                spriteKey = row.optString("spriteKey", formId)
            )
            row.stringArray("abilities").forEachIndexed { index, abilityId ->
                formAbilities += FormAbilityEntity(formId, abilityId, index)
            }
            row.stringArray("moves").forEach { moveId ->
                formMoves += FormMoveEntity(formId, moveId)
            }
            val first = REGULATION_ORDER.indexOf(introducedIn).coerceAtLeast(0)
            REGULATION_ORDER.drop(first).forEach { regulationId ->
                formRegulations += FormRegulationEntity(formId, regulationId)
            }
        }

        val teamDao = database.teamDao()
        val validFormIds = forms.map { it.formId }.toSet()
        val abilitiesByForm = formAbilities.groupBy { it.formId }
            .mapValues { (_, rows) -> rows.map { it.abilityId }.toSet() }
        val movesByForm = formMoves.groupBy { it.formId }
            .mapValues { (_, rows) -> rows.map { it.moveId }.toSet() }

        database.withTransaction {
            // Migrate saved teams before replacing catalog rows. Removed cosmetic/battle-only
            // variants collapse to their selectable base form; unknown references become empty slots.
            val migratedSlots = teamDao.getAllSlots().mapNotNull { slot ->
                val oldFormId = slot.formId ?: return@mapNotNull null
                if (oldFormId in validFormIds) {
                    val allowedAbilities = abilitiesByForm[oldFormId].orEmpty()
                    val allowedMoves = movesByForm[oldFormId].orEmpty()
                    slot.copy(
                        abilityId = slot.abilityId?.takeIf { it in allowedAbilities },
                        move1Id = slot.move1Id?.takeIf { it in allowedMoves },
                        move2Id = slot.move2Id?.takeIf { it in allowedMoves },
                        move3Id = slot.move3Id?.takeIf { it in allowedMoves },
                        move4Id = slot.move4Id?.takeIf { it in allowedMoves }
                    )
                } else {
                    val canonicalId = canonicalSelectableFormId(oldFormId)
                    if (canonicalId in validFormIds) {
                        slot.copy(
                            formId = canonicalId,
                            abilityId = null,
                            move1Id = null,
                            move2Id = null,
                            move3Id = null,
                            move4Id = null
                        )
                    } else {
                        slot.copy(
                            formId = null,
                            abilityId = null,
                            itemId = null,
                            move1Id = null,
                            move2Id = null,
                            move3Id = null,
                            move4Id = null
                        )
                    }
                }
            }
            teamDao.upsertSlots(migratedSlots)

            // Replace all catalog tables so forms removed from the curated roster cannot linger in Room.
            dao.clearFormAbilities()
            dao.clearFormMoves()
            dao.clearFormRegulations()
            dao.clearForms()
            dao.clearAbilities()
            dao.clearMoves()
            dao.clearItems()
            dao.clearRegulations()
            dao.insertRegulations(
                listOf(
                    RegulationEntity("M-A", "Regulación M-A", null, null),
                    RegulationEntity("M-B", "Regulación M-B", null, null),
                    RegulationEntity("M-C", "Regulación M-C", null, null),
                    RegulationEntity("M-D", "Regulación M-D", null, null)
                )
            )
            dao.insertAbilities(abilities)
            dao.insertMoves(moves)
            dao.insertItems(items)
            dao.insertForms(forms)
            dao.insertFormAbilities(formAbilities)
            dao.insertFormMoves(formMoves)
            dao.insertFormRegulations(formRegulations)
        }
    }

    private val REGULATION_ORDER = listOf("M-A", "M-B", "M-C", "M-D")

    private fun JSONObject.array(name: String): List<JSONObject> {
        val values = optJSONArray(name) ?: JSONArray()
        return (0 until values.length()).mapNotNull { values.optJSONObject(it) }
    }

    private fun JSONObject.stringArray(name: String): List<String> {
        val values = optJSONArray(name) ?: JSONArray()
        return (0 until values.length()).mapNotNull { index ->
            values.optString(index).takeIf { it.isNotBlank() && it != "null" }
        }
    }

    private fun JSONObject.nullableString(name: String): String? =
        if (isNull(name) || !has(name)) null else optString(name).takeIf { it.isNotBlank() }

    private fun JSONObject.nullableInt(name: String): Int? =
        if (isNull(name) || !has(name)) null else optInt(name)
}
