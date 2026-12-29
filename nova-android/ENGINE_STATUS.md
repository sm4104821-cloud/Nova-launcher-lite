# NOVA Engine Readiness

Status: **prototype only — Minecraft is not launchable yet**.

The Android app build checks only the NOVA interface and Android packaging. It does not prove that Minecraft can start.

## Implemented in the current prototype

- NOVA landscape interface and navigation
- Official Minecraft release metadata lookup/download
- Local display-name profile
- Locally saved RAM preference
- Android folder picker for a mods directory

## Not implemented / not verified

- Java runtime installation and selection
- Minecraft libraries and assets download
- Native game renderer and input bridge
- Real game process launch
- Fabric/Forge installation into the selected game instance
- Applying RAM preference to the game JVM
- Physical-device gameplay validation

## Engine integration direction

Use the separately documented Amethyst-Android integration plan at the repository root. Keep the UI prototype clearly labelled until a real engine is integrated and validated on ARM64 Android.

## Build validation

The `nova-independent-android.yml` workflow builds this Android prototype. A green workflow means the prototype compiles; it does not mean the Minecraft engine is connected.
