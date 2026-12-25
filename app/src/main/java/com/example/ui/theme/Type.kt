package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppFontOption
import com.example.engine.TypographyEngineConfig
import java.io.File

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val RubikFontFamily = FontFamily(
    Font(R.font.rubik, FontWeight.Normal),
    Font(R.font.rubik, FontWeight.Medium),
    Font(R.font.rubik, FontWeight.SemiBold),
    Font(R.font.rubik, FontWeight.Bold)
)

val LalezarFontFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Normal),
    Font(R.font.lalezar, FontWeight.Medium),
    Font(R.font.lalezar, FontWeight.SemiBold),
    Font(R.font.lalezar, FontWeight.Bold)
)

val NotoNaskhFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.SemiBold),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

private val cachedCustomFonts = mutableMapOf<String, FontFamily>()

fun fontFamilyFor(option: AppFontOption): FontFamily = when (option) {
    AppFontOption.VAZIRMATN -> VazirmatnFontFamily
    AppFontOption.CAIRO -> CairoFontFamily
    AppFontOption.RUBIK -> RubikFontFamily
    AppFontOption.LALEZAR -> LalezarFontFamily
    AppFontOption.NOTO_NASKH -> NotoNaskhFontFamily
    AppFontOption.INTER -> InterFontFamily
    AppFontOption.PLUS_JAKARTA -> PlusJakartaFontFamily
    AppFontOption.SPACE_GROTESK -> SpaceGroteskFontFamily
    AppFontOption.JETBRAINS_MONO -> JetBrainsMonoFontFamily
}

fun fontFamilyForEngine(cfg: TypographyEngineConfig): FontFamily {
    val customPath = cfg.customFontPath
    if (!customPath.isNullOrBlank()) {
        val file = File(customPath)
        if (file.exists()) {
            return cachedCustomFonts.getOrPut(customPath) {
                runCatching { FontFamily(Typeface.createFromFile(file)) }
                    .getOrElse { fontFamilyFor(cfg.fontOption) }
            }
        }
    }
    return fontFamilyFor(cfg.fontOption)
}

private fun shiftWeight(base: FontWeight, offset: Int): FontWeight {
    val shifted = (base.weight + offset * 100).coerceIn(300, 900)
    return FontWeight(shifted)
}

fun typographyFor(option: AppFontOption): Typography =
    typographyForEngine(TypographyEngineConfig(fontOption = option))

fun typographyForEngine(cfg: TypographyEngineConfig, glowColor: Color = Color(0xFF38BDF8)): Typography {
    val family = fontFamilyForEngine(cfg)
    val scale = cfg.textScale.coerceIn(0.80f, 1.40f)
    val lineScale = cfg.lineHeightScale.coerceIn(0.85f, 1.45f)
    val letterSp = cfg.letterSpacingSp.coerceIn(-0.8f, 3.0f).sp
    val shadow = when {
        cfg.textGlowEnabled -> Shadow(color = glowColor.copy(alpha = 0.65f), offset = Offset.Zero, blurRadius = 10f)
        cfg.textShadowEnabled -> Shadow(color = Color.Black.copy(alpha = 0.28f), offset = Offset(1f, 2f), blurRadius = 4f)
        else -> null
    }

    fun style(size: Float, line: Float, weight: FontWeight, withShadow: Boolean = false) = TextStyle(
        fontFamily = family,
        fontWeight = shiftWeight(weight, cfg.weightOffset),
        fontSize = (size * scale).sp,
        lineHeight = (line * scale * lineScale).sp,
        letterSpacing = letterSp,
        shadow = if (withShadow) shadow else null
    )

    return Typography(
        displaySmall = style(30f, 42f, FontWeight.Bold, withShadow = true),
        headlineMedium = style(23f, 33f, FontWeight.Bold, withShadow = true),
        headlineSmall = style(19f, 29f, FontWeight.SemiBold, withShadow = true),
        titleLarge = style(18f, 27f, FontWeight.Bold, withShadow = true),
        titleMedium = style(16f, 24f, FontWeight.SemiBold),
        titleSmall = style(14f, 21f, FontWeight.Medium),
        bodyLarge = style(15f, 24f, FontWeight.Normal),
        bodyMedium = style(14f, 22f, FontWeight.Normal),
        bodySmall = style(12f, 18f, FontWeight.Normal),
        labelLarge = style(14f, 20f, FontWeight.SemiBold),
        labelMedium = style(12f, 16f, FontWeight.Medium),
        labelSmall = style(11f, 16f, FontWeight.Medium)
    )
}
