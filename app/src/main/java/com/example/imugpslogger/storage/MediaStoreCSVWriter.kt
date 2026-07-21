package com.example.imugpslogger.storage

import android.content.Context
import com.example.imugpslogger.data.SensorData
import java.io.BufferedWriter
import java.io.OutputStreamWriter

class MediaStoreCSVWriter(
    private val context: Context
) : CSVWriter {

    private var writer: BufferedWriter? = null

    override fun open() {

        val uri = FileFactory.createCsvFile(context)

        val outputStream = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Unable to open output stream.")

        writer = BufferedWriter(
            OutputStreamWriter(outputStream)
        )

        writer!!.apply {
            write(CSVHeader.header())
            newLine()
            flush()
        }
    }

    override fun append(sensorData: SensorData) {

        val writer = writer
            ?: throw IllegalStateException("Writer is not open.")

        writer.write(CSVFormatter.format(sensorData))
        writer.newLine()
    }

    override fun flush() {

        val writer = writer
            ?: throw IllegalStateException("Writer is not open.")

        writer.flush()
    }

    override fun close() {

        val writer = writer
            ?: throw IllegalStateException("Writer is not open.")

        writer.flush()
        writer.close()

        this.writer = null
    }
}