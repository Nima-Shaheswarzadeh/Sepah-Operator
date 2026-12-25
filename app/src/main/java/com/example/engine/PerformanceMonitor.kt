package com.example.engine

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Choreographer
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DeviceCapabilities(
    val apiLevel: Int,
    val supportsRenderEffect: Boolean,
    val supportsAgslShaders: Boolean,
    val displayRefreshRateHz: Float,
    val memoryClassMb: Int,
    val isLowRamDevice: Boolean,
    val gpuRendererLabel: String
)

data class LivePerfMetrics(
    val measuredFps: Int? = null,
    val frameTimeMs: Float? = null,
    val heapUsedMb: Int = 0,
    val heapMaxMb: Int = 0,
    val jankFrameCount: Int = 0
)

/**
 * Real device capability probe + real Choreographer FPS/FrameTime monitor.
 * Never fabricates telemetry — when unmeasured, FPS and frame time stay null.
 */
object PerformanceMonitor {

    private val _isAppInForeground = MutableStateFlow(true)
    val isAppInForeground: StateFlow<Boolean> = _isAppInForeground.asStateFlow()

    fun setAppForeground(foreground: Boolean) {
        _isAppInForeground.value = foreground
    }

    fun probeCapabilities(context: Context): DeviceCapabilities {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val refreshRate = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate ?: 60f
        val api = Build.VERSION.SDK_INT
        return DeviceCapabilities(
            apiLevel = api,
            supportsRenderEffect = api >= Build.VERSION_CODES.S,
            supportsAgslShaders = api >= Build.VERSION_CODES.TIRAMISU,
            displayRefreshRateHz = refreshRate,
            memoryClassMb = am?.memoryClass ?: 256,
            isLowRamDevice = am?.isLowRamDevice ?: false,
            gpuRendererLabel = "${Build.MANUFACTURER} ${Build.MODEL} (API $api)"
        )
    }

    fun currentMemorySnapshot(): Pair<Int, Int> {
        val rt = Runtime.getRuntime()
        val usedMb = ((rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)).toInt()
        val maxMb = (rt.maxMemory() / (1024L * 1024L)).toInt()
        return usedMb to maxMb
    }

    fun effectiveParticleLimit(config: PerformanceEngineConfig, requested: Int, isLowRam: Boolean): Int {
        val cap = when (config.profile) {
            PerformanceProfile.BATTERY_SAVER -> 8
            PerformanceProfile.LOW -> 14
            PerformanceProfile.BALANCED -> 32
            PerformanceProfile.HIGH -> 56
            PerformanceProfile.ULTRA -> 88
            PerformanceProfile.ADAPTIVE -> if (isLowRam) 16 else 36
            PerformanceProfile.CUSTOM -> requested
        }
        return requested.coerceAtMost(cap)
    }

    fun shouldRunAgsl(config: PerformanceEngineConfig, capabilities: DeviceCapabilities): Boolean {
        if (!capabilities.supportsAgslShaders || !config.agslShadersEnabled) return false
        return config.profile != PerformanceProfile.BATTERY_SAVER &&
            config.profile != PerformanceProfile.LOW
    }

    fun shouldAnimateContinuously(
        perf: PerformanceEngineConfig,
        accessibility: AccessibilityEngineConfig,
        isForeground: Boolean
    ): Boolean {
        if (accessibility.reducedMotion) return false
        if (perf.pauseWhenBackgrounded && !isForeground) return false
        return perf.profile != PerformanceProfile.BATTERY_SAVER
    }
}

/**
 * Observes real Choreographer frame callbacks only while the Telemetry panel is visible.
 */
@Composable
fun rememberRealPerfMetrics(active: Boolean): State<LivePerfMetrics> {
    val state = remember {
        val (used, max) = PerformanceMonitor.currentMemorySnapshot()
        mutableStateOf(LivePerfMetrics(heapUsedMb = used, heapMaxMb = max))
    }

    DisposableEffect(active) {
        if (!active) return@DisposableEffect onDispose { }

        val choreographer = Choreographer.getInstance()
        var lastFrameNs = 0L
        var windowStartNs = 0L
        var framesInWindow = 0
        var jankCount = 0
        var running = true

        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!running) return
                if (lastFrameNs != 0L) {
                    val deltaMs = (frameTimeNanos - lastFrameNs) / 1_000_000f
                    if (deltaMs > 34f) jankCount++
                    if (windowStartNs == 0L) windowStartNs = frameTimeNanos
                    framesInWindow++
                    val elapsedMs = (frameTimeNanos - windowStartNs) / 1_000_000f
                    if (elapsedMs >= 500f) {
                        val fps = ((framesInWindow * 1000f) / elapsedMs).toInt().coerceIn(1, 240)
                        val (used, max) = PerformanceMonitor.currentMemorySnapshot()
                        state.value = LivePerfMetrics(
                            measuredFps = fps,
                            frameTimeMs = deltaMs,
                            heapUsedMb = used,
                            heapMaxMb = max,
                            jankFrameCount = jankCount
                        )
                        framesInWindow = 0
                        windowStartNs = frameTimeNanos
                    }
                }
                lastFrameNs = frameTimeNanos
                choreographer.postFrameCallback(this)
            }
        }
        choreographer.postFrameCallback(callback)

        onDispose {
            running = false
            choreographer.removeFrameCallback(callback)
        }
    }
    return state
}
