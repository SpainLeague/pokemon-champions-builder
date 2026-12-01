# Pokémon Champions Builder

Android team-building app for Pokémon Champions. This repository is independent from the Torneo 0% tournament website.

## Development branch

Current work: `feature/android-app-foundation`

The `main` branch is intentionally not being changed during this development phase.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- Room for local/offline teams and catalog storage
- DataStore planned for app preferences and active regulation
- Gradle / Android Gradle Plugin
- Minimum Android API 26

## Current implementation

- Android app module and Compose entry point.
- Bottom navigation for **Equipos**, **Consejos** and **Pokédex**.
- Local Room database schema for teams, six team slots, Pokémon forms, abilities, moves, items and regulation metadata.
- Team creation and local team listing.
- Pokédex search by Pokémon name, ability or move, with M-C / M-D selector (the catalog data still needs importing).
- Complete 18-type effectiveness chart.
- Defensive analysis with type interactions and a first catalog of defensive ability effects, including immunities, damage reduction, move-category effects and redirection metadata.
- Initial recommendation-ranking engine based on team weaknesses, defensive coverage and supplied move coverage.
- Team validation for six slots, duplicate held items and regulation availability.
- English Level 50 Showdown text exporter (domain logic; UI integration remains pending).
- Cumulative regulation policy and the nine M-D form IDs explicitly discussed by the user.
- Unit tests for key type/ability interactions.
- GitHub Actions workflow for Android assembly and unit tests.

## Important status

This is an active development foundation, **not yet a finished or installable release**. The full verified Champions roster, complete move/ability/item catalog, full team editor, recommendation UI, complete catalog import, Showdown export UI, and final Android QA remain to be completed. The current M-D policy entries do not claim to represent all announced M-D additions.

See [regulation and catalog data policy](docs/REGULATIONS_AND_DATA.md) for sources and verification rules.

## Build

Open the repository root in Android Studio with JDK 17 and Android SDK 36 installed. The CI workflow also runs:

```bash
gradle assembleDebug testDebugUnitTest
```

On a successful CI run, the debug APK is uploaded as a GitHub Actions artifact.
