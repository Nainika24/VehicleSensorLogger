package com.example.imugpslogger.storage

import com.example.imugpslogger.data.SensorData

/**
 * Defines the contract for writing SensorData to storage.
 *
 * Implementations may write to:
 * - CSV files
 * - JSON files
 * - Databases
 * - Cloud storage
 *
 * RecordingManager depends only on this interface.
 */
interface CSVWriter {

    /**
     * Opens a new recording session.
     */
    fun open()

    /**
     * Appends one sensor sample.
     */
    fun append(sensorData: SensorData)

    /**
     * Flushes pending data.
     */
    fun flush()

    /**
     * Closes the recording session.
     */
    fun close()
}