package com.example.imugpslogger

import android.Manifest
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
import com.example.imugpslogger.data.SensorData
import com.example.imugpslogger.gps.GPSManager
import com.example.imugpslogger.recording.RecordingManager
import com.example.imugpslogger.sensors.SensorHelper
import com.example.imugpslogger.ui.MainScreen
import com.example.imugpslogger.ui.theme.IMUGPSDataLoggerTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var sensorHelper: SensorHelper
    private lateinit var gpsManager: GPSManager
    private lateinit var recordingManager: RecordingManager

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                gpsManager.startLocationUpdates()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorHelper = SensorHelper(this)
        gpsManager = GPSManager(this)

        recordingManager = RecordingManager(
            context = this,
            sensorHelper = sensorHelper,
            gpsManager = gpsManager
        )

        // Start collecting sensor data
        sensorHelper.startListening()

        // Start collecting GPS data if permission is already granted
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            gpsManager.startLocationUpdates()
        } else {
            requestPermissionLauncher.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        enableEdgeToEdge()

        setContent {
            IMUGPSDataLoggerTheme {

                // Holds the latest sensor + GPS data
                var currentSensorData by remember {
                    mutableStateOf<SensorData?>(null)
                }

                /*
                 * Update the UI every 200 milliseconds.
                 *
                 * SensorHelper and GPSManager continuously receive
                 * data in the background. Here we simply read their
                 * latest values and give them to Compose.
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
                                try {
                                    recordingManager.start()
                                } catch (_: IllegalStateException) {
                                }
                            },

                            onStopRecording = {
                                try {
                                    recordingManager.stop()
                                } catch (_: IllegalStateException) {
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {

        recordingManager.release()

        sensorHelper.stopListening()

        gpsManager.stopLocationUpdates()

        super.onDestroy()
    }
}