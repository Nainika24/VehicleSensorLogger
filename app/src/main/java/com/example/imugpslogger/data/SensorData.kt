package com.example.imugpslogger.data

data class SensorData(

    // Timestamp
    val timestamp: String,

    // GPS
    val latitude: Double,
    val longitude: Double,

    // Accelerometer
    val accelX: Float,
    val accelY: Float,
    val accelZ: Float,

    // Gyroscope
    val gyroX: Float,
    val gyroY: Float,
    val gyroZ: Float,

    // Magnetometer
    val magnetX: Float,
    val magnetY: Float,
    val magnetZ: Float,

    // Kilometer segment
    val kilometer: Int
)