package com.hadia.safeher

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class ShakeSosDetector(
    context: Context,
    private val onShakeSosTriggered: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var shakeCount = 0
    private var lastShakeTime: Long = 0

    // Shake sensitivity aur timing settings
    private val shakeThreshold = 15.0f   // 3 strong shakes detect karne ke liye
    private val shakeWindowMs = 2500L    // 2.5 seconds ke andar 3 dafa shake zaroori hai
    private val minTimeBetweenShakes = 300L // Ek hi shake ko do baar count hone se rokne ke liye

    fun startListening() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Gravity minus karke asal shake force nikalna
        val gForce = sqrt((x * x + y * y + z * z).toDouble()).toFloat() - SensorManager.GRAVITY_EARTH

        if (gForce > shakeThreshold) {
            val currentTime = System.currentTimeMillis()

            // Agar 2.5 seconds se zyada waqt guzar gaya ho to count reset karein
            if (currentTime - lastShakeTime > shakeWindowMs) {
                shakeCount = 0
            }

            if (currentTime - lastShakeTime > minTimeBetweenShakes) {
                shakeCount++
                lastShakeTime = currentTime

                // 3 dafa shake poora hone par SOS trigger karein
                if (shakeCount >= 3) {
                    shakeCount = 0
                    onShakeSosTriggered()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Iski zaroorat nahi hai
    }
}
