package com.example.imugpslogger.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun MainScreen(
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit
) {

    var isRecording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }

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

    val timerText = String.format("%02d:%02d:%02d", hours, minutes, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "IMU GPS Logger",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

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

        InfoCard(title = "Location") {
            Text("Latitude : 0.000000")
            Spacer(modifier = Modifier.height(4.dp))
            Text("Longitude : 0.000000")
        }

        Spacer(modifier = Modifier.height(16.dp))

        InfoCard(title = "Accelerometer") {
            Text("X : 0.0")
            Text("Y : 0.0")
            Text("Z : 0.0")
        }

        Spacer(modifier = Modifier.height(16.dp))

        InfoCard(title = "Gyroscope") {
            Text("X : 0.0")
            Text("Y : 0.0")
            Text("Z : 0.0")
        }

        Spacer(modifier = Modifier.height(16.dp))

        InfoCard(title = "Magnetometer") {
            Text("X : 0.0")
            Text("Y : 0.0")
            Text("Z : 0.0")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onStartRecording()
                isRecording = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("START RECORDING")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                onStopRecording()
                isRecording = false
                seconds = 0
            },
            modifier = Modifier.fillMaxWidth()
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