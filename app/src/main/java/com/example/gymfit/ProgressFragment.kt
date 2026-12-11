package com.example.gymfit

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import kotlin.math.abs
import kotlin.math.sqrt

class ProgressFragment : Fragment(R.layout.fragment_progress), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null

    private lateinit var tvReps: TextView
    private lateinit var tvBalance: TextView
    private lateinit var btnReps: Button
    private lateinit var btnBalance: Button
    private var countingReps = false
    private var reps = 0
    private var lastRepTime = 0L
    private val gravity = FloatArray(3)
    private var balancing = false
    private var rotationSum = 0f
    private var samples = 0
    private var timer: CountDownTimer? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvReps = view.findViewById(R.id.tvReps)
        tvBalance = view.findViewById(R.id.tvBalance)
        btnReps = view.findViewById(R.id.btnReps)
        btnBalance = view.findViewById(R.id.btnBalance)

        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        val best = prefs().getInt("best_balance", -1)
        if (best >= 0) tvBalance.text = "Mejor equilibrio: $best/100"

        btnReps.setOnClickListener {
            if (accelerometer == null) { toast("Este dispositivo no tiene acelerómetro"); return@setOnClickListener }
            countingReps = !countingReps
            if (countingReps) {
                reps = 0; tvReps.text = "Reps: 0"
                btnReps.text = "Parar contador"
            } else {
                btnReps.text = "Iniciar contador de reps"
            }
            updateListeners()
        }

        btnBalance.setOnClickListener {
            if (gyroscope == null) { toast("Este dispositivo no tiene giroscopio"); return@setOnClickListener }
            if (balancing) return@setOnClickListener
            startBalanceTest()
        }
    }

    private fun startBalanceTest() {
        balancing = true
        rotationSum = 0f
        samples = 0
        btnBalance.isEnabled = false
        updateListeners()

        timer = object : CountDownTimer(15_000, 1_000) {
            override fun onTick(ms: Long) { tvBalance.text = "Quieto... ${ms / 1000} s" }
            override fun onFinish() { finishBalanceTest() }
        }.start()
    }

    private fun finishBalanceTest() {
        balancing = false
        btnBalance.isEnabled = true
        updateListeners()

        val avg = if (samples > 0) rotationSum / samples else 0f   // rad/s medios
        val score = (100 - avg * 100).toInt().coerceIn(0, 100)
        tvBalance.text = "Equilibrio: $score/100"

         if (score > prefs().getInt("best_balance", -1)) {
            prefs().edit().putInt("best_balance", score).apply()
        }
    }

     private fun updateListeners() {
        sensorManager.unregisterListener(this)
        if (countingReps) accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        if (balancing) gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> if (countingReps) {
                 val alpha = 0.8f
                for (i in 0..2) gravity[i] = alpha * gravity[i] + (1 - alpha) * event.values[i]
                val x = event.values[0] - gravity[0]
                val y = event.values[1] - gravity[1]
                val z = event.values[2] - gravity[2]
                val magnitude = sqrt(x * x + y * y + z * z)

                val now = System.currentTimeMillis()
                if (magnitude > 4f && now - lastRepTime > 700) {   // umbral + tiempo mínimo entre reps
                    lastRepTime = now
                    reps++
                    tvReps.text = "Reps: $reps"
                }
            }
            Sensor.TYPE_GYROSCOPE -> if (balancing) {
                val (gx, gy, gz) = event.values
                rotationSum += sqrt(gx * gx + gy * gy + gz * gz)
                samples++
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

     override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
       }

    override fun onResume() {
        super.onResume()
        updateListeners()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
    }

    private fun prefs() = requireContext().getSharedPreferences("gymfit_prefs", Context.MODE_PRIVATE)
    private fun toast(m: String) = Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show()
}