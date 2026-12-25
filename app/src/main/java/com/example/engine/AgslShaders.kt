package com.example.engine

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Real Android 13+ (API 33) AGSL RuntimeShader library.
 * Always invoked via Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU with Canvas fallbacks
 * for API 24-32 and Battery Saver / Low Performance profiles.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
object AgslShaders {

    /** Liquid Aurora & Mesh fluid shader with smooth cosine domain warping */
    private const val AURORA_SHADER_SRC = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float uIntensity;
        uniform float uGlow;
        uniform float2 uTilt;
        uniform float2 uTouch;
        layout(color) uniform half4 uColorBg;
        layout(color) uniform half4 uColor1;
        layout(color) uniform half4 uColor2;
        layout(color) uniform half4 uColor3;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0, 1.0));
            float2 shift = uTilt * 0.08;
            float t = uTime * 0.45;
            float2 p = uv + shift;
            float w1 = sin(p.x * 3.8 + t) * 0.22 + cos(p.y * 2.9 - t * 0.7) * 0.18;
            float w2 = cos(p.x * 4.4 - t * 0.85) * 0.20 + sin(p.y * 3.6 + t * 1.1) * 0.16;
            float d1 = 1.0 - smoothstep(0.0, 0.78, length(p - float2(0.28 + w1 * 0.35, 0.26 + w2 * 0.30)));
            float d2 = 1.0 - smoothstep(0.0, 0.82, length(p - float2(0.76 - w2 * 0.30, 0.74 - w1 * 0.35)));
            float d3 = 1.0 - smoothstep(0.0, 0.65, length(p - float2(0.52 + sin(t * 0.6) * 0.22, 0.48 + cos(t * 0.5) * 0.20)));
            float touchGlow = 1.0 - smoothstep(0.0, 0.40, length(uv - uTouch));

            half3 col = uColorBg.rgb;
            col = mix(col, uColor1.rgb, half(d1 * uIntensity * 0.70));
            col = mix(col, uColor2.rgb, half(d2 * uIntensity * 0.65));
            col = mix(col, uColor3.rgb, half(d3 * uIntensity * 0.45));
            col += uColor1.rgb * half(touchGlow * uGlow * 0.22);
            return half4(col, 1.0);
        }
    """

    /** Plasma / Synthwave / Holographic wave interference shader */
    private const val PLASMA_SHADER_SRC = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float uIntensity;
        uniform float uGlow;
        uniform float2 uTilt;
        layout(color) uniform half4 uColorBg;
        layout(color) uniform half4 uColor1;
        layout(color) uniform half4 uColor2;
        layout(color) uniform half4 uColor3;

        half4 main(float2 fragCoord) {
            float2 uv = (fragCoord / max(uResolution, float2(1.0, 1.0))) * 2.0 - 1.0;
            uv += uTilt * 0.14;
            float t = uTime * 0.65;
            float v = sin(uv.x * 3.1 + t)
                    + sin((uv.y * 3.4 + t * 0.7))
                    + sin((uv.x + uv.y) * 2.6 - t * 0.9)
                    + sin(length(uv) * 4.5 - t * 1.1);
            float n = (v * 0.25) * 0.5 + 0.5;
            half3 wave = mix(uColor1.rgb, uColor2.rgb, half(smoothstep(0.15, 0.85, n)));
            wave = mix(wave, uColor3.rgb, half(smoothstep(0.55, 1.0, sin(n * 6.28 + t) * 0.5 + 0.5)));
            half3 col = mix(uColorBg.rgb, wave, half(clamp(uIntensity * (0.42 + uGlow * 0.22), 0.12, 0.78)));
            return half4(col, 1.0);
        }
    """

    /** Water Ripple / Liquid Caustic shader */
    private const val WATER_RIPPLE_SHADER_SRC = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float uIntensity;
        uniform float uGlow;
        uniform float2 uTouch;
        layout(color) uniform half4 uColorBg;
        layout(color) uniform half4 uColor1;
        layout(color) uniform half4 uColor2;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0, 1.0));
            float2 c = uTouch;
            float dist = length(uv - c);
            float r1 = sin(dist * 26.0 - uTime * 2.8) * exp(-dist * 2.2);
            float r2 = sin(length(uv - float2(0.75, 0.25)) * 18.0 - uTime * 1.8) * 0.35;
            float crest = clamp((r1 + r2) * 0.5 + 0.5, 0.0, 1.0);
            half3 base = mix(uColorBg.rgb, uColor1.rgb, half(crest * uIntensity * 0.45));
            float glint = smoothstep(0.78, 1.0, crest) * uGlow;
            base += uColor2.rgb * half(glint * 0.35);
            return half4(base, 1.0);
        }
    """

    /** Liquid Glass lens sheen / chromatic caustic rim overlay shader */
    private const val LIQUID_GLASS_CARD_SRC = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float uLightAngle;
        uniform float uSpecular;
        uniform float uChromatic;
        uniform float uRefraction;
        uniform float2 uTilt;
        layout(color) uniform half4 uTint;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0, 1.0));
            float2 centered = uv - 0.5;
            float edge = max(abs(centered.x), abs(centered.y)) * 2.0;
            float rimMask = smoothstep(0.72, 1.0, edge);
            float ang = uLightAngle * 0.01745329;
            float2 lightDir = float2(cos(ang), sin(ang)) + uTilt * 0.55;
            float sheenBand = pow(clamp(1.0 - abs(dot(centered, normalize(lightDir + 0.001)) - sin(uTime * 0.45) * 0.12), 0.0, 1.0), 4.0);
            half3 prism = half3(
                half(0.95 * rimMask * uChromatic),
                half(0.82 * rimMask * uChromatic * 0.65),
                half(1.00 * rimMask * uChromatic * 1.15)
            );
            half3 spec = half3(1.0) * half(sheenBand * uSpecular * 0.24 + rimMask * uRefraction * 0.18);
            half3 outCol = uTint.rgb * half(0.08 + rimMask * 0.12) + prism * half(0.28) + spec;
            float outAlpha = clamp(uSpecular * sheenBand * 0.28 + rimMask * (0.20 + uRefraction * 0.22), 0.0, 0.52);
            return half4(outCol, half(outAlpha));
        }
    """

    fun createBackdropShader(preset: ShaderBackdropPreset): RuntimeShader? {
        val src = when (preset) {
            ShaderBackdropPreset.AURORA,
            ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT,
            ShaderBackdropPreset.NEBULA,
            ShaderBackdropPreset.SMOKE,
            ShaderBackdropPreset.FIRE -> AURORA_SHADER_SRC
            ShaderBackdropPreset.PLASMA,
            ShaderBackdropPreset.HOLOGRAPHIC_SURFACE,
            ShaderBackdropPreset.RETRO_SYNTHWAVE -> PLASMA_SHADER_SRC
            ShaderBackdropPreset.WATER_RIPPLE,
            ShaderBackdropPreset.LIQUID_WAVES -> WATER_RIPPLE_SHADER_SRC
            else -> return null
        }
        return runCatching { RuntimeShader(src) }.getOrNull()
    }

    fun createLiquidGlassOverlay(): RuntimeShader? =
        runCatching { RuntimeShader(LIQUID_GLASS_CARD_SRC) }.getOrNull()
}
