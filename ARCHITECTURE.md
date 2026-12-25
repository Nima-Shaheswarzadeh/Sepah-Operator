# Baygan Architecture & Ultimate Personalization Engine Guide

## Overview
Baygan («بایگان») uses a clean MVVM + central state engine architecture in Kotlin & Jetpack Compose:
- **Existing Business Layer (Preserved)**: Room DB (`RecordEntity`, `RecordDao`, `RecordRepository`), `SettingsDataStore`, `ExcelExporter` (XLSX/CSV/PDF), `SpecCardRenderer`, `LocationHelper`, `NearbySyncManager`, `LocalWifiNsdSyncManager`, `SyncBundleExporter`, and `SecurityHelper` (Biometric/PIN).
- **Ultimate Personalization Engine (`com.example.engine.*`)**:
  - `EngineModels.kt`: Schema-versioned `UltimateProfile` (v1) + all 12 subsystem configs and enums.
  - `ThemePresets.kt`: 13 curated style preset specs (`StylePresetSpec`) + `applyPreset()`.
  - `PersonalizationStore.kt`: DataStore JSON storage (`ultimate_profile_json`), unlimited saved presets (`filesDir/baygan_presets.json`), 25-step Undo/Redo history, JSON export/import/share (`FileProvider`), custom `.ttf`/`.otf` font copying, and local background image copying.
  - `AgslShaders.kt`: Crash-safe Android 13+ (API 33+) AGSL backdrop `RuntimeShader` sources using `float3` RGB uniforms.
  - `ShaderBackdropEngine.kt`: 26 animated/procedural shader backdrops with API 24–32 Canvas fallbacks and downsampled local image decoding.
  - `MotionEngine.kt`: 33 motion presets, configurable spring/tween physics, and effect modifiers (`bayganMagneticTouch`, `bayganTilt3D`, `bayganShimmerOverlay`, `bayganAnimatedBeam`).
  - `ColorEngine.kt`: HEX/RGB/HSL/HSV converters, WCAG 2.1 contrast auditing, ColorBlindAssist shifts, bitmap dominant palette extraction, day/night scheduler, and local Smart Design Assistant.
  - `PerformanceMonitor.kt`: Real device capability probe + real `Choreographer` FPS/frame-time/jank/heap telemetry (zero mocked numbers).
  - `SensorMotionController.kt`: Real gravity/accelerometer tilt sensor remapped cleanly via `LocalView.current.display?.rotation`.
  - `HapticEngine.kt`: Native `HapticFeedbackConstants` wrapper per interaction event.

## How to Extend

### Adding a New UI Style Preset
1. Add a new entry to `UiStylePreset` in `EngineModels.kt` with Persian & English titles, category, and description.
2. Add a corresponding `StylePresetSpec(...)` block in `ThemePresets.kt`.
3. `PresetsGalleryPanel` and `BayganTheme` automatically discover and render it.

### Adding a New Shader Backdrop
1. Add an entry to `ShaderBackdropPreset` in `EngineModels.kt` (set `usesAgslOnApi33 = true` if backed by AGSL).
2. Add its AGSL source in `AgslShaders.kt` (optional for API 33+) and its Canvas fallback branch in `ShaderBackdropEngine.kt`.

### Adding a New Surface Material
1. Add an entry to `SurfaceMaterialKind` in `EngineModels.kt`.
2. Add its rendering recipe in `BayganSurface` inside `GlassSurface.kt`.

## Changelog
- **v2.2 — High-Res Wallpapers, Macro Textures & Live Animated Galleries**: Bundled 8 HD bespoke wallpapers (`BuiltInWallpaper`) with live Ken Burns breathing motion and 4 PBR-style macro surface textures (`SurfaceTextureKind`) loaded asynchronously via Coil 2 (`AsyncImage`). Added visual wallpaper, texture, and live shader galleries inside **«ظاهر رابط کاربری»**, plus a 2-column live animated shader gallery and 6 live micro-effect preview toggles inside **«انیمیشن‌ها»**.
- **v2.1 — Unified 13-Style Appearance & Crash-Free Liquid Glass**: Removed the extra Design Studio screen and merged all personalization into **«ظاهر رابط کاربری»** inside Settings with a live preview, list of the exact 13 requested styles (including **کریستالی**, **نولل (NullUi)**, **Glass HQ**, **LiquidGL**, **Vitro**, **Android Liquid Glass**), and explicit **اعمال** button. Fixed the Liquid Glass AGSL crash by moving per-card optics to safe GPU `drawWithCache` layering and hardening backdrop uniforms and sensor rotation guards. Harmonized `TopAppBar`, `StyledBottomBar`, and `NavigationRail` with every material recipe.
- **v2.0 — Ultimate UI & Personalization Engine**: Added modular personalization engines, 26 shaders, 33 motion presets, Undo/Redo, unlimited JSON presets, local image palette extraction, custom font import, adaptive NavBar variants, and reorderable Home blocks.

## Open-Source & Security Notes
- No broad storage permissions requested — custom backgrounds and palette photos use the zero-permission Android Photo Picker (`ActivityResultContracts.PickVisualMedia`).
- Custom fonts & JSON presets use Storage Access Framework (`OpenDocument` / `CreateDocument`).
- Fonts bundled in `res/font/` include Vazirmatn, Cairo, Rubik, Lalezar, Noto Naskh Arabic, Inter, Plus Jakarta Sans, Space Grotesk, and JetBrains Mono.
