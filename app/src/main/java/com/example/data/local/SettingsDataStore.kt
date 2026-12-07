package com.example.data.local

import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "baygan_settings")

enum class ThemeMode(val titleFa: String, val titleEn: String) {
    AUTO("خودکار سیستم", "System Auto"),
    LIGHT("حالت روشن", "Light Mode"),
    DARK("حالت تیره", "Dark Mode")
}

enum class GlassStyle(val titleFa: String, val subtitleFa: String, val titleEn: String, val subtitleEn: String) {
    GOOGLE_SYSTEM(
        "سیستمی گوگل (پیش‌فرض)", "الهام‌گرفته از طراحی بومی اندروید و Material You",
        "Google System (Default)", "Native Android Material You surfaces"
    ),
    IOS_CUPERTINO(
        "طراحی iOS (آیفون)", "کارت‌های گروهی تمیز، خطوط جداکننده ظریف و حال‌وهوای آیفون",
        "iOS Cupertino", "Grouped clean cards & refined iOS styling"
    ),
    BLUR(
        "بلور (Blur)", "محوشدگی نرم و شفاف لایه پس‌زمینه",
        "Blur", "Soft translucent glass layer"
    ),
    ACRYLIC(
        "اکریلیک (Acrylic)", "شیشه مات با بافت دانه‌ای و درخشش لبه",
        "Acrylic", "Frosted noise texture & luminous edge"
    ),
    MICA(
        "میکا (Mica)", "ته‌رنگ ملایم محیطی و کنتراست خوانا",
        "Mica", "Subtle ambient tint & crisp contrast"
    ),
    MICA_ALT(
        "میکا آلت (Mica Alt)", "لایه‌بندی عمیق‌تر با تنالیته محیطی متمایز",
        "Mica Alt", "Deeper layered ambient surface"
    ),
    LIQUID_GLASS(
        "شیشه مایع (Liquid Glass)", "بازتاب نور انحنایی، حاشیه درخشان و شکست نور",
        "Liquid Glass", "Curved specular highlights & luminous rim"
    ),
    STEAMED_GLASS(
        "شیشه بخارگرفته", "مه‌آلودگی غلیظ با هاله نرم و خوانایی بالا",
        "Steamed Glass", "Dense frosted mist with clear readability"
    )
}

enum class BackgroundStyle(val titleFa: String, val titleEn: String) {
    SYSTEM_CLEAN("پس‌زمینه سیستمی گوگل (پیش‌فرض)", "Google System Clean"),
    AURORA_MESH("شفق ملایم پویا", "Soft Aurora Mesh"),
    OCEAN_GRADIENT("گرادیان اقیانوسی", "Ocean Gradient"),
    WARM_SAND("طیف گرم و آرام", "Warm Sand"),
    MIDNIGHT_NEON("طیف نئونی", "Neon Spectrum"),
    HERO_ART("طرح موج شیشه‌ای", "Glass Wave Art"),
    ANIMATED_WAVES("امواج متحرک سیال (زنده)", "Animated Fluid Waves"),
    ANIMATED_PARTICLES("ذرات و نورهای شناور (زنده)", "Floating Luminous Orbs"),
    ANIMATED_AURORA_PULSE("پالس نورانی متحرک (زنده)", "Animated Aurora Pulse")
}

enum class IconVisualStyle(val titleFa: String, val titleEn: String) {
    IOS_COLORFUL("آیکون رنگی (سبک iOS)", "Colorful Badges (iOS)"),
    WIN11_MONOCHROME("آیکون تک‌رنگ (سبک ویندوز ۱۱)", "Monochrome (Win 11)"),
    HIDDEN("بدون آیکون (فقط متن)", "Text Only (Hidden)")
}

enum class AppFontOption(val titleFa: String, val titleEn: String, val isPersianFriendly: Boolean) {
    VAZIRMATN("وزیرمتن (فارسی استاندارد)", "Vazirmatn (Persian Std)", true),
    CAIRO("قاهره / Cairo", "Cairo", true),
    RUBIK("روبیک / Rubik", "Rubik", true),
    LALEZAR("لاله‌زار (ضخیم و نمایشی)", "Lalezar (Display)", true),
    NOTO_NASKH("نوتو نسخ (اداری و خوانا)", "Noto Naskh Arabic", true),
    INTER("Inter (انگلیسی مدرن)", "Inter (Modern)", false),
    PLUS_JAKARTA("Plus Jakarta Sans", "Plus Jakarta Sans", false),
    SPACE_GROTESK("Space Grotesk", "Space Grotesk", false),
    JETBRAINS_MONO("JetBrains Mono (کد و ارقام)", "JetBrains Mono", false)
}

enum class EditorLayoutMode(val titleFa: String, val titleEn: String) {
    ACCORDION("تاشو / آکاردئونی (پیشنهادی)", "Accordion (Expandable)"),
    MENU_SELECTOR("منویی / دکمه‌ای", "Button Menu"),
    DRAWER("کشویی کناری", "Side Drawer"),
    TREE("درختی سلسله‌مراتبی", "Tree Hierarchy"),
    TABS("تب‌بندی کلاسیک", "Classic Tabs")
}

enum class AnimationStyle(val titleFa: String, val titleEn: String) {
    SPRING_BOUNCE("فنری و پرانرژی", "Spring Bounce"),
    SMOOTH_FADE("محو شدن نرم", "Smooth Fade"),
    SLIDE_HORIZONTAL("کشویی افقی", "Horizontal Slide"),
    SCALE_ZOOM("بزرگ‌نمایی نرم", "Scale Zoom"),
    STAGGERED_WAVE("موجی آبشاری", "Staggered Wave"),
    NONE("بدون انیمیشن (آنی)", "No Animation")
}

enum class AnimationSpeed(val titleFa: String, val titleEn: String, val durationMultiplier: Float) {
    SLOW("آرام", "Slow", 1.55f),
    NORMAL("معمولی", "Normal", 1.0f),
    FAST("سریع", "Fast", 0.55f)
}

enum class AppLanguage(val titleFa: String) {
    PERSIAN_RTL("فارسی (راست‌چین)"),
    ENGLISH_LTR("English (LTR)")
}

enum class AccentPreset(val titleFa: String, val titleEn: String, val primaryHex: Long, val secondaryHex: Long) {
    GOOGLE_BLUE("آبی سیستمی گوگل", "Google Blue", 0xFF1A73E8, 0xFF00897B),
    IOS_BLUE("آبی آیفون (iOS)", "iOS Blue", 0xFF007AFF, 0xFF34C759),
    ROYAL_INDIGO("نیلی سلطنتی", "Royal Indigo", 0xFF3F51B5, 0xFF00ACC1),
    EMERALD_MINT("زمردی و نعنایی", "Emerald Mint", 0xFF0F9D58, 0xFF26A69A),
    CORAL_SUNSET("مرجانی و غروب", "Coral Sunset", 0xFFE65100, 0xFFF4511E),
    VIOLET_PLUM("بنفش مدرن", "Violet Plum", 0xFF7B1FA2, 0xFFAB47BC),
    SLATE_CYAN("فیروزه‌ای و گرافیت", "Slate Cyan", 0xFF00838F, 0xFF546E7A)
}

enum class LibraryCardStyle(val titleFa: String, val titleEn: String) {
    FULL_CARD("کارت کامل", "Full Card"),
    COMPACT("لیست فشرده", "Compact List"),
    GRID("شبکه دو ستونه", "2-Col Grid"),
    EXCEL_TABLE("نمای جدول اکسل", "Excel Table"),
    PLATE_BADGE("نمای پلاک‌محور", "Plate Badges")
}

enum class UiDensity(val titleFa: String, val titleEn: String, val scale: Float) {
    COMPACT("فشرده", "Compact", 0.72f),
    NORMAL("عادی", "Normal", 1.0f),
    SPACIOUS("با فاصله", "Spacious", 1.32f)
}

enum class LockMode(val titleFa: String, val titleEn: String) {
    NONE("بدون رمز (ورود مستقیم)", "No Lock"),
    PIN("رمز عددی (PIN)", "Numeric PIN"),
    BIOMETRIC_OR_PIN("اثر انگشت / چهره + رمز", "Biometric + PIN")
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val glassStyle: GlassStyle = GlassStyle.GOOGLE_SYSTEM,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.SYSTEM_CLEAN,
    val accentPreset: AccentPreset = AccentPreset.GOOGLE_BLUE,
    val iconStyle: IconVisualStyle = IconVisualStyle.IOS_COLORFUL,
    val fontOption: AppFontOption = AppFontOption.VAZIRMATN,
    val editorLayoutMode: EditorLayoutMode = EditorLayoutMode.ACCORDION,
    val animationStyle: AnimationStyle = AnimationStyle.SPRING_BOUNCE,
    val animationSpeed: AnimationSpeed = AnimationSpeed.NORMAL,
    val language: AppLanguage = AppLanguage.PERSIAN_RTL,
    val uiDensity: UiDensity = UiDensity.NORMAL,
    val useDynamicColor: Boolean = true,
    val blurIntensity: Float = 16f,
    val glassOpacity: Float = 0.78f,
    val cornerRadiusDp: Float = 20f,
    val libraryCardStyle: LibraryCardStyle = LibraryCardStyle.FULL_CARD,
    val lockMode: LockMode = LockMode.NONE,
    val pinHash: String = "",
    val operatorName: String = "اپراتور ${Build.MODEL ?: "اندروید"}",
    val showSplashAnimation: Boolean = true
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val BACKGROUND_STYLE = stringPreferencesKey("background_style")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val FONT_OPTION = stringPreferencesKey("font_option")
        val EDITOR_LAYOUT = stringPreferencesKey("editor_layout")
        val ANIMATION_STYLE = stringPreferencesKey("animation_style")
        val ANIMATION_SPEED = stringPreferencesKey("animation_speed")
        val LANGUAGE = stringPreferencesKey("language")
        val UI_DENSITY = stringPreferencesKey("ui_density")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val LIBRARY_CARD_STYLE = stringPreferencesKey("library_card_style")
        val LOCK_MODE = stringPreferencesKey("lock_mode")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val OPERATOR_NAME = stringPreferencesKey("operator_name")
        val SHOW_SPLASH = booleanPreferencesKey("show_splash")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.AUTO,
            glassStyle = prefs[Keys.GLASS_STYLE]?.let { runCatching { GlassStyle.valueOf(it) }.getOrNull() }
                ?: GlassStyle.GOOGLE_SYSTEM,
            backgroundStyle = prefs[Keys.BACKGROUND_STYLE]?.let { runCatching { BackgroundStyle.valueOf(it) }.getOrNull() }
                ?: BackgroundStyle.SYSTEM_CLEAN,
            accentPreset = prefs[Keys.ACCENT_PRESET]?.let { runCatching { AccentPreset.valueOf(it) }.getOrNull() }
                ?: AccentPreset.GOOGLE_BLUE,
            iconStyle = prefs[Keys.ICON_STYLE]?.let { runCatching { IconVisualStyle.valueOf(it) }.getOrNull() }
                ?: IconVisualStyle.IOS_COLORFUL,
            fontOption = prefs[Keys.FONT_OPTION]?.let { runCatching { AppFontOption.valueOf(it) }.getOrNull() }
                ?: AppFontOption.VAZIRMATN,
            editorLayoutMode = prefs[Keys.EDITOR_LAYOUT]?.let { runCatching { EditorLayoutMode.valueOf(it) }.getOrNull() }
                ?: EditorLayoutMode.ACCORDION,
            animationStyle = prefs[Keys.ANIMATION_STYLE]?.let { runCatching { AnimationStyle.valueOf(it) }.getOrNull() }
                ?: AnimationStyle.SPRING_BOUNCE,
            animationSpeed = prefs[Keys.ANIMATION_SPEED]?.let { runCatching { AnimationSpeed.valueOf(it) }.getOrNull() }
                ?: AnimationSpeed.NORMAL,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.PERSIAN_RTL,
            uiDensity = prefs[Keys.UI_DENSITY]?.let { runCatching { UiDensity.valueOf(it) }.getOrNull() }
                ?: UiDensity.NORMAL,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: true,
            blurIntensity = prefs[Keys.BLUR_INTENSITY] ?: 16f,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.78f,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 20f,
            libraryCardStyle = prefs[Keys.LIBRARY_CARD_STYLE]?.let { runCatching { LibraryCardStyle.valueOf(it) }.getOrNull() }
                ?: LibraryCardStyle.FULL_CARD,
            lockMode = prefs[Keys.LOCK_MODE]?.let { runCatching { LockMode.valueOf(it) }.getOrNull() }
                ?: LockMode.NONE,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            operatorName = prefs[Keys.OPERATOR_NAME]?.takeIf { it.isNotBlank() }
                ?: "اپراتور ${Build.MODEL ?: "اندروید"}",
            showSplashAnimation = prefs[Keys.SHOW_SPLASH] ?: true
        )
    }

    suspend fun updateThemeMode(mode: ThemeMode) = context.settingsDataStore.edit {
        it[Keys.THEME_MODE] = mode.name
    }

    suspend fun updateGlassStyle(style: GlassStyle) = context.settingsDataStore.edit {
        it[Keys.GLASS_STYLE] = style.name
        if (style != GlassStyle.GOOGLE_SYSTEM && style != GlassStyle.IOS_CUPERTINO &&
            it[Keys.BACKGROUND_STYLE] == BackgroundStyle.SYSTEM_CLEAN.name
        ) {
            it[Keys.BACKGROUND_STYLE] = BackgroundStyle.AURORA_MESH.name
        }
    }

    suspend fun updateBackgroundStyle(bg: BackgroundStyle) = context.settingsDataStore.edit {
        it[Keys.BACKGROUND_STYLE] = bg.name
    }

    suspend fun updateAccentPreset(preset: AccentPreset) = context.settingsDataStore.edit {
        it[Keys.ACCENT_PRESET] = preset.name
    }

    suspend fun updateIconStyle(style: IconVisualStyle) = context.settingsDataStore.edit {
        it[Keys.ICON_STYLE] = style.name
    }

    suspend fun updateFontOption(font: AppFontOption) = context.settingsDataStore.edit {
        it[Keys.FONT_OPTION] = font.name
    }

    suspend fun updateEditorLayoutMode(mode: EditorLayoutMode) = context.settingsDataStore.edit {
        it[Keys.EDITOR_LAYOUT] = mode.name
    }

    suspend fun updateAnimationStyle(style: AnimationStyle) = context.settingsDataStore.edit {
        it[Keys.ANIMATION_STYLE] = style.name
    }

    suspend fun updateAnimationSpeed(speed: AnimationSpeed) = context.settingsDataStore.edit {
        it[Keys.ANIMATION_SPEED] = speed.name
    }

    suspend fun updateLanguage(lang: AppLanguage) = context.settingsDataStore.edit {
        it[Keys.LANGUAGE] = lang.name
    }

    suspend fun updateUiDensity(density: UiDensity) = context.settingsDataStore.edit {
        it[Keys.UI_DENSITY] = density.name
    }

    suspend fun updateDynamicColor(enabled: Boolean) = context.settingsDataStore.edit {
        it[Keys.USE_DYNAMIC_COLOR] = enabled
    }

    suspend fun updateBlurIntensity(value: Float) = context.settingsDataStore.edit {
        it[Keys.BLUR_INTENSITY] = value.coerceIn(0f, 32f)
    }

    suspend fun updateGlassOpacity(value: Float) = context.settingsDataStore.edit {
        it[Keys.GLASS_OPACITY] = value.coerceIn(0.45f, 0.96f)
    }

    suspend fun updateCornerRadius(value: Float) = context.settingsDataStore.edit {
        it[Keys.CORNER_RADIUS] = value.coerceIn(8f, 32f)
    }

    suspend fun updateLibraryCardStyle(style: LibraryCardStyle) = context.settingsDataStore.edit {
        it[Keys.LIBRARY_CARD_STYLE] = style.name
    }

    suspend fun updateLockSettings(mode: LockMode, pinHash: String) = context.settingsDataStore.edit {
        it[Keys.LOCK_MODE] = mode.name
        it[Keys.PIN_HASH] = pinHash
    }

    suspend fun updateOperatorName(name: String) = context.settingsDataStore.edit {
        it[Keys.OPERATOR_NAME] = name.trim().ifBlank { "اپراتور من" }
    }

    suspend fun resetAppearanceDefaults() = context.settingsDataStore.edit {
        it[Keys.THEME_MODE] = ThemeMode.AUTO.name
        it[Keys.GLASS_STYLE] = GlassStyle.GOOGLE_SYSTEM.name
        it[Keys.BACKGROUND_STYLE] = BackgroundStyle.SYSTEM_CLEAN.name
        it[Keys.ACCENT_PRESET] = AccentPreset.GOOGLE_BLUE.name
        it[Keys.ICON_STYLE] = IconVisualStyle.IOS_COLORFUL.name
        it[Keys.FONT_OPTION] = AppFontOption.VAZIRMATN.name
        it[Keys.UI_DENSITY] = UiDensity.NORMAL.name
        it[Keys.USE_DYNAMIC_COLOR] = true
        it[Keys.BLUR_INTENSITY] = 16f
        it[Keys.GLASS_OPACITY] = 0.78f
        it[Keys.CORNER_RADIUS] = 20f
    }
}
