package com.pintarkey.ime.core

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class FeedbackManager(context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    var hapticEnabled: Boolean = true
    var soundEnabled: Boolean = true

    fun performKeyFeedback(isSpecialKey: Boolean = false) {
        if (hapticEnabled && vibrator.hasVibrator()) {
            val durationMs = if (isSpecialKey) 18L else 12L
            vibrator.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        }
        if (soundEnabled) {
            val effect = if (isSpecialKey) {
                AudioManager.FX_KEYPRESS_STANDARD
            } else {
                AudioManager.FX_KEY_CLICK
            }
            audioManager.playSoundEffect(effect, -1f)
        }
    }
}
