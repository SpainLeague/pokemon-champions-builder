# Regulation and catalog data policy

## Authority and update rules

The in-game **Recruit → Recruit Pokémon → Roster Info** screen is the final verification source for the currently usable roster. Official Pokémon HOME / Pokémon Champions announcements are the authority for regulation dates, carry-over rules and newly announced additions.

Third-party databases are useful for cross-checking form names, types and move information, but they must not silently override an official legality decision. Pokémon Showdown data is a reference for validation only, not the source of truth for Pokémon Champions legality or Champions-specific stats and move availability.

Every imported form must record:
- a stable form ID (not a display name);
- National Pokédex number and form/species identity;
- Spanish and English names;
- types, base stats and available abilities;
- the regulation in which it first became legal;
- the source and date used to verify it;
- whether a move is transfer-only, if applicable.

Regulations are cumulative. A form introduced in M-A, M-B or M-C remains available in later sets unless an official rule explicitly removes it. No later regulation import may delete earlier legal forms by default.

## Verified regulation facts

### Regulation M-C
- Official period: 9 September 2026, 02:00 UTC – 2 December 2026, 01:59 UTC.
- The official Pokémon HOME announcement lists six newly permitted Mega Evolutions: Mega Absol Z, Mega Salamence, Mega Garchomp Z, Mega Lucario Z, Mega Golisopod and Mega Baxcalibur.
- Duplicate held items are not allowed.
- The official announcement links to the eligible Pokémon roster and gives the battle timers.

Official source: https://news.pokemon-home.com/en/page/816.html

Cross-check: https://www.serebii.net/pokemonchampions/rankedbattle/regulationm-c.shtml

### Regulation M-D
- Official period: 2 December 2026, 02:00 UTC – 3 March 2027, 01:59 UTC.
- Pokémon eligible in M-A through M-C remain eligible.
- The official announcement says the set adds 24 newly available Pokémon and four Mega Evolutions.
- The public announcement names Heatran, Dondozo and Tatsugiri, plus Mega Heatran and Mega Tatsugiri. It directs players to the in-game Roster Info screen for the complete roster.

Official source: https://www.pokemon.com/us/news/regulation-set-m-d-is-coming-to-pokemon-champions

Cross-check: https://www.serebii.net/pokemonchampions/rankedbattle/regulationm-d.shtml

## M-D additions represented in the current policy

The offline Android catalog now contains the nine publicly named M-D form records:
- Heatran and Mega Heatran;
- Dondozo;
- Tatsugiri Curly, Droopy and Stretchy forms;
- the three corresponding Mega Tatsugiri forms.

These nine records are included in the selectable catalog. Their identity, types and reference base stats are sourced from the pinned PokéPC Dataset snapshot; Mega Heatran's Water Compaction and Mega Tatsugiri's new entry-triggered Special Attack boost are recorded from current M-D reporting. The nine new forms' Champions-specific learnsets are not yet verified, so the move lists remain empty rather than being filled with main-series guesses. They can be added to teams and viewed in the Pokédex, but their move pickers remain incomplete. They are **not** claimed to be the complete M-D additions. The official announcement states 24 new Pokémon and four Mega Evolutions; the remaining entries must be verified against the in-game roster before importing them.

## Import acceptance checks

Before a catalog release:
1. Compare the full legal form list with the in-game regulation roster.
2. Confirm base and Mega forms are separate records only where the game treats them as selectable forms.
3. Do not duplicate cosmetic-only variants that do not alter selectable battle data.
4. Verify each form's Champions types, stats and ability; do not assume main-series values where Champions differs.
5. Verify move learnsets against the Champions move database and mark transfer-only moves.
6. Confirm the new regulation contains every previously legal form unless the official rules say otherwise.
7. Run duplicate-ID, missing-field, type-chart and ability-interaction tests.


## Catalog research started (1 December 2026)

The full regulation roster can be researched without asking the user to type the Pokémon names manually.

### Working roster reference

- Pokéos M-D roster page reports **402 eligible Pokémon/form entries** and includes a searchable roster: https://www.pokeos.com/es/db/games/champions/ranked-battles/regulation-m-d
- Its page confirms the cumulative M-A–M-C carry-over and lists the currently confirmed M-D additions. Treat it as a community-maintained working roster, not the official authority.
- The official Pokémon.com notice remains the legality authority and says the complete list is visible in-game at Recruit → Recruit Pokémon → Roster Info: https://www.pokemon.com/us/news/regulation-set-m-d-is-coming-to-pokemon-champions

### Structured battle-data reference

- The public repository https://github.com/otterlyclueless/pokemon-champions-data provides structured Pokémon roster, stats, moves, abilities, items and learnsets under **CC BY 4.0**.
- Its README labels the dataset as 258 characters and April 2026-era data. It is useful as a structured starting point, but it is not sufficient by itself for the current M-D roster and must not be imported wholesale as if it were current.
- Credit is required if any of its data is incorporated: Pokemon Champions Data — https://github.com/otterlyclueless/pokemon-champions-data (CC BY 4.0).

### Important discrepancy to resolve before import

The sources currently expose different counts and snapshots (Pokéos: 402 eligible entries; the structured CC BY dataset: 258 characters). These counts may use different form granularity and update dates. The importer must reconcile entries by stable form identity and regulation introduction, not by comparing raw counts or matching display names alone.

The initial catalog import will therefore be split into:
1. a regulation legality manifest (which selectable forms are legal in M-A, M-B, M-C and M-D);
2. a Champions battle-data catalog (types, stats, abilities, moves, items and learnsets);
3. source metadata per record (URL, retrieval date, confidence/status and any manual verification note).

No record should be marked fully verified merely because it appears in a community roster. Any unresolved stats, ability or learnset differences must remain flagged for review rather than silently filled with main-series assumptions.
