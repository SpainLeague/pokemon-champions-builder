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
- Pokémon and item sprite URL resolution with remote fallback sources; current manifest maps 240 Pokémon, 93 regular items and 31 Mega Stones. Mega fallback URLs now use stable form IDs.
- Showdown paste import and export from the team editor (English names, Level 50); import maps known Pokémon, items, abilities and moves, without importing EVs or natures.
- No EV editor, EV optimizer or nature selector. Export does not add a default nature or EV spread.

## Not yet complete / cannot be truthfully marked verified

1. **M-D roster scope:** the nine publicly named form entries are selectable (Heatran, Mega Heatran, Dondozo, three Tatsugiri forms and three Mega Tatsugiri forms). Additional announced M-D additions remain pending an authoritative in-game roster; M-D move lists are intentionally deferred and are not a release blocker.
2. **Champions-specific data verification:** M-D move lists are intentionally out of scope and remain empty. For M-A through M-C, 141 alternate forms inherit the Champions learnset of their canonical base species; the 345-form M-C selectable catalog has been cross-checked against an independent community roster reference, but final in-game legality verification remains pending. Three M-C Z Mega forms have been corrected to become available from M-C rather than M-A.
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
