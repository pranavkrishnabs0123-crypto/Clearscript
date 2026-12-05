package com.example.clearscript

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ClinicVisit(
    val id: String,
    val dateLabel: String,
    val clinicOrDoctor: String,
    val reason: String,
    val takeaway: String
)

object VisitSeed {
    val defaultVisits = listOf(
        ClinicVisit(
            id = "V-01",
            dateLabel = "18 Nov 2026",
            clinicOrDoctor = "Dr. Ananya Rao • General Medicine",
            reason = "Follow-up on HbA1c & BP",
            takeaway = "Keep Metformin 500mg BID after meals; monitor morning BP."
        ),
        ClinicVisit(
            id = "V-02",
            dateLabel = "02 Oct 2026",
            clinicOrDoctor = "City Diagnostic & Clinic",
            reason = "Routine blood panel & fatigue check",
            takeaway = "Mild hemoglobin dip noted; add iron-rich meals and recheck."
        )
    )
}

@Composable
fun RecentVisitsCard(
    visits: List<ClinicVisit>,
    onAddVisit: (ClinicVisit) -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }
    var dateText by remember { mutableStateOf("05 Dec 2026") }
    var doctorText by remember { mutableStateOf("") }
    var reasonText by remember { mutableStateOf("") }
    var takeawayText by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Recent Visits",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { showAddForm = !showAddForm }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(if (showAddForm) "Cancel" else "Add Visit")
            }
        }

        if (showAddForm) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("Visit Date (e.g. 05 Dec 2026)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = doctorText,
                        onValueChange = { doctorText = it },
                        label = { Text("Doctor or Clinic Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reasonText,
                        onValueChange = { reasonText = it },
                        label = { Text("Chief Reason for Visit") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = takeawayText,
                        onValueChange = { takeawayText = it },
                        label = { Text("Key Doctor Takeaway / Instruction") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (doctorText.isNotBlank() && reasonText.isNotBlank()) {
                                onAddVisit(
                                    ClinicVisit(
                                        id = "V-${visits.size + 1}",
                                        dateLabel = dateText.trim().ifEmpty { "05 Dec 2026" },
                                        clinicOrDoctor = doctorText.trim(),
                                        reason = reasonText.trim(),
                                        takeaway = takeawayText.trim().ifEmpty { "Follow-up scheduled." }
                                    )
                                )
                                doctorText = ""
                                reasonText = ""
                                takeawayText = ""
                                showAddForm = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Visit to History")
                    }
                }
            }
        }

        visits.forEach { visit ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${visit.dateLabel} • ${visit.reason}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            visit.clinicOrDoctor,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )
                        Text(
                            visit.takeaway,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            }
        }
    }
}