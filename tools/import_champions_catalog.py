#!/usr/bin/env python3
"""Build the offline Pokémon Champions catalog from a pinned, MIT-licensed source snapshot.

This tool runs only during development/import. The Android app consumes the generated
JSON asset and never contacts the source repository at runtime.
"""
from __future__ import annotations

import concurrent.futures
import json
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app/src/main/assets/catalog/champions-catalog.json"
SOURCE_REVISION = "f2cd0720d69da414690f33db89685c283a5da4a3"
BASE = f"https://raw.githubusercontent.com/pokepc/dataset/{SOURCE_REVISION}/"

MB_NEW = {
    "vileplume", "qwilfish", "sceptile", "blaziken", "swampert", "mawile",
    "metagross", "staraptor", "musharna", "scolipede", "scrafty", "eelektross",
    "pyroar", "malamar", "barbaracle", "dragalge", "grimmsnarl", "falinks",
    "overqwil", "houndstone", "annihilape", "gholdengo",
}
MC_NEW = {
    "wigglytuff", "persian", "farfetchd", "mrmime", "swalot", "salamence",
    "gogoat", "golisopod", "rillaboom", "cinderace", "inteleon", "thievul",
    "toxtricity", "grapploct", "perrserker", "sirfetchd", "pincurchin",
    "indeedee", "pawmot", "arboliva", "squawkabilly", "mabosstiff", "baxcalibur",
}
# These Z Mega forms were added in M-C even though their base species were already legal.
MC_FORM_ADDITIONS = {"absol-mega-z", "garchomp-mega-z", "lucario-mega-z"}

MD_FORM_OVERRIDES = {
    "heatran": {"nameEs": "Heatran", "nameEn": "Heatran", "formLabelEs": None,
        "introducedIn": "M-D", "isMega": False, "abilities": ["flashfire", "flamebody"]},
    "heatran-mega": {"nameEs": "Mega-Heatran", "nameEn": "Mega Heatran", "formLabelEs": "Mega",
        "introducedIn": "M-D", "isMega": True, "abilities": ["watercompaction"]},
    "dondozo": {"nameEs": "Dondozo", "nameEn": "Dondozo", "formLabelEs": None,
        "introducedIn": "M-D", "isMega": False, "abilities": ["unaware", "oblivious", "waterveil"]},
    "tatsugiri": {"nameEs": "Tatsugiri (Forma Curvada)", "nameEn": "Tatsugiri (Curly Form)", "formLabelEs": "Forma Curvada",
        "introducedIn": "M-D", "isMega": False, "abilities": ["commander", "stormdrain"]},
    "tatsugiri-droopy": {"nameEs": "Tatsugiri (Forma Caída)", "nameEn": "Tatsugiri (Droopy Form)", "formLabelEs": "Forma Caída",
        "introducedIn": "M-D", "isMega": False, "abilities": ["commander", "stormdrain"]},
    "tatsugiri-stretchy": {"nameEs": "Tatsugiri (Forma Extendida)", "nameEn": "Tatsugiri (Stretchy Form)", "formLabelEs": "Forma Extendida",
        "introducedIn": "M-D", "isMega": False, "abilities": ["commander", "stormdrain"]},
    "tatsugiri-mega": {"nameEs": "Mega-Tatsugiri (Forma Curvada)", "nameEn": "Mega Tatsugiri (Curly Form)", "formLabelEs": "Mega · Forma Curvada",
        "introducedIn": "M-D", "isMega": True, "abilities": ["megatatsugirientryboost"]},
    "tatsugiri-droopy-mega": {"nameEs": "Mega-Tatsugiri (Forma Caída)", "nameEn": "Mega Tatsugiri (Droopy Form)", "formLabelEs": "Mega · Forma Caída",
        "introducedIn": "M-D", "isMega": True, "abilities": ["megatatsugirientryboost"]},
    "tatsugiri-stretchy-mega": {"nameEs": "Mega-Tatsugiri (Forma Extendida)", "nameEn": "Mega Tatsugiri (Stretchy Form)", "formLabelEs": "Mega · Forma Extendida",
        "introducedIn": "M-D", "isMega": True, "abilities": ["megatatsugirientryboost"]},
}
MD_FORM_IDS = list(MD_FORM_OVERRIDES.keys())

# Eight held items officially added to the M-D regulation.
# Keep this list explicit: items present in the generic base-game dataset are not
# automatically legal in Pokémon Champions.
MD_ITEM_ADDITIONS = {
    "choiceband": ("Cinta Elección", "Choice Band"),
    "toxicorb": ("Toxisfera", "Toxic Orb"),
    "flameorb": ("Llamasfera", "Flame Orb"),
    "choicespecs": ("Gafas Elección", "Choice Specs"),
    "weaknesspolicy": ("Seguro de Debilidad", "Weakness Policy"),
    "assaultvest": ("Chaleco Asalto", "Assault Vest"),
    "adrenalineorb": ("Nerviosfera", "Adrenaline Orb"),
    "mirrorherb": ("Hierba Copia", "Mirror Herb"),
}

# PokéPC contains simulator forms that are not separate selectable roster entries.
# Keep genuine battle-selectable forms (regional forms, Rotom appliances, sizes,
# gender-specific species forms, Tauros breeds, etc.) and omit cosmetic or in-battle-only variants.
SELECTABLE_GENDER_FORMS = {"meowstic-f", "indeedee-f", "basculegion-f"}
BATTLE_ONLY_FORMS = {"aegislash-blade", "mimikyu-busted", "morpeko-hangry", "palafin-hero"}
OTHER_NONSELECTABLE_FORMS = {"polteageist-antique", "maushold-three", "sinistcha-masterpiece"}


def is_selectable_form(form_id: str) -> bool:
    if form_id.endswith("-f") and form_id not in SELECTABLE_GENDER_FORMS:
        return False
    if form_id.startswith(("vivillon-", "furfrou-", "alcremie-", "florges-", "castform-")):
        return False
    if form_id in BATTLE_ONLY_FORMS or form_id in OTHER_NONSELECTABLE_FORMS:
        return False
    return True


def get_json(path: str):
    request = urllib.request.Request(BASE + path, headers={"User-Agent": "PokemonChampionsBuilder-catalog-import/1.0"})
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.loads(response.read().decode("utf-8"))

def read_local(path: str):
    return json.loads((ROOT / path).read_text(encoding="utf-8"))

def intro_for(form_id: str) -> str:
    # Form-specific Mega releases override the base species' earlier introduction.
    if form_id in MC_FORM_ADDITIONS:
        return "M-C"
    # Regional and ordinary Mega forms inherit their species' first regulation.
    if any(form_id == name or form_id.startswith(name + "-") for name in MC_NEW):
        return "M-C"
    if any(form_id == name or form_id.startswith(name + "-") for name in MB_NEW):
        return "M-B"
    return "M-A"

def translated_name(table, key, fallback):
    entry = table.get(key, {})
    return entry.get("name") or entry.get("formName") or fallback

def main():
    roster = read_local("app/src/main/assets/catalog/source/roster-mc.json")
    es_pokemon = read_local("app/src/main/assets/catalog/source/es-es/pokemon-base.json")
    en_pokemon = read_local("app/src/main/assets/catalog/source/en-us/pokemon-base.json")
    es_forms = read_local("app/src/main/assets/catalog/source/es-es/pokemon.json")
    en_forms = {}  # English base names are sufficient; form labels are translated separately in Spanish.
    es_moves = read_local("app/src/main/assets/catalog/source/es-es/moves.json")
    en_moves = read_local("app/src/main/assets/catalog/source/en-us/moves.json")
    es_abilities = read_local("app/src/main/assets/catalog/source/es-es/abilities.json")
    en_abilities = read_local("app/src/main/assets/catalog/source/en-us/abilities.json")
    es_items = read_local("app/src/main/assets/catalog/source/es-es/items.json")
    en_items = read_local("app/src/main/assets/catalog/source/en-us/items.json")
    base_moves = {x["id"]: x for x in read_local("app/src/main/assets/catalog/source/moves-base.json")}
    base_abilities = {x["id"]: x for x in read_local("app/src/main/assets/catalog/source/abilities-base.json")}
    base_items = {x["id"]: x for x in read_local("app/src/main/assets/catalog/source/items-base.json")}
    champions_moves = {x["id"]: x for x in read_local("app/src/main/assets/catalog/source/moves-mc.json")}
    champions_items = {x["id"]: x for x in read_local("app/src/main/assets/catalog/source/items-mc.json")}

    def load_pokemon(form_id):
        base = get_json(f"data/pokemon/{form_id}.json")
        try:
            champions = get_json(f"data/mods/champions/pokemon/{form_id}.json")
        except Exception:
            champions = {}
        es_entry = es_pokemon.get(form_id, {})
        en_entry = en_pokemon.get(form_id, {})
        es_form = es_forms.get(form_id, {})
        en_form = en_forms.get(form_id, {})
        base_es = es_entry.get("name") or es_entry.get("formName") or form_id
        base_en = en_entry.get("name") or en_entry.get("formName") or form_id
        label_es = es_form.get("formName")
        label_en = en_form.get("formName")
        name_es = es_entry.get("name") or (f"{base_es} ({label_es})" if label_es else base_es)
        name_en = en_entry.get("name") or (f"{base_en} ({label_en})" if label_en else base_en)
        abilities = [base.get("ability1"), base.get("ability2"), base.get("abilityHidden")]
        abilities = list(dict.fromkeys(x for x in abilities if x))
        learnset = champions.get("learnset", [])
        # Cosmetic, regional and Mega forms inherit the Champions learnset from
        # their canonical base species when the form-specific record has none.
        # This is still Champions data (not a main-series learnset).
        if not learnset:
            base_species = base.get("baseSpecies") or form_id
            if base_species != form_id:
                try:
                    learnset = get_json(
                        f"data/mods/champions/pokemon/{base_species}.json"
                    ).get("learnset", [])
                except Exception:
                    learnset = []
        return {
            "formId": form_id,
            "speciesId": base.get("dexNum", 0),
            "nationalDex": base.get("dexNum", 0),
            "nameEs": name_es,
            "nameEn": name_en,
            "formLabelEs": label_es,
            "primaryType": base.get("type1", "normal"),
            "secondaryType": base.get("type2"),
            "hp": base.get("baseHp", 1),
            "attack": base.get("baseAtk", 1),
            "defense": base.get("baseDef", 1),
            "specialAttack": base.get("baseSpAtk", 1),
            "specialDefense": base.get("baseSpDef", 1),
            "speed": base.get("baseSpeed", 1),
            "introducedIn": intro_for(form_id),
            "isMega": bool(base.get("isMega")),
            "spriteKey": form_id,
            "abilities": abilities,
            "moves": learnset,
            "sourceStatus": "candidate_needs_roster_crosscheck",
            "sourceId": "pokepc-dataset",
        }

    forms = []
    errors = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=12) as pool:
        selectable_ids = [form_id for form_id in roster["pokemon"] if is_selectable_form(form_id)]
        futures = {pool.submit(load_pokemon, form_id): form_id for form_id in selectable_ids}
        for future in concurrent.futures.as_completed(futures):
            form_id = futures[future]
            try:
                forms.append(future.result())
            except Exception as error:
                errors.append({"id": form_id, "error": str(error)})
    # Add every publicly confirmed M-D form using stable IDs from the pinned MIT data source.
    # The M-D announcement confirms legality; Champions learnsets for these newcomers remain
    # explicitly unverified until a Champions-specific source is available.
    existing_ids = {x["formId"] for x in forms}
    for form_id in MD_FORM_IDS:
        if form_id in existing_ids:
            continue
        record = load_pokemon(form_id)
        record.update(MD_FORM_OVERRIDES[form_id])
        record["moves"] = []
        record["sourceStatus"] = "confirmed_md_identity_stats_and_types_from_pokepc_battle_reference_moves_unverified"
        record["movesStatus"] = "unverified_champions_learnset"
        forms.append(record)
    forms.sort(key=lambda x: (x["nationalDex"], x["formId"]))
    if errors:
        raise SystemExit("Catalog import incomplete; unresolved Pokémon records: " + json.dumps(errors[:20], ensure_ascii=False))
    form_ids = {x["formId"] for x in forms}

    abilities = []
    for ability_id in roster["abilities"]:
        source = base_abilities.get(ability_id, {})
        abilities.append({
            "abilityId": ability_id,
            "nameEs": translated_name(es_abilities, ability_id, source.get("psName", ability_id)),
            "nameEn": translated_name(en_abilities, ability_id, source.get("psName", ability_id)),
            "descriptionEs": None,
        })

    extra_abilities = {
        "watercompaction": ("Hidrorrefuerzo", "Water Compaction",
            "Aumenta la Defensa dos niveles al recibir daño de un movimiento de tipo Agua."),
        "waterveil": ("Velo Agua", "Water Veil",
            "Impide que el Pokémon sea quemado."),
        "commander": ("Comandar", "Commander",
            "Si Tatsugiri tiene a Dondozo como aliado activo, se activa el efecto de Comandar."),
        "stormdrain": ("Colector", "Storm Drain",
            "Atrae los movimientos de tipo Agua hacia el Pokémon, lo hace inmune a ellos y aumenta su Ataque Especial."),
        "megatatsugirientryboost": ("Habilidad de Mega-Tatsugiri (nombre pendiente)",
            "Mega Tatsugiri entry boost (provisional)",
            "Aumenta el Ataque Especial un nivel cada vez que entra en combate; nombre oficial pendiente."),
    }
    existing_abilities = {x["abilityId"] for x in abilities}
    for ability_id, names in extra_abilities.items():
        if ability_id not in existing_abilities:
            abilities.append({"abilityId": ability_id, "nameEs": names[0], "nameEn": names[1], "descriptionEs": names[2]})

    moves = []
    for move_id in roster["moves"]:
        source = base_moves.get(move_id, {})
        override = champions_moves.get(move_id, {})
        if override.get("usable") is False:
            continue
        moves.append({
            "moveId": move_id,
            "nameEs": translated_name(es_moves, move_id, source.get("psName", move_id)),
            "nameEn": translated_name(en_moves, move_id, source.get("psName", move_id)),
            "type": source.get("type", "normal"),
            "category": source.get("category", "status"),
            "power": override.get("power", source.get("power")),
            "accuracy": override.get("accuracy", source.get("accuracy")),
            "descriptionEs": None,
        })

    items = []
    item_ids = list(dict.fromkeys([*roster["items"], *MD_ITEM_ADDITIONS.keys()]))
    for item_id in item_ids:
        source = base_items.get(item_id, {})
        override = MD_ITEM_ADDITIONS.get(item_id)
        items.append({
            "itemId": item_id,
            "nameEs": override[0] if override else translated_name(
                es_items, item_id, source.get("psName", item_id)
            ),
            "nameEn": override[1] if override else translated_name(
                en_items, item_id, source.get("psName", item_id)
            ),
            "descriptionEs": None,
            "spriteKey": item_id,
        })

    extra_items = {
        "heatranite": ("Heatranita", "Heatranite"),
        "tatsugirinite": ("Tatsugirita", "Tatsugirinite"),
        "latiasite": ("Latiasita", "Latiasite"),
        "latiosite": ("Latiosita", "Latiosite"),
    }
    existing_items = {x["itemId"] for x in items}
    for item_id, names in extra_items.items():
        if item_id not in existing_items:
            items.append({"itemId": item_id, "nameEs": names[0], "nameEn": names[1],
                          "descriptionEs": "Permite megaevolucionar a la forma correspondiente.",
                          "spriteKey": item_id})

    catalog = {
        "schemaVersion": 1,
        "source": {
            "repository": "https://github.com/pokepc/dataset",
            "revision": SOURCE_REVISION,
            "license": "MIT",
            "licenseFile": "app/src/main/assets/catalog/source/LICENSE-pokepc.txt",
            "retrievedAt": "2026-12-01",
            "attribution": "PokéPC Dataset — https://github.com/pokepc/dataset (MIT). See repository credits for upstream data sources.",
        },
        "status": {
            "snapshotRegulation": "M-C + confirmed M-D additions",
            "pokemonCandidateCount": len(forms),
            "mDConfirmedAdditionsIncluded": True,
            "mDComplete": False,
            "legalRosterVerifiedInGame": False,
            "notes": "Cumulative M-A to M-C candidate roster plus nine publicly confirmed M-D forms. Newcomer Champions learnsets remain unverified; the full M-D list of 24 new Pokémon and four Mega Evolutions still requires in-game roster cross-check.",
        },
        "pokemon": forms,
        "abilities": abilities,
        "moves": moves,
        "items": items,
        "pendingMdAdditions": [],
    }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(catalog, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {OUT} — {len(forms)} Pokémon forms, {len(abilities)} abilities, {len(moves)} moves, {len(items)} items.")

if __name__ == "__main__":
    main()
