package com.example.engine

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Distinct, crash-safe Android 13+ (API 33+) AGSL RuntimeShader library.
 * Every major backdrop preset now has its OWN genuine mathematical shader program —
 * no more collapsing unrelated effects into a single shared Aurora shader!
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
object AgslShaders {

    private const val AURORA_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt; uniform float2 uTouch;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float2 p = uv + clamp(uTilt, float2(-1.0), float2(1.0)) * 0.06;
            float t = uTime * 0.42;
            float ribbon1 = exp(-abs(p.y - (0.30 + 0.14 * sin(p.x * 4.2 + t))) * 6.0);
            float ribbon2 = exp(-abs(p.y - (0.66 + 0.16 * cos(p.x * 3.6 - t * 0.8))) * 5.2);
            float veil = exp(-abs(p.x - (0.50 + 0.20 * sin(t * 0.6))) * 3.2) * 0.55;
            float touch = 1.0 - smoothstep(0.0, 0.36, length(uv - uTouch));
            float3 col = uBg;
            col = mix(col, uC1, clamp(ribbon1 * uIntensity * 0.78, 0.0, 0.88));
            col = mix(col, uC2, clamp(ribbon2 * uIntensity * 0.72, 0.0, 0.85));
            col = mix(col, uC3, clamp(veil * uIntensity * 0.48, 0.0, 0.72));
            col += uC1 * (touch * uGlow * 0.20);
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val MESH_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt; uniform float2 uTouch;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float t = uTime * 0.35;
            float2 c1 = float2(0.22 + 0.14 * sin(t), 0.25 + 0.12 * cos(t * 0.8));
            float2 c2 = float2(0.78 - 0.14 * cos(t * 0.9), 0.30 + 0.16 * sin(t * 0.7));
            float2 c3 = float2(0.50 + 0.18 * sin(t * 1.1), 0.78 - 0.10 * cos(t));
            float d1 = 1.0 - smoothstep(0.0, 0.72, length(uv - c1));
            float d2 = 1.0 - smoothstep(0.0, 0.72, length(uv - c2));
            float d3 = 1.0 - smoothstep(0.0, 0.75, length(uv - c3));
            float3 col = uBg;
            col = mix(col, uC1, d1 * uIntensity * 0.75);
            col = mix(col, uC2, d2 * uIntensity * 0.70);
            col = mix(col, uC3, d3 * uIntensity * 0.65);
            col += uC2 * (uGlow * 0.08 * (1.0 - smoothstep(0.0, 0.4, length(uv - uTouch))));
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val NEBULA_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt; uniform float2 uTouch;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = (fragCoord / max(uResolution, float2(1.0))) * 2.0 - 1.0;
            float t = uTime * 0.25;
            float swirl = sin(uv.x * 3.0 + sin(uv.y * 2.8 + t)) + cos(uv.y * 3.5 - cos(uv.x * 2.5 - t));
            float dust = smoothstep(-0.8, 1.4, swirl);
            float core = exp(-length(uv + uTilt * 0.1) * 1.75);
            float3 col = mix(uBg * 0.35, uC1, dust * uIntensity * 0.58);
            col = mix(col, uC2, core * uIntensity * 0.72);
            col += uC3 * (smoothstep(0.65, 1.0, sin(uv.x * 12.0 + t) * sin(uv.y * 12.0 - t)) * uGlow * 0.28);
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val SMOKE_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt; uniform float2 uTouch;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float t = uTime * 0.30;
            float y = uv.y + t * 0.12;
            float f1 = sin(uv.x * 5.0 + sin(y * 4.2)) * 0.5 + 0.5;
            float f2 = cos(uv.x * 3.5 - sin(y * 6.0 + t)) * 0.5 + 0.5;
            float plume = clamp((f1 * f2) * (1.15 - uv.y * 0.6), 0.0, 1.0);
            float3 col = mix(uBg, mix(uC1, uC2, f2), plume * uIntensity * 0.52);
            col += uC3 * (plume * plume * uGlow * 0.15);
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val FIRE_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt; uniform float2 uTouch;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float t = uTime * 1.45;
            float flicker = sin(uv.x * 14.0 + sin(uv.y * 8.0 - t) * 2.0) * 0.5 + 0.5;
            float rise = clamp(1.0 - uv.y * 1.25 + flicker * 0.36, 0.0, 1.0);
            float heat = rise * rise;
            float3 flame = mix(uC3, uC1, smoothstep(0.10, 0.55, heat));
            flame = mix(flame, uC2, smoothstep(0.55, 0.95, heat));
            float3 col = mix(uBg, flame, clamp(heat * uIntensity * 0.95, 0.0, 0.95));
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val PLASMA_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = (fragCoord / max(uResolution, float2(1.0))) * 2.0 - 1.0;
            uv += clamp(uTilt, float2(-1.0), float2(1.0)) * 0.12;
            float t = uTime * 0.65;
            float v = sin(uv.x * 3.8 + t) + sin(uv.y * 3.4 + t * 0.7) + sin((uv.x + uv.y) * 2.8 - t) + sin(length(uv) * 5.0 - t);
            float n = clamp((v * 0.25) * 0.5 + 0.5, 0.0, 1.0);
            float3 wave = mix(uC1, uC2, smoothstep(0.15, 0.85, n));
            wave = mix(wave, uC3, smoothstep(0.55, 1.0, sin(n * 6.283 + t) * 0.5 + 0.5));
            return half4(clamp(mix(uBg, wave, clamp(uIntensity * (0.42 + uGlow * 0.22), 0.12, 0.76)), float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val HOLOGRAPHIC_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float phase = (uv.x + uv.y * 0.7) * 5.2 + uTime * 0.8 + (uTilt.x - uTilt.y) * 1.4;
            float3 rainbow = 0.5 + 0.5 * cos(phase + float3(0.0, 2.094, 4.188));
            float sheen = smoothstep(0.65, 1.0, sin(uv.x * 16.0 - uv.y * 12.0 + uTime));
            float3 holo = mix(mix(uC1, uC2, uv.y), rainbow, 0.58) + float3(sheen * uGlow * 0.25);
            return half4(clamp(mix(uBg, holo, uIntensity * 0.62), float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val SYNTHWAVE_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTilt;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2; uniform float3 uC3;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float horizon = 0.54;
            float3 col = mix(uC3, uC1, smoothstep(0.0, horizon, uv.y));
            if (uv.y > horizon) {
                float p = max(uv.y - horizon, 0.015);
                float gx = abs(fract((uv.x - 0.5) / p * 0.42 + 0.5) - 0.5);
                float gy = abs(fract(0.32 / p - uTime * 0.45) - 0.5);
                float grid = (1.0 - smoothstep(0.0, 0.06, gx)) + (1.0 - smoothstep(0.0, 0.08, gy));
                col = mix(uBg * 0.5, uC2, clamp(grid * 0.72 * uIntensity, 0.0, 1.0));
            } else {
                float sun = 1.0 - smoothstep(0.16, 0.175, length((uv - float2(0.5, 0.38)) * float2(1.0, 1.55)));
                col = mix(col, mix(float3(1.0, 0.90, 0.20), uC1, uv.y * 1.8), sun * 0.85);
            }
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val WATER_RIPPLE_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTouch;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float dist = length(uv - uTouch);
            float r1 = sin(dist * 26.0 - uTime * 2.8) * exp(-dist * 2.1);
            float r2 = sin(length(uv - float2(0.75, 0.25)) * 18.0 - uTime * 1.8) * 0.4;
            float crest = clamp((r1 + r2) * 0.5 + 0.5, 0.0, 1.0);
            float3 base = mix(uBg, uC1, crest * uIntensity * 0.48);
            base += uC2 * (smoothstep(0.74, 1.0, crest) * uGlow * 0.34);
            return half4(clamp(base, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val LIQUID_WAVES_SHADER_SRC = """
        uniform float2 uResolution; uniform float uTime; uniform float uIntensity;
        uniform float uGlow; uniform float2 uTouch;
        uniform float3 uBg; uniform float3 uC1; uniform float3 uC2;
        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            float w1 = sin(uv.x * 6.2 + uTime * 1.1) * 0.08 + 0.38;
            float w2 = cos(uv.x * 4.8 - uTime * 0.9) * 0.10 + 0.62;
            float s1 = smoothstep(w1 - 0.05, w1 + 0.05, uv.y);
            float s2 = smoothstep(w2 - 0.06, w2 + 0.06, uv.y);
            float caustic = smoothstep(0.72, 1.0, sin(uv.x * 16.0 + uTime) * cos(uv.y * 12.0 - uTime));
            float3 col = mix(uBg, uC1, s1 * uIntensity * 0.58);
            col = mix(col, uC2, s2 * uIntensity * 0.48);
            col += float3(1.0) * (caustic * uGlow * 0.16);
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    fun createBackdropShader(preset: ShaderBackdropPreset): RuntimeShader? {
        val src = when (preset) {
            ShaderBackdropPreset.AURORA -> AURORA_SHADER_SRC
            ShaderBackdropPreset.DYNAMIC_MESH_GRADIENT -> MESH_SHADER_SRC
            ShaderBackdropPreset.NEBULA -> NEBULA_SHADER_SRC
            ShaderBackdropPreset.SMOKE -> SMOKE_SHADER_SRC
            ShaderBackdropPreset.FIRE -> FIRE_SHADER_SRC
            ShaderBackdropPreset.PLASMA -> PLASMA_SHADER_SRC
            ShaderBackdropPreset.HOLOGRAPHIC_SURFACE -> HOLOGRAPHIC_SHADER_SRC
            ShaderBackdropPreset.RETRO_SYNTHWAVE -> SYNTHWAVE_SHADER_SRC
            ShaderBackdropPreset.WATER_RIPPLE -> WATER_RIPPLE_SHADER_SRC
            ShaderBackdropPreset.LIQUID_WAVES -> LIQUID_WAVES_SHADER_SRC
            else -> return null
        }
        return runCatching { RuntimeShader(src) }.getOrNull()
    }
}
