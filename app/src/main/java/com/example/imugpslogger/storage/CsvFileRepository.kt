package com.example.imugpslogger.storage

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import com.example.imugpslogger.constants.StorageConstants

data class CsvFile(
    val name: String,
    val uri: Uri,
    val dateModified: Long
)

class CsvFileRepository(
    private val context: Context
) {

    fun getCsvFiles(): List<CsvFile> {

        val files = mutableListOf<CsvFile>()

        val collection =
            MediaStore.Files.getContentUri("external")

        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATE_MODIFIED
        )

        context.contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
        )?.use { cursor: Cursor ->

            val idColumn =
                cursor.getColumnIndexOrThrow(
                    MediaStore.Files.FileColumns._ID
                )

            val nameColumn =
                cursor.getColumnIndexOrThrow(
                    MediaStore.Files.FileColumns.DISPLAY_NAME
                )

            val dateColumn =
                cursor.getColumnIndexOrThrow(
                    MediaStore.Files.FileColumns.DATE_MODIFIED
                )

            while (cursor.moveToNext()) {

                val name =
                    cursor.getString(nameColumn)

                /*
                 * Only look for CSV files created by
                 * this application.
                 */
                val isOurCsv =
                    name.startsWith(
                        StorageConstants.FILE_PREFIX
                    ) &&
                            name.endsWith(
                                StorageConstants.FILE_EXTENSION
                            )

                if (isOurCsv) {

                    val id =
                        cursor.getLong(idColumn)

                    val dateModified =
                        cursor.getLong(dateColumn)

                    val uri =
                        Uri.withAppendedPath(
                            collection,
                            id.toString()
                        )

                    files.add(
                        CsvFile(
                            name = name,
                            uri = uri,
                            dateModified = dateModified
                        )
                    )
                }
            }
        }

        return files
    }
}