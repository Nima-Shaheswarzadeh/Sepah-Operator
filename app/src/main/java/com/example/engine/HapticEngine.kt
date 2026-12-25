package com.example.engine

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Real Android Haptic Feedback engine supporting distinct styles for taps, tab switches, and success.
 */
object HapticEngine {

    fun perform(view: View, config: HapticEngineConfig, event: HapticEvent) {
        if (!config.enabled) return
        val style = when (event) {
            HapticEvent.TAP -> config.tapFeedback
            HapticEvent.TAB_SWITCH -> config.tabSwitchFeedback
            HapticEvent.SUCCESS -> config.successFeedback
        }
        if (style == HapticStyle.OFF) return

        val constant = when (style) {
            HapticStyle.SOFT -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) HapticFeedbackConstants.TEXT_HANDLE_MOVE
                else HapticFeedbackConstants.CLOCK_TICK
            }
            HapticStyle.MEDIUM -> HapticFeedbackConstants.VIRTUAL_KEY
            HapticStyle.CRISP -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM
                else HapticFeedbackConstants.KEYBOARD_TAP
            }
            HapticStyle.HEAVY -> HapticFeedbackConstants.LONG_PRESS
            HapticStyle.OFF -> return
        }
        runCatching {
            view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
        }
    }

    enum class HapticEvent {
        TAP, TAB_SWITCH, SUCCESS
    }
}
