package com.example.imugpslogger.constants

import android.os.Environment

object StorageConstants {

    /** Folder inside Documents/ */
    const val DIRECTORY_NAME = "IMUGPSLogger"

    /** CSV filename prefix */
    const val FILE_PREFIX = "sensor_log_"

    /** CSV extension */
    const val FILE_EXTENSION = ".csv"

    /** MIME type */
    const val MIME_TYPE = "text/csv"

    /** Returns the MediaStore relative path */
    fun relativePath(): String =
        Environment.DIRECTORY_DOCUMENTS + "/$DIRECTORY_NAME"
}