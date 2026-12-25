# Test Report

## Verified Automated Test Results (`./gradlew :app:testDebugUnitTest :app:assembleDebug`)
- `BUILD SUCCESSFUL in 1m 40s` (`compileSdk = 37`, `targetSdk = 36`, `minSdk = 24`)
- `com.example.EngineUnitTest`: **8 tests, 0 failures, 0 errors**
- `com.example.ExampleRobolectricTest`: **4 tests, 0 failures, 0 errors**
- `com.example.ExampleUnitTest`: **5 tests, 0 failures, 0 errors**
- **Total**: **17 / 17 passed**

## Verified APK Output
- `app/build/outputs/apk/debug/app-debug.apk` (`32M`)
- `releases/Baygan-latest.apk` (`32M`)
- SHA-256 (verified identical): `ee76a0d80ee8b94e7d59c16c08b7d66c95f2c08298285fa937dd077636eebfc9`

## Coverage Summary (`EngineUnitTest.kt`)
- All 13 legacy `UiStylePreset` entries resolve valid specs and apply cleanly.
- All 20 `DesignFamily` entries resolve valid specs and apply matching switch/slider/navDock/shapeGrammar tokens.
- Migration coverage across all 13 legacy presets → `DesignFamily`.
- Component catalog counts: 8 `SwitchVariant`, 8 `SliderVariant`, 8 `NavDockVariant`, 5 `ShapeGrammar`, 3 `StudioLevel`.
- Honest `probeRendererTier(...)` checks for API 34, API 31, API 29, and Battery Saver.
- Preserved v2.2 assets: 9 `BuiltInWallpaper` entries, 5 `SurfaceTextureKind` entries, >= 10 AGSL shaders, `wallpaperKenBurns` default true.
- ColorEngine conversions, WCAG contrast ratio, JSON round-trip, PerformanceMonitor gating.

## Environment Limitation
No Android Emulator or ADB is available in this container; visual screenshot inspection and live touch testing of the draggable Liquid Glass lens must be performed on a real Android device or emulator after installing `releases/Baygan-latest.apk`.
