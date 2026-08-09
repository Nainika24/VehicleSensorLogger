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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import kotlinx.coroutines.delay
import com.example.imugpslogger.recording.RecordingService

@Composable
fun MainScreen(
    sensorData: SensorData?,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit
) {

    var isRecording by remember {
        mutableStateOf(RecordingService.isRunning)
    }

    var seconds by remember {
        mutableIntStateOf(0)
    }

    // Recording timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                delay(1000)
                seconds++
            }
        }
    }

    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60

    val timerText = String.format(
        "%02d:%02d:%02d",
        hours,
        minutes,
        secs
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Title
        Text(
            text = "IMU GPS Logger",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        // STATUS
        InfoCard(title = "Status") {

            Text(
                text = if (isRecording)
                    "🔴 Recording"
                else
                    "🟢 Not Recording"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Recording Time",
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = timerText,
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // LOCATION
        InfoCard(title = "Location") {

            Text(
                text = String.format(
                    "Latitude : %.6f",
                    sensorData?.latitude ?: 0.0
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = String.format(
                    "Longitude : %.6f",
                    sensorData?.longitude ?: 0.0
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ACCELEROMETER
        InfoCard(title = "Accelerometer") {

            Text(
                text = String.format(
                    "X : %.3f",
                    sensorData?.accelX ?: 0f
                )
            )

            Text(
                text = String.format(
                    "Y : %.3f",
                    sensorData?.accelY ?: 0f
                )
            )

            Text(
                text = String.format(
                    "Z : %.3f",
                    sensorData?.accelZ ?: 0f
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // GYROSCOPE
        InfoCard(title = "Gyroscope") {

            Text(
                text = String.format(
                    "X : %.3f",
                    sensorData?.gyroX ?: 0f
                )
            )

            Text(
                text = String.format(
                    "Y : %.3f",
                    sensorData?.gyroY ?: 0f
                )
            )

            Text(
                text = String.format(
                    "Z : %.3f",
                    sensorData?.gyroZ ?: 0f
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // MAGNETOMETER
        InfoCard(title = "Magnetometer") {

            Text(
                text = String.format(
                    "X : %.3f",
                    sensorData?.magnetX ?: 0f
                )
            )

            Text(
                text = String.format(
                    "Y : %.3f",
                    sensorData?.magnetY ?: 0f
                )
            )

            Text(
                text = String.format(
                    "Z : %.3f",
                    sensorData?.magnetZ ?: 0f
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // START RECORDING
        Button(
            onClick = {
                onStartRecording()
                isRecording = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isRecording
        ) {
            Text("START RECORDING")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // STOP RECORDING
        OutlinedButton(
            onClick = {
                onStopRecording()
                isRecording = false
                seconds = 0
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isRecording
        ) {
            Text("STOP RECORDING")
        }

        Spacer(modifier = Modifier.height(20.dp))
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

            Spacer(modifier = Modifier.height(8.dp))

            content()
        }
    }
}