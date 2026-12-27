# NOVA Launcher Lite — Java Engine Integration Roadmap

**Target branch:** `feature/login-system`  
**Status:** Planning only. No playable Java engine is integrated yet.

This roadmap turns the existing Android/WebView shell into a real Android Minecraft Java launcher. It is intentionally separate from the existing build workflow: a successful shell APK build must never be described as a playable launcher build.

## Current baseline

- Android Activity and packaged WebView UI exist.
- Version and Fabric catalog helpers retrieve metadata, but do not install a complete game.
- Local profile is a display name, not an authenticated Minecraft session.
- Microsoft and Ely.by sign-in are placeholders.
- The launch action does not start Minecraft.
- Existing CI builds the Android shell only.

## Architecture decision

Use a maintained Android Java-launcher engine as the technical foundation rather than trying to implement Minecraft's rendering/runtime stack from scratch. Evaluate the current Amethyst/Pojav-derived codebase and its license, maintenance status, Android SDK/NDK requirements, native submodules, and runtime distribution before selecting a pinned upstream revision.

Keep NOVA's own branding and UI as a separate layer. Integrate engine functionality behind native Kotlin interfaces so the UI does not depend directly on engine internals.

## Milestones and acceptance checks

### 0 — Engine feasibility gate
- Review upstream license and required notices.
- Pin an exact upstream commit; do not build from a floating branch.
- Identify required submodules, NDK/CMake versions, JRE packages, graphics backends, and ABI support.
- Confirm the upstream project can build an unmodified debug APK in a clean environment.
- Record any features that are unavailable or device-dependent.

**Pass condition:** reproducible upstream build instructions and a successful clean baseline build.

### 1 — Native engine integration
- Add the engine as a clearly isolated module or documented source integration.
- Preserve upstream license files and notices.
- Connect NOVA's launch screen to the native engine entry point.
- Add structured progress, cancellation, and error reporting.
- Keep engine-specific code out of the WebView JavaScript.

**Pass condition:** NOVA can open the engine's game screen without claiming a game is installed.

### 2 — Game installation and Java runtime
- Fetch Mojang version metadata and validate downloads.
- Install the selected Minecraft version, libraries, assets, and logging configuration.
- Provision a Java runtime compatible with that Minecraft version and Android ABI.
- Store files in app-scoped game-instance directories.
- Support retryable downloads and clear disk-space/network errors.

**Pass condition:** a clean instance can be installed and its required files verified.

### 3 — Accounts and offline profiles
- Keep offline/local profiles explicitly labelled as offline; they are not Microsoft authentication.
- Implement Microsoft authorization using the supported public-client flow and secure token storage.
- Validate Xbox/Minecraft services and Java entitlement before enabling authenticated online play.
- Add Ely.by only after its OAuth flow and any secret-bearing exchange are safely handled by a trusted backend.
- Never commit client secrets or print access/refresh tokens in logs.

**Pass condition:** account state is validated and accurately reflected in the UI.

### 4 — Fabric and mods
- Resolve Fabric Loader versions against the selected Minecraft version.
- Install Fabric's profile and required libraries.
- Import JARs through Android's Storage Access Framework.
- Inspect Fabric mod metadata and warn about incompatible game/loader versions and missing dependencies.
- Keep separate Vanilla and Fabric instances.

**Pass condition:** a Fabric instance launches and a compatible test mod is detected by the game.

### 5 — Settings and performance
- Connect memory allocation, Java arguments, resolution scale, renderer, and controls to the actual engine.
- Treat FPS as a measured runtime result, not a promised target.
- Test on the intended Android devices and record version, renderer, resolution, and mod set.
- Provide conservative defaults and reset-to-default controls.

**Pass condition:** settings demonstrably affect the running game and survive restart.

### 6 — Release quality
- Add automated tests for metadata parsing, profile generation, download verification, and settings.
- Run a clean CI build for each supported ABI.
- Test fresh install, update, cancellation, low storage, offline startup, and crash recovery.
- Publish an APK only after the game has launched successfully on a physical Android device.
- Keep the shell-only artifact clearly labelled until all release checks pass.

## Immediate blocker

The current GitHub-connected editing/build workflow can inspect and update repository text/source files, but it cannot perform the required recursive upstream clone, native submodule build, physical-device launch, or graphics/runtime validation in this session. Therefore this roadmap can be committed safely, but it does not create a playable APK.

## Branch safety

All NOVA integration work must target `feature/login-system`. Do not commit to `main` as part of this work.
