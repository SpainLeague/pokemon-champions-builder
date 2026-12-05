# Offline catalog

## Current import

The bundled offline catalog now contains: **376 selectable form records, 230 abilities, 522 moves and 178 items**. The 376 entries comprise the cumulative M-A to M-C roster plus 31 M-D forms. M-D learnsets are included from the verified Champions v1.3.0 data snapshot.

The app's catalog is generated locally during development by `tools/import_champions_catalog.py`. The importer appends the confirmed M-D forms and the eight new M-D held items reproducibly, preserving stable source IDs.
The Android app will read the generated `app/src/main/assets/catalog/champions-catalog.json`; it will not call any catalog API at runtime.

Spanish item names for all 178 catalog entries are bundled from the pinned PokéPC Dataset `data/i18n/es-es/items.json` source and merged with the existing Champions item descriptions. The catalog validator rejects missing or English-fallback item names in the Spanish field.

The first source snapshot is pinned to PokéPC Dataset commit `f2cd0720d69da414690f33db89685c283a5da4a3` (MIT). Its raw reference files and the complete MIT license text are retained under `app/src/main/assets/catalog/source/`.

Attribution: **PokéPC Dataset — https://github.com/pokepc/dataset (MIT)**. The source repository also credits Pokémon Showdown, PokéAPI, Project Pokémon, Serebii.net and Bulbapedia. We retain this attribution and do not copy species flavor text or artwork into the catalog.

## Important limits

- The pinned source roster contains 477 raw M-C candidate IDs. The importer filters 132 cosmetic or battle-only variants and retains 345 M-C selectable records (264 standard roster rows plus 81 Mega forms). It then adds nine publicly named M-D entries, for 354 total. The exact filtered IDs are checked by CI against the pinned source roster.
- The script preserves stable form IDs and excludes cosmetic/battle-only variants that are not separate roster choices: gender-only records except Meowstic-F, Indeedee-F and Basculegion-F; Vivillon patterns; Furfrou trims; Alcremie sweet/cream combinations; Florges colours; Castform battle forms; and other battle-only variants. Alternate forms without their own Champions learnset inherit the base species' Champions learnset.
- The 31 M-D form entries are included as selectable records, including the newly eligible species and Mega forms. Their moves come from the Champions v1.3.0 data snapshot and are filtered to moves marked as available in-game. The eight M-D held-item additions are included explicitly; generic base-game items are not added automatically.
- The official M-D announcement says 24 newly available Pokémon and four Mega Evolutions, and directs players to in-game Recruit → Recruit Pokémon → Roster Info for the full list.
- The 264 standard M-C rows and 81 Mega forms are independently cross-checked against the PokéMaps M-C roster reference. This is a community reference, not the final authority; the in-game Roster Info check is still required before marking the entire pool fully verified.
- The MIT license and upstream credits are preserved. MIT covers the source repository's licensed material; it does not grant rights to Pokémon trademarks, characters or other franchise IP. Keep the app private unless redistribution rights are reviewed.

## Update process

1. Review the official in-game regulation roster.
2. Update the pinned source revision and this attribution record when the dataset changes.
3. Run `python tools/import_champions_catalog.py`.
4. Resolve missing records and validate duplicate IDs, forms, abilities, learnsets, types and stats.
5. Only then mark the relevant regulation roster as verified.

Official regulation sources:
- M-A: https://news.pokemon-home.com/en/page/750.html
- M-B: https://champions-news.pokemon-home.com/en/page/777.html
- M-C: https://news.pokemon-home.com/en/page/821.html
- M-D: https://www.pokemon.com/us/news/regulation-set-m-d-is-coming-to-pokemon-champions


### Item artwork

Held-item sprites resolve from canonical English display-name slugs (for example `silkscarf` → `silk-scarf` and `airballoon` → `air-balloon`). Mega stones also try their canonical PokeAPI artwork before legacy sprite fallbacks. Special aliases cover King's Rock, Leek, Latiasite, and Latiosite.

### M-D held items

The eight new held items are included explicitly in the importer: Choice Band, Toxic Orb, Flame Orb, Choice Specs, Weakness Policy, Assault Vest, Adrenaline Orb and Mirror Herb. The four newly permitted Mega Stones (Latiasite, Latiosite, Heatranite and Tatsugirinite) are also present. The validator checks all eight IDs and the expected 178-item total. Items are not added merely because they exist in the generic base-item dataset.
