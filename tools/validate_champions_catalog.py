#!/usr/bin/env python3
"""Validate the bundled offline Pokémon Champions catalog and M-D additions."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "app/src/main/assets/catalog/champions-catalog.json"
SPRITES = ROOT / "app/src/main/assets/sprites/sprite-manifest.json"

EXPECTED_MC_FORM_ADDITIONS = {"absol-mega-z", "garchomp-mega-z", "lucario-mega-z"}

EXPECTED_MD = {
    "heatran",
    "heatran-mega",
    "dondozo",
    "tatsugiri",
    "tatsugiri-droopy",
    "tatsugiri-stretchy",
    "tatsugiri-mega",
    "tatsugiri-droopy-mega",
    "tatsugiri-stretchy-mega",
}


def main() -> None:
    catalog = json.loads(CATALOG.read_text(encoding="utf-8"))
    sprites = json.loads(SPRITES.read_text(encoding="utf-8"))

    pokemon = catalog["pokemon"]
    ids = [row["formId"] for row in pokemon]
    if len(ids) != len(set(ids)):
        raise SystemExit("Duplicate Pokémon formId in catalog")

    by_id = {row["formId"]: row for row in pokemon}
    missing = EXPECTED_MD - set(by_id)
    if missing:
        raise SystemExit(f"Missing confirmed M-D forms: {sorted(missing)}")

    for form_id in EXPECTED_MC_FORM_ADDITIONS:
        if form_id not in by_id:
            raise SystemExit(f"Missing M-C Mega form: {form_id}")
        if by_id[form_id].get("introducedIn") != "M-C":
            raise SystemExit(f"{form_id} must be introduced in M-C")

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
    for item_id in ("heatranite", "tatsugirinite"):
        if item_id not in item_ids:
            raise SystemExit(f"Missing M-D Mega Stone: {item_id}")

    if catalog.get("status", {}).get("mDComplete") is not False:
        raise SystemExit("M-D must not be marked complete before the full roster is verified")

    print(
        f"Catalog valid: {len(pokemon)} Pokémon forms, "
        f"{len(catalog['abilities'])} abilities, {len(catalog['moves'])} moves, "
        f"{len(catalog['items'])} items; {len(EXPECTED_MD)} confirmed M-D forms."
    )


if __name__ == "__main__":
    main()
