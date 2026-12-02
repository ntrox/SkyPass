package com.v2ray.ang.ui.mobile.main.component

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.awaitCancellation

/** Projects the current screen normal onto the neutral screen plane. */
internal fun indigoTiltOffset(neutral: FloatArray, current: FloatArray, rotation: Int): Offset {
    val right = neutral[0] * current[2] + neutral[3] * current[5] + neutral[6] * current[8]
    val up = neutral[1] * current[2] + neutral[4] * current[5] + neutral[7] * current[8]
    val screen = when (rotation) {
        Surface.ROTATION_90 -> Offset(up, right)
        Surface.ROTATION_180 -> Offset(-right, up)
        Surface.ROTATION_270 -> Offset(-up, -right)
        else -> Offset(right, -up)
    }
    return Offset((screen.x / .3f).coerceIn(-1f, 1f), (screen.y / .3f).coerceIn(-1f, 1f))
}

@Composable
internal fun rememberIndigoTilt(): State<Offset> {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val offset = remember { mutableStateOf(Offset.Zero) }
    val manager = remember(context) { context.getSystemService(SensorManager::class.java) }
    LaunchedEffect(lifecycle, view, manager) {
        val sensors = manager ?: return@LaunchedEffect
        val sensor = sensors.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: return@LaunchedEffect
        val motionScale = coroutineContext[MotionDurationScale]
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (motionScale?.scaleFactor == 0f) return@repeatOnLifecycle
            val neutral = FloatArray(9)
            val current = FloatArray(9)
            var lastRotation: Int? = null
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rotation = view.display?.rotation ?: return
                    if (motionScale?.scaleFactor == 0f) {
                        offset.value = Offset.Zero
                        lastRotation = null
                        return
                    }
                    SensorManager.getRotationMatrixFromVector(current, event.values)
                    if (lastRotation != rotation) {
                        current.copyInto(neutral)
                        lastRotation = rotation
                        offset.value = Offset.Zero
                    } else {
                        val target = indigoTiltOffset(neutral, current, rotation)
                        val previous = offset.value
                        offset.value = previous + (target - previous) * .18f
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (!sensors.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)) return@repeatOnLifecycle
            try {
                awaitCancellation()
            } finally {
                sensors.unregisterListener(listener)
                offset.value = Offset.Zero
            }
        }
    }
    return offset
}
