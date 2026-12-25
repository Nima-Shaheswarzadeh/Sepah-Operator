# Performance Report

## Optimizations Applied
1. **No Recursive Backdrop Loops**: `DynamicAppBackdrop` captures only `ShaderBackdropHost`, never wrapping foreground cards or lists.
2. **Safe AGSL Gating**: Optical AGSL refraction and blur only run on supported API levels when performance profile is not `BATTERY_SAVER` or `LOW`.
3. **Async Image Loading**: All 8 HD wallpapers and 4 macro surface textures load asynchronously via Coil 2 (`io.coil-kt:coil-compose:2.7.0`) instead of blocking composition.
4. **Pause When Backgrounded & Reduced Motion**: `PerformanceMonitor.shouldAnimateContinuously(...)` suspends infinite backdrop/shader animations automatically when app is paused or Accessibility Reduced Motion is enabled.
5. **Real-World Profiling Notice**: No Android emulator or physical device is available inside this cloud build container; frame-time profiling (Perfetto / Macrobenchmark) should be validated on a target device.
