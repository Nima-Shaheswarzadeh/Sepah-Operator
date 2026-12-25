# Baygan Design Engine 2.0 — Design Architecture

## Overview
Baygan Design Engine 2.0 replaces ad-hoc styling with a layered, token-driven native Compose graphics architecture while preserving 100% of Baygan's business logic, Room DB records, P2P sync, Jalali calendar, plates, PDF/XLSX/CSV export, PIN/Biometric lock, RTL/LTR localization, and v2.2 HD visual assets.

## Package Layout (`com.example.design.*`)
- `core/DesignEngineCore.kt` — Honest `RendererTier` probing, `LocalAppBackdrop`, `LocalRendererTier`.
- `tokens/DesignFamilies.kt` — 20 independent `DesignFamily` specs, `ShapeGrammar` (5), `SwitchVariant` (8), `SliderVariant` (8), `NavDockVariant` (8), `StudioLevel` (3), migration from legacy 13 `UiStylePreset` entries.
- `renderer/liquidglass/LiquidGlassSurface.kt` — Real optical Liquid Glass modifier powered by `io.github.kyant0:backdrop:2.0.1` (`drawBackdrop`, `vibrancy`, `blur`, `lens` with depth curvature & RGB chromatic aberration, `Highlight`, `Shadow`, `InnerShadow`).
- `motion/DistinctMotionRegistry.kt` — Physics & geometry registry (3D Flip, RotationZ, Parallax, Stagger, Wave, Morph, Circular Reveal, API 31+ Blur crossfade, Magnetic Pointer, Squash & Stretch).
- `components/BayganSwitches.kt`, `BayganSliders.kt`, `BayganNavBars.kt` — Distinct Component Registry with 8 variants per family.
- `preview/OpticalTestLabScreen.kt` — Calibration stage with checkerboard, diagonal lines, rainbow bars, drifting orbs, draggable live Liquid Glass lens, and honest tier badge.
- `preview/RealSandboxPreview.kt` — Full-screen isolated preview rendering actual `HomeScreen`, `BayganNavigationBar`, 8 switches, 8 sliders, and motion lab using in-memory sample records (zero DB writes).
- `studio/DesignStudio2Section.kt` — Modular Design Studio 2.0 embedded inside Settings → Appearance.

## Backdrop Capture Cycle Safety
`DynamicAppBackdrop` attaches `Modifier.layerBackdrop(layerBackdrop)` **only** to `ShaderBackdropHost`. Foreground glass cards, switches, sliders, and docks sample that layer via `LocalAppBackdrop` — eliminating any recursive draw cycle.
