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
import com.example.imugpslogger.recording.RecordingService
import com.example.imugpslogger.sensors.SensorHelper
import com.example.imugpslogger.ui.MainScreen
import com.example.imugpslogger.ui.theme.IMUGPSDataLoggerTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var sensorHelper: SensorHelper
    private lateinit var gpsManager: GPSManager

    /*
     * Location permission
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
     * Notification permission
     *
     * Required on Android 13+ for normal notification display.
     */
    private val requestNotificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // Nothing else required here.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorHelper = SensorHelper(this)
        gpsManager = GPSManager(this)

        /*
         * Start sensor collection for the live UI.
         */
        sensorHelper.startListening()

        /*
         * Start GPS if permission is already granted.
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
         * Request notification permission on Android 13+.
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

                /*
                 * Latest sensor + GPS data shown on screen.
                 */
                var currentSensorData by remember {
                    mutableStateOf(
                        null as com.example.imugpslogger.data.SensorData?
                    )
                }

                /*
                 * Update live UI every 200 ms.
                 */
                LaunchedEffect(Unit) {

                    while (true) {

                        currentSensorData =
                            sensorHelper.getCurrentSensorData(
                                latitude = gpsManager.getLatitude(),
                                longitude = gpsManager.getLongitude()
                            )

                        delay(200)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        MainScreen(

                            sensorData = currentSensorData,

                            onStartRecording = {

                                startRecordingService()
                            },

                            onStopRecording = {

                                stopRecordingService()
                            }
                        )
                    }
                }
            }
        }
    }

    /*
     * Starts the background recording service.
     */
    private fun startRecordingService() {

        val intent = Intent(
            this,
            RecordingService::class.java
        ).apply {
            action = RecordingService.ACTION_START
        }

        ContextCompat.startForegroundService(
            this,
            intent
        )
    }

    /*
     * Stops the background recording service.
     */
    private fun stopRecordingService() {

        val intent = Intent(
            this,
            RecordingService::class.java
        ).apply {
            action = RecordingService.ACTION_STOP
        }

        startService(intent)
    }

    override fun onDestroy() {

        /*
         * IMPORTANT:
         *
         * We DO NOT stop the RecordingService here.
         *
         * This allows recording to continue even when
         * MainActivity is destroyed.
         */

        sensorHelper.stopListening()
        gpsManager.stopLocationUpdates()

        super.onDestroy()
    }
}