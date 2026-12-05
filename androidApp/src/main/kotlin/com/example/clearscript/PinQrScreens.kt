package com.example.clearscript

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun PinProtectedQrCard(patient: PatientSummary) {
    var pinEnabled by remember { mutableStateOf(true) }
    var pin by remember { mutableStateOf("1234") }

    val basePayload = remember(patient) { patient.encodeQrPayload() }
    val qrString by remember(basePayload, pinEnabled, pin) {
        mutableStateOf(
            if (pinEnabled && pin.length in 4..8 && pin.all { it.isDigit() }) {
                PinQrCodec.encryptWithPin(basePayload, pin)
            } else {
                basePayload
            }
        )
    }
    val qrBitmap = remember(qrString) { buildQrBitmap(qrString, size = 600) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Require PIN for Doctor Scan", fontWeight = FontWeight.Bold)
            Switch(checked = pinEnabled, onCheckedChange = { pinEnabled = it })
        }

        if (pinEnabled) {
            OutlinedTextField(
                value = pin,
                onValueChange = { next ->
                    if (next.length <= 8 && next.all { it.isDigit() }) pin = next
                },
                label = { Text("4–8 Digit Doctor Unlock PIN") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Tell PIN to doctor when they scan: $pin",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${patient.name} • ${patient.age}y • Blood ${patient.bloodGroup}",
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "PIN Protected Health QR",
                        modifier = Modifier.size(200.dp)
                    )
                }
                Text(
                    if (pinEnabled) "PIN Locked (CSP1)" else "Unlocked QR (CS1)",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun DoctorPinUnlockView(
    scannedQr: String,
    onScannedQrChange: (String) -> Unit
) {
    var doctorPin by remember { mutableStateOf("1234") }
    val decryptResult = remember(scannedQr, doctorPin) {
        PinQrCodec.decryptWithPin(scannedQr, doctorPin)
    }
    val brief = remember(decryptResult) {
        decryptResult.getOrNull()?.let { decodeQrPayload(it) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Doctor QR Unlock & 10s Brief",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OutlinedTextField(
                value = doctorPin,
                onValueChange = { next ->
                    if (next.length <= 8 && next.all { it.isDigit() }) doctorPin = next
                },
                label = { Text("Enter Patient PIN") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (brief != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "CRITICAL ALERTS",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB71C1C)
                        )
                        Text("Allergies: ${brief.allergies}", fontWeight = FontWeight.SemiBold)
                        Text("Abnormal Labs: ${brief.flags}", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Patient: ${brief.header}", fontWeight = FontWeight.Bold)
                        Text("Conditions: ${brief.conditions}")
                        Text("Medications: ${brief.medications}")
                        Text("Emergency Contact: ${brief.sos}")
                    }
                }
            }
        } else {
            item {
                Text(
                    decryptResult.exceptionOrNull()?.message ?: "Enter valid PIN to view summary",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        item {
            OutlinedTextField(
                value = scannedQr,
                onValueChange = onScannedQrChange,
                label = { Text("Scanned QR Payload") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }
    }
}