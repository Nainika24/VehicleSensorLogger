package com.example.imugpslogger.recording

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.provider.MediaStore
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.example.imugpslogger.R

class CameraRecordingService : LifecycleService() {

    private var videoCapture: VideoCapture<Recorder>? = null

    private var recording: Recording? = null

    companion object {

        const val ACTION_START =
            "com.example.imugpslogger.START_CAMERA_RECORDING"

        const val ACTION_STOP =
            "com.example.imugpslogger.STOP_CAMERA_RECORDING"

        private const val CHANNEL_ID =
            "camera_recording_channel"

        private const val NOTIFICATION_ID = 2001

        var isRunning = false
            private set
    }

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> {
                startCameraRecording()
            }

            ACTION_STOP -> {
                stopCameraRecording()
            }
        }

        return super.onStartCommand(
            intent,
            flags,
            startId
        )
    }

    private fun startCameraRecording() {

        if (isRunning) {
            return
        }

        /*
         * Start foreground service.
         *
         * Android 10+ supports foreground service
         * type declarations.
         *
         * Android 11+ supports the camera type
         * directly in startForeground().
         */
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

            startForeground(
                NOTIFICATION_ID,
                createNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            )

        } else {

            startForeground(
                NOTIFICATION_ID,
                createNotification()
            )
        }

        isRunning = true

        /*
         * Get CameraX provider.
         */
        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            try {

                val cameraProvider =
                    cameraProviderFuture.get()

                /*
                 * Use the back camera.
                 */
                val cameraSelector =
                    CameraSelector.DEFAULT_BACK_CAMERA

                /*
                 * Create video recorder.
                 */
                val recorder =
                    Recorder.Builder()
                        .setQualitySelector(
                            QualitySelector.from(
                                Quality.HIGHEST
                            )
                        )
                        .build()

                videoCapture =
                    VideoCapture.withOutput(
                        recorder
                    )

                /*
                 * Remove any existing camera binding.
                 */
                cameraProvider.unbindAll()

                /*
                 * Bind CameraX to this foreground service.
                 *
                 * There is no Preview because this service
                 * is responsible for background recording.
                 */
                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    videoCapture
                )

                /*
                 * Start video automatically.
                 */
                startRecordingToMediaStore()

            } catch (_: Exception) {

                isRunning = false

                stopForeground(
                    STOP_FOREGROUND_REMOVE
                )

                stopSelf()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun startRecordingToMediaStore() {

        val videoCapture =
            videoCapture ?: return

        /*
         * Create a timestamped video filename.
         */
        val timestamp =
            System.currentTimeMillis()

        val fileName =
            "camera_$timestamp.mp4"

        /*
         * Save video to:
         *
         * Movies/IMUGPSLogger
         */
        val contentValues =
            ContentValues().apply {

                put(
                    MediaStore.Video.Media.DISPLAY_NAME,
                    fileName
                )

                put(
                    MediaStore.Video.Media.MIME_TYPE,
                    "video/mp4"
                )

                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "Movies/IMUGPSLogger"
                )
            }

        val mediaStoreOutput =
            MediaStoreOutputOptions
                .Builder(
                    contentResolver,
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                )
                .setContentValues(
                    contentValues
                )
                .build()

        /*
         * Start recording.
         */
        recording =
            videoCapture.output
                .prepareRecording(
                    this,
                    mediaStoreOutput
                )
                .start(
                    ContextCompat.getMainExecutor(this)
                ) { event ->

                    when (event) {

                        /*
                         * Recording started.
                         */
                        is VideoRecordEvent.Start -> {

                            isRunning = true
                        }

                        /*
                         * Recording finished.
                         */
                        is VideoRecordEvent.Finalize -> {

                            recording = null

                            if (event.hasError()) {

                                isRunning = false
                            }
                        }
                    }
                }
    }

    private fun stopCameraRecording() {

        /*
         * Stop video recording.
         */
        recording?.stop()

        recording = null

        isRunning = false

        /*
         * Remove foreground notification.
         */
        stopForeground(
            STOP_FOREGROUND_REMOVE
        )

        /*
         * Stop service.
         */
        stopSelf()
    }

    private fun createNotification(): Notification {

        return NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle(
                "IMU GPS Logger"
            )
            .setContentText(
                "Camera + sensor recording active"
            )
            .setSmallIcon(
                R.mipmap.ic_launcher
            )
            .setOngoing(true)
            .setPriority(
                NotificationCompat.PRIORITY_LOW
            )
            .build()
    }

    private fun createNotificationChannel() {

        val channel =
            NotificationChannel(
                CHANNEL_ID,
                "Camera Recording",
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

    override fun onBind(
        intent: Intent
    ): IBinder? {

        return super.onBind(intent)
    }

    override fun onDestroy() {

        /*
         * Make sure video stops if the service
         * is destroyed.
         */
        recording?.stop()

        recording = null

        isRunning = false

        super.onDestroy()
    }
}