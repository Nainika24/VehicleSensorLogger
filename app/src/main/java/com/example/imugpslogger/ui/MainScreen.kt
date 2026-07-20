package com.example.imugpslogger.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen() {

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

        // Status
        InfoCard(title = "Status") {

            Text("🟢 Not Recording")

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Recording Time",
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "00:00:00",
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Location
        InfoCard(title = "Location") {

            Text("Latitude : 0.000000")

            Spacer(modifier = Modifier.height(4.dp))

            Text("Longitude : 0.000000")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Accelerometer
        InfoCard(title = "Accelerometer") {

            Text("X : 0.0")

            Text("Y : 0.0")

            Text("Z : 0.0")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gyroscope
        InfoCard(title = "Gyroscope") {

            Text("X : 0.0")

            Text("Y : 0.0")

            Text("Z : 0.0")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Magnetometer
        InfoCard(title = "Magnetometer") {

            Text("X : 0.0")

            Text("Y : 0.0")

            Text("Z : 0.0")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("START RECORDING")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { },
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