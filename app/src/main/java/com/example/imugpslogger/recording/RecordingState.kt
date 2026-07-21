package com.example.imugpslogger.recording

/**
 * Represents the current state of a recording session.
 */
enum class RecordingState {

    /**
     * No recording is currently in progress.
     */
    IDLE,

    /**
     * Sensor data is actively being recorded.
     */
    RECORDING
}