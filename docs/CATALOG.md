# Offline catalog

## Current import

The generated offline snapshot now contains: **486 candidate form records, 222 abilities, 512 usable moves and 168 items**. These counts describe the source snapshot, not the number of unique legal team choices.

The app's catalog is generated locally during development by `tools/import_champions_catalog.py`. The importer appends the nine confirmed M-D forms reproducibly, preserving stable source IDs.
The Android app will read the generated `app/src/main/assets/catalog/champions-catalog.json`; it will not call any catalog API at runtime.

The first source snapshot is pinned to PokéPC Dataset commit `f2cd0720d69da414690f33db89685c283a5da4a3` (MIT). Its raw reference files and the complete MIT license text are retained under `app/src/main/assets/catalog/source/`.

Attribution: **PokéPC Dataset — https://github.com/pokepc/dataset (MIT)**. The source repository also credits Pokémon Showdown, PokéAPI, Project Pokémon, Serebii.net and Bulbapedia. We retain this attribution and do not copy species flavor text or artwork into the catalog.

## Important limits

- The pinned source roster is an M-C snapshot containing 477 candidate form IDs. Its granularity differs from other community roster counts (for example, Pokéos currently reports 402 for M-D), so it is not automatically considered the final selectable pool.
- The script imports source-listed forms and preserves each form ID. Alternate forms without their own Champions learnset inherit the base species' Champions learnset; this fixed 141 empty alternate-form records. Cosmetic and gender variants still require roster-level verification before the entire pool can be marked legal.
- The nine publicly named M-D form entries are included as selectable records: Heatran, Mega Heatran, Dondozo, Tatsugiri Curly/Droopy/Stretchy and their three Mega forms. Their types and reference stats come from the pinned PokéPC source. M-D move lists are deliberately deferred and left empty; this does not block the MC-first release.
- The official M-D announcement says 24 newly available Pokémon and four Mega Evolutions, and directs players to in-game Recruit → Recruit Pokémon → Roster Info for the full list.
- No imported roster entry is marked as fully verified until it has been checked against the in-game roster and Champions-specific battle data.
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
