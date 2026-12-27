# NOVA Launcher Lite — Fabric and Mods Implementation Plan

## What exists today

The web interface can remember a selected loader label (Vanilla/Fabric) and a list of mod names in browser local storage. This is a planning/profile feature only. It does not install Fabric, download mod files, inspect JARs, or launch Minecraft.

## Required Android-side components

A real Android Java launcher needs a native Android application layer. The web page cannot create the Minecraft game process or safely manage the required files by itself.

Suggested modules:

- `launcher-core`: version profile model, launch configuration, progress/error reporting.
- `version-manifest`: read Mojang version manifests and download the selected version metadata and libraries.
- `java-runtime`: provision and select a compatible Android Java runtime for the selected Minecraft version.
- `fabric-installer`: resolve a Fabric Loader version for a Minecraft version and install the corresponding profile using Fabric's supported installer process.
- `mod-manager`: manage user-selected mod JARs in the selected instance's `mods/` directory.
- `account`: authenticated account/session handling; never treat a typed local username as an authenticated online account.

## Fabric install flow

1. User chooses a Minecraft version.
2. Query Fabric's official meta service for loader versions compatible with that Minecraft version.
3. User selects a loader version, or the launcher chooses a compatible stable release.
4. Resolve and install the Fabric profile and its required libraries.
5. Save the installed profile separately from Vanilla so either can be launched.
6. Verify required files and show a useful error if any download or install step fails.

Do not hard-code a Fabric Loader version as universally compatible. Compatibility depends on the selected Minecraft version.

## Mod management flow

1. Select a game instance and its Minecraft/Fabric profile.
2. Import a mod JAR through Android's Storage Access Framework file picker.
3. Store a copy in that instance's `mods/` directory.
4. Read the mod metadata where possible (for Fabric mods, inspect `fabric.mod.json` inside the JAR).
5. Check declared Minecraft and Fabric Loader compatibility before enabling the mod.
6. Show missing dependencies and incompatible-version warnings; do not silently claim a mod is installed if validation fails.
7. Allow enabling/disabling by moving the file out of or into the active instance's mod directory, preserving the original file.

## Important safeguards

- Treat downloaded JARs as executable code. Only import mods from sources the user trusts.
- Do not bypass Android storage permissions or silently scan unrelated files.
- Verify download checksums where the upstream source publishes them.
- Keep separate game instances to prevent one mod set from breaking another.
- Never bundle Microsoft or Ely.by client secrets in the app.
- Do not show "Installed" until the file is actually present and validated in the selected instance.

## Next engineering milestone

Create the native Android project shell and a testable version-profile model first. Then implement official version metadata downloads, Java runtime provisioning, Fabric profile installation, and finally per-instance mod import/validation. The existing HTML page can remain the lightweight front end, but it is not the game engine.
