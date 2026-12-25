package com.example.design.tokens

import com.example.data.local.AppFontOption
import com.example.data.local.IconVisualStyle
import com.example.data.local.ThemeMode
import com.example.data.local.UiDensity
import com.example.engine.BuiltInWallpaper
import com.example.engine.ButtonVariant
import com.example.engine.CardVariant
import com.example.engine.HomeLayoutKind
import com.example.engine.IconPackKind
import com.example.engine.MotionPreset
import com.example.engine.NavBarVariant
import com.example.engine.ShaderBackdropPreset
import com.example.engine.SurfaceMaterialKind
import com.example.engine.SurfaceTextureKind
import com.example.engine.UiStylePreset
import com.example.engine.UltimateProfile
import kotlinx.serialization.Serializable

/**
 * 20 genuinely distinct Design Families for Baygan Design Engine 2.0.
 * Each family defines independent tokens, shapes, component variants, navigation chrome,
 * motion language, wallpaper pairing, and macro surface texture.
 */
@Serializable
enum class DesignFamily(
    val titleFa: String,
    val titleEn: String,
    val categoryFa: String,
    val categoryEn: String,
    val summaryFa: String,
    val summaryEn: String
) {
    LIQUID_GLASS("شیشه مایع واقعی", "Liquid Glass", "اپتیکی", "Optical", "شکست نور، لنز و پراکندگی RGB واقعی با Backdrop", "Real AGSL lens refraction & dispersion"),
    CRYSTAL("کریستالی", "Crystal", "اپتیکی", "Optical", "برش‌های شفاف منشوری با لبه‌های درخشان", "Beveled crystal optics & crisp specular rims"),
    FROSTED_ICE("شیشه بخار مات یخ‌زده", "Frosted Ice", "اپتیکی", "Optical", "شیشه مات مه‌آلود با بافت مرمر و آرامش بالا", "Dense frosted mist with alabaster veins"),
    TITANIUM("تیتانیوم", "Titanium", "صنعتی", "Industrial", "فلز برس‌خورده هوافضا با داک صنعتی", "Brushed aerospace titanium & HUD dock"),
    MATERIAL_3_EXPRESSIVE("متریال ۳ اکسپرسیو", "Material 3 Expressive", "مدرن", "Modern", "رنگ‌های پویا، کپسول‌های پرانرژی و فیزیک فنری", "Expressive M3 shapes & spring physics"),
    NOIR("نویر (NullUi)", "Noir / NullUi", "مینیمال", "Minimal", "مشکی خالص، خطوط مویی و بدون هیچ نویز اضافه", "Zero-noise obsidian hairline minimalism"),
    BENTO("بنتو", "Bento", "مدرن", "Modern", "چیدمان ماژولار شبکه‌ای با کارت‌های متمایز", "Modular bento blocks & structured cards"),
    MINIMAL_PRO("مینیمال پرو", "Minimal Pro", "مینیمال", "Minimal", "فضای تنفس بالا، تایپوگرافی دقیق و بدون شلوغی", "Airy Swiss hierarchy & crisp typography"),
    QUANTUM("کوانتوم", "Quantum", "آینده‌نگر", "Futuristic", "انرژی آبی-فیروزه‌ای با پرتوهای نوری چرخان", "Electric quantum beams & deep depth"),
    FLUENT("فلوئنت ویندوز ۱۱", "Fluent Win 11", "دسکتاپ", "Desktop", "ساختار تمیز ویندوز ۱۱ با آیکون تک‌رنگ", "Clean Fluent geometry & monochrome icons"),
    ACRYLIC("اکریلیک بافت‌دار", "Acrylic", "اپتیکی", "Optical", "شیشه نیمه‌شفاف با دانه میکرو و بافت واقعی", "Textured acrylic noise & soft depth"),
    MICA("میکا لایه‌ای", "Mica", "دسکتاپ", "Desktop", "ته‌رنگ ملایم محیطی برای خوانایی طولانی", "Ambient layered tint for long readability"),
    CYBERPUNK("سایبرپانک", "Cyberpunk", "آینده‌نگر", "Futuristic", "کنتراست تند نئون سرخابی و فیروزه‌ای", "High-contrast neon magenta & cyan grid"),
    AMOLED("آمولد خالص", "AMOLED", "مینیمال", "Minimal", "پس‌زمینه کاملاً سیاه برای کاهش مصرف نمایشگر", "True #000000 OLED contrast & low draw"),
    LUXURY("لوکس طلایی", "Luxury", "ویژه", "Signature", "ابسیدین مخملی با جزئیات طلایی شامپاینی", "Obsidian silk & warm champagne accents"),
    HOLOGRAPHIC("هولوگرافیک", "Holographic", "اپتیکی", "Optical", "طیف رنگین‌کمانی Glass HQ با درخشش منشوری", "Iridescent opal foil & rainbow corner prism"),
    NEO_BRUTALISM("نئو بروتالیسم", "Neo-Brutalism", "ویژه", "Signature", "خطوط ضخیم، سایه سفت و گوشه‌های قاطع", "Bold outlines, sharp corners & tactile pop"),
    CLAY("سفال نرم (Clay)", "Clay", "نرم", "Soft", "فرم‌های برجسته نرم با گوشه‌های بسیار گرد", "Plump tactile clay surfaces & soft warmth"),
    RETRO("رترو سینث‌ویو", "Retro", "ویژه", "Signature", "افق غروب نئون و حس کلاسیک دهه ۸۰", "Synthwave sunset horizon & crisp scanlines"),
    MODERN_CLASSIC("مدرن کلاسیک", "Modern Classic", "مدرن", "Modern", "تعادل حرفه‌ای رنگ، فاصله و خوانایی اداری", "Timeless balanced corporate-grade clarity")
}

@Serializable
enum class SwitchVariant(val titleFa: String, val titleEn: String) {
    NATIVE_MATERIAL("متریال استاندارد", "Native Material"),
    GLASS_TOGGLE("شیشه‌ای شفاف", "Glass Toggle"),
    LIQUID_LENS_SWITCH("لنز مایع اپتیکی", "Liquid Lens"),
    SQUASH_TOGGLE("فشاری کشسان", "Squash Toggle"),
    CAPSULE_TOGGLE("کپسولی کلاسیک", "Capsule"),
    MINIMAL_TOGGLE("مینیمال باریک", "Minimal"),
    SEGMENTED_TOGGLE("دوحالته (روشن/خاموش)", "Segmented"),
    SPRING_TOGGLE("فنری پرشی", "Spring Toggle")
}

@Serializable
enum class SliderVariant(val titleFa: String, val titleEn: String) {
    MATERIAL("متریال استاندارد", "Material"),
    LIQUID_GLASS("شیشه مایع", "Liquid Glass"),
    LENS_THUMB("دستگیره لنزی", "Lens Thumb"),
    GRADIENT("طیف گرادیانی", "Gradient"),
    SEGMENTED("تکه‌تکه (Segmented)", "Segmented"),
    DISCRETE_STEP("پله‌ای دقیق", "Discrete Step"),
    MINIMAL("خطی مینیمال", "Minimal"),
    CAPSULE("کپسولی ضخیم", "Capsule")
}

@Serializable
enum class NavDockVariant(val titleFa: String, val titleEn: String) {
    MATERIAL_BAR("نوار متریال ۳", "Material Bar"),
    FLOATING_GLASS_DOCK("داک شیشه‌ای شناور", "Floating Glass Dock"),
    CAPSULE_NAVIGATION("ناوبری کپسولی", "Capsule Navigation"),
    ELASTIC_INDICATOR("نشانگر کشسان", "Elastic Indicator"),
    MORPHING_INDICATOR("نشانگر دگردیس", "Morphing Indicator"),
    MINIMAL_TAB_BAR("تب‌بار مینیمال", "Minimal Tab Bar"),
    SEGMENTED_NAVIGATION("ناوبری تکه‌بندی‌شده", "Segmented Nav"),
    ADAPTIVE_RAIL("ریل تطبیقی کنار", "Adaptive Rail")
}

@Serializable
enum class ShapeGrammar(val titleFa: String, val titleEn: String) {
    ROUNDED("گرد متعادل", "Rounded"),
    SQUIRCLE("مربع‌گرد نرم", "Squircle"),
    PILL("کپسولی کامل", "Pill"),
    SHARP("تیز و دقیق", "Sharp"),
    BRUTALIST("بروتالیستی قاطع", "Brutalist")
}

@Serializable
enum class StudioLevel(val titleFa: String, val titleEn: String) {
    BASIC("ساده", "Basic"),
    ADVANCED("پیشرفته", "Advanced"),
    EXPERT("حرفه‌ای", "Expert")
}

data class DesignFamilySpec(
    val family: DesignFamily,
    val basePreset: UiStylePreset,
    val themeMode: ThemeMode,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val lightBgHex: Long,
    val lightSurfaceHex: Long,
    val lightTextHex: Long,
    val darkBgHex: Long,
    val darkSurfaceHex: Long,
    val darkTextHex: Long,
    val shapeGrammar: ShapeGrammar,
    val cornerRadiusDp: Float,
    val density: UiDensity,
    val materialKind: SurfaceMaterialKind,
    val surfaceTexture: SurfaceTextureKind,
    val textureOpacity: Float,
    val glassEnabled: Boolean,
    val glassOpacity: Float,
    val blurIntensity: Float,
    val refractionStrength: Float,
    val chromaticAberration: Float,
    val specularIntensity: Float,
    val frostAmount: Float,
    val switchVariant: SwitchVariant,
    val sliderVariant: SliderVariant,
    val navDockVariant: NavDockVariant,
    val buttonVariant: ButtonVariant,
    val cardVariant: CardVariant,
    val homeLayoutKind: HomeLayoutKind,
    val motionPreset: MotionPreset,
    val shaderBackdrop: ShaderBackdropPreset,
    val wallpaper: BuiltInWallpaper,
    val fontOption: AppFontOption,
    val iconPack: IconPackKind,
    val iconStyle: IconVisualStyle,
    val amoledPureBlack: Boolean = false,
    val shimmer: Boolean = false,
    val animatedBorder: Boolean = false,
    val glowPulse: Boolean = false
)

object DesignFamilies {

    private val specs: Map<DesignFamily, DesignFamilySpec> = listOf(
        DesignFamilySpec(
            DesignFamily.LIQUID_GLASS, UiStylePreset.LIQUID_GLASS, ThemeMode.AUTO,
            0xFF007AFF, 0xFF0EA5E9, 0xFF8B5CF6,
            0xFFEAF2FF, 0xFFFFFFFF, 0xFF0F172A, 0xFF070C17, 0xFF141E30, 0xFFF8FAFC,
            ShapeGrammar.PILL, 24f, UiDensity.NORMAL, SurfaceMaterialKind.LIQUID_GLASS,
            SurfaceTextureKind.NONE, 0.12f, true, 0.62f, 22f, 0.78f, 0.48f, 0.90f, 0.18f,
            SwitchVariant.LIQUID_LENS_SWITCH, SliderVariant.LENS_THUMB, NavDockVariant.FLOATING_GLASS_DOCK,
            ButtonVariant.GLASS, CardVariant.GLASS, HomeLayoutKind.LIST,
            MotionPreset.SPRING, ShaderBackdropPreset.AURORA, BuiltInWallpaper.LIQUID_AURORA,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL, shimmer = true
        ),
        DesignFamilySpec(
            DesignFamily.CRYSTAL, UiStylePreset.CRYSTAL, ThemeMode.LIGHT,
            0xFF0284C7, 0xFF06B6D4, 0xFF6366F1,
            0xFFF0F9FF, 0xFFFFFFFF, 0xFF0C1A2A, 0xFF050C18, 0xFF0F1D32, 0xFFF0F9FF,
            ShapeGrammar.SQUIRCLE, 16f, UiDensity.NORMAL, SurfaceMaterialKind.CRYSTAL,
            SurfaceTextureKind.IRIDESCENT_FOIL, 0.18f, true, 0.58f, 16f, 0.86f, 0.62f, 0.96f, 0.08f,
            SwitchVariant.GLASS_TOGGLE, SliderVariant.LIQUID_GLASS, NavDockVariant.MORPHING_INDICATOR,
            ButtonVariant.GLASS, CardVariant.GLASS, HomeLayoutKind.LIST,
            MotionPreset.SCALE, ShaderBackdropPreset.LIGHT_RAYS, BuiltInWallpaper.CRYSTAL_PRISM,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME
        ),
        DesignFamilySpec(
            DesignFamily.FROSTED_ICE, UiStylePreset.FROSTED_GLASS, ThemeMode.AUTO,
            0xFF3B82F6, 0xFF64748B, 0xFF94A3B8,
            0xFFEFF4FA, 0xFFF8FAFF, 0xFF1E293B, 0xFF0F172A, 0xFF1E293B, 0xFFF1F5F9,
            ShapeGrammar.ROUNDED, 22f, UiDensity.SPACIOUS, SurfaceMaterialKind.FROSTED,
            SurfaceTextureKind.FROSTED_MARBLE, 0.22f, true, 0.80f, 28f, 0.26f, 0.12f, 0.52f, 0.82f,
            SwitchVariant.CAPSULE_TOGGLE, SliderVariant.CAPSULE, NavDockVariant.CAPSULE_NAVIGATION,
            ButtonVariant.TONAL, CardVariant.GLASS, HomeLayoutKind.LIST,
            MotionPreset.FADE, ShaderBackdropPreset.FLOATING_ORBS, BuiltInWallpaper.SUNSET_GLASS,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL
        ),
        DesignFamilySpec(
            DesignFamily.TITANIUM, UiStylePreset.TITANIUM, ThemeMode.DARK,
            0xFFD4D4D8, 0xFFA1A1AA, 0xFF38BDF8,
            0xFFE2E8F0, 0xFFF1F5F9, 0xFF0F172A, 0xFF141619, 0xFF22262C, 0xFFF4F4F5,
            ShapeGrammar.SHARP, 10f, UiDensity.COMPACT, SurfaceMaterialKind.TITANIUM,
            SurfaceTextureKind.BRUSHED_TITANIUM, 0.24f, false, 0.94f, 4f, 0.08f, 0.0f, 0.72f, 0.05f,
            SwitchVariant.SEGMENTED_TOGGLE, SliderVariant.DISCRETE_STEP, NavDockVariant.SEGMENTED_NAVIGATION,
            ButtonVariant.FILLED, CardVariant.OUTLINED, HomeLayoutKind.LIST,
            MotionPreset.SLIDE, ShaderBackdropPreset.METALLIC_SURFACE, BuiltInWallpaper.OBSIDIAN_SILK,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME
        ),
        DesignFamilySpec(
            DesignFamily.MATERIAL_3_EXPRESSIVE, UiStylePreset.MATERIAL_YOU, ThemeMode.AUTO,
            0xFF1A73E8, 0xFF00897B, 0xFF7C3AED,
            0xFFF6F8FB, 0xFFFFFFFF, 0xFF111418, 0xFF0E1117, 0xFF181D27, 0xFFF2F4F8,
            ShapeGrammar.PILL, 24f, UiDensity.NORMAL, SurfaceMaterialKind.STANDARD,
            SurfaceTextureKind.NONE, 0.0f, false, 0.96f, 0f, 0f, 0f, 0.14f, 0f,
            SwitchVariant.SPRING_TOGGLE, SliderVariant.MATERIAL, NavDockVariant.ELASTIC_INDICATOR,
            ButtonVariant.FILLED, CardVariant.ELEVATED, HomeLayoutKind.LIST,
            MotionPreset.SPRING, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL
        ),
        DesignFamilySpec(
            DesignFamily.NOIR, UiStylePreset.NULL_UI, ThemeMode.DARK,
            0xFFE4E4E7, 0xFFA1A1AA, 0xFF71717A,
            0xFFFAFAFA, 0xFFFFFFFF, 0xFF09090B, 0xFF000000, 0xFF0B0B0D, 0xFFFAFAFA,
            ShapeGrammar.SHARP, 8f, UiDensity.COMPACT, SurfaceMaterialKind.NULL_MINIMAL,
            SurfaceTextureKind.NONE, 0.0f, false, 0.98f, 0f, 0f, 0f, 0.05f, 0f,
            SwitchVariant.MINIMAL_TOGGLE, SliderVariant.MINIMAL, NavDockVariant.MINIMAL_TAB_BAR,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, HomeLayoutKind.LIST,
            MotionPreset.FADE, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.VAZIRMATN, IconPackKind.MINIMAL, IconVisualStyle.WIN11_MONOCHROME, amoledPureBlack = true
        ),
        DesignFamilySpec(
            DesignFamily.BENTO, UiStylePreset.BENTO_UI, ThemeMode.AUTO,
            0xFF2563EB, 0xFF10B981, 0xFFF59E0B,
            0xFFF1F5F9, 0xFFFFFFFF, 0xFF0F172A, 0xFF0A0D12, 0xFF141922, 0xFFF8FAFC,
            ShapeGrammar.SQUIRCLE, 22f, UiDensity.NORMAL, SurfaceMaterialKind.BENTO,
            SurfaceTextureKind.NONE, 0.0f, false, 0.96f, 0f, 0f, 0f, 0.25f, 0f,
            SwitchVariant.SEGMENTED_TOGGLE, SliderVariant.SEGMENTED, NavDockVariant.SEGMENTED_NAVIGATION,
            ButtonVariant.PILL, CardVariant.OUTLINED, HomeLayoutKind.BENTO,
            MotionPreset.STAGGER, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL
        ),
        DesignFamilySpec(
            DesignFamily.MINIMAL_PRO, UiStylePreset.NULL_UI, ThemeMode.LIGHT,
            0xFF0F172A, 0xFF475569, 0xFF94A3B8,
            0xFFFBFBFD, 0xFFFFFFFF, 0xFF0F172A, 0xFF0E1014, 0xFF161920, 0xFFF1F5F9,
            ShapeGrammar.ROUNDED, 14f, UiDensity.SPACIOUS, SurfaceMaterialKind.STANDARD,
            SurfaceTextureKind.NONE, 0.0f, false, 0.98f, 0f, 0f, 0f, 0.08f, 0f,
            SwitchVariant.MINIMAL_TOGGLE, SliderVariant.MINIMAL, NavDockVariant.MINIMAL_TAB_BAR,
            ButtonVariant.OUTLINED, CardVariant.FLAT_TONAL, HomeLayoutKind.LIST,
            MotionPreset.FADE, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.VAZIRMATN, IconPackKind.MINIMAL, IconVisualStyle.WIN11_MONOCHROME
        ),
        DesignFamilySpec(
            DesignFamily.QUANTUM, UiStylePreset.VITRO, ThemeMode.DARK,
            0xFF38BDF8, 0xFF818CF8, 0xFFC084FC,
            0xFFE8EDFF, 0xFFFFFFFF, 0xFF0B1120, 0xFF04071A, 0xFF0E1638, 0xFFF5F8FF,
            ShapeGrammar.SQUIRCLE, 20f, UiDensity.NORMAL, SurfaceMaterialKind.VITRO_SHADER,
            SurfaceTextureKind.CARBON_WEAVE, 0.14f, true, 0.62f, 24f, 0.72f, 0.68f, 0.88f, 0.22f,
            SwitchVariant.LIQUID_LENS_SWITCH, SliderVariant.GRADIENT, NavDockVariant.FLOATING_GLASS_DOCK,
            ButtonVariant.NEON_GLOW, CardVariant.GRADIENT_BORDER, HomeLayoutKind.BENTO,
            MotionPreset.FLIP, ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT, BuiltInWallpaper.VITRO_CYBER,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL, animatedBorder = true, glowPulse = true
        ),
        DesignFamilySpec(
            DesignFamily.FLUENT, UiStylePreset.FLUENT_DESIGN, ThemeMode.AUTO,
            0xFF0067C0, 0xFF0078D4, 0xFF5C2D91,
            0xFFF3F3F3, 0xFFFFFFFF, 0xFF1B1B1B, 0xFF1C1C1C, 0xFF282828, 0xFFF5F5F5,
            ShapeGrammar.ROUNDED, 10f, UiDensity.COMPACT, SurfaceMaterialKind.MICA,
            SurfaceTextureKind.NONE, 0.0f, false, 0.92f, 16f, 0.12f, 0.04f, 0.36f, 0.35f,
            SwitchVariant.CAPSULE_TOGGLE, SliderVariant.DISCRETE_STEP, NavDockVariant.MATERIAL_BAR,
            ButtonVariant.FILLED, CardVariant.OUTLINED, HomeLayoutKind.LIST,
            MotionPreset.SLIDE, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME
        ),
        DesignFamilySpec(
            DesignFamily.ACRYLIC, UiStylePreset.ACRYLIC, ThemeMode.AUTO,
            0xFF2563EB, 0xFF0D9488, 0xFF6366F1,
            0xFFEDF2F7, 0xFFFFFFFF, 0xFF0F172A, 0xFF0F131B, 0xFF1B2230, 0xFFF1F5F9,
            ShapeGrammar.ROUNDED, 16f, UiDensity.NORMAL, SurfaceMaterialKind.ACRYLIC,
            SurfaceTextureKind.FROSTED_MARBLE, 0.24f, true, 0.78f, 22f, 0.22f, 0.10f, 0.42f, 0.48f,
            SwitchVariant.GLASS_TOGGLE, SliderVariant.LIQUID_GLASS, NavDockVariant.CAPSULE_NAVIGATION,
            ButtonVariant.TONAL, CardVariant.GLASS, HomeLayoutKind.LIST,
            MotionPreset.SPRING, ShaderBackdropPreset.NOISE, BuiltInWallpaper.OBSIDIAN_SILK,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.WIN11_MONOCHROME
        ),
        DesignFamilySpec(
            DesignFamily.MICA, UiStylePreset.FLUENT_DESIGN, ThemeMode.AUTO,
            0xFF0EA5E9, 0xFF6366F1, 0xFF14B8A6,
            0xFFF0F4F9, 0xFFFAFBFD, 0xFF18202C, 0xFF161922, 0xFF222736, 0xFFF1F5F9,
            ShapeGrammar.ROUNDED, 12f, UiDensity.NORMAL, SurfaceMaterialKind.MICA,
            SurfaceTextureKind.FROSTED_MARBLE, 0.08f, false, 0.90f, 14f, 0.08f, 0.0f, 0.26f, 0.28f,
            SwitchVariant.NATIVE_MATERIAL, SliderVariant.MATERIAL, NavDockVariant.MATERIAL_BAR,
            ButtonVariant.TONAL, CardVariant.FLAT_TONAL, HomeLayoutKind.LIST,
            MotionPreset.PARALLAX, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.MILKY_STUDIO,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME
        ),
        DesignFamilySpec(
            DesignFamily.CYBERPUNK, UiStylePreset.VITRO, ThemeMode.DARK,
            0xFFFF0080, 0xFF00F5FF, 0xFFFACC15,
            0xFFFFF1F2, 0xFFFFFFFF, 0xFF1A0918, 0xFF070212, 0xFF140929, 0xFFFDF4FF,
            ShapeGrammar.BRUTALIST, 6f, UiDensity.COMPACT, SurfaceMaterialKind.VITRO_SHADER,
            SurfaceTextureKind.CARBON_WEAVE, 0.24f, true, 0.72f, 14f, 0.52f, 0.78f, 0.85f, 0.14f,
            SwitchVariant.SEGMENTED_TOGGLE, SliderVariant.GRADIENT, NavDockVariant.SEGMENTED_NAVIGATION,
            ButtonVariant.NEON_GLOW, CardVariant.GRADIENT_BORDER, HomeLayoutKind.GRID,
            MotionPreset.ROTATION, ShaderBackdropPreset.RETRO_SYNTHWAVE, BuiltInWallpaper.VITRO_CYBER,
            AppFontOption.SPACE_GROTESK, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL, animatedBorder = true
        ),
        DesignFamilySpec(
            DesignFamily.AMOLED, UiStylePreset.NULL_UI, ThemeMode.DARK,
            0xFF38BDF8, 0xFF22C55E, 0xFFA855F7,
            0xFFFFFFFF, 0xFFF8FAFC, 0xFF09090B, 0xFF000000, 0xFF050507, 0xFFFFFFFF,
            ShapeGrammar.ROUNDED, 14f, UiDensity.COMPACT, SurfaceMaterialKind.NULL_MINIMAL,
            SurfaceTextureKind.NONE, 0.0f, false, 1.0f, 0f, 0f, 0f, 0.08f, 0f,
            SwitchVariant.MINIMAL_TOGGLE, SliderVariant.MINIMAL, NavDockVariant.MINIMAL_TAB_BAR,
            ButtonVariant.OUTLINED, CardVariant.OUTLINED, HomeLayoutKind.LIST,
            MotionPreset.FADE, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.VAZIRMATN, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME, amoledPureBlack = true
        ),
        DesignFamilySpec(
            DesignFamily.LUXURY, UiStylePreset.TITANIUM, ThemeMode.DARK,
            0xFFD4AF37, 0xFFF5D07B, 0xFF9CA3AF,
            0xFFFAF8F5, 0xFFFFFFFF, 0xFF1F1B14, 0xFF0C0A08, 0xFF191510, 0xFFFAF3E0,
            ShapeGrammar.SQUIRCLE, 18f, UiDensity.SPACIOUS, SurfaceMaterialKind.CRYSTAL,
            SurfaceTextureKind.BRUSHED_TITANIUM, 0.16f, true, 0.78f, 16f, 0.36f, 0.22f, 0.78f, 0.24f,
            SwitchVariant.CAPSULE_TOGGLE, SliderVariant.GRADIENT, NavDockVariant.CAPSULE_NAVIGATION,
            ButtonVariant.FILLED, CardVariant.GRADIENT_BORDER, HomeLayoutKind.LIST,
            MotionPreset.WAVE, ShaderBackdropPreset.SMOKE, BuiltInWallpaper.OBSIDIAN_SILK,
            AppFontOption.NOTO_NASKH, IconPackKind.OUTLINED, IconVisualStyle.WIN11_MONOCHROME, shimmer = true
        ),
        DesignFamilySpec(
            DesignFamily.HOLOGRAPHIC, UiStylePreset.GLASS_HQ, ThemeMode.LIGHT,
            0xFF18181B, 0xFF06B6D4, 0xFFEC4899,
            0xFFE5EAF0, 0xFFF8FAFC, 0xFF0F172A, 0xFF0E1118, 0xFF1A202C, 0xFFF8FAFC,
            ShapeGrammar.PILL, 22f, UiDensity.NORMAL, SurfaceMaterialKind.GLASS_HQ_PRISM,
            SurfaceTextureKind.IRIDESCENT_FOIL, 0.22f, true, 0.62f, 20f, 0.78f, 0.86f, 0.94f, 0.22f,
            SwitchVariant.LIQUID_LENS_SWITCH, SliderVariant.LENS_THUMB, NavDockVariant.MORPHING_INDICATOR,
            ButtonVariant.GLASS, CardVariant.GLASS, HomeLayoutKind.BENTO,
            MotionPreset.MORPH, ShaderBackdropPreset.HOLOGRAPHIC_SURFACE, BuiltInWallpaper.MILKY_STUDIO,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL, shimmer = true
        ),
        DesignFamilySpec(
            DesignFamily.NEO_BRUTALISM, UiStylePreset.BENTO_UI, ThemeMode.LIGHT,
            0xFF111111, 0xFFFFD600, 0xFFFF3366,
            0xFFFFFBEA, 0xFFFFFFFF, 0xFF09090B, 0xFF18181B, 0xFF27272A, 0xFFFAFAFA,
            ShapeGrammar.BRUTALIST, 4f, UiDensity.COMPACT, SurfaceMaterialKind.BENTO,
            SurfaceTextureKind.NONE, 0.0f, false, 1.0f, 0f, 0f, 0f, 0.0f, 0f,
            SwitchVariant.SQUASH_TOGGLE, SliderVariant.SEGMENTED, NavDockVariant.SEGMENTED_NAVIGATION,
            ButtonVariant.BRUTALIST, CardVariant.NEO_OFFSET, HomeLayoutKind.GRID,
            MotionPreset.BOUNCE, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.RUBIK, IconPackKind.FILLED, IconVisualStyle.IOS_COLORFUL
        ),
        DesignFamilySpec(
            DesignFamily.CLAY, UiStylePreset.FROSTED_GLASS, ThemeMode.LIGHT,
            0xFF6366F1, 0xFFEC4899, 0xFF14B8A6,
            0xFFEEF2FF, 0xFFFFFFFF, 0xFF1E1B4B, 0xFF16182C, 0xFF232645, 0xFFEEF2FF,
            ShapeGrammar.PILL, 28f, UiDensity.SPACIOUS, SurfaceMaterialKind.STANDARD,
            SurfaceTextureKind.NONE, 0.0f, false, 0.94f, 6f, 0.05f, 0.0f, 0.35f, 0.12f,
            SwitchVariant.SQUASH_TOGGLE, SliderVariant.CAPSULE, NavDockVariant.ELASTIC_INDICATOR,
            ButtonVariant.PILL, CardVariant.ELEVATED, HomeLayoutKind.BENTO,
            MotionPreset.ELASTIC, ShaderBackdropPreset.ORGANIC_SHAPES, BuiltInWallpaper.EMERALD_GLASS,
            AppFontOption.CAIRO, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL
        ),
        DesignFamilySpec(
            DesignFamily.RETRO, UiStylePreset.ANDROID_LIQUID_GLASS, ThemeMode.DARK,
            0xFFFB7185, 0xFFFBBF24, 0xFF38BDF8,
            0xFFFFF7ED, 0xFFFFFFFF, 0xFF2A140E, 0xFF140724, 0xFF24103B, 0xFFFDE68A,
            ShapeGrammar.ROUNDED, 14f, UiDensity.NORMAL, SurfaceMaterialKind.VITRO_SHADER,
            SurfaceTextureKind.NONE, 0.0f, true, 0.72f, 12f, 0.42f, 0.56f, 0.65f, 0.18f,
            SwitchVariant.CAPSULE_TOGGLE, SliderVariant.GRADIENT, NavDockVariant.CAPSULE_NAVIGATION,
            ButtonVariant.NEON_GLOW, CardVariant.GRADIENT_BORDER, HomeLayoutKind.LIST,
            MotionPreset.ZOOM, ShaderBackdropPreset.RETRO_SYNTHWAVE, BuiltInWallpaper.SUNSET_GLASS,
            AppFontOption.RUBIK, IconPackKind.TWO_TONE, IconVisualStyle.IOS_COLORFUL
        ),
        DesignFamilySpec(
            DesignFamily.MODERN_CLASSIC, UiStylePreset.MATERIAL_YOU, ThemeMode.AUTO,
            0xFF1E3A8A, 0xFF0F766E, 0xFF475569,
            0xFFF8FAFC, 0xFFFFFFFF, 0xFF0F172A, 0xFF0F172A, 0xFF1E293B, 0xFFF8FAFC,
            ShapeGrammar.ROUNDED, 14f, UiDensity.NORMAL, SurfaceMaterialKind.STANDARD,
            SurfaceTextureKind.NONE, 0.0f, false, 0.98f, 0f, 0f, 0f, 0.12f, 0f,
            SwitchVariant.NATIVE_MATERIAL, SliderVariant.MATERIAL, NavDockVariant.MATERIAL_BAR,
            ButtonVariant.FILLED, CardVariant.ELEVATED, HomeLayoutKind.LIST,
            MotionPreset.SLIDE, ShaderBackdropPreset.SYSTEM_CLEAN, BuiltInWallpaper.NONE,
            AppFontOption.VAZIRMATN, IconPackKind.ROUNDED, IconVisualStyle.IOS_COLORFUL
        )
    ).associateBy { it.family }

    fun specFor(family: DesignFamily): DesignFamilySpec =
        specs[family] ?: specs.getValue(DesignFamily.MATERIAL_3_EXPRESSIVE)

    fun migrateFromPreset(preset: UiStylePreset): DesignFamily = when (preset) {
        UiStylePreset.LIQUID_GLASS -> DesignFamily.LIQUID_GLASS
        UiStylePreset.CRYSTAL -> DesignFamily.CRYSTAL
        UiStylePreset.FROSTED_GLASS -> DesignFamily.FROSTED_ICE
        UiStylePreset.FLUENT_DESIGN -> DesignFamily.FLUENT
        UiStylePreset.ACRYLIC -> DesignFamily.ACRYLIC
        UiStylePreset.MATERIAL_YOU -> DesignFamily.MATERIAL_3_EXPRESSIVE
        UiStylePreset.BENTO_UI -> DesignFamily.BENTO
        UiStylePreset.TITANIUM -> DesignFamily.TITANIUM
        UiStylePreset.NULL_UI -> DesignFamily.NOIR
        UiStylePreset.GLASS_HQ -> DesignFamily.HOLOGRAPHIC
        UiStylePreset.LIQUID_GL -> DesignFamily.LIQUID_GLASS
        UiStylePreset.VITRO -> DesignFamily.QUANTUM
        UiStylePreset.ANDROID_LIQUID_GLASS -> DesignFamily.LIQUID_GLASS
    }

    fun applyFamily(
        base: UltimateProfile,
        family: DesignFamily,
        preserveThemeMode: Boolean = false
    ): UltimateProfile {
        val s = specFor(family)
        return base.copy(
            activeStylePreset = s.basePreset,
            designFamily = family,
            themeMode = if (preserveThemeMode) base.themeMode else s.themeMode,
            colors = base.colors.copy(
                useCustomColors = family != DesignFamily.MATERIAL_3_EXPRESSIVE,
                primaryHex = s.primaryHex,
                secondaryHex = s.secondaryHex,
                accentHex = s.tertiaryHex,
                backgroundHex = s.lightBgHex,
                surfaceHex = s.lightSurfaceHex,
                textHex = s.lightTextHex,
                amoledPureBlack = s.amoledPureBlack
            ),
            material = base.material.copy(
                kind = s.materialKind,
                surfaceTexture = s.surfaceTexture,
                textureOpacity = s.textureOpacity,
                elevationDp = if (s.amoledPureBlack || family == DesignFamily.NOIR) 0f else 4f,
                borderWidthDp = if (family == DesignFamily.NEO_BRUTALISM) 2.2f else 1.1f
            ),
            liquidGlass = base.liquidGlass.copy(
                enabled = s.glassEnabled,
                opacity = s.glassOpacity,
                blurIntensity = s.blurIntensity,
                refractionStrength = s.refractionStrength,
                chromaticAberration = s.chromaticAberration,
                specularIntensity = s.specularIntensity,
                frostAmount = s.frostAmount
            ),
            animation = base.animation.copy(
                primaryPreset = s.motionPreset,
                pageEnter = s.motionPreset,
                shimmerEnabled = s.shimmer,
                animatedBorderEnabled = s.animatedBorder,
                glowPulseEnabled = s.glowPulse
            ),
            typography = base.typography.copy(fontOption = s.fontOption),
            layout = base.layout.copy(
                cornerRadiusDp = s.cornerRadiusDp,
                density = s.density,
                homeLayoutKind = s.homeLayoutKind
            ),
            shader = base.shader.copy(
                backdropPreset = s.shaderBackdrop,
                builtInWallpaper = s.wallpaper,
                primaryShaderHex = s.primaryHex,
                secondaryShaderHex = s.secondaryHex,
                tertiaryShaderHex = s.tertiaryHex
            ),
            components = base.components.copy(
                buttonVariant = s.buttonVariant,
                cardVariant = s.cardVariant,
                navBarVariant = when (s.navDockVariant) {
                    NavDockVariant.MATERIAL_BAR -> NavBarVariant.MATERIAL_BAR
                    NavDockVariant.MINIMAL_TAB_BAR -> NavBarVariant.MINIMAL_FLAT
                    NavDockVariant.SEGMENTED_NAVIGATION -> NavBarVariant.HUD_DOCK
                    else -> NavBarVariant.FLOATING_GLASS_PILL
                },
                switchVariant = s.switchVariant,
                sliderVariant = s.sliderVariant,
                navDockVariant = s.navDockVariant,
                shapeGrammar = s.shapeGrammar
            ),
            icons = base.icons.copy(packKind = s.iconPack, visualStyle = s.iconStyle)
        )
    }
}
