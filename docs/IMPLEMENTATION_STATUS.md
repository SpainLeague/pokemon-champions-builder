# Implementation status

This branch is an active Android development build, not a finished release.

## Implemented in the current branch

- Bottom navigation for Teams, Advice and Pokédex.
- Local Room storage for teams, six team slots and the imported catalogue.
- Per-team regulation selection (M-A through M-D).
- Pokémon, ability, held-item and four-move selection.
- In-editor checks for team size, duplicate held items and regulation introduction.
- Defensive team coverage by attacking type, including type effectiveness, supported ability immunities/reductions and redirection.
- Initial team recommendations using defensive coverage, ability options and learnable move types.
- Pokédex search, type filtering and detail views for stats, abilities and imported moves.
- Pokémon and item sprite URL resolution with remote fallback sources.
- Showdown export from the team editor (English names, Level 50).
- No EV editor, EV optimizer or nature selector. Export does not add a default nature or EV spread.

## Not yet complete / cannot be truthfully marked verified

1. **Complete legal M-D roster:** the official announcement confirms 24 newly added Pokémon and four Mega Evolutions but directs players to the in-game Roster Info for the full list. Only the nine specifically identified forms are tracked as confirmed additions in this project. The full remaining roster must be checked against the game; unknown entries must not be fabricated.
2. **Champions-specific data verification:** every form's stats, ability, learnset, Mega details and item compatibility needs in-game or otherwise authoritative validation. The bundled snapshot is a candidate dataset, not a certified legal roster.
3. **Defensive mechanics:** the current engine covers a useful first group of type-based abilities and selected move properties. It does not yet model every stateful, field, priority, redirection, stat-stage or battle-order interaction. Recommendation scoring is preliminary, not a battle simulator.
4. **Sprite completeness:** the manifest contains a curated subset and fallback URLs. It is not a guarantee that every Champions form, Mega and item image resolves; remote images require internet access.
5. **End-to-end QA:** install and exercise the app on a physical Android device, check persistence across restarts, test regulation changes and verify all pickers/export workflows.
6. **Release packaging:** generate and test a release-signed APK/AAB after QA. A successful debug CI build alone is not a release.

## Explicitly out of scope unless requested

- EV editor or automatic EV optimizer.
- Nature selector.
- Changes to the separate Torneo 0% tournament website/repository.

## Safe development boundary

All work stays on `feature/android-app-foundation`. Do not merge or deploy to `main` without explicit authorization. The tournament website repository is not a target for this project.
