package com.example.imugpslogger.recording

import android.content.Context
import com.example.imugpslogger.constants.SamplingConfig
import com.example.imugpslogger.gps.GPSManager
import com.example.imugpslogger.sensors.SensorHelper
import com.example.imugpslogger.storage.MediaStoreCSVWriter
import kotlinx.coroutines.*

class RecordingManager(
    private val context: Context,
    private val sensorHelper: SensorHelper,
    private val gpsManager: GPSManager
) {

    private var state = RecordingState.IDLE

    private var session: RecordingSession? = null

    private val scope = CoroutineScope(
        Dispatchers.IO + SupervisorJob()
    )

    private var recordingJob: Job? = null

    /**
     * Returns the current recording state.
     */
    fun getState(): RecordingState = state

    /**
     * Starts a new recording session.
     */
    fun start() {

        if (state == RecordingState.RECORDING) {
            throw IllegalStateException(
                "Recording is already in progress."
            )
        }

        val writer = MediaStoreCSVWriter(context)

        writer.open()

        session = RecordingSession(
            writer = writer
        )

        state = RecordingState.RECORDING

        recordingJob = scope.launch {

            while (isActive) {

                val session = session
                    ?: throw IllegalStateException(
                        "No active recording session."
                    )

                val sensorData = sensorHelper.getCurrentSensorData(
                    gpsManager.getLatitude(),
                    gpsManager.getLongitude()
                )

                session.writer.append(sensorData)

                delay(SamplingConfig.SAMPLE_INTERVAL_MS)
            }
        }
    }

    /**
     * Stops the current recording session.
     */
    fun stop() {

        if (state == RecordingState.IDLE) {
            throw IllegalStateException(
                "No recording is currently in progress."
            )
        }

        recordingJob?.cancel()
        recordingJob = null

        val session = session
            ?: throw IllegalStateException(
                "No active recording session."
            )

        session.writer.flush()
        session.writer.close()

        this.session = null

        state = RecordingState.IDLE
    }

    /**
     * Releases all recording resources.
     * Call from Activity.onDestroy().
     */
    fun release() {

        if (state == RecordingState.RECORDING) {
            stop()
        }

        scope.cancel()
    }
}