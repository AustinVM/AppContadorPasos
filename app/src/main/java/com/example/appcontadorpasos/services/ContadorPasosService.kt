package com.example.appcontadorpasos.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.room.Room
import com.example.appcontadorpasos.ContadorPasosState
import com.example.appcontadorpasos.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.getValue
import kotlin.math.sqrt
import com.example.appcontadorpasos.data.AppDatabase
import com.example.appcontadorpasos.data.ContadorPasosEntity
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.firstOrNull

class ContadorPasosService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // Base de datos y Coroutine Scope
    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "step-counter-db"
        ).build()
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // --- Variables del Algoritmo ---
    private var lastMagnitude = 0.0
    private var stepThreshold = 10.5 // Umbral de magnitud para detectar un paso (ajustar)
    private var lastPeakTime: Long = 0
    private var stepsToday = 0
    private var todayDate: String = getTodayDateString()

    // --- Constantes del Servicio ---
    private val NOTIFICATION_CHANNEL_ID = "StepCounterChannel"
    private val NOTIFICATION_ID = 1

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification(stepsToday))

        // Cargar los pasos de hoy al iniciar
        loadStepsForToday()

        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        return START_STICKY // El servicio se reinicia si el sistema lo mata
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // 1. Calcular la magnitud del vector de aceleración
            // M = sqrt(x^2 + y^2 + z^2)
            val magnitude = sqrt((x * x + y * y + z * z).toDouble())

            // 2. Verificar la fecha (para reiniciar el conteo a medianoche)
            checkDate()

            // 3. Algoritmo Básico de Detección de Picos (Pasos)
            val currentTime = System.currentTimeMillis()
            if (magnitude > stepThreshold && lastMagnitude <= stepThreshold && (currentTime - lastPeakTime > 500)) {
                stepsToday++
                lastPeakTime = currentTime
                Log.d("StepCounter", "¡Paso detectado! Total hoy: $stepsToday")

                // 1. ACTUALIZACIÓN CLAVE: Escribir en el Singleton
                ContadorPasosState.updateSteps(stepsToday)

                // 2. Guardar en DB (persistencia, no tiempo real)
                saveSteps()

                // 3. Actualizar notificación (más lento, solo cuando sea necesario)
                updateNotification()
            }
            lastMagnitude = magnitude
        }
    }

    private fun checkDate() {
        val newDate = getTodayDateString()
        if (newDate != todayDate) {
            // Es un nuevo día, reiniciar conteo
            stepsToday = 0
            todayDate = newDate
        }
    }

    private fun saveSteps() {
        scope.launch {
            val stepData = ContadorPasosEntity(date = todayDate, steps = stepsToday)
            db.stepDao().upsert(stepData)
        }
    }

    private fun loadStepsForToday() {
        scope.launch {
            val stepData = db.stepDao().getStepsForDate(todayDate).firstOrNull()
            stepsToday = stepData?.steps ?: 0

            // ACTUALIZACIÓN CLAVE: Sincronizar el estado en tiempo real con la DB al inicio
            ContadorPasosState.updateSteps(stepsToday)

            updateNotification()
        }
    }

    // --- Gestión del Servicio y Notificación ---

    private fun createNotification(steps: Int): Notification {
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Contador de Pasos Activo")
            .setContentText("Pasos hoy: $steps")
            .setSmallIcon(R.drawable.footsteps) // <-- ¡LÍNEA AÑADIDA/MODIFICADA!
            .setOngoing(true)
            .build()
    }

    private fun updateNotification() {
        val notification = createNotification(stepsToday)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Contador de Pasos",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No necesario para este caso
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        scope.cancel() // Cancelar coroutines
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // --- Utilidad ---
    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}