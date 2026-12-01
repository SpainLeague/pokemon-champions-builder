# Offline catalog

## Current import

The app's catalog is generated locally during development by `tools/import_champions_catalog.py`.
The Android app will read the generated `app/src/main/assets/catalog/champions-catalog.json`; it will not call any catalog API at runtime.

The first source snapshot is pinned to PokéPC Dataset commit `f2cd0720d69da414690f33db89685c283a5da4a3` (MIT). Its raw reference files and the complete MIT license text are retained under `app/src/main/assets/catalog/source/`.

Attribution: **PokéPC Dataset — https://github.com/pokepc/dataset (MIT)**. The source repository also credits Pokémon Showdown, PokéAPI, Project Pokémon, Serebii.net and Bulbapedia. We retain this attribution and do not copy species flavor text or artwork into the catalog.

## Important limits

- The pinned source roster is an M-C snapshot containing 477 candidate form IDs. Its granularity differs from other community roster counts, so it is not automatically considered the final selectable pool.
- The script imports only source-listed forms and preserves each form ID. Cosmetic and gender variants remain explicitly flagged by their source metadata in the generation process; they must be reconciled before they are exposed as separate team slots.
- M-D is not complete in this source snapshot. Heatran, Mega Heatran, Dondozo and the three Tatsugiri forms plus their Mega forms are recorded as pending, not silently fabricated as complete Pokémon records.
- The official M-D announcement says 24 newly available Pokémon and four Mega Evolutions, and directs players to in-game Recruit → Recruit Pokémon → Roster Info for the full list.
- No imported roster entry is marked as fully verified until it has been checked against the in-game roster and Champions-specific battle data.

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
