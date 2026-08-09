package com.example.imugpslogger.recording

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.imugpslogger.R
import com.example.imugpslogger.gps.GPSManager
import com.example.imugpslogger.sensors.SensorHelper

class RecordingService : Service() {

    private lateinit var sensorHelper: SensorHelper
    private lateinit var gpsManager: GPSManager
    private lateinit var recordingManager: RecordingManager

    companion object {

        const val ACTION_START =
            "com.example.imugpslogger.START_RECORDING"

        const val ACTION_STOP =
            "com.example.imugpslogger.STOP_RECORDING"

        private const val CHANNEL_ID = "recording_channel"
        private const val NOTIFICATION_ID = 1001

        var isRunning = false
            private set
    }

    override fun onCreate() {
        super.onCreate()

        sensorHelper = SensorHelper(this)
        gpsManager = GPSManager(this)

        recordingManager = RecordingManager(
            context = this,
            sensorHelper = sensorHelper,
            gpsManager = gpsManager
        )

        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> {
                startRecording()
            }

            ACTION_STOP -> {
                stopRecording()
            }
        }

        return START_NOT_STICKY
    }

    private fun startRecording() {

        /*
         * The service must enter the foreground immediately.
         */
        startForeground(
            NOTIFICATION_ID,
            createNotification()
        )

        /*
         * Tell the UI that recording is active.
         */
        isRunning = true

        /*
         * Start sensors and GPS.
         */
        sensorHelper.startListening()
        gpsManager.startLocationUpdates()

        /*
         * Start the existing CSV recording system.
         */
        try {

            recordingManager.start()

        } catch (_: IllegalStateException) {

            // Recording was already running.
        }
    }

    private fun stopRecording() {

        /*
         * Stop the existing CSV recording.
         */
        try {

            recordingManager.stop()

        } catch (_: IllegalStateException) {

            // Recording was already stopped.
        }

        /*
         * Tell the UI that recording has stopped.
         */
        isRunning = false

        /*
         * Stop sensors and GPS.
         */
        sensorHelper.stopListening()
        gpsManager.stopLocationUpdates()

        /*
         * Remove foreground notification.
         */
        stopForeground(STOP_FOREGROUND_REMOVE)

        /*
         * Stop this service.
         */
        stopSelf()
    }

    private fun createNotification(): Notification {

        return NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle("IMU GPS Logger")
            .setContentText(
                "Recording sensor and GPS data..."
            )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setPriority(
                NotificationCompat.PRIORITY_LOW
            )
            .build()
    }

    private fun createNotificationChannel() {

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Recording",
            NotificationManager.IMPORTANCE_LOW
        )

        val notificationManager =
            getSystemService(
                NotificationManager::class.java
            )

        notificationManager.createNotificationChannel(
            channel
        )
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {

        /*
         * The service is actually being destroyed,
         * so recording is no longer active.
         */
        isRunning = false

        try {

            recordingManager.release()

        } catch (_: Exception) {
        }

        sensorHelper.stopListening()
        gpsManager.stopLocationUpdates()

        super.onDestroy()
    }
}