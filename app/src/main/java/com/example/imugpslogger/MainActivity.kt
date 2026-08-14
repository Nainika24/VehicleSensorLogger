package com.example.imugpslogger

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.imugpslogger.gps.GPSManager
import com.example.imugpslogger.recording.CameraRecordingService
import com.example.imugpslogger.recording.RecordingService
import com.example.imugpslogger.sensors.SensorHelper
import com.example.imugpslogger.ui.MainScreen
import com.example.imugpslogger.ui.RecordedFilesScreen
import com.example.imugpslogger.ui.theme.IMUGPSDataLoggerTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var sensorHelper: SensorHelper
    private lateinit var gpsManager: GPSManager

    /*
     * Location permission.
     */
    private val requestLocationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                gpsManager.startLocationUpdates()
            }
        }

    /*
     * Notification permission.
     */
    private val requestNotificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // Nothing else required here.
        }

    /*
     * Camera permission.
     *
     * This is requested only when the user chooses
     * YES, CAMERA.
     */
    private val requestCameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                startRecordingWithCamera()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorHelper = SensorHelper(this)
        gpsManager = GPSManager(this)

        /*
         * Start sensors.
         */
        sensorHelper.startListening()

        /*
         * Location permission.
         */
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            gpsManager.startLocationUpdates()

        } else {

            requestLocationPermissionLauncher.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        /*
         * Notification permission.
         */
        if (
            android.os.Build.VERSION.SDK_INT >=
            android.os.Build.VERSION_CODES.TIRAMISU
        ) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                requestNotificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        enableEdgeToEdge()

        setContent {

            IMUGPSDataLoggerTheme {

                var showRecordedFiles by remember {
                    mutableStateOf(false)
                }

                var currentSensorData by remember {
                    mutableStateOf(
                        null as com.example.imugpslogger.data.SensorData?
                    )
                }

                /*
                 * Continuously update live GPS
                 * and sensor values.
                 */
                LaunchedEffect(Unit) {

                    while (true) {

                        currentSensorData =
                            sensorHelper.getCurrentSensorData(
                                latitude =
                                    gpsManager.getLatitude(),
                                longitude =
                                    gpsManager.getLongitude()
                            )

                        delay(200)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier.padding(
                            innerPadding
                        )
                    ) {

                        if (showRecordedFiles) {

                            RecordedFilesScreen(
                                onBack = {
                                    showRecordedFiles = false
                                }
                            )

                        } else {

                            MainScreen(

                                sensorData =
                                    currentSensorData,

                                /*
                                 * SENSOR ONLY
                                 */
                                onStartRecording = {
                                    startSensorRecording()
                                },

                                /*
                                 * SENSOR + CAMERA
                                 */
                                onStartRecordingWithCamera = {
                                    requestCameraRecording()
                                },

                                /*
                                 * STOP EVERYTHING
                                 */
                                onStopRecording = {
                                    stopAllRecording()
                                },

                                /*
                                 * RECORDED FILES
                                 */
                                onOpenRecordedFiles = {
                                    showRecordedFiles = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    /*
     * Start GPS + IMU only.
     */
    private fun startSensorRecording() {

        val intent = Intent(
            this,
            RecordingService::class.java
        ).apply {

            action =
                RecordingService.ACTION_START
        }

        ContextCompat.startForegroundService(
            this,
            intent
        )
    }

    /*
     * User selected YES, CAMERA.
     *
     * First check camera permission.
     */
    private fun requestCameraRecording() {

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            startRecordingWithCamera()

        } else {

            requestCameraPermissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    /*
     * Start GPS + IMU and camera together.
     */
    private fun startRecordingWithCamera() {

        /*
         * Start GPS + IMU CSV service.
         */
        val sensorIntent = Intent(
            this,
            RecordingService::class.java
        ).apply {

            action =
                RecordingService.ACTION_START
        }

        ContextCompat.startForegroundService(
            this,
            sensorIntent
        )

        /*
         * Start camera foreground service.
         *
         * CameraRecordingService automatically
         * starts video recording.
         */
        val cameraIntent = Intent(
            this,
            CameraRecordingService::class.java
        ).apply {

            action =
                CameraRecordingService.ACTION_START
        }

        ContextCompat.startForegroundService(
            this,
            cameraIntent
        )
    }

    /*
     * Stop BOTH GPS/IMU and camera.
     */
    private fun stopAllRecording() {

        /*
         * Stop GPS + IMU.
         */
        val sensorIntent = Intent(
            this,
            RecordingService::class.java
        ).apply {

            action =
                RecordingService.ACTION_STOP
        }

        startService(sensorIntent)

        /*
         * Stop camera.
         */
        val cameraIntent = Intent(
            this,
            CameraRecordingService::class.java
        ).apply {

            action =
                CameraRecordingService.ACTION_STOP
        }

        startService(cameraIntent)
    }

    override fun onDestroy() {

        /*
         * Do NOT stop the recording services here.
         *
         * Both services are designed to continue
         * when MainActivity is destroyed/minimized.
         */
        sensorHelper.stopListening()
        gpsManager.stopLocationUpdates()

        super.onDestroy()
    }
}