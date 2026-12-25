package com.example.engine

import com.example.data.local.AccentPreset
import com.example.data.local.AnimationSpeed
import com.example.data.local.AnimationStyle
import com.example.data.local.AppFontOption
import com.example.data.local.AppLanguage
import com.example.data.local.BackgroundStyle
import com.example.data.local.EditorLayoutMode
import com.example.data.local.GlassStyle
import com.example.data.local.IconVisualStyle
import com.example.data.local.LibraryCardStyle
import com.example.data.local.ThemeMode
import com.example.data.local.UiDensity
import com.example.design.tokens.DesignFamily
import com.example.design.tokens.NavDockVariant
import com.example.design.tokens.ShapeGrammar
import com.example.design.tokens.SliderVariant
import com.example.design.tokens.SwitchVariant
import kotlinx.serialization.Serializable

/**
 * Exactly 13 curated, independent UI Style Presets requested by the user:
 * Liquid Glass, Crystal (کریستالی), Frosted Ice Glass, Fluent Windows 11, Textured Acrylic,
 * Material You, Bento, Titanium, NullUi (نولل), Glass HQ, LiquidGL, Vitro, and Android Liquid Glass.
 */
@Serializable
enum class UiStylePreset(
    val titleFa: String,
    val titleEn: String,
    val categoryFa: String,
    val categoryEn: String,
    val descriptionFa: String,
    val descriptionEn: String
) {
    LIQUID_GLASS(
        "شیشه مایع", "Liquid Glass", "شیشه‌ای", "Glass",
        "بازتاب نور لنزی، انحنای شفاف و لبه منشوری نرم",
        "Optical curved lens highlights & prismatic rim"
    ),
    CRYSTAL(
        "کریستالی", "Crystal", "شیشه‌ای", "Glass",
        "شفافیت درخشان، لبه‌های تیز آینه‌ای و کنتراست بالا",
        "Ultra-clear crystalline sheen & crisp specular edge"
    ),
    FROSTED_GLASS(
        "شیشه بخار مات یخ‌زده", "Frosted Ice Glass", "شیشه‌ای", "Glass",
        "بخار مات یخ‌زده با پخش نرم نور و خوانایی عالی",
        "Dense frosted ice diffusion with calm legibility"
    ),
    FLUENT_DESIGN(
        "فلوئنت ویندوز ۱۱", "Fluent Windows 11", "مدرن", "Modern",
        "ترکیب میکا و عمق لایه‌ای ویندوز ۱۱ با خطوط ظریف",
        "Windows 11 Mica layered depth & subtle border light"
    ),
    ACRYLIC(
        "اکریلیک بافت‌دار", "Textured Acrylic", "مدرن", "Modern",
        "سطح اکریلیک مات با بافت دانه‌ای ریز و درخشش لبه",
        "Tinted frost surface with fine micro-grain noise"
    ),
    MATERIAL_YOU(
        "متریال یو", "Material You", "مدرن", "Modern",
        "طراحی استاندارد و هماهنگ اندروید با رنگ‌پذیری پویا",
        "Native Android Material You tonal elevation"
    ),
    BENTO_UI(
        "بنتو", "Bento", "مدرن", "Modern",
        "ماژول‌های هندسی منظم با مرزبندی شفاف و متوازن",
        "Modular geometric bento compartments & rhythm"
    ),
    TITANIUM(
        "تیتانیوم", "Titanium", "صنعتی", "Industrial",
        "فلز برس‌خورده تیتانیوم با بازتاب جهت‌دار و وقار بالا",
        "Brushed titanium finish with machined metallic bevels"
    ),
    NULL_UI(
        "نولل (NullUi)", "NullUi", "مینیمال", "Minimal",
        "مینیمال خالص با کنتراست تیغه‌ای، سطح تمیز و خطوط تک‌پیکسلی",
        "Zero-noise hairline minimalism inspired by NullUi"
    ),
    GLASS_HQ(
        "Glass HQ", "Glass HQ", "شیشه‌ای", "Glass",
        "رندر شیشه‌ای و انیمیشن فنری با طیف منشوری گوشه‌ها",
        "Glass render & spring physics with rainbow prism glints"
    ),
    LIQUID_GL(
        "LiquidGL", "LiquidGL", "شیشه‌ای", "Glass",
        "شکست نور، شیشه مایع و لنز تعاملی روی موج آبی زنده",
        "Refractive optical lens over luminous liquid waves"
    ),
    VITRO(
        "Vitro", "Vitro", "شیشه‌ای", "Glass",
        "شیشه مایع با Shader و درخشش آبی-بنفش روی سطوح تاریک",
        "Shader-driven glassmorphism slabs with electric glow"
    ),
    ANDROID_LIQUID_GLASS(
        "Android Liquid Glass", "Android Liquid Glass", "شیشه‌ای", "Glass",
        "افکت شیشه واقعی برای اندروید با پراکندگی و شکست نور",
        "Real Android liquid glass pills with dispersion & refraction"
    )
}

@Serializable
enum class SurfaceMaterialKind {
    STANDARD,
    LIQUID_GLASS,
    CRYSTAL,
    FROSTED,
    GLASSMORPHISM,
    ACRYLIC,
    MICA,
    BENTO,
    TITANIUM,
    NULL_MINIMAL,
    GLASS_HQ_PRISM,
    LIQUID_GL_LENS,
    VITRO_SHADER,
    ANDROID_LIQUID_OPTICS
}

@Serializable
enum class ShaderBackdropPreset(
    val titleFa: String,
    val titleEn: String,
    val usesAgslOnApi33: Boolean = false
) {
    SYSTEM_CLEAN("ساده سیستمی", "System Clean"),
    AURORA("شفق قطبی", "Aurora", true),
    LIQUID_WAVES("امواج مایع", "Liquid Waves", true),
    PLASMA("پلاسما", "Plasma", true),
    GALAXY("کهکشان", "Galaxy"),
    STAR_FIELD("میدان ستارگان", "Star Field"),
    PARTICLE_NETWORK("شبکه ذرات", "Particle Network"),
    DIGITAL_RAIN("باران دیجیتال", "Digital Rain"),
    CIRCUIT_BOARD("برد الکترونیکی", "Circuit Board"),
    ANIMATED_GRID("شبکه متحرک", "Animated Grid"),
    NOISE("نویز اپتیکی", "Noise"),
    FILM_GRAIN("دانه فیلم (Film Grain)", "Film Grain"),
    NEBULA("سحابی", "Nebula", true),
    FIRE("شعله آتش", "Fire", true),
    SMOKE("دود سیال", "Smoke", true),
    WATER_RIPPLE("موج آب", "Water Ripple", true),
    HOLOGRAPHIC_SURFACE("سطح هولوگرافیک", "Holographic Surface", true),
    LIGHT_RAYS("پرتوهای نور", "Light Rays"),
    DYNAMIC_MESH_GRADIENT("گرادیان مش پویا", "Dynamic Mesh Gradient", true),
    ANIMATED_GEOMETRIC_SHAPES("اشکال هندسی متحرک", "Geometric Shapes"),
    ORGANIC_SHAPES("اشکال ارگانیک", "Organic Shapes"),
    FLOATING_ORBS("گوی‌های شناور", "Floating Orbs"),
    RETRO_SYNTHWAVE("سینث‌ویو رترو", "Retro Synthwave", true),
    METALLIC_SURFACE("سطح متالیک", "Metallic Surface"),
    ABSTRACT_3D("سه‌بعدی انتزاعی", "Abstract 3D"),
    LOCAL_IMAGE("تصویر دلخواه کاربر", "User Local Image")
}

@Serializable
enum class MotionPreset(val titleFa: String, val titleEn: String) {
    SPRING("فنری (Spring)", "Spring"),
    BOUNCE("پرشی (Bounce)", "Bounce"),
    ELASTIC("کشسان (Elastic)", "Elastic"),
    FADE("محو شدن (Fade)", "Fade"),
    SLIDE("کشویی (Slide)", "Slide"),
    SCALE("مقیاس (Scale)", "Scale"),
    ROTATION("چرخش (Rotation)", "Rotation"),
    ZOOM("زوم (Zoom)", "Zoom"),
    FLIP("پشت‌ورو (Flip)", "Flip"),
    MORPH("دگردیسی (Morph)", "Morph"),
    SHARED_ELEMENT("المان مشترک", "Shared Element"),
    PARALLAX("پارالاکس (Parallax)", "Parallax"),
    STAGGER("آبشاری (Stagger)", "Stagger"),
    RIPPLE("موج لمس (Ripple)", "Ripple"),
    MAGNETIC("مغناطیسی (Magnetic)", "Magnetic"),
    SPOTLIGHT("نورافکن (Spotlight)", "Spotlight"),
    SHIMMER("درخشش (Shimmer)", "Shimmer"),
    GLOW("هاله نوری (Glow)", "Glow"),
    PARTICLE("ذرات (Particle)", "Particle"),
    FLOATING("شناور (Floating)", "Floating"),
    WAVE("موجی (Wave)", "Wave"),
    LIQUID_MOTION("حرکت مایع", "Liquid Motion"),
    ANIMATED_GRADIENT("گرادیان متحرک", "Animated Gradient"),
    ANIMATED_BORDER("حاشیه متحرک", "Animated Border"),
    ANIMATED_BEAM("پرتو نورانی حاشیه", "Animated Beam"),
    REVEAL("آشکارسازی (Reveal)", "Reveal"),
    BLUR_TRANSITION("گذار محو (Blur)", "Blur Transition"),
    SCROLL_ANIMATION("انیمیشن اسکرول", "Scroll Animation"),
    DYNAMIC_LAYOUT("چیدمان پویا", "Dynamic Layout"),
    TILT_3D("شیب سه‌بعدی (3D Tilt)", "3D Tilt"),
    HERO_TRANSITION("انتقال قهرمان (Hero)", "Hero Transition"),
    KINETIC_TYPOGRAPHY("تایپوگرافی متحرک", "Kinetic Typography"),
    NONE("بدون انیمیشن", "None")
}

@Serializable
enum class EasingCurveOption(val titleFa: String, val titleEn: String) {
    FAST_OUT_SLOW_IN("سریع-آرام استاندارد", "FastOutSlowIn"),
    LINEAR("خطی", "Linear"),
    EASE_IN("شتاب‌گیرنده", "Ease In"),
    EASE_OUT("ترمزکننده", "Ease Out"),
    OVERSHOOT("گذر و بازگشت", "Overshoot")
}

@Serializable
enum class ButtonVariant(val titleFa: String, val titleEn: String) {
    FILLED("توپر مدرن", "Filled"),
    TONAL("تنال نرم", "Tonal"),
    OUTLINED("خطی شفاف", "Outlined"),
    GLASS("شیشه‌ای", "Glass"),
    NEON_GLOW("نئون درخشان", "Neon Glow"),
    BRUTALIST("بروتالیستی", "Brutalist"),
    PILL("کپسولی", "Pill")
}

@Serializable
enum class CardVariant(val titleFa: String, val titleEn: String) {
    ELEVATED("برجسته استاندارد", "Elevated"),
    GLASS("شیشه‌ای شفاف", "Glass"),
    OUTLINED("خطی ظریف", "Outlined"),
    FLAT_TONAL("تخت تنال", "Flat Tonal"),
    GRADIENT_BORDER("حاشیه گرادیانی", "Gradient Border"),
    NEO_OFFSET("سایه سفت نئو", "Hard Offset")
}

@Serializable
enum class NavBarVariant(val titleFa: String, val titleEn: String) {
    MATERIAL_BAR("نوار متریال ۳", "Material Bar"),
    FLOATING_GLASS_PILL("کپسول شناور شیشه‌ای", "Floating Glass Pill"),
    MINIMAL_FLAT("مینیمال تخت", "Minimal Flat"),
    HUD_DOCK("داک صنعتی HUD", "HUD Dock")
}

@Serializable
enum class NavPlacement(val titleFa: String, val titleEn: String) {
    AUTO("هوشمند (گوشی/تبلت)", "Auto Adaptive"),
    BOTTOM("پایین صفحه", "Bottom Bar"),
    SIDE_RAIL("نوار کناری", "Side Rail")
}

@Serializable
enum class HomeLayoutKind(val titleFa: String, val titleEn: String) {
    LIST("لیستی کلاسیک", "List"),
    BENTO("بنتو ماژولار", "Bento Grid"),
    GRID("شبکه دو ستونه", "2-Col Grid")
}

@Serializable
enum class ComponentSurfaceTarget {
    CARDS, BUTTONS, MENUS, SLIDERS, NAVBAR, DIALOGS
}

@Serializable
enum class IconPackKind(val titleFa: String, val titleEn: String) {
    ROUNDED("گرد مدرن", "Rounded"),
    OUTLINED("خطی ظریف", "Outlined"),
    FILLED("توپر کلاسیک", "Filled"),
    TWO_TONE("دورنگ", "Two-Tone"),
    MINIMAL("مینیمال", "Minimal"),
    ANIMATED("متحرک تعاملی", "Animated")
}

@Serializable
enum class HapticStyle(val titleFa: String, val titleEn: String) {
    OFF("غیرفعال", "Off"),
    SOFT("لطیف", "Soft"),
    MEDIUM("استاندارد", "Medium"),
    CRISP("قاطع و دقیق", "Crisp"),
    HEAVY("قوی", "Heavy")
}

@Serializable
enum class PerformanceProfile(val titleFa: String, val titleEn: String) {
    BATTERY_SAVER("ذخیره باتری", "Battery Saver"),
    LOW("سبک (دستگاه ضعیف)", "Low Performance"),
    BALANCED("متعادل (پیشنهادی)", "Balanced"),
    HIGH("کیفیت بالا", "High Quality"),
    ULTRA("فوق‌العاده (Ultra)", "Ultra Graphics"),
    ADAPTIVE("تطبیقی هوشمند", "Adaptive"),
    CUSTOM("سفارشی", "Custom")
}

@Serializable
enum class ColorBlindAssist(val titleFa: String, val titleEn: String) {
    NONE("عادی", "Normal"),
    DEUTERANOPIA("کمک سبز-قرمز", "Deuteranopia Assist"),
    PROTANOPIA("کمک قرمز-سبز", "Protanopia Assist"),
    TRITANOPIA("کمک آبی-زرد", "Tritanopia Assist")
}

@Serializable
enum class GradientKind(val titleFa: String, val titleEn: String) {
    LINEAR("خطی", "Linear"),
    RADIAL("شعاعی", "Radial"),
    MESH("مش چندنقطه‌ای", "Mesh")
}

@Serializable
enum class TextAlignOption(val titleFa: String, val titleEn: String) {
    START("شروع خط", "Start"),
    CENTER("وسط‌چین", "Center"),
    END("پایان خط", "End")
}

@Serializable
enum class HomeBlockId(val titleFa: String, val titleEn: String) {
    HERO("کارت خوش‌آمد و دکمه +", "Hero Summary & CTA"),
    QUICK_STATS("آمار سریع پرونده‌ها", "Quick Stats Row"),
    RECENT_RECORDS("آخرین پرونده‌ها", "Recent Records List")
}

@Serializable
data class ColorEngineConfig(
    val useCustomColors: Boolean = false,
    val primaryHex: Long = 0xFF1A73E8,
    val secondaryHex: Long = 0xFF00897B,
    val accentHex: Long = 0xFF5856D6,
    val backgroundHex: Long = 0xFFF6F8FB,
    val surfaceHex: Long = 0xFFFFFFFF,
    val textHex: Long = 0xFF111418,
    val iconHex: Long = 0xFF1A73E8,
    val errorHex: Long = 0xFFD92D20,
    val successHex: Long = 0xFF16A34A,
    val gradientKind: GradientKind = GradientKind.MESH,
    val gradientStops: List<Long> = listOf(0xFF1A73E8, 0xFF00897B, 0xFF7C3AED),
    val amoledPureBlack: Boolean = false,
    val scheduleDayNight: Boolean = false,
    val nightStartHour: Int = 19,
    val nightEndHour: Int = 6,
    val useDynamicWallpaperColors: Boolean = true
)

@Serializable
data class MaterialEngineConfig(
    val kind: SurfaceMaterialKind = SurfaceMaterialKind.STANDARD,
    val elevationDp: Float = 2f,
    val borderWidthDp: Float = 0.8f,
    val borderOpacity: Float = 0.45f,
    val grainIntensity: Float = 0.15f,
    val shadowIntensity: Float = 0.35f,
    val innerShadowIntensity: Float = 0.18f,
    val specularHighlight: Float = 0.45f,
    val surfaceTexture: SurfaceTextureKind = SurfaceTextureKind.NONE,
    val textureOpacity: Float = 0.16f
)

@Serializable
data class LiquidGlassConfig(
    val enabled: Boolean = false,
    val refractionStrength: Float = 0.45f,
    val refractiveIndex: Float = 1.48f,
    val blurIntensity: Float = 18f,
    val opacity: Float = 0.78f,
    val thicknessDp: Float = 12f,
    val curvature: Float = 0.55f,
    val specularIntensity: Float = 0.72f,
    val chromaticAberration: Float = 0.28f,
    val edgeReflection: Float = 0.65f,
    val frostAmount: Float = 0.25f,
    val edgeLighting: Float = 0.60f,
    val glassTintHex: Long = 0xFF93C5FD,
    val tintAmount: Float = 0.14f,
    val innerShadow: Float = 0.22f,
    val outerShadow: Float = 0.35f,
    val glowIntensity: Float = 0.25f,
    val distortion: Float = 0.32f,
    val reflectionMotion: Float = 0.40f,
    val lightAngleDeg: Float = 38f,
    val touchReactive: Boolean = true,
    val motionReactive: Boolean = true,
    val gyroscopeReactive: Boolean = true,
    val shapeMorphing: Boolean = true,
    val lensEffect: Float = 0.45f,
    val renderQuality: Float = 0.75f,
    val samplingSteps: Int = 8,
    val applyToCards: Boolean = true,
    val applyToButtons: Boolean = true,
    val applyToMenus: Boolean = true,
    val applyToSliders: Boolean = true,
    val applyToNavBar: Boolean = true,
    val applyToDialogs: Boolean = true
)

@Serializable
data class AnimationEngineConfig(
    val primaryPreset: MotionPreset = MotionPreset.SPRING,
    val speedMultiplier: Float = 1.0f,
    val durationMs: Int = 240,
    val intensity: Float = 1.0f,
    val bounce: Float = 0.22f,
    val mass: Float = 1.0f,
    val stiffness: Float = 380f,
    val friction: Float = 26f,
    val damping: Float = 0.76f,
    val easingCurve: EasingCurveOption = EasingCurveOption.FAST_OUT_SLOW_IN,
    val delayMs: Int = 0,
    val repeatCount: Int = 1,
    val directionSign: Int = 1,
    val amplitude: Float = 1.0f,
    val loopEnabled: Boolean = false,
    val pageEnter: MotionPreset = MotionPreset.SPRING,
    val pageExit: MotionPreset = MotionPreset.FADE,
    val menuOpen: MotionPreset = MotionPreset.SCALE,
    val buttonTap: MotionPreset = MotionPreset.RIPPLE,
    val tabSwitch: MotionPreset = MotionPreset.SLIDE,
    val cardAppear: MotionPreset = MotionPreset.STAGGER,
    val scrollEffect: MotionPreset = MotionPreset.PARALLAX,
    val notificationEffect: MotionPreset = MotionPreset.BOUNCE,
    val shimmerEnabled: Boolean = false,
    val glowPulseEnabled: Boolean = false,
    val animatedBorderEnabled: Boolean = false,
    val tilt3DEnabled: Boolean = false,
    val magneticEnabled: Boolean = false,
    val spotlightEnabled: Boolean = false
)

@Serializable
data class TypographyEngineConfig(
    val fontOption: AppFontOption = AppFontOption.VAZIRMATN,
    val customFontName: String? = null,
    val customFontPath: String? = null,
    val textScale: Float = 1.0f,
    val weightOffset: Int = 0,
    val letterSpacingSp: Float = 0f,
    val lineHeightScale: Float = 1.0f,
    val textColorOverrideHex: Long? = null,
    val textShadowEnabled: Boolean = false,
    val textGlowEnabled: Boolean = false,
    val gradientTextEnabled: Boolean = false,
    val alignment: TextAlignOption = TextAlignOption.START,
    val kineticHeadings: Boolean = false
)

@Serializable
data class LayoutEngineConfig(
    val density: UiDensity = UiDensity.NORMAL,
    val cardSizeScale: Float = 1.0f,
    val componentSpacingDp: Float = 10f,
    val cornerRadiusDp: Float = 20f,
    val homeLayoutKind: HomeLayoutKind = HomeLayoutKind.LIST,
    val navPlacement: NavPlacement = NavPlacement.AUTO,
    val oneHandedMode: Boolean = false,
    val showHeroBannerImage: Boolean = true,
    val showQuickStats: Boolean = true,
    val showRecentPlates: Boolean = true,
    val homeBlockOrder: List<HomeBlockId> = listOf(HomeBlockId.HERO, HomeBlockId.QUICK_STATS, HomeBlockId.RECENT_RECORDS),
    val editorLayoutMode: EditorLayoutMode = EditorLayoutMode.ACCORDION,
    val libraryCardStyle: LibraryCardStyle = LibraryCardStyle.FULL_CARD
)

@Serializable
data class ShaderEngineConfig(
    val backdropPreset: ShaderBackdropPreset = ShaderBackdropPreset.SYSTEM_CLEAN,
    val speed: Float = 1.0f,
    val directionDeg: Float = 45f,
    val particleCount: Int = 24,
    val intensity: Float = 0.65f,
    val quality: Float = 0.78f,
    val density: Float = 0.6f,
    val blur: Float = 0f,
    val glow: Float = 0.45f,
    val touchReactive: Boolean = true,
    val motionReactive: Boolean = true,
    val localImageUri: String? = null,
    val useCustomColors: Boolean = false,
    val primaryShaderHex: Long = 0xFF1A73E8,
    val secondaryShaderHex: Long = 0xFF00C7BE,
    val tertiaryShaderHex: Long = 0xFF7C3AED,
    val builtInWallpaper: BuiltInWallpaper = BuiltInWallpaper.NONE,
    val wallpaperOpacity: Float = 0.72f,
    val wallpaperKenBurns: Boolean = true
)

@Serializable
data class ComponentEngineConfig(
    val buttonVariant: ButtonVariant = ButtonVariant.FILLED,
    val cardVariant: CardVariant = CardVariant.ELEVATED,
    val navBarVariant: NavBarVariant = NavBarVariant.MATERIAL_BAR,
    val buttonHeightDp: Float = 48f,
    val controlCornerDp: Float = 16f,
    val borderWidthDp: Float = 1.0f,
    val paddingScale: Float = 1.0f,
    val switchVariant: SwitchVariant = SwitchVariant.NATIVE_MATERIAL,
    val sliderVariant: SliderVariant = SliderVariant.MATERIAL,
    val navDockVariant: NavDockVariant = NavDockVariant.MATERIAL_BAR,
    val shapeGrammar: ShapeGrammar = ShapeGrammar.ROUNDED
)

@Serializable
data class IconEngineConfig(
    val packKind: IconPackKind = IconPackKind.ROUNDED,
    val visualStyle: IconVisualStyle = IconVisualStyle.IOS_COLORFUL,
    val sizeDp: Float = 32f,
    val strokeWeight: Float = 1.0f,
    val customTintHex: Long? = null
)

@Serializable
data class HapticEngineConfig(
    val enabled: Boolean = true,
    val tapFeedback: HapticStyle = HapticStyle.SOFT,
    val tabSwitchFeedback: HapticStyle = HapticStyle.MEDIUM,
    val successFeedback: HapticStyle = HapticStyle.CRISP
)

@Serializable
data class AccessibilityEngineConfig(
    val reducedMotion: Boolean = false,
    val highContrastBoost: Boolean = false,
    val enforceMinTouchTarget: Boolean = true,
    val respectSystemFontScale: Boolean = true,
    val colorBlindAssist: ColorBlindAssist = ColorBlindAssist.NONE
)

@Serializable
data class PerformanceEngineConfig(
    val profile: PerformanceProfile = PerformanceProfile.BALANCED,
    val targetFps: Int = 60,
    val agslShadersEnabled: Boolean = true,
    val pauseWhenBackgrounded: Boolean = true,
    val limitOffscreenAnimations: Boolean = true,
    val autoDegradeOnDrop: Boolean = true
)

/**
 * Full versioned personalization profile — single source of truth for the entire app.
 */
@Serializable
data class UltimateProfile(
    val schemaVersion: Int = 2,
    val activeStylePreset: UiStylePreset = UiStylePreset.MATERIAL_YOU,
    val designFamily: DesignFamily = DesignFamily.MATERIAL_3_EXPRESSIVE,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val colors: ColorEngineConfig = ColorEngineConfig(),
    val material: MaterialEngineConfig = MaterialEngineConfig(),
    val liquidGlass: LiquidGlassConfig = LiquidGlassConfig(),
    val animation: AnimationEngineConfig = AnimationEngineConfig(),
    val typography: TypographyEngineConfig = TypographyEngineConfig(),
    val layout: LayoutEngineConfig = LayoutEngineConfig(),
    val shader: ShaderEngineConfig = ShaderEngineConfig(),
    val components: ComponentEngineConfig = ComponentEngineConfig(),
    val icons: IconEngineConfig = IconEngineConfig(),
    val haptics: HapticEngineConfig = HapticEngineConfig(),
    val accessibility: AccessibilityEngineConfig = AccessibilityEngineConfig(),
    val performance: PerformanceEngineConfig = PerformanceEngineConfig(),
    val screenStyleOverrides: Map<String, UiStylePreset> = emptyMap()
)

@Serializable
data class SavedThemePreset(
    val id: String,
    val name: String,
    val category: String = "سفارشی",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val profile: UltimateProfile
)

/**
 * Helper mappings between legacy AppSettings enums and UltimateProfile engines so nothing breaks.
 */
fun GlassStyle.toPreset(): UiStylePreset = when (this) {
    GlassStyle.GOOGLE_SYSTEM -> UiStylePreset.MATERIAL_YOU
    GlassStyle.IOS_CUPERTINO -> UiStylePreset.ANDROID_LIQUID_GLASS
    GlassStyle.BLUR -> UiStylePreset.FROSTED_GLASS
    GlassStyle.ACRYLIC -> UiStylePreset.ACRYLIC
    GlassStyle.MICA -> UiStylePreset.FLUENT_DESIGN
    GlassStyle.MICA_ALT -> UiStylePreset.FLUENT_DESIGN
    GlassStyle.LIQUID_GLASS -> UiStylePreset.LIQUID_GLASS
    GlassStyle.STEAMED_GLASS -> UiStylePreset.FROSTED_GLASS
}

fun BackgroundStyle.toShaderPreset(): ShaderBackdropPreset = when (this) {
    BackgroundStyle.SYSTEM_CLEAN -> ShaderBackdropPreset.SYSTEM_CLEAN
    BackgroundStyle.AURORA_MESH -> ShaderBackdropPreset.AURORA
    BackgroundStyle.OCEAN_GRADIENT -> ShaderBackdropPreset.LIQUID_WAVES
    BackgroundStyle.WARM_SAND -> ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT
    BackgroundStyle.MIDNIGHT_NEON -> ShaderBackdropPreset.PLASMA
    BackgroundStyle.HERO_ART -> ShaderBackdropPreset.LIGHT_RAYS
    BackgroundStyle.ANIMATED_WAVES -> ShaderBackdropPreset.LIQUID_WAVES
    BackgroundStyle.ANIMATED_PARTICLES -> ShaderBackdropPreset.FLOATING_ORBS
    BackgroundStyle.ANIMATED_AURORA_PULSE -> ShaderBackdropPreset.NEBULA
}

fun AnimationStyle.toMotionPreset(): MotionPreset = when (this) {
    AnimationStyle.SPRING_BOUNCE -> MotionPreset.SPRING
    AnimationStyle.SMOOTH_FADE -> MotionPreset.FADE
    AnimationStyle.SLIDE_HORIZONTAL -> MotionPreset.SLIDE
    AnimationStyle.SCALE_ZOOM -> MotionPreset.SCALE
    AnimationStyle.STAGGERED_WAVE -> MotionPreset.STAGGER
    AnimationStyle.NONE -> MotionPreset.NONE
}

fun MotionPreset.toLegacyAnimationStyle(): AnimationStyle = when (this) {
    MotionPreset.SPRING, MotionPreset.BOUNCE, MotionPreset.ELASTIC -> AnimationStyle.SPRING_BOUNCE
    MotionPreset.FADE, MotionPreset.BLUR_TRANSITION, MotionPreset.REVEAL -> AnimationStyle.SMOOTH_FADE
    MotionPreset.SLIDE, MotionPreset.PARALLAX, MotionPreset.SCROLL_ANIMATION -> AnimationStyle.SLIDE_HORIZONTAL
    MotionPreset.SCALE, MotionPreset.ZOOM, MotionPreset.FLIP, MotionPreset.MORPH, MotionPreset.HERO_TRANSITION, MotionPreset.SHARED_ELEMENT -> AnimationStyle.SCALE_ZOOM
    MotionPreset.NONE -> AnimationStyle.NONE
    else -> AnimationStyle.STAGGERED_WAVE
}

fun AccentPreset.toPrimaryHex(): Long = primaryHex
fun AnimationSpeed.toSpeedMultiplier(): Float = when (this) {
    AnimationSpeed.SLOW -> 1.55f
    AnimationSpeed.NORMAL -> 1.0f
    AnimationSpeed.FAST -> 0.55f
}
