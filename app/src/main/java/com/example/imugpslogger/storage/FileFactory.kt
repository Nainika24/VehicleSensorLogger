package com.example.imugpslogger.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.example.imugpslogger.constants.StorageConstants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileFactory {

    /**
     * Creates a new CSV file in Documents/IMUGPSLogger
     * and returns its Uri.
     */
    fun createCsvFile(context: Context): Uri {

        val timestamp = SimpleDateFormat(
            "yyyyMMdd_HHmmss",
            Locale.getDefault()
        ).format(Date())

        val fileName =
            StorageConstants.FILE_PREFIX +
                    timestamp +
                    StorageConstants.FILE_EXTENSION

        val values = ContentValues().apply {

            put(
                MediaStore.MediaColumns.DISPLAY_NAME,
                fileName
            )

            put(
                MediaStore.MediaColumns.MIME_TYPE,
                StorageConstants.MIME_TYPE
            )

            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                StorageConstants.relativePath()
            )
        }

        return requireNotNull(

            context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                values
            )

        ) { "Failed to create CSV file." }
    }
}