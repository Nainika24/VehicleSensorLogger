package com.example.imugpslogger.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.imugpslogger.data.SensorData
import com.example.imugpslogger.utils.TimestampUtil

class SensorHelper(context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val gyroscope =
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val magnetometer =
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    // Latest Accelerometer Values
    private var accelX = 0f
    private var accelY = 0f
    private var accelZ = 0f

    // Latest Gyroscope Values
    private var gyroX = 0f
    private var gyroY = 0f
    private var gyroZ = 0f

    // Latest Magnetometer Values
    private var magnetX = 0f
    private var magnetY = 0f
    private var magnetZ = 0f

    fun startListening() {

        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        gyroscope?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        magnetometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    fun getCurrentSensorData(
        latitude: Double,
        longitude: Double
    ): SensorData {

        return SensorData(
            timestamp = TimestampUtil.getCurrentTimestamp(),

            latitude = latitude,
            longitude = longitude,

            accelX = accelX,
            accelY = accelY,
            accelZ = accelZ,

            gyroX = gyroX,
            gyroY = gyroY,
            gyroZ = gyroZ,

            magnetX = magnetX,
            magnetY = magnetY,
            magnetZ = magnetZ,

            // Default value.
            // RecordingManager replaces this with the
            // calculated kilometre value while recording.
            kilometer = 0
        )
    }

    override fun onSensorChanged(event: SensorEvent?) {

        event ?: return

        when (event.sensor.type) {

            Sensor.TYPE_ACCELEROMETER -> {
                accelX = event.values[0]
                accelY = event.values[1]
                accelZ = event.values[2]
            }

            Sensor.TYPE_GYROSCOPE -> {
                gyroX = event.values[0]
                gyroY = event.values[1]
                gyroZ = event.values[2]
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                magnetX = event.values[0]
                magnetY = event.values[1]
                magnetZ = event.values[2]
            }
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // No action required.
    }
}