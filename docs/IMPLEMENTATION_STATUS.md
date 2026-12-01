# Implementation status

This branch is an active Android development build, not a finished release.

## Implemented in the current branch

- Bottom navigation for Teams, Advice and Pokédex.
- Local Room storage for teams, six team slots and the imported catalogue; bundled catalog refresh on app startup.
- Per-team regulation selection (M-A through M-D).
- Pokémon, ability, held-item and four-move selection.
- In-editor checks for team size, duplicate held items and regulation introduction.
- Defensive team coverage by attacking type, including type effectiveness, supported ability immunities/reductions and redirection.
- Initial team recommendations using defensive coverage, ability options and learnable move types.
- Pokédex and team-picker search by name, ability and move; type filters, sort options and detail views for stats, abilities and imported moves.
- Pokémon and item sprite URL resolution with remote fallback sources; current manifest maps 240 Pokémon, 93 regular items and 31 Mega Stones.
- Showdown paste import and export from the team editor (English names, Level 50); import maps known Pokémon, items, abilities and moves, without importing EVs or natures.
- No EV editor, EV optimizer or nature selector. Export does not add a default nature or EV spread.

## Not yet complete / cannot be truthfully marked verified

1. **Complete legal M-D roster:** the nine publicly confirmed forms are now selectable in the catalog (Heatran, Mega Heatran, Dondozo, three Tatsugiri forms and three Mega Tatsugiri forms). The official announcement confirms 24 new Pokémon and four Mega Evolutions, so the remaining entries must still be checked against in-game Roster Info; unknown entries must not be fabricated.
2. **Champions-specific data verification:** the nine M-D additions have their identities, types, reference stats, abilities and Mega Stones represented. Their Champions-specific learnsets are still unverified and left empty rather than guessed. The app can store these forms in teams and show their stats/abilities, but cannot yet offer a verified move picker for them. For M-A through M-C, 141 alternate forms now inherit the Champions learnset of their canonical base species; the 477-form candidate roster still needs in-game legality cross-check.
3. **Defensive mechanics:** compact Champions ability IDs are now normalized, and the engine covers a broader first group of type-based abilities and selected move properties. It does not yet model every stateful, field, priority, redirection, stat-stage or battle-order interaction. Recommendation scoring is preliminary, not a battle simulator.
4. **Sprite completeness:** the manifest contains 240 Pokémon, 93 regular item and 31 Mega Stone mappings, plus fallback URLs. It is not a guarantee that every Champions form, Mega and item image resolves; remote images require internet access.
5. **End-to-end QA:** install and exercise the app on a physical Android device, check persistence across restarts, test regulation changes and verify all pickers, Showdown import/export and sprite fallbacks.
6. **Release packaging:** generate and test a release-signed APK/AAB after QA. A successful debug CI build alone is not a release.

## Explicitly out of scope unless requested

- EV editor or automatic EV optimizer.
- Nature selector.
- Changes to the separate Torneo 0% tournament website/repository.

## Safe development boundary

All work stays on `feature/android-app-foundation`. Do not merge or deploy to `main` without explicit authorization. The tournament website repository is not a target for this project.
