# Compatibility Matrix (`RendererTier`)

Baygan Design Engine 2.0 honestly reports runtime graphics capabilities via `probeRendererTier(...)`:

| Android API / Profile | Tier | Real Blur | Real AGSL Refraction | RGB Dispersion | Notes |
|---|---|---|---|---|---|
| API 33+ (`BALANCED` / `HIGH` / `ULTRA`) | `REAL_OPTICAL_AGSL_BACKDROP` | Yes | Yes | Yes | Full `io.github.kyant0:backdrop` optical pipeline |
| API 31–32 (`BALANCED`+) | `RENDER_EFFECT_BLUR_BACKDROP` | Yes | No | No | `RenderEffect` backdrop blur + highlights |
| API 24–30 or `BATTERY_SAVER` / `LOW` | `COMPAT_FROSTED_FALLBACK` | No | No | No | Crisp lightweight layered frosted surface |

- `minSdk`: 24
- `compileSdk` / `targetSdk`: 36
- Screen sizes: Compact, Medium, Expanded (`WindowWidthSizeClass` + `NavigationRail` / adaptive dual-pane library)
- Directions: Full Persian RTL & English LTR support.
