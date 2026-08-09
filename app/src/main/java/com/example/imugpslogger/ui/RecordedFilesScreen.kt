package com.example.imugpslogger.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.imugpslogger.storage.CsvFile
import com.example.imugpslogger.storage.CsvFileRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordedFilesScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val repository = remember {
        CsvFileRepository(context)
    }

    var files by remember {
        mutableStateOf<List<CsvFile>>(emptyList())
    }

    var selectedFile by remember {
        mutableStateOf<CsvFile?>(null)
    }

    fun loadFiles() {
        files = repository.getCsvFiles()
    }

    LaunchedEffect(Unit) {
        loadFiles()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Button(
            onClick = onBack
        ) {
            Text("BACK")
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "Recorded Files",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            onClick = {
                loadFiles()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("REFRESH FILES")
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        if (files.isEmpty()) {

            Text(
                text = "No recordings found."
            )

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                items(files) { file ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedFile = file
                            }
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {

                            Column {

                                Text(
                                    text = file.name,
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleMedium
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        formatDate(
                                            file.dateModified
                                        ),
                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /*
     * File action dialog.
     */
    selectedFile?.let { file ->

        AlertDialog(

            onDismissRequest = {
                selectedFile = null
            },

            title = {
                Text("CSV File")
            },

            text = {
                Text(file.name)
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        openCsvFile(
                            context = context,
                            file = file
                        )

                        selectedFile = null
                    }
                ) {
                    Text("OPEN")
                }
            },

            dismissButton = {

                Row {

                    TextButton(
                        onClick = {

                            shareCsvFile(
                                context = context,
                                file = file
                            )

                            selectedFile = null
                        }
                    ) {
                        Text("SHARE")
                    }

                    TextButton(
                        onClick = {
                            selectedFile = null
                        }
                    ) {
                        Text("CANCEL")
                    }
                }
            }
        )
    }
}

private fun openCsvFile(
    context: Context,
    file: CsvFile
) {

    val intent = Intent(
        Intent.ACTION_VIEW
    ).apply {

        setDataAndType(
            file.uri,
            "text/csv"
        )

        addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    try {

        context.startActivity(intent)

    } catch (_: ActivityNotFoundException) {

        Toast.makeText(
            context,
            "No app available to open CSV files.",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun shareCsvFile(
    context: Context,
    file: CsvFile
) {

    val intent = Intent(
        Intent.ACTION_SEND
    ).apply {

        type = "text/csv"

        putExtra(
            Intent.EXTRA_STREAM,
            file.uri
        )

        addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    val chooser = Intent.createChooser(
        intent,
        "Share CSV file"
    )

    context.startActivity(chooser)
}

private fun formatDate(
    timestampSeconds: Long
): String {

    val date =
        Date(timestampSeconds * 1000)

    return SimpleDateFormat(
        "dd MMM yyyy, HH:mm",
        Locale.getDefault()
    ).format(date)
}