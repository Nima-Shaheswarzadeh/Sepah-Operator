package com.example.engine

import androidx.annotation.DrawableRes
import com.example.R
import kotlinx.serialization.Serializable

/**
 * Curated high-resolution bundled wallpapers stored in res/drawable/.
 * Paired cleanly with Coil AsyncImage + subtle optional Ken Burns motion.
 */
@Serializable
enum class BuiltInWallpaper(
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    @DrawableRes val drawableRes: Int?,
    val isDarkOptimized: Boolean = true
) {
    NONE(
        "بدون تصویر", "None",
        "فقط رنگ یا شیدر پس‌زمینه", "Pure color or shader only",
        null, false
    ),
    LIQUID_AURORA(
        "شفق مایع", "Liquid Aurora",
        "نوارهای ابریشمی فیروزه‌ای و بنفش", "Teal & violet liquid glass ribbons",
        R.drawable.img_bg_liquid_aurora, true
    ),
    CRYSTAL_PRISM(
        "منشور کریستالی", "Crystal Prism",
        "کریستال‌های شفاف با شکست طیفی", "Faceted crystal with spectral glints",
        R.drawable.img_bg_crystal_prism, false
    ),
    AZURE_WAVES(
        "امواج لاجوردی", "Azure Waves",
        "موج‌های شیشه‌ای آبی زنده (LiquidGL)", "Luminous fluid blue glass waves",
        R.drawable.img_bg_azure_waves, false
    ),
    VITRO_CYBER(
        "صفحات نوری Vitro", "Vitro Planes",
        "شیشه‌های معلق آبی و بنفش نئون", "Glowing cobalt & amethyst glass planes",
        R.drawable.img_bg_vitro_cyber, true
    ),
    MILKY_STUDIO(
        "استودیو شیری", "Milky Studio",
        "سفید نقره‌ای با طیف گوشه‌ای (Glass HQ)", "Alabaster silver with prism corners",
        R.drawable.img_bg_milky_studio, false
    ),
    OBSIDIAN_SILK(
        "ابریشم ابسیدین", "Obsidian Silk",
        "موج مشکی مات با لبه شامپاینی", "Matte black silk with champagne rims",
        R.drawable.img_bg_obsidian_silk, true
    ),
    EMERALD_GLASS(
        "شیشه زمردی", "Emerald Glass",
        "روبان‌های زمردی عمیق و آرام", "Sculpted jade & sea-glass ribbons",
        R.drawable.img_bg_emerald_glass, true
    ),
    SUNSET_GLASS(
        "شیشه غروب", "Sunset Glass",
        "لایه‌های شیشه مات کهربایی و رز", "Frosted amber, peach & indigo dusk",
        R.drawable.img_bg_sunset_glass, true
    )
}

/**
 * Real macro surface textures overlaid softly on BayganSurface cards.
 */
@Serializable
enum class SurfaceTextureKind(
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    @DrawableRes val drawableRes: Int?
) {
    NONE(
        "بدون تکسچر", "None",
        "سطح صاف دیجیتال", "Clean smooth surface",
        null
    ),
    BRUSHED_TITANIUM(
        "تیتانیوم برس‌خورده", "Brushed Titanium",
        "بافت فلزی خطی هوافضا", "Fine horizontal brushed metal grain",
        R.drawable.img_tex_brushed_titanium
    ),
    FROSTED_MARBLE(
        "مرمر مات یخ‌زده", "Frosted Marble",
        "رگه‌های لطیف کوارتز سفید و یخی", "Delicate alabaster & ice quartz veins",
        R.drawable.img_tex_frosted_marble
    ),
    CARBON_WEAVE(
        "بافت فیبر کربن", "Carbon Weave",
        "الگوی مورب دقیق کربن تیره", "Precision matte carbon twill weave",
        R.drawable.img_tex_carbon_weave
    ),
    IRIDESCENT_FOIL(
        "فویل رنگین‌کمانی", "Iridescent Opal",
        "تابش مرواریدی و هولوگرافیک ملایم", "Soft pearlescent opal foil sheen",
        R.drawable.img_tex_iridescent_foil
    )
}
