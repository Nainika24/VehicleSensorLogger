package com.example.imugpslogger.storage

object CSVHeader {

    /**
     * Ordered list of CSV column names.
     *
     * The order here MUST match the order produced by
     * CSVFormatter.format(sensorData).
     */
    private val columns = listOf(
        "Timestamp",
        "Latitude",
        "Longitude",
        "AccelX",
        "AccelY",
        "AccelZ",
        "GyroX",
        "GyroY",
        "GyroZ",
        "MagnetX",
        "MagnetY",
        "MagnetZ"
    )

    /**
     * Returns the CSV header row.
     */
    fun header(): String =
        columns.joinToString(",")
}