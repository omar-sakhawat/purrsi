package com.purrsi.ui.skin

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Lightweight lifecycle-aware tilt observer for 2.5D parallax depth and natural eye contact.
 * Returns normalized [-1f..1f] (tiltX, tiltY) pairs and automatically unregisters on dispose.
 * Fails gracefully with (0f, 0f) on devices or test environments without motion sensors.
 */
@Composable
fun rememberDeviceTilt(enabled: Boolean): State<Pair<Float, Float>> {
    val ctx = LocalContext.current
    val tiltState = remember { mutableStateOf(0f to 0f) }

    DisposableEffect(ctx, enabled) {
        if (!enabled || !com.purrsi.data.PurrsiPreferences.isGyroPhysicsEnabled(ctx)) {
            tiltState.value = 0f to 0f
            return@DisposableEffect onDispose {}
        }
        val manager = runCatching {
            ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        }.getOrNull()
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (manager == null || sensor == null) {
            tiltState.value = 0f to 0f
            return@DisposableEffect onDispose {}
        }

        var smoothX = 0f
        var smoothY = 0f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.values.size < 3) return
                // Roll left/right (values[0]) and pitch relative to natural ~40deg handheld angle
                val rawX = (-event.values[0] / 5.2f).coerceIn(-1f, 1f)
                val rawY = ((event.values[1] - 4.8f) / 4.8f).coerceIn(-1f, 1f)
                smoothX += (rawX - smoothX) * 0.14f
                smoothY += (rawY - smoothY) * 0.14f
                if (kotlin.math.abs(smoothX - tiltState.value.first) > 0.012f ||
                    kotlin.math.abs(smoothY - tiltState.value.second) > 0.012f
                ) {
                    tiltState.value = smoothX to smoothY
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val registered = runCatching {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }.getOrDefault(false)

        onDispose {
            if (registered) {
                runCatching { manager.unregisterListener(listener) }
            }
            tiltState.value = 0f to 0f
        }
    }

    return tiltState
}
