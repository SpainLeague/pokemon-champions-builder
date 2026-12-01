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

PENDING_MD = [
    {"id": "heatran", "nameEs": "Heatran", "status": "needs_champions_data"},
    {"id": "heatran-mega", "nameEs": "Mega-Heatran", "status": "needs_champions_data"},
    {"id": "dondozo", "nameEs": "Dondozo", "status": "needs_champions_data"},
    {"id": "tatsugiri-curly", "nameEs": "Tatsugiri (Forma Curvada)", "status": "needs_champions_data"},
    {"id": "tatsugiri-droopy", "nameEs": "Tatsugiri (Forma Caída)", "status": "needs_champions_data"},
    {"id": "tatsugiri-stretchy", "nameEs": "Tatsugiri (Forma Extendida)", "status": "needs_champions_data"},
    {"id": "mega-tatsugiri-curly", "nameEs": "Mega-Tatsugiri (Forma Curvada)", "status": "needs_champions_data"},
    {"id": "mega-tatsugiri-droopy", "nameEs": "Mega-Tatsugiri (Forma Caída)", "status": "needs_champions_data"},
    {"id": "mega-tatsugiri-stretchy", "nameEs": "Mega-Tatsugiri (Forma Extendida)", "status": "needs_champions_data"},
]

def get_json(path: str):
    request = urllib.request.Request(BASE + path, headers={"User-Agent": "PokemonChampionsBuilder-catalog-import/1.0"})
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.loads(response.read().decode("utf-8"))

def read_local(path: str):
    return json.loads((ROOT / path).read_text(encoding="utf-8"))

def intro_for(form_id: str) -> str:
    # Form IDs are matched by species prefix so regional and Mega forms inherit
    # their species' first regulation unless an official form-specific rule says otherwise.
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
        if not learnset and form_id.endswith("-mega"):
            base_id = form_id[:-5]
            try:
                learnset = get_json(f"data/mods/champions/pokemon/{base_id}.json").get("learnset", [])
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
        futures = {pool.submit(load_pokemon, form_id): form_id for form_id in roster["pokemon"]}
        for future in concurrent.futures.as_completed(futures):
            form_id = futures[future]
            try:
                forms.append(future.result())
            except Exception as error:
                errors.append({"id": form_id, "error": str(error)})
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
    for item_id in roster["items"]:
        source = base_items.get(item_id, {})
        items.append({
            "itemId": item_id,
            "nameEs": translated_name(es_items, item_id, source.get("psName", item_id)),
            "nameEn": translated_name(en_items, item_id, source.get("psName", item_id)),
            "descriptionEs": None,
            "spriteKey": item_id,
        })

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
            "snapshotRegulation": "M-C",
            "pokemonCandidateCount": len(forms),
            "mDComplete": False,
            "legalRosterVerifiedInGame": False,
            "notes": "M-C community dataset snapshot. Do not treat this candidate roster as the final M-D legal pool until cross-checked against in-game Roster Info.",
        },
        "pokemon": forms,
        "abilities": abilities,
        "moves": moves,
        "items": items,
        "pendingMdAdditions": PENDING_MD,
    }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(catalog, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {OUT} — {len(forms)} Pokémon forms, {len(abilities)} abilities, {len(moves)} moves, {len(items)} items.")

if __name__ == "__main__":
    main()
