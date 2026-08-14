package com.example.imugpslogger.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imugpslogger.data.SensorData
import com.example.imugpslogger.recording.RecordingService
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun MainScreen(
    sensorData: SensorData?,
    onStartRecording: () -> Unit,
    onStartRecordingWithCamera: () -> Unit,
    onStopRecording: () -> Unit,
    onOpenRecordedFiles: () -> Unit
) {

    var isRecording by remember {
        mutableStateOf(RecordingService.isRunning)
    }

    var seconds by remember {
        mutableIntStateOf(0)
    }

    var showCameraDialog by remember {
        mutableStateOf(false)
    }

    /*
     * Keep UI synchronized with the foreground service.
     */
    LaunchedEffect(Unit) {

        while (true) {

            isRecording = RecordingService.isRunning

            delay(500)
        }
    }

    /*
     * Recording timer.
     */
    LaunchedEffect(isRecording) {

        if (isRecording) {

            while (RecordingService.isRunning) {

                delay(1000)

                seconds++
            }
        }
    }

    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60

    val timerText = String.format(
        Locale.getDefault(),
        "%02d:%02d:%02d",
        hours,
        minutes,
        secs
    )

    /*
     * Camera recording choice dialog.
     */
    if (showCameraDialog) {

        AlertDialog(
            onDismissRequest = {
                showCameraDialog = false
            },

            title = {
                Text("Record Camera?")
            },

            text = {
                Text(
                    "Do you want to record camera video " +
                            "along with the GPS and IMU data?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        showCameraDialog = false

                        /*
                         * Start GPS + IMU and camera
                         * as one recording session.
                         */
                        onStartRecordingWithCamera()

                        isRecording = true
                        seconds = 0
                    }
                ) {
                    Text("YES, CAMERA")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        showCameraDialog = false

                        /*
                         * GPS + IMU only.
                         */
                        onStartRecording()

                        isRecording = true
                        seconds = 0
                    }
                ) {
                    Text("NO, SENSOR ONLY")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "IMU GPS Logger",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        InfoCard(title = "Status") {

            Text(
                text = if (isRecording) {
                    "🔴 Recording"
                } else {
                    "🟢 Not Recording"
                }
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "Recording Time",
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = timerText,
                fontSize = 22.sp
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        InfoCard(title = "Location") {

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Latitude : %.6f",
                    sensorData?.latitude ?: 0.0
                )
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Longitude : %.6f",
                    sensorData?.longitude ?: 0.0
                )
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        InfoCard(title = "Accelerometer") {

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "X : %.3f",
                    sensorData?.accelX ?: 0f
                )
            )

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Y : %.3f",
                    sensorData?.accelY ?: 0f
                )
            )

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Z : %.3f",
                    sensorData?.accelZ ?: 0f
                )
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        InfoCard(title = "Gyroscope") {

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "X : %.3f",
                    sensorData?.gyroX ?: 0f
                )
            )

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Y : %.3f",
                    sensorData?.gyroY ?: 0f
                )
            )

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Z : %.3f",
                    sensorData?.gyroZ ?: 0f
                )
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        InfoCard(title = "Magnetometer") {

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "X : %.3f",
                    sensorData?.magnetX ?: 0f
                )
            )

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Y : %.3f",
                    sensorData?.magnetY ?: 0f
                )
            )

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "Z : %.3f",
                    sensorData?.magnetZ ?: 0f
                )
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        /*
         * Start recording.
         */
        if (!isRecording) {

            Button(
                onClick = {

                    /*
                     * Ask whether camera should
                     * be included.
                     */
                    showCameraDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("START RECORDING")
            }

        } else {

            OutlinedButton(
                onClick = {

                    /*
                     * Stop the entire recording session.
                     */
                    onStopRecording()

                    isRecording = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("STOP RECORDING")
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        /*
         * Open recorded CSV files.
         */
        OutlinedButton(
            onClick = onOpenRecordedFiles,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("RECORDED FILES")
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            content()
        }
    }
}