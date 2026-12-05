#!/usr/bin/env python3
"""Validate the bundled offline Pokémon Champions catalog and M-D additions."""
from __future__ import annotations

import json
from pathlib import Path

from import_champions_catalog import is_selectable_form

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "app/src/main/assets/catalog/champions-catalog.json"
SPRITES = ROOT / "app/src/main/assets/sprites/sprite-manifest.json"
SOURCE_ROSTER = ROOT / "app/src/main/assets/catalog/source/roster-mc.json"

EXPECTED_MC_FORM_ADDITIONS = {"absol-mega-z", "garchomp-mega-z", "lucario-mega-z"}
NONSELECTABLE_IDS = {"aegislash-blade", "mimikyu-busted", "morpeko-hangry", "palafin-hero",
                     "polteageist-antique", "maushold-three", "sinistcha-masterpiece"}

EXPECTED_MD = {
    "heatran", "heatran-mega", "dondozo",
    "tatsugiri", "tatsugiri-droopy", "tatsugiri-stretchy",
    "tatsugiri-mega", "tatsugiri-droopy-mega", "tatsugiri-stretchy-mega",
    "grumpig", "flygon", "zangoose", "seviper", "kecleon",
    "regirock", "regice", "registeel", "latias", "latias-mega",
    "latios", "latios-mega", "porygon-z", "regigigas", "cryogonal",
    "cobalion", "terrakion", "virizion",     "regieleki", "regidrago", "grafaiai", "flamigo",
}


def main() -> None:
    catalog = json.loads(CATALOG.read_text(encoding="utf-8"))
    sprites = json.loads(SPRITES.read_text(encoding="utf-8"))

    pokemon = catalog["pokemon"]
    source_roster = json.loads(SOURCE_ROSTER.read_text(encoding="utf-8"))
    expected_mc_ids = {form_id for form_id in source_roster["pokemon"] if is_selectable_form(form_id)}
    actual_mc_ids = {row["formId"] for row in pokemon if row.get("introducedIn") != "M-D"}
    if len(expected_mc_ids) != 345:
        raise SystemExit(f"Expected 345 selectable M-C source forms after curation, found {len(expected_mc_ids)}")
    if actual_mc_ids != expected_mc_ids:
        missing_ids = sorted(expected_mc_ids - actual_mc_ids)
        extra_ids = sorted(actual_mc_ids - expected_mc_ids)
        raise SystemExit(f"Selectable M-C roster mismatch; missing={missing_ids[:20]}, extra={extra_ids[:20]}")
    ids = [row["formId"] for row in pokemon]
    if len(ids) != len(set(ids)):
        raise SystemExit("Duplicate Pokémon formId in catalog")

    by_id = {row["formId"]: row for row in pokemon}
    if len(pokemon) != 376:
        raise SystemExit(f"Expected 376 selectable forms (264 M-C roster rows + 81 M-C Megas + 31 M-D forms), found {len(pokemon)}")
    if any(form_id in by_id for form_id in NONSELECTABLE_IDS):
        raise SystemExit("Battle-only or non-selectable form found in the app catalog")
    if any(row["formId"].endswith("-f") and row["formId"] not in {"meowstic-f", "indeedee-f", "basculegion-f"} for row in pokemon):
        raise SystemExit("Cosmetic gender variant found in selectable catalog")
    for prefix in ("vivillon-", "furfrou-", "alcremie-", "florges-", "castform-"):
        if any(row["formId"].startswith(prefix) for row in pokemon):
            raise SystemExit(f"Cosmetic or battle-only form found: {prefix}")
    missing = EXPECTED_MD - set(by_id)
    if missing:
        raise SystemExit(f"Missing confirmed M-D forms: {sorted(missing)}")

    for form_id in EXPECTED_MC_FORM_ADDITIONS:
        if form_id not in by_id:
            raise SystemExit(f"Missing M-C Mega form: {form_id}")
        if by_id[form_id].get("introducedIn") != "M-C":
            raise SystemExit(f"{form_id} must be introduced in M-C")

    mc_forms = [row for row in pokemon if row.get("introducedIn") == "M-C"]
    if len(mc_forms) != 35:
        raise SystemExit(f"Expected 35 M-C forms (29 selectable roster entries + 6 Mega forms), found {len(mc_forms)}")

    for form_id in EXPECTED_MD:
        row = by_id[form_id]
        if row.get("introducedIn") != "M-D":
            raise SystemExit(f"{form_id} must be introduced in M-D")
        for field in ("nameEs", "nameEn", "primaryType", "hp", "attack", "defense",
                      "specialAttack", "specialDefense", "speed", "abilities", "moves"):
            if field not in row:
                raise SystemExit(f"{form_id} is missing {field}")
        if row.get("movesStatus") != "unverified_champions_learnset":
            raise SystemExit(f"{form_id} must keep its learnset verification status explicit")

    missing_mc_moves = [
        row["formId"] for row in pokemon
        if row.get("introducedIn") != "M-D" and not row.get("moves")
    ]
    if missing_mc_moves:
        raise SystemExit(
            "M-A/M-B/M-C forms must inherit Champions learnsets from their base species: "
            + ", ".join(missing_mc_moves[:20])
        )

    ability_ids = {row["abilityId"] for row in catalog["abilities"]}
    missing_ability_refs = sorted({
        ability for row in pokemon for ability in row.get("abilities", [])
        if ability not in ability_ids
    })
    if missing_ability_refs:
        raise SystemExit("Missing ability records: " + ", ".join(missing_ability_refs))

    item_ids = {row["itemId"] for row in catalog["items"]}
    for ability_id in ("watercompaction", "megatatsugirientryboost", "waterveil", "commander", "stormdrain"):
        if ability_id not in ability_ids:
            raise SystemExit(f"Missing M-D ability: {ability_id}")
    for item_id in ("heatranite", "tatsugirinite", "latiasite", "latiosite"):
        if item_id not in item_ids:
            raise SystemExit(f"Missing M-D Mega Stone: {item_id}")

    expected_md_items = {
        "choiceband", "toxicorb", "flameorb", "choicespecs",
        "weaknesspolicy", "assaultvest", "adrenalineorb", "mirrorherb",
    }
    missing_md_items = expected_md_items - item_ids
    if missing_md_items:
        raise SystemExit(f"Missing confirmed M-D held items: {sorted(missing_md_items)}")
    missing_item_names = [row["itemId"] for row in catalog["items"] if not row.get("nameEs")]
    if missing_item_names:
        raise SystemExit("Items missing Spanish names: " + ", ".join(missing_item_names))
    untranslated_item_names = [row["itemId"] for row in catalog["items"] if row.get("nameEs") == row.get("nameEn")]
    if untranslated_item_names:
        raise SystemExit("Items still using English names in Spanish catalog: " + ", ".join(untranslated_item_names))

    if len(catalog["items"]) != 178:
        raise SystemExit(f"Expected 178 items (166 M-C + 8 M-D + 4 Mega Stones), found {len(catalog['items'])}")

    if catalog.get("status", {}).get("mDComplete") is not True:
        raise SystemExit("M-D must be marked complete once all confirmed roster forms are included")

    print(
        f"Catalog valid: {len(pokemon)} Pokémon forms, "
        f"{len(catalog['abilities'])} abilities, {len(catalog['moves'])} moves, "
        f"{len(catalog['items'])} items; {len(EXPECTED_MD)} confirmed M-D forms."
    )


if __name__ == "__main__":
    main()
