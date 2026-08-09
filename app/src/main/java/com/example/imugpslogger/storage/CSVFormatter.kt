package com.example.imugpslogger.storage

import com.example.imugpslogger.data.SensorData

/**
 * Converts SensorData objects into CSV rows.
 *
 * The order of values returned here MUST always match
 * the header defined in CSVHeader.
 */
object CSVFormatter {

    /**
     * Converts one SensorData object into a CSV row.
     */
    fun format(sensorData: SensorData): String {

        return listOf(
            sensorData.timestamp,

            sensorData.latitude,
            sensorData.longitude,

            sensorData.accelX,
            sensorData.accelY,
            sensorData.accelZ,

            sensorData.gyroX,
            sensorData.gyroY,
            sensorData.gyroZ,

            sensorData.magnetX,
            sensorData.magnetY,
            sensorData.magnetZ,

            sensorData.kilometer

        ).joinToString(",")
    }
}