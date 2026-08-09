package com.example.imugpslogger.recording

import android.content.Context
import com.example.imugpslogger.constants.SamplingConfig
import com.example.imugpslogger.gps.GPSManager
import com.example.imugpslogger.sensors.SensorHelper
import com.example.imugpslogger.storage.MediaStoreCSVWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.*
import kotlinx.coroutines.cancel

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

    /*
     * Previous GPS position.
     */
    private var previousLatitude: Double? = null
    private var previousLongitude: Double? = null

    /*
     * Total distance travelled in metres.
     */
    private var totalDistanceMeters = 0.0

    /*
     * Current kilometre segment.
     *
     * 0 = 0–1 km
     * 1 = 1–2 km
     * 2 = 2–3 km
     * etc.
     */
    private var currentKilometer = 0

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

        /*
         * Reset distance tracking for the new recording.
         */
        previousLatitude = null
        previousLongitude = null
        totalDistanceMeters = 0.0
        currentKilometer = 0

        val writer = MediaStoreCSVWriter(context)

        writer.open()

        session = RecordingSession(
            writer = writer
        )

        state = RecordingState.RECORDING

        recordingJob = scope.launch {

            while (isActive) {

                val currentSession = session
                    ?: throw IllegalStateException(
                        "No active recording session."
                    )

                val latitude = gpsManager.getLatitude()
                val longitude = gpsManager.getLongitude()

                /*
                 * Calculate distance from the previous GPS point.
                 */
                if (isValidLocation(latitude, longitude)) {

                    val previousLat = previousLatitude
                    val previousLon = previousLongitude

                    if (
                        previousLat != null &&
                        previousLon != null
                    ) {

                        val distance = calculateDistanceMeters(
                            previousLat,
                            previousLon,
                            latitude,
                            longitude
                        )

                        /*
                         * Ignore extremely large GPS jumps.
                         *
                         * This prevents a GPS glitch from suddenly
                         * adding several kilometres.
                         */
                        if (distance <= MAX_ACCEPTABLE_DISTANCE_METERS) {

                            totalDistanceMeters += distance

                            currentKilometer =
                                floor(
                                    totalDistanceMeters / METERS_PER_KILOMETER
                                ).toInt()
                        }
                    }

                    previousLatitude = latitude
                    previousLongitude = longitude
                }

                /*
                 * Create sensor data with the current kilometre.
                 */
                val sensorData = sensorHelper
                    .getCurrentSensorData(
                        latitude = latitude,
                        longitude = longitude
                    )
                    .copy(
                        kilometer = currentKilometer
                    )

                /*
                 * Write the data to the CSV.
                 */
                currentSession.writer.append(sensorData)

                delay(
                    SamplingConfig.SAMPLE_INTERVAL_MS
                )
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

        val currentSession = session
            ?: throw IllegalStateException(
                "No active recording session."
            )

        currentSession.writer.flush()
        currentSession.writer.close()

        session = null

        /*
         * Reset distance tracking.
         */
        previousLatitude = null
        previousLongitude = null
        totalDistanceMeters = 0.0
        currentKilometer = 0

        state = RecordingState.IDLE
    }

    /**
     * Releases all recording resources.
     */
    fun release() {

        if (state == RecordingState.RECORDING) {
            stop()
        }

        scope.cancel()
    }

    /**
     * Checks whether a GPS coordinate is valid.
     *
     * 0,0 is treated as "no GPS fix yet".
     */
    private fun isValidLocation(
        latitude: Double,
        longitude: Double
    ): Boolean {

        return !(
                latitude == 0.0 &&
                        longitude == 0.0
                )
    }

    /**
     * Calculates the distance between two GPS coordinates
     * using the Haversine formula.
     *
     * Result is returned in metres.
     */
    private fun calculateDistanceMeters(
        latitude1: Double,
        longitude1: Double,
        latitude2: Double,
        longitude2: Double
    ): Double {

        val earthRadiusMeters = 6_371_000.0

        val lat1Radians =
            Math.toRadians(latitude1)

        val lat2Radians =
            Math.toRadians(latitude2)

        val deltaLatitude =
            Math.toRadians(latitude2 - latitude1)

        val deltaLongitude =
            Math.toRadians(longitude2 - longitude1)

        val a =
            sin(deltaLatitude / 2).pow(2) +
                    cos(lat1Radians) *
                    cos(lat2Radians) *
                    sin(deltaLongitude / 2).pow(2)

        val c =
            2 * atan2(
                sqrt(a),
                sqrt(1 - a)
            )

        return earthRadiusMeters * c
    }

    companion object {

        /*
         * One kilometre in metres.
         */
        private const val METERS_PER_KILOMETER = 1000.0

        /*
         * Ignore GPS jumps larger than 100 metres
         * between consecutive samples.
         *
         * This protects the distance calculation from
         * obvious GPS glitches.
         */
        private const val MAX_ACCEPTABLE_DISTANCE_METERS = 100.0
    }
}