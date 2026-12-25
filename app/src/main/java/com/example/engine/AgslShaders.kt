package com.example.engine

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Crash-safe Android 13+ (API 33) AGSL RuntimeShader library.
 * - Eliminates pow(0, ...) NaNs and unguarded normalize(0) divisions.
 * - Uses only standard float uniforms (uColor*) avoids Skia layout(color) edge-case crashes
 *   on older SwiftShader/Adreno/Mali drivers.
 * - Never used inside LazyColumn card overlays (cards use silky GPU Canvas drawWithCache optics).
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
object AgslShaders {

    private const val AURORA_SHADER_SRC = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float uIntensity;
        uniform float uGlow;
        uniform float2 uTilt;
        uniform float2 uTouch;
        uniform float3 uBg;
        uniform float3 uC1;
        uniform float3 uC2;
        uniform float3 uC3;

        half4 main(float2 fragCoord) {
            float2 res = max(uResolution, float2(1.0, 1.0));
            float2 uv = fragCoord / res;
            float2 p = uv + clamp(uTilt, float2(-1.0), float2(1.0)) * 0.06;
            float t = uTime * 0.42;
            float w1 = sin(p.x * 3.5 + t) * 0.20 + cos(p.y * 2.8 - t * 0.65) * 0.16;
            float w2 = cos(p.x * 4.1 - t * 0.80) * 0.18 + sin(p.y * 3.3 + t * 0.95) * 0.15;
            float d1 = 1.0 - smoothstep(0.0, 0.78, length(p - float2(0.26 + w1 * 0.30, 0.24 + w2 * 0.28)));
            float d2 = 1.0 - smoothstep(0.0, 0.82, length(p - float2(0.76 - w2 * 0.28, 0.74 - w1 * 0.30)));
            float d3 = 1.0 - smoothstep(0.0, 0.65, length(p - float2(0.50 + sin(t * 0.55) * 0.20, 0.48 + cos(t * 0.50) * 0.18)));
            float touchGlow = 1.0 - smoothstep(0.0, 0.38, length(uv - uTouch));

            float3 col = uBg;
            col = mix(col, uC1, clamp(d1 * uIntensity * 0.68, 0.0, 0.85));
            col = mix(col, uC2, clamp(d2 * uIntensity * 0.62, 0.0, 0.85));
            col = mix(col, uC3, clamp(d3 * uIntensity * 0.42, 0.0, 0.80));
            col += uC1 * (touchGlow * uGlow * 0.18);
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val PLASMA_SHADER_SRC = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float uIntensity;
        uniform float uGlow;
        uniform float2 uTilt;
        uniform float3 uBg;
        uniform float3 uC1;
        uniform float3 uC2;
        uniform float3 uC3;

        half4 main(float2 fragCoord) {
            float2 res = max(uResolution, float2(1.0, 1.0));
            float2 uv = (fragCoord / res) * 2.0 - 1.0;
            uv += clamp(uTilt, float2(-1.0), float2(1.0)) * 0.12;
            float t = uTime * 0.60;
            float v = sin(uv.x * 3.0 + t)
                    + sin(uv.y * 3.2 + t * 0.7)
                    + sin((uv.x + uv.y) * 2.4 - t * 0.85)
                    + sin(length(uv) * 4.2 - t);
            float n = clamp((v * 0.25) * 0.5 + 0.5, 0.0, 1.0);
            float3 wave = mix(uC1, uC2, smoothstep(0.15, 0.85, n));
            float w3 = smoothstep(0.55, 1.0, sin(n * 6.283 + t) * 0.5 + 0.5);
            wave = mix(wave, uC3, w3);
            float amt = clamp(uIntensity * (0.40 + uGlow * 0.20), 0.12, 0.72);
            float3 col = mix(uBg, wave, amt);
            return half4(clamp(col, float3(0.0), float3(1.0)), 1.0);
        }
    """

    private const val WATER_RIPPLE_SHADER_SRC = """
        uniform float2 uResolution;
        uniform float uTime;
        uniform float uIntensity;
        uniform float uGlow;
        uniform float2 uTouch;
        uniform float3 uBg;
        uniform float3 uC1;
        uniform float3 uC2;

        half4 main(float2 fragCoord) {
            float2 res = max(uResolution, float2(1.0, 1.0));
            float2 uv = fragCoord / res;
            float dist = length(uv - uTouch);
            float r1 = sin(dist * 24.0 - uTime * 2.6) * exp(-dist * 2.2);
            float r2 = sin(length(uv - float2(0.75, 0.25)) * 16.0 - uTime * 1.6) * 0.35;
            float crest = clamp((r1 + r2) * 0.5 + 0.5, 0.0, 1.0);
            float3 base = mix(uBg, uC1, crest * uIntensity * 0.45);
            float glint = smoothstep(0.76, 1.0, crest) * uGlow;
            base += uC2 * (glint * 0.30);
            return half4(clamp(base, float3(0.0), float3(1.0)), 1.0);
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
}
