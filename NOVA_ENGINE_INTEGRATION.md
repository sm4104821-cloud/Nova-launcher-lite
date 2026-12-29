# NOVA Minecraft Engine Integration

## Current status

The `nova-android/` app is currently a launcher UI prototype. It can show the official version list and save version metadata, a local profile name, a RAM preference, and a selected mods folder. It does **not** yet contain a working Minecraft Java runtime, native renderer, complete library/assets installer, or game launch pipeline. The Play action must remain disabled or clearly marked unavailable until those pieces are connected and tested.

## Engine baseline

The upstream project selected for the Android Java Edition engine is **Amethyst-Android**:

- Repository: https://github.com/AngelAuraMC/Amethyst-Android
- License: GNU LGPL v3 (review and comply with the complete license and notices before redistributing modified binaries/source).
- Upstream supports Minecraft Java Edition and Fabric/Forge. Its repository documents a recursive clone and the Gradle task `:app_pojavlauncher:assembleDebug`.
- Upstream build documentation: https://github.com/AngelAuraMC/Amethyst-Android#building

Do not copy isolated runtime helper classes into NOVA and claim that this is engine integration. Amethyst depends on native code, submodules, runtime assets, and build configuration.

## Required integration stages

1. **Pin and vendor the engine source**: choose a specific reviewed Amethyst commit/tag, clone it recursively (including submodules), preserve upstream license notices, and record the exact revision in this document.
2. **Build the engine independently**: use a Linux CI runner with a configured JDK and Android SDK/NDK; build the upstream Android target exactly as documented. Confirm the produced APK and native libraries are valid before changing NOVA.
3. **Choose the app architecture**: integrate the engine as an Android Gradle module or maintain a clearly separated engine module. Avoid launching a second app through an undocumented intent as a substitute for integration.
4. **Connect NOVA UI to engine APIs**: profile selection, version selection, Java runtime selection, game directory, renderer, input, and launch/log callbacks must be wired to real engine interfaces.
5. **Connect mod management**: install Fabric/Forge through supported engine mechanisms and ensure the selected mods directory is the directory actually used by the launched instance.
6. **Connect performance settings**: map NOVA RAM and renderer options to engine-supported settings; reject unsupported values and show the effective configuration.
7. **Validate on device**: install the debug APK on ARM64 Android, launch a clean vanilla version, then test a Fabric instance, keyboard/mouse input, world loading, and logs. Do not describe the launcher as playable until these checks pass.

## Build command documented by upstream

```bash
git clone --recursive https://github.com/AngelAuraMC/Amethyst-Android.git
cd Amethyst-Android
./gradlew :app_pojavlauncher:assembleDebug
```

The upstream README notes that a JDK/JAVA_HOME is required and that the repository must not be cloned into a path containing spaces. A successful upstream build alone is **not** a NOVA-integrated build.

## Acceptance checklist

- [ ] Engine source pinned and license notices preserved
- [ ] Recursive submodules and native dependencies available in CI
- [ ] Upstream engine builds successfully
- [ ] NOVA UI launches the engine in-process through a documented interface
- [ ] Vanilla Minecraft launches and reaches a world on ARM64 Android
- [ ] Fabric installation and mod loading verified
- [ ] Mods folder and selected profile are actually used by the game
- [ ] RAM/performance controls map to effective engine settings
- [ ] Keyboard/mouse input and game logs verified
- [ ] Final APK installed and tested on a physical device

## Honesty rule

Until the acceptance checklist is complete, label generated APKs as prototypes and never advertise them as a working Minecraft launcher.
