# Pokémon Champions Builder

Android team-building app for Pokémon Champions. This repository is independent from the Torneo 0% tournament website.

## Development branch

Current work: `feature/android-app-foundation`

The `main` branch is intentionally not being changed during this development phase.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- Room for local/offline teams and catalog storage
- DataStore for app preferences and active regulation
- Gradle / Android Gradle Plugin
- Minimum Android API 26

## Current implementation

- Android app module and Compose entry point.
- Bottom navigation for **Equipos**, **Consejos** and **Pokédex**.
- Local Room database schema for teams, six team slots, Pokémon forms, abilities, moves, items and regulation metadata.
- One-time Room import from the bundled catalog JSON; the app does not query an external catalog at runtime.
- Team creation, local team listing and six-slot team editor with per-team regulation.
- Pokémon, ability, item and four-move selection per slot; team data persists locally.
- In-editor validation for six-member limit, duplicate held items and regulation availability.
- Team defensive coverage view showing weaknesses, resistances, immunities and redirection.
- Pokédex search by Pokémon name, ability or move, with M-C / M-D selector.
- Offline catalog snapshot imported into the app assets: 486 candidate form records, 219 abilities, 512 usable moves and 168 items, including the nine publicly confirmed M-D forms. The candidate roster is not yet a verified M-D legality list.
- Complete 18-type effectiveness chart.
- Defensive analysis with type interactions and a first catalog of defensive ability effects, including immunities, damage reduction, move-category effects and redirection metadata.
- Initial recommendation screen with three ranked candidates, ability variants, defensive coverage and learnable move-type coverage.
- Pokédex detail dialog with base stats, abilities and imported learnset.
- Sprite resolver reusing the tournament sprite manifest for known Pokémon and Mega Stones, with remote fallbacks.
- Team validation for six slots, duplicate held items and regulation availability.
- English Level 50 Showdown export integrated into the team editor; no EV editor, EV optimizer or nature selector is included.
- Cumulative regulation policy and nine selectable confirmed M-D forms: Heatran, Mega Heatran, Dondozo, three Tatsugiri forms and their three Mega forms.
- Unit tests for key type/ability interactions.
- GitHub Actions workflow for Android assembly and unit tests.

## Important status

This is an active development build, **not yet a finished release**. The nine publicly confirmed M-D forms are now in the bundled catalog; the full M-D roster and Champions-specific learnsets for these additions still require verification. The nine new forms currently have no move options in the picker until those learnsets are sourced. Defensive and recommendation scoring are first-pass implementations and need battle-by-battle validation. Sprite URLs are remote, so sprites require connectivity. The app still needs end-to-end testing on a physical Android device and a release build. The current M-D policy entries do not claim to represent all announced M-D additions. The official announcement confirms 24 newly added Pokémon and four Mega Evolutions but directs players to the in-game roster for the complete list; unverified entries are deliberately not fabricated.

See [regulation and catalog data policy](docs/REGULATIONS_AND_DATA.md) for sources and verification rules.

## Build

Open the repository root in Android Studio with JDK 17 and Android SDK 36 installed. The CI workflow also runs:

```bash
gradle assembleDebug testDebugUnitTest
```

On a successful CI run, the debug APK is uploaded as a GitHub Actions artifact.
