package com.example.imugpslogger

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.imugpslogger.recording.RecordingService
import com.example.imugpslogger.ui.theme.IMUGPSDataLoggerTheme

class CameraActivity : ComponentActivity() {

    companion object {

        const val EXTRA_AUTO_START =
            "AUTO_START_RECORDING"
    }

    private var videoCapture: VideoCapture<Recorder>? = null

    private var recording: Recording? = null

    private var isRecording by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*
         * MainActivity sends this when the user chooses:
         *
         * YES, CAMERA
         */
        val autoStartRecording =
            intent.getBooleanExtra(
                EXTRA_AUTO_START,
                false
            )

        setContent {

            IMUGPSDataLoggerTheme {

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {

                    /*
                     * Camera preview.
                     */
                    AndroidView(

                        factory = { context ->

                            PreviewView(context).also { previewView ->

                                startCamera(
                                    previewView,
                                    autoStartRecording
                                )
                            }
                        },

                        modifier = Modifier.fillMaxSize()
                    )

                    /*
                     * Camera controls.
                     */
                    Column(
                        modifier = Modifier
                            .align(
                                Alignment.BottomCenter
                            )
                            .fillMaxWidth()
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = if (isRecording) {
                                "Recording video..."
                            } else {
                                "Camera ready"
                            },

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurface
                        )

                        /*
                         * START / STOP VIDEO
                         */
                        Button(
                            onClick = {

                                if (isRecording) {

                                    stopAllRecording()

                                } else {

                                    startVideo()
                                }
                            },

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = if (isRecording) {
                                    "STOP RECORDING"
                                } else {
                                    "START VIDEO"
                                }
                            )
                        }

                        /*
                         * Close camera.
                         */
                        Button(
                            onClick = {

                                if (isRecording) {

                                    stopAllRecording()

                                } else {

                                    finish()
                                }
                            },

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Text("CLOSE CAMERA")
                        }
                    }
                }
            }
        }
    }

    private fun startCamera(
        previewView: PreviewView,
        autoStartRecording: Boolean
    ) {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            try {

                val cameraProvider =
                    cameraProviderFuture.get()

                /*
                 * Camera preview.
                 */
                val preview =
                    Preview.Builder()
                        .build()

                preview.surfaceProvider =
                    previewView.surfaceProvider

                /*
                 * Video recorder.
                 */
                val recorder =
                    Recorder.Builder()
                        .setQualitySelector(
                            QualitySelector.from(
                                Quality.HIGHEST
                            )
                        )
                        .build()

                videoCapture =
                    VideoCapture.withOutput(
                        recorder
                    )

                /*
                 * Remove previous camera bindings.
                 */
                cameraProvider.unbindAll()

                /*
                 * Bind preview + video capture
                 * to this Activity.
                 */
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    videoCapture
                )

                /*
                 * If the user selected:
                 *
                 * YES, CAMERA
                 *
                 * automatically start the video.
                 */
                if (autoStartRecording) {

                    startVideo()
                }

            } catch (exception: Exception) {

                Toast.makeText(
                    this,
                    "Unable to open camera: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun startVideo() {

        /*
         * Don't start another recording
         * if one is already running.
         */
        if (recording != null) {
            return
        }

        val videoCapture =
            videoCapture ?: return

        val timestamp =
            System.currentTimeMillis()

        val fileName =
            "camera_$timestamp.mp4"

        val contentValues =
            ContentValues().apply {

                put(
                    MediaStore.Video.Media.DISPLAY_NAME,
                    fileName
                )

                put(
                    MediaStore.Video.Media.MIME_TYPE,
                    "video/mp4"
                )

                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "Movies/IMUGPSLogger"
                )
            }

        val mediaStoreOutput =
            MediaStoreOutputOptions.Builder(
                contentResolver,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            )
                .setContentValues(
                    contentValues
                )
                .build()

        recording =
            videoCapture.output
                .prepareRecording(
                    this,
                    mediaStoreOutput
                )
                .start(
                    ContextCompat.getMainExecutor(this)
                ) { event ->

                    when (event) {

                        /*
                         * Camera recording has started.
                         */
                        is VideoRecordEvent.Start -> {

                            isRecording = true
                        }

                        /*
                         * Camera recording has finished.
                         */
                        is VideoRecordEvent.Finalize -> {

                            isRecording = false

                            recording = null

                            if (event.hasError()) {

                                Toast.makeText(
                                    this,
                                    "Video recording failed",
                                    Toast.LENGTH_LONG
                                ).show()

                            } else {

                                Toast.makeText(
                                    this,
                                    "Video saved",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
    }

    /*
     * Stops BOTH:
     *
     * 1. Camera video
     * 2. GPS + IMU CSV
     */
    private fun stopAllRecording() {

        /*
         * Stop camera video.
         */
        recording?.stop()

        recording = null

        isRecording = false

        /*
         * Stop GPS + IMU recording service.
         */
        val intent = Intent(
            this,
            RecordingService::class.java
        ).apply {

            action =
                RecordingService.ACTION_STOP
        }

        startService(intent)

        /*
         * Return to the main screen.
         */
        finish()
    }

    override fun onDestroy() {

        /*
         * If the Activity is destroyed while recording,
         * make sure the video is stopped.
         */
        recording?.stop()

        recording = null

        isRecording = false

        super.onDestroy()
    }
}