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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat

import com.example.imugpslogger.gps.GPSManager
import com.example.imugpslogger.recording.RecordingManager
import com.example.imugpslogger.sensors.SensorHelper
import com.example.imugpslogger.ui.MainScreen
import com.example.imugpslogger.ui.theme.IMUGPSDataLoggerTheme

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

        sensorHelper.startListening()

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
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        MainScreen(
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

@Composable
fun Greeting(
    name: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    IMUGPSDataLoggerTheme {
        Greeting("IMU GPS Logger")
    }
}