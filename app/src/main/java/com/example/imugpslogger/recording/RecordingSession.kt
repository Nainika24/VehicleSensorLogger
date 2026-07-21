package com.example.imugpslogger.recording

import com.example.imugpslogger.storage.CSVWriter

/**
 * Represents a single recording session.
 *
 * A session owns the CSV writer used to store sensor data
 * and records when the session started.
 */
data class RecordingSession(

    /**
     * Time (milliseconds since epoch) when recording started.
     */
    val startTimeMillis: Long = System.currentTimeMillis(),

    /**
     * Writer responsible for persisting sensor data.
     */
    val writer: CSVWriter
)