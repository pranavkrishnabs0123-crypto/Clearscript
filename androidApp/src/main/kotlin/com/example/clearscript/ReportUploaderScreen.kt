package com.example.clearscript

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ReportUploaderScreen(
    onReportExtracted: (String) -> Unit
) {
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var pastedReportText by remember {
        mutableStateOf("HbA1c 8.4%, Hemoglobin 10.8 g/dL. Diagnosis: Uncontrolled Type 2 DM & Hypertension. Rx: Tab Metformin 500mg BID.")
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedFileName = uri?.lastPathSegment ?: "Selected report"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Upload Prescription or Lab Report",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedButton(
            onClick = { filePicker.launch("*/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(selectedFileName ?: "Choose PDF / Image from Device")
        }

        OutlinedTextField(
            value = pastedReportText,
            onValueChange = { pastedReportText = it },
            label = { Text("Extracted / Pasted Report Text") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4
        )

        Button(
            onClick = { onReportExtracted(pastedReportText) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simplify Terms & Flag Labs")
        }
    }
}
