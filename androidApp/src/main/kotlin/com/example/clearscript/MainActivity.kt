package com.example.clearscript

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF0B57D0),
                    primaryContainer = Color(0xFFD3E3FD)
                )
            ) {
                ClearScriptFullApp(
                    onSetLanguage = { lang -> applyVoiceLanguage(tts, lang) },
                    onSpeak = { message ->
                        if (ttsReady) {
                            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "clearscript_tts")
                        }
                    }
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("en", "IN")
            ttsReady = true
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClearScriptFullApp(
    onSetLanguage: (VoiceLanguage) -> String,
    onSpeak: (String) -> Unit
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var isLoggedIn by remember { mutableStateOf(false) }
    var userRole by remember { mutableStateOf(UserRole.PATIENT) }
    var userName by remember { mutableStateOf("Patient") }

    // 0: Home, 1: Terms, 2: QR Card, 3: Doctor, 4: Edit, 5: Uploader
    var activeScreen by remember { mutableIntStateOf(0) }
    var patient by remember { mutableStateOf(ClearScriptSeed.defaultPatient) }
    var scannedPayload by remember { mutableStateOf(ClearScriptSeed.defaultPatient.encodeQrPayload()) }
    var visits by remember { mutableStateOf(VisitSeed.defaultVisits) }
    var selectedLanguage by remember { mutableStateOf(VoiceLanguage.ENGLISH) }
    var voiceStatus by remember { mutableStateOf("English voice ready") }

    if (!isLoggedIn) {
        AuthScreen(
            onAuthenticated = { role, name ->
                userRole = role
                userName = name
                isLoggedIn = true
                activeScreen = 0
            }
        )
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clickable {
                            activeScreen = 6
                            scope.launch { drawerState.close() }
                        },
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile Photo",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = patient.name.ifEmpty { userName },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${userRole.label} • Blood ${patient.bloodGroup}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("My Profile") },
                    selected = activeScreen == 6,
                    onClick = {
                        activeScreen = 6
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    label = { Text("Edit Profile & Meds") },
                    selected = activeScreen == 4,
                    onClick = {
                        activeScreen = 4
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Patient Medical History") },
                    selected = activeScreen == 5,
                    onClick = {
                        activeScreen = 5
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.LockOpen, contentDescription = null) },
                    label = { Text("Lock-Screen Emergency QR") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        context.startActivity(Intent(context, EmergencyQrActivity::class.java))
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Share, contentDescription = null) },
                    label = { Text("Share Wallet Card") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        WalletCardExporter.shareWalletCard(context, patient, patient.encodeQrPayload())
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(Modifier.weight(1f))
                HorizontalDivider()

                NavigationDrawerItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    label = { Text("Sign Out") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        isLoggedIn = false
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Menu")
                        }
                    },
                    title = {
                        Column {
                            Text("ClearScript", fontWeight = FontWeight.Bold)
                            Text(
                                "Plain Terms • PIN QR Card • 10s Doctor Brief",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = activeScreen == 0,
                        onClick = { activeScreen = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = activeScreen == 1,
                        onClick = { activeScreen = 1 },
                        icon = { Icon(Icons.Default.Translate, contentDescription = null) },
                        label = { Text("Terms") }
                    )
                    NavigationBarItem(
                        selected = activeScreen == 2,
                        onClick = { activeScreen = 2 },
                        icon = { Icon(Icons.Default.QrCode2, contentDescription = null) },
                        label = { Text("QR Card") }
                    )
                    NavigationBarItem(
                        selected = activeScreen == 3,
                        onClick = { activeScreen = 3 },
                        icon = { Icon(Icons.Default.MedicalServices, contentDescription = null) },
                        label = { Text("Doctor") }
                    )
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                when (activeScreen) {
                    0 -> HomeDashboardScreen(
                        userRole = userRole,
                        userName = userName,
                        patient = patient,
                        onOpenTermsTab = { activeScreen = 1 },
                        onOpenQrTab = { activeScreen = 2 },
                        onOpenDoctorTab = { activeScreen = 3 },
                        onOpenEditTab = { activeScreen = 4 },
                        onOpenLockScreenQr = {
                            context.startActivity(Intent(context, EmergencyQrActivity::class.java))
                        },
                        onLogout = { isLoggedIn = false }
                    )
                    1 -> TermsAndLabsTab(
                        patient = patient,
                        selectedLanguage = selectedLanguage,
                        voiceStatus = voiceStatus,
                        onSelectLanguage = { lang ->
                            selectedLanguage = lang
                            voiceStatus = onSetLanguage(lang)
                        },
                        onNoteChange = { updated -> patient = patient.copy(noteText = updated) },
                        onSpeak = onSpeak,
                        visits = visits,
                        onAddVisit = { newVisit -> visits = visits + newVisit }
                    )
                    2 -> QrCardWithExtrasTab(patient = patient)
                    3 -> DoctorPinUnlockView(
                        scannedQr = scannedPayload,
                        onScannedQrChange = { scannedPayload = it }
                    )
                    4 -> PatientEditorSection(
                        patient = patient,
                        onSavePatient = { updated ->
                            patient = updated
                            scannedPayload = updated.encodeQrPayload()
                            activeScreen = 0
                        }
                    )
                    5 -> PatientMedicalHistoryScreen(
                        patient = patient,
                        onSaveMedicalHistory = { updated ->
                            patient = updated
                            scannedPayload = updated.encodeQrPayload()
                            activeScreen = 0
                        }
                    )
                    6 -> if (userRole == UserRole.PATIENT) {
                        PatientProfileScreen(
                            patient = patient,
                            userName = userName,
                            onUpdatePatient = { updated -> patient = updated },
                            onNavigateEdit = { activeScreen = 4 },
                            onNavigateHistory = { activeScreen = 5 }
                        )
                    } else {
                        DoctorProfileScreen(
                            userName = userName,
                            onNavigateDoctorBrief = { activeScreen = 3 }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TermsAndLabsTab(
    patient: PatientSummary,
    selectedLanguage: VoiceLanguage,
    voiceStatus: String,
    onSelectLanguage: (VoiceLanguage) -> Unit,
    onNoteChange: (String) -> Unit,
    onSpeak: (String) -> Unit,
    visits: List<ClinicVisit>,
    onAddVisit: (ClinicVisit) -> Unit
) {
    val matchedTerms = remember(patient.noteText) {
        ClearScriptSeed.glossary.filter { patient.noteText.contains(it.term, ignoreCase = true) }
    }
    var activeTerm by remember(matchedTerms) { mutableStateOf(matchedTerms.firstOrNull()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Voice Language", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VoiceLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = selectedLanguage == lang,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(lang.label) }
                    )
                }
            }
            Text(voiceStatus, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }

        item {
            OutlinedTextField(
                value = patient.noteText,
                onValueChange = onNoteChange,
                label = { Text("Medical Note / Prescription") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        }

        item {
            Text("Tap a Term to Simplify", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            if (matchedTerms.isEmpty()) {
                Text("Try HbA1c, Hypertension, BID, Hemoglobin, or Metformin.")
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    matchedTerms.take(3).forEach { card ->
                        FilterChip(
                            selected = activeTerm?.term == card.term,
                            onClick = { activeTerm = card },
                            label = { Text(card.term) }
                        )
                    }
                }
            }
        }

        activeTerm?.let { card ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${card.term} → ${card.simpleTitle}",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                onSpeak("${card.term} means ${card.simpleTitle}. ${card.explanation}")
                            }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Listen")
                                Spacer(Modifier.width(4.dp))
                                Text("Listen")
                            }
                        }
                        Text(card.explanation)
                        HorizontalDivider()
                        Text("Ask your doctor:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        Text("• ${card.questionForDoctor}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Text("Abnormal Lab Flags", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        items(patient.labs) { lab ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (lab.isAbnormal) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(lab.name, fontWeight = FontWeight.Bold)
                        Text("${lab.value} ${lab.unit} (Ref: ${lab.minNormal}–${lab.maxNormal})", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        lab.statusText,
                        fontWeight = FontWeight.Bold,
                        color = if (lab.isAbnormal) Color(0xFFB71C1C) else Color(0xFF1B5E20)
                    )
                }
            }
        }

        item {
            RecentVisitsCard(
                visits = visits,
                onAddVisit = onAddVisit
            )
        }
    }
}

@Composable
fun QrCardWithExtrasTab(patient: PatientSummary) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            PinProtectedQrCard(patient = patient)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(context, EmergencyQrActivity::class.java))
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Lock Screen")
            }
            Button(
                onClick = {
                    WalletCardExporter.shareWalletCard(context, patient, patient.encodeQrPayload())
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Wallet Card")
            }
        }
    }
}
