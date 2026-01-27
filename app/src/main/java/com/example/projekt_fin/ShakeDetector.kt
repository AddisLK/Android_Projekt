package com.example.projekt_fin

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

// Klasa nasłuchująca zdarzeń z czujnika.
// funkcja onShake ,wykona się gdy wykryjemy wstrząs.
class ShakeDetector(private val onShake: () -> Unit) : SensorEventListener {
    private var lastShakeTime: Long = 0

    // Ta funkcja uruchamia się za każdym razem, gdy telefon wykryje ruch
    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            // Pobieramy wartości z 3 osi (X, Y, Z)
            val x = it.values[0]
            val y = it.values[1]
            val z = it.values[2]

            // Dzielimy przez grawitację ziemską, aby uzyskać wynik w jednostkach 'G'
            val gX = x / SensorManager.GRAVITY_EARTH
            val gY = y / SensorManager.GRAVITY_EARTH
            val gZ = z / SensorManager.GRAVITY_EARTH

            // Obliczamy całkowitą siłę przyspieszenia (wzór na długość wektora)
            val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

            // Jeśli siła przekracza próg 2.7G, uznajemy to za wstrząs
            if (gForce > 2.7f) {
                val now = System.currentTimeMillis()
                // Zabezpieczenie: reagujemy na wstrząs nie częściej niż raz na sekundę (1000ms)
                if (now - lastShakeTime > 1000) {
                    lastShakeTime = now
                    onShake() // Uruchomienie akcji (wyczyszczenie tekstu)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // funkcja wymagana do dzialania przez interfjes
    }
}