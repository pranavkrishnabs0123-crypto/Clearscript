package com.example.clearscript

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PatientEditorSection(
    patient: PatientSummary,
    onSavePatient: (PatientSummary) -> Unit
) {
    var name by remember(patient) { mutableStateOf(patient.name) }
    var ageText by remember(patient) { mutableStateOf(patient.age.toString()) }
    var bloodGroup by remember(patient) { mutableStateOf(patient.bloodGroup) }
    var allergies by remember(patient) { mutableStateOf(patient.allergies) }
    var medications by remember(patient) { mutableStateOf(patient.medications) }
    var sos by remember(patient) { mutableStateOf(patient.emergencyContact) }
    var savedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Edit Patient Health Card Details",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; savedBanner = false },
            label = { Text("Patient Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it.filter(Char::isDigit); savedBanner = false },
                label = { Text("Age") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = bloodGroup,
                onValueChange = { bloodGroup = it; savedBanner = false },
                label = { Text("Blood Group") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = allergies,
            onValueChange = { allergies = it; savedBanner = false },
            label = { Text("Allergies (Critical Alert)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = medications,
            onValueChange = { medications = it; savedBanner = false },
            label = { Text("Active Medications") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = sos,
            onValueChange = { sos = it; savedBanner = false },
            label = { Text("Emergency Contact") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val parsedAge = ageText.toIntOrNull()?.coerceIn(1, 120) ?: patient.age
                onSavePatient(
                    patient.copy(
                        name = name.trim().ifEmpty { patient.name },
                        age = parsedAge,
                        bloodGroup = bloodGroup.trim().ifEmpty { patient.bloodGroup },
                        allergies = allergies.trim().ifEmpty { "None" },
                        medications = medications.trim().ifEmpty { "None" },
                        emergencyContact = sos.trim().ifEmpty { patient.emergencyContact }
                    )
                )
                savedBanner = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update QR Card & Doctor Brief")
        }

        if (savedBanner) {
            Text(
                "Updated! Switch to QR Card or Doctor Brief to see live changes.",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}