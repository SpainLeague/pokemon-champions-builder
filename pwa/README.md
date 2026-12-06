# Pokémon Champions Builder — PWA prototype

This is an isolated iPhone/web prototype. It lives under `pwa/` and does not modify the Android application source, Gradle configuration, package, version, or release workflow.

## Included
- Installable web app manifest and service worker.
- Standalone iPhone home-screen experience.
- Existing Android app icon and splash artwork reused as visual assets.
- Responsive dark interface, light-mode toggle, and navigation shell.
- Spanish install hint for Safari: Share → Add to Home Screen.

## Important
This is only the installable shell/prototype. The actual team builder, Pokédex data, tournament results, persistence, and Showdown/VRPastes integrations have not yet been ported. Those features need a separate web implementation and testing on iOS Safari.

## Local preview
Serve this folder over HTTPS or localhost; service workers do not run from `file://`.

## iPhone installation
Open the deployed HTTPS URL in Safari, tap Share, then Add to Home Screen.