package com.example.clearscript

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PatientMedicalHistoryScreen(
    patient: PatientSummary,
    onSaveMedicalHistory: (PatientSummary) -> Unit
) {
    var history by remember(patient) { mutableStateOf(patient.medicalHistory) }
    var savedBanner by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Patient Medical History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Log past diagnoses, surgeries, chronic conditions, and family medical history.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = history,
                        onValueChange = { history = it; savedBanner = false },
                        label = { Text("Comprehensive Medical History") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 6
                    )

                    Button(
                        onClick = {
                            onSaveMedicalHistory(patient.copy(medicalHistory = history))
                            savedBanner = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.History, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save & Encode in QR Health Card")
                    }

                    if (savedBanner) {
                        Text(
                            "Medical history updated and secured in offline QR card!",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
