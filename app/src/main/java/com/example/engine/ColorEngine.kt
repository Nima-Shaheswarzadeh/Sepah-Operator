package com.example.engine

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

/**
 * Pure local Color Engine: HEX/RGB/HSL/HSV conversions, WCAG 2.1 contrast auditing,
 * bitmap dominant palette extraction, day/night scheduling, and smart aesthetic generator.
 */
object ColorEngine {

    fun parseHexColor(input: String): Long? {
        val clean = input.trim().removePrefix("#").uppercase()
        return when (clean.length) {
            6 -> ("FF$clean").toLongOrNull(16)
            8 -> clean.toLongOrNull(16)
            else -> null
        }
    }

    fun toHexString(argb: Long, includeAlpha: Boolean = false): String {
        val masked = argb and 0xFFFFFFFFL
        return if (includeAlpha) {
            "#%08X".format(masked)
        } else {
            "#%06X".format(masked and 0xFFFFFFL)
        }
    }

    fun toRgb(argb: Long): Triple<Int, Int, Int> {
        val c = argb.toInt()
        return Triple((c shr 16) and 0xFF, (c shr 8) and 0xFF, c and 0xFF)
    }

    fun fromRgb(r: Int, g: Int, b: Int, a: Int = 255): Long {
        return ((a.coerceIn(0, 255).toLong() shl 24) or
            (r.coerceIn(0, 255).toLong() shl 16) or
            (g.coerceIn(0, 255).toLong() shl 8) or
            b.coerceIn(0, 255).toLong())
    }

    /** Returns Triple(hue 0..360, saturation 0..1, value 0..1) */
    fun toHsv(argb: Long): Triple<Float, Float, Float> {
        val (r, g, b) = toRgb(argb)
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f
        val cMax = max(rf, max(gf, bf))
        val cMin = min(rf, min(gf, bf))
        val delta = cMax - cMin
        val h = when {
            delta == 0f -> 0f
            cMax == rf -> 60f * (((gf - bf) / delta) % 6f)
            cMax == gf -> 60f * (((bf - rf) / delta) + 2f)
            else -> 60f * (((rf - gf) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }
        val s = if (cMax == 0f) 0f else delta / cMax
        return Triple(h, s, cMax)
    }

    fun fromHsv(h: Float, s: Float, v: Float, a: Float = 1f): Long {
        val hue = ((h % 360f) + 360f) % 360f
        val sat = s.coerceIn(0f, 1f)
        val value = v.coerceIn(0f, 1f)
        val c = value * sat
        val x = c * (1f - abs((hue / 60f) % 2f - 1f))
        val m = value - c
        val (r1, g1, b1) = when {
            hue < 60f -> Triple(c, x, 0f)
            hue < 120f -> Triple(x, c, 0f)
            hue < 180f -> Triple(0f, c, x)
            hue < 240f -> Triple(0f, x, c)
            hue < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return fromRgb(
            ((r1 + m) * 255f).toInt(),
            ((g1 + m) * 255f).toInt(),
            ((b1 + m) * 255f).toInt(),
            (a.coerceIn(0f, 1f) * 255f).toInt()
        )
    }

    /** Returns Triple(hue 0..360, saturation 0..1, lightness 0..1) */
    fun toHsl(argb: Long): Triple<Float, Float, Float> {
        val (r, g, b) = toRgb(argb)
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f
        val cMax = max(rf, max(gf, bf))
        val cMin = min(rf, min(gf, bf))
        val delta = cMax - cMin
        val l = (cMax + cMin) / 2f
        val s = if (delta == 0f) 0f else delta / (1f - abs(2f * l - 1f)).coerceAtLeast(0.0001f)
        val (h, _, _) = toHsv(argb)
        return Triple(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
    }

    fun fromHsl(h: Float, s: Float, l: Float): Long {
        val sat = s.coerceIn(0f, 1f)
        val light = l.coerceIn(0f, 1f)
        val v = light + sat * min(light, 1f - light)
        val sv = if (v == 0f) 0f else 2f * (1f - light / v)
        return fromHsv(h, sv, v)
    }

    /** WCAG 2.1 relative luminance */
    fun relativeLuminance(argb: Long): Double {
        val (r, g, b) = toRgb(argb)
        fun channel(v: Int): Double {
            val s = v / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    /** WCAG 2.1 contrast ratio (1.0 to 21.0) */
    fun contrastRatio(fgArgb: Long, bgArgb: Long): Float {
        val l1 = relativeLuminance(fgArgb)
        val l2 = relativeLuminance(bgArgb)
        val hi = max(l1, l2)
        val lo = min(l1, l2)
        return ((hi + 0.05) / (lo + 0.05)).toFloat()
    }

    fun contrastLabel(ratio: Float, isEnglish: Boolean): String = when {
        ratio >= 7f -> if (isEnglish) "AAA Excellent" else "عالی (AAA)"
        ratio >= 4.5f -> if (isEnglish) "AA Readable" else "خوانا (AA)"
        ratio >= 3f -> if (isEnglish) "Large Text Only" else "متن درشت (AA+)"
        else -> if (isEnglish) "Low Contrast!" else "کنتراست ضعیف!"
    }

    fun suggestReadableText(bgArgb: Long): Long {
        val whiteRatio = contrastRatio(0xFFFFFFFF, bgArgb)
        val darkRatio = contrastRatio(0xFF0F172A, bgArgb)
        return if (whiteRatio >= darkRatio) 0xFFFFFFFF else 0xFF0F172A
    }

    /** Color blind simulation/assistance tint shift for accessibility */
    fun applyColorBlindAssist(color: Color, mode: ColorBlindAssist): Color {
        if (mode == ColorBlindAssist.NONE) return color
        val argb = color.toArgb().toLong() and 0xFFFFFFFFL
        val (h, s, v) = toHsv(argb)
        val shiftedHue = when (mode) {
            ColorBlindAssist.DEUTERANOPIA -> if (h in 70f..160f) (h + 48f) % 360f else h
            ColorBlindAssist.PROTANOPIA -> if (h < 35f || h > 330f) (h + 38f) % 360f else h
            ColorBlindAssist.TRITANOPIA -> if (h in 180f..270f) (h - 32f + 360f) % 360f else h
            ColorBlindAssist.NONE -> h
        }
        return Color(fromHsv(shiftedHue, (s * 1.08f).coerceAtMost(1f), v, color.alpha))
    }

    /** Generates a harmonious 3-color analogic/triadic palette from a primary seed color */
    fun harmoniousPalette(seedArgb: Long): List<Long> {
        val (h, s, v) = toHsv(seedArgb)
        val sec = fromHsv((h + 42f) % 360f, (s * 0.92f).coerceIn(0.35f, 0.95f), v.coerceIn(0.48f, 0.94f))
        val ter = fromHsv((h + 150f) % 360f, (s * 0.85f).coerceIn(0.35f, 0.92f), v.coerceIn(0.45f, 0.92f))
        return listOf(seedArgb, sec, ter)
    }

    /** Extracts dominant vivid palette colors directly from a local Android Bitmap (zero external libraries) */
    fun extractPaletteFromBitmap(bitmap: Bitmap): List<Long> {
        val scaled = Bitmap.createScaledBitmap(bitmap, 48, 48, true)
        val buckets = mutableMapOf<Int, Int>()
        for (y in 0 until scaled.height step 2) {
            for (x in 0 until scaled.width step 2) {
                val px = scaled.getPixel(x, y)
                val a = (px shr 24) and 0xFF
                if (a < 180) continue
                val r = ((px shr 16) and 0xFF) / 32 * 32 + 16
                val g = ((px shr 8) and 0xFF) / 32 * 32 + 16
                val b = (px and 0xFF) / 32 * 32 + 16
                val key = (r.coerceAtMost(255) shl 16) or (g.coerceAtMost(255) shl 8) or b.coerceAtMost(255)
                buckets[key] = (buckets[key] ?: 0) + 1
            }
        }
        val ranked = buckets.entries
            .sortedByDescending { entry ->
                val (_, s, v) = toHsv((0xFF000000L or entry.key.toLong()))
                val vividBonus = if (s > 0.25f && v in 0.2f..0.95f) 2.2f else 0.7f
                entry.value * vividBonus
            }
            .map { 0xFF000000L or it.key.toLong() }
            .distinct()

        return if (ranked.size >= 3) {
            val p = ranked[0]
            val s = ranked.firstOrNull { abs(toHsv(it).first - toHsv(p).first) > 25f } ?: harmoniousPalette(p)[1]
            val t = ranked.firstOrNull {
                abs(toHsv(it).first - toHsv(p).first) > 55f && abs(toHsv(it).first - toHsv(s).first) > 30f
            } ?: harmoniousPalette(p)[2]
            listOf(p, s, t)
        } else {
            harmoniousPalette(ranked.firstOrNull() ?: 0xFF1A73E8)
        }
    }

    /** Real local day/night clock check */
    fun isScheduledNightNow(nightStartHour: Int, nightEndHour: Int): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (nightStartHour > nightEndHour) {
            hour >= nightStartHour || hour < nightEndHour
        } else {
            hour in nightStartHour until nightEndHour
        }
    }

    /** Generates a tasteful, high-contrast random theme using aesthetic rules */
    fun randomizeAestheticProfile(current: UltimateProfile, seed: Long = System.nanoTime()): UltimateProfile {
        val rng = Random(seed)
        val preset = UiStylePreset.entries[rng.nextInt(UiStylePreset.entries.size)]
        val base = ThemePresets.applyPreset(current, preset)
        val hue = rng.nextFloat() * 360f
        val sat = 0.58f + rng.nextFloat() * 0.28f
        val primary = fromHsv(hue, sat, 0.78f)
        val secondary = fromHsv((hue + 48f + rng.nextFloat() * 40f) % 360f, sat * 0.9f, 0.76f)
        val tertiary = fromHsv((hue + 145f + rng.nextFloat() * 55f) % 360f, sat * 0.85f, 0.80f)
        val shaderCandidates = ShaderBackdropPreset.entries.filter { it != ShaderBackdropPreset.LOCAL_IMAGE }
        val chosenShader = shaderCandidates[rng.nextInt(shaderCandidates.size)]
        val motionCandidates = MotionPreset.entries.filter { it != MotionPreset.NONE }
        val chosenMotion = motionCandidates[rng.nextInt(motionCandidates.size)]
        return base.copy(
            colors = base.colors.copy(
                useCustomColors = true,
                primaryHex = primary,
                secondaryHex = secondary,
                accentHex = tertiary,
                gradientStops = listOf(primary, secondary, tertiary)
            ),
            shader = base.shader.copy(
                backdropPreset = chosenShader,
                primaryShaderHex = primary,
                secondaryShaderHex = secondary,
                tertiaryShaderHex = tertiary
            ),
            animation = base.animation.copy(primaryPreset = chosenMotion, pageEnter = chosenMotion)
        )
    }

    data class DesignAuditItem(
        val titleFa: String,
        val titleEn: String,
        val detailFa: String,
        val detailEn: String,
        val isWarning: Boolean
    )

    /** Local Smart Design Assistant — detects real contrast, perf, and motion issues */
    fun analyzeDesign(profile: UltimateProfile, isDark: Boolean, apiLevel: Int, isLowRam: Boolean): List<DesignAuditItem> {
        val issues = mutableListOf<DesignAuditItem>()
        val spec = ThemePresets.specFor(profile.activeStylePreset)
        val bg = if (profile.colors.useCustomColors) {
            profile.colors.backgroundHex
        } else if (isDark) spec.darkBg else spec.lightBg
        val text = if (profile.colors.useCustomColors) {
            profile.colors.textHex
        } else if (isDark) spec.darkText else spec.lightText
        val ratio = contrastRatio(text, bg)

        if (ratio < 4.5f) {
            issues.add(
                DesignAuditItem(
                    titleFa = "هشدار کنتراست متن (${"%.1f".format(ratio)}:1)",
                    titleEn = "Low text contrast (${"%.1f".format(ratio)}:1)",
                    detailFa = "برای خوانایی بهتر در حالت ${if (isDark) "تیره" else "روشن"}، دکمه اصلاح خودکار کنتراست را بزنید.",
                    detailEn = "Tap auto-fix contrast to meet WCAG AA (4.5:1) readability.",
                    isWarning = true
                )
            )
        } else {
            issues.add(
                DesignAuditItem(
                    titleFa = "کنتراست عالی (${"%.1f".format(ratio)}:1)",
                    titleEn = "Healthy contrast (${"%.1f".format(ratio)}:1)",
                    detailFa = "خوانایی متن‌ها استاندارد WCAG را برآورده می‌کند.",
                    detailEn = "Text readability meets WCAG AA/AAA guidelines.",
                    isWarning = false
                )
            )
        }

        if (profile.liquidGlass.enabled && apiLevel < 33) {
            issues.add(
                DesignAuditItem(
                    titleFa = "حالت سازگار شیشه مایع فعال است",
                    titleEn = "Compatible Liquid Glass fallback active",
                    detailFa = "روی اندروید پایین‌تر از ۱۳ شیدرهای AGSL با رندر سبک Canvas جایگزین می‌شوند.",
                    detailEn = "Below Android 13, AGSL RuntimeShaders smoothly fall back to hardware Canvas.",
                    isWarning = false
                )
            )
        }

        if (isLowRam && (profile.shader.particleCount > 30 || profile.performance.profile == PerformanceProfile.ULTRA)) {
            issues.add(
                DesignAuditItem(
                    titleFa = "پیشنهاد کاهش مصرف رم",
                    titleEn = "Memory optimization suggested",
                    detailFa = "پروفایل متعادل یا ذخیره باتری روی این دستگاه روان‌تر اجرا می‌شود.",
                    detailEn = "Switch to Balanced or Battery Saver for smoother frame times.",
                    isWarning = true
                )
            )
        }

        if (profile.accessibility.reducedMotion && profile.animation.primaryPreset != MotionPreset.NONE) {
            issues.add(
                DesignAuditItem(
                    titleFa = "کاهش حرکت روشن است",
                    titleEn = "Reduced Motion enabled",
                    detailFa = "انیمیشن‌های شدید و پس‌زمینه‌های پرحرکت برای آسایش چشم محدود شده‌اند.",
                    detailEn = "Heavy transitions and continuous shader motion are automatically toned down.",
                    isWarning = false
                )
            )
        }
        return issues
    }
}
