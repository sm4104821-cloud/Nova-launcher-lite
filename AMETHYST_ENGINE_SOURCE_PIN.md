# NOVA — Amethyst Engine Source Pin

This file records the upstream source selected for the first engine-integration pass. It is a source reference, not an engine import.

## Selected upstream

- Repository: https://github.com/AngelAuraMC/Amethyst-Android
- Upstream branch inspected: `v3_openjdk`
- Pinned commit inspected: `b0c24f8b7646aeda6dba23bdbb1c71d778ef904f`
- Upstream license: GNU LGPL-3.0
- Upstream Android application module: `:app_pojavlauncher`
- Upstream debug build task: `:app_pojavlauncher:assembleDebug`

Do not track the moving branch in a release build. Revisit and deliberately update this pin after reviewing upstream changes.

## Native integration requirements observed

The upstream repository is a complete Android launcher project, not a small Gradle library. Its root project includes:

- `:app_pojavlauncher`
- `:jre_lwjgl3glfw` and versioned LWJGL subprojects
- `:arc_dns_injector`
- `:MioLibPatcher`
- `:forge_installer`
- `:androidnsbypass`

Its `.gitmodules` declares native/source dependencies for MobileGlues, SDL, sdl2-compat, MioLibPatcher, and androidnsbypass. A recursive source checkout is required.

The inspected upstream app build uses Android Gradle Plugin 9.3.1, compile SDK 37, NDK 27.3.13750724, and a native ndk-build project at `app_pojavlauncher/src/main/jni/Android.mk`. It also expects prebuilt mobile JRE components and custom LWJGL/GLFW support.

## NOVA integration constraints

1. Do not copy only the upstream Kotlin/Java UI files; the native engine, submodules, runtime components, and packaging configuration are required.
2. Keep NOVA work on `feature/login-system`; do not alter `main`.
3. Preserve LGPL-3.0 notices and provide the corresponding source/license obligations for distributed derivative builds.
4. Rebrand package/application IDs and authorities deliberately; do not ship with the upstream Amethyst application ID.
5. Avoid overwriting NOVA's existing WebView shell until a complete engine-backed application build is available.
6. Keep NOVA's current shell build labelled as a shell build. A successful shell build is not evidence that Minecraft starts.

## Next required engineering action

Perform a recursive checkout of the pinned upstream commit in a real Android build workspace, then build its unmodified debug APK as a baseline. Only after that succeeds should the engine be integrated into NOVA and its application identity, UI, account flow, and settings be adapted.

## Current environment limitation

The GitHub file-editing connection can commit text/source files but cannot create a recursive checkout with gitlinks/submodules, run the Android NDK/Gradle native build, or launch the result on a physical device. This source pin is therefore preparation for the integration; it does not claim that the engine has been merged or built.
