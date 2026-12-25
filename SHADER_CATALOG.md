# Shader & Wallpaper Catalog

## Distinct Mathematical AGSL Shaders (API 33+, `AgslShaders.kt`)
Every major AGSL preset compiles its own distinct shader program:
1. `AURORA` — Flowing vertical aurora ribbons
2. `DYNAMIC_MESH_GRADIENT` — Multi-node animated mesh gradient field
3. `NEBULA` — Layered FBM cosmic nebula clouds
4. `SMOKE` — Smooth drifting fluid smoke wisps
5. `FIRE` — Rising vertical turbulent flame field
6. `PLASMA` — Classic interference sine plasma
7. `HOLOGRAPHIC_SURFACE` — Iridescent specular rainbow foil
8. `RETRO_SYNTHWAVE` — Perspective neon grid + sunset horizon
9. `WATER_RIPPLE` — Concentric radial interference ripples
10. `LIQUID_WAVES` — Smooth refractive liquid sine waves

Plus 16 Compose Canvas procedural effects (Star Field, Galaxy, Particle Network, Digital Rain, Circuit Board, Film Grain, Noise, Floating Orbs, Light Rays, etc.) supporting API 24+.

## Preserved v2.2 HD Wallpapers (9:16, `app/src/main/res/drawable/`)
1. `img_bg_liquid_aurora.jpg`
2. `img_bg_crystal_prism.jpg`
3. `img_bg_obsidian_silk.jpg`
4. `img_bg_azure_waves.jpg`
5. `img_bg_vitro_cyber.jpg`
6. `img_bg_sunset_glass.jpg`
7. `img_bg_milky_studio.jpg`
8. `img_bg_emerald_glass.jpg`

**Ken Burns Bug Fix**: `ShaderBackdropEngine.kt` now evaluates `animateWallpaper = canAnimate && hasBuiltInWallpaper && shaderCfg.wallpaperKenBurns` independently from `animateShader`, so HD wallpapers animate smoothly even in `SYSTEM_CLEAN` shader mode.
