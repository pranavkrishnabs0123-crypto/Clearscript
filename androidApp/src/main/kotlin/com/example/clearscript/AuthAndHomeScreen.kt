package com.example.clearscript

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

enum class UserRole(val label: String) {
    PATIENT("Patient"),
    DOCTOR("Doctor")
}

@Suppress("DEPRECATION")
@Composable
fun AuthScreen(
    onAuthenticated: (role: UserRole, userName: String) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(UserRole.PATIENT) }
    var fullName by remember { mutableStateOf("") }
    var contactOrEmail by remember { mutableStateOf("ramesh.k@example.com") }
    var password by remember { mutableStateOf("123456") }
    var errorText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "ClearScript",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isSignUp) "Create your offline health profile" else "Sign in to access your health card",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF475569)
            )
        }

        item {
            Text("Continue As", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                UserRole.entries.forEach { role ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = { selectedRole = role },
                        label = { Text(role.label) }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isSignUp) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; errorText = null },
                            label = {
                                Text(if (selectedRole == UserRole.DOCTOR) "Doctor Full Name (e.g. Dr. Ananya Rao)" else "Patient Full Name")
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = contactOrEmail,
                        onValueChange = { contactOrEmail = it; errorText = null },
                        label = { Text("Phone or Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorText = null },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorText?.let { msg ->
                        Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            if (contactOrEmail.isBlank() || password.length < 4) {
                                errorText = "Enter a valid phone/email and at least 4-character password."
                            } else {
                                val displayName = if (fullName.isBlank()) {
                                    if (selectedRole == UserRole.DOCTOR) "Dr. Clinician" else "Patient"
                                } else {
                                    fullName.trim()
                                }
                                onAuthenticated(selectedRole, displayName)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isSignUp) "Create Account" else "Log In")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSignUp) "Already have an account? " else "New to ClearScript? ",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (isSignUp) "Log In" else "Sign Up",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        isSignUp = !isSignUp
                        errorText = null
                    }
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Your health summary stays on your device and is shared only when a doctor scans your QR card with your PIN.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeDashboardScreen(
    userRole: UserRole,
    userName: String,
    patient: PatientSummary,
    onOpenTermsTab: () -> Unit,
    onOpenQrTab: () -> Unit,
    onOpenDoctorTab: () -> Unit,
    onOpenEditTab: () -> Unit,
    onOpenLockScreenQr: () -> Unit,
    onLogout: () -> Unit
) {
    val abnormalCount = remember(patient.labs) { patient.labs.count { it.isAbnormal } }
    var medsTaken by remember { mutableStateOf(false) }
    var bpChecked by remember { mutableStateOf(false) }
    var waterLogged by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Welcome, $userName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${userRole.label} Mode • 100% Offline Ready",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569)
                    )
                }
                TextButton(onClick = onLogout) {
                    Text("Sign Out")
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${patient.name} • ${patient.age} yrs",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                "Blood ${patient.bloodGroup}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text("Phone: ${patient.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                    Text("Gmail: ${patient.email}", style = MaterialTheme.typography.bodySmall)
                    Text("Allergies: ${patient.allergies}", fontWeight = FontWeight.SemiBold, color = Color(0xFFB71C1C))
                    Text("Active Meds: ${patient.medications}", style = MaterialTheme.typography.bodySmall)
                    Text("Emergency SOS: ${patient.emergencyContact}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Interactive Daily Health Checklist", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("• Take morning/evening medications (BID)")
                        Checkbox(checked = medsTaken, onCheckedChange = { medsTaken = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("• Check & record home blood pressure")
                        Checkbox(checked = bpChecked, onCheckedChange = { bpChecked = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("• Stay hydrated (Log 2L water)")
                        Checkbox(checked = waterLogged, onCheckedChange = { waterLogged = it })
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (abnormalCount > 0) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (abnormalCount > 0) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (abnormalCount > 0) Color(0xFFB71C1C) else Color(0xFF1B5E20)
                    )
                    Text(
                        text = if (abnormalCount > 0) {
                            "$abnormalCount abnormal lab result(s) flagged for quick doctor review."
                        } else {
                            "All tracked lab results are within normal range."
                        },
                        fontWeight = FontWeight.SemiBold,
                        color = if (abnormalCount > 0) Color(0xFFB71C1C) else Color(0xFF1B5E20),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "Simple Terms",
                    subtitle = "Plain words + voice",
                    icon = Icons.Default.Translate,
                    onClick = onOpenTermsTab,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "PIN QR Card",
                    subtitle = "Offline health pass",
                    icon = Icons.Default.QrCode2,
                    onClick = onOpenQrTab,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "Doctor Brief",
                    subtitle = "10s scan & unlock",
                    icon = Icons.Default.MedicalServices,
                    onClick = onOpenDoctorTab,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Edit Profile",
                    subtitle = "Allergies & meds",
                    icon = Icons.Default.Edit,
                    onClick = onOpenEditTab,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenLockScreenQr,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open Lock-Screen Emergency QR View")
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
        }
    }
}