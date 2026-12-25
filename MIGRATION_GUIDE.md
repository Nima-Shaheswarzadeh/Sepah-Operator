# Migration Guide (v1 / v2.2 → Design Engine 2.0)

## Automatic Schema Migration
`UltimateProfile.schemaVersion` bumped from `1` → `2`.
`PersonalizationStore.migrateSchemaIfNeeded(...)` runs automatically when decoding persisted DataStore JSON:
- Legacy `activeStylePreset` (13 `UiStylePreset` entries) maps cleanly to a matching `DesignFamily` via `DesignFamilies.migrateFromPreset(...)`.
- New fields (`designFamily`, `switchVariant`, `sliderVariant`, `navDockVariant`, `shapeGrammar`) supply safe defaults via `kotlinx.serialization` (`ignoreUnknownKeys = true`, `encodeDefaults = true`).

## Preserved Assets & Data
- Room DB (`RecordEntity`, `RecordDao`, `RecordRepository`) schema unchanged — zero user record loss.
- All 12 v2.2 HD drawables (8 wallpapers + 4 macro textures) preserved untouched.
- `applicationId` (`com.aistudio.baygan.kqzvmx`), `signingConfigs`, and `debug.keystore` preserved untouched.
