# Baygan Reimagined — Redesign Plan

1. **Preserve Core & v2.2 Assets**: Room DB, `BayganViewModel`, `SettingsDataStore`, Jalali calendar, plates, exports, P2P sync, 8 HD wallpapers, and 4 macro surface textures remain intact.
2. **Real Optical Rendering**: Integrate `io.github.kyant0:backdrop:2.0.1` for real pixel-bending Liquid Glass with honest 3-tier capability fallback (`AGSL 33+` / `RenderEffect 31+` / `Compat Fallback`).
3. **20 Distinct Design Families**: Expand from 13 presets to 20 independent design systems covering palette, typography, `ShapeGrammar`, surface renderer, component variants, motion, wallpaper, and macro texture.
4. **Component & Motion Registries**: Ship 8 switches, 8 sliders, 8 navigation bars/docks, and visibly distinct motion physics (3D Flip, RotationZ, Wave, Morph, Circular Reveal, Blur Crossfade, Magnetic Pointer, Squash & Stretch).
5. **Interactive Verification Screens**: Provide Optical Test Lab (draggable lens over calibration grid) and isolated Real Sandbox Preview (zero Room writes).
6. **Bug Fix**: Separate Ken Burns wallpaper animation from `SYSTEM_CLEAN` shader state so wallpapers animate smoothly even when no shader overlay is active.
7. **Verification & APK**: Compile, run JVM unit tests, assemble debug APK, and publish `releases/Baygan-latest.apk` with SHA-256 verification.
