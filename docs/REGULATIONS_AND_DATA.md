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

The current policy contains the user-requested confirmed entries:
- Heatran and Mega Heatran;
- Dondozo;
- Tatsugiri Curly, Droopy and Stretchy forms;
- the three corresponding Mega Tatsugiri forms.

These are the nine form records currently represented in the policy. They are **not** claimed to be the complete M-D additions. The official announcement states 24 new Pokémon and four Mega Evolutions; the remaining entries must be verified against the in-game roster before importing them.

## Import acceptance checks

Before a catalog release:
1. Compare the full legal form list with the in-game regulation roster.
2. Confirm base and Mega forms are separate records only where the game treats them as selectable forms.
3. Do not duplicate cosmetic-only variants that do not alter selectable battle data.
4. Verify each form's Champions types, stats and ability; do not assume main-series values where Champions differs.
5. Verify move learnsets against the Champions move database and mark transfer-only moves.
6. Confirm the new regulation contains every previously legal form unless the official rules say otherwise.
7. Run duplicate-ID, missing-field, type-chart and ability-interaction tests.
