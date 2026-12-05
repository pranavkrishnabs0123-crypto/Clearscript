package com.example.clearscript

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

data class LabResult(
    val name: String,
    val value: Double,
    val unit: String,
    val minNormal: Double,
    val maxNormal: Double,
    val trend: String
) {
    val isAbnormal: Boolean get() = value < minNormal || value > maxNormal
    val flagLabel: String get() = when {
        value > maxNormal -> "HIGH $trend"
        value < minNormal -> "LOW $trend"
        else -> "NORMAL $trend"
    }
    val statusText: String get() = flagLabel
}

data class PatientProfile(
    val id: String,
    val name: String,
    val age: Int,
    val bloodGroup: String,
    val emergencyContact: String,
    val allergies: List<String>,
    val conditions: List<String>,
    val medications: List<String>,
    val recentNote: String,
    val labs: List<LabResult>
) {
    fun toQrPayload(): String {
        val abnormalLabs = labs.filter { it.isAbnormal }
            .joinToString(", ") { "${it.name}:${it.value}${it.unit}(${it.flagLabel})" }
            .ifEmpty { "None" }

        return listOf(
            "CS1",
            "$name ($age yrs, $bloodGroup)",
            "ALLERGY:${allergies.joinToString(", ").ifEmpty { "None" }}",
            "COND:${conditions.joinToString(", ").ifEmpty { "None" }}",
            "MEDS:${medications.joinToString(", ").ifEmpty { "None" }}",
            "FLAGS:$abnormalLabs",
            "SOS:$emergencyContact"
        ).joinToString("|")
    }

    companion object {
        fun fromQrPayload(raw: String): ParsedDoctorSummary? {
            if (!raw.startsWith("CS1|")) return null
            val parts = raw.split("|")
            if (parts.size < 7) return null
            return ParsedDoctorSummary(
                patientHeader = parts[1],
                allergies = parts[2].removePrefix("ALLERGY:"),
                conditions = parts[3].removePrefix("COND:"),
                medications = parts[4].removePrefix("MEDS:"),
                abnormalFlags = parts[5].removePrefix("FLAGS:"),
                emergencyContact = parts[6].removePrefix("SOS:")
            )
        }
    }
}

data class ParsedDoctorSummary(
    val patientHeader: String,
    val allergies: String,
    val conditions: String,
    val medications: String,
    val abnormalFlags: String,
    val emergencyContact: String
) {
    val header: String get() = patientHeader
    val flags: String get() = abnormalFlags
    val sos: String get() = emergencyContact
}

data class TermExplanation(
    val term: String,
    val simpleTitle: String,
    val plainMeaning: String,
    val questionForDoctor: String
) {
    val explanation: String get() = plainMeaning
}

object MedicalGlossary {
    val terms = listOf(
        TermExplanation(
            term = "HbA1c",
            simpleTitle = "3-Month Average Blood Sugar",
            plainMeaning = "Shows your average blood sugar level over the past 2 to 3 months. Levels above 6.5% usually indicate diabetes needs tighter control.",
            questionForDoctor = "My HbA1c is elevated—should we adjust my diet or medication dose?"
        ),
        TermExplanation(
            term = "Hypertension",
            simpleTitle = "High Blood Pressure",
            plainMeaning = "Blood pushes against artery walls with higher force than normal, making the heart work harder over time.",
            questionForDoctor = "What target blood pressure reading should I aim for at home?"
        ),
        TermExplanation(
            term = "BID",
            simpleTitle = "Twice a Day",
            plainMeaning = "Medical shorthand meaning take this medicine two times daily, typically around 12 hours apart.",
            questionForDoctor = "Should I take my BID medicine before or after food?"
        ),
        TermExplanation(
            term = "Hemoglobin",
            simpleTitle = "Oxygen-Carrying Blood Protein",
            plainMeaning = "Carries oxygen from your lungs to the rest of your body. Low levels (anemia) can make you feel tired or dizzy.",
            questionForDoctor = "Do I need iron-rich foods or supplements for my hemoglobin level?"
        ),
        TermExplanation(
            term = "Metformin",
            simpleTitle = "Blood Sugar Control Medicine",
            plainMeaning = "Helps lower blood sugar levels and improves how your body uses insulin.",
            questionForDoctor = "What side effects should I report right away?"
        )
    )

    val samplePatient = PatientProfile(
        id = "PT-1042",
        name = "Patient Name",
        age = 54,
        bloodGroup = "O+",
        emergencyContact = "+91 98450 12345",
        allergies = listOf("Penicillin", "Sulfa drugs"),
        conditions = listOf("Type 2 Diabetes", "Hypertension"),
        medications = listOf("Metformin 500mg BID", "Amlodipine 5mg OD"),
        recentNote = "Lab report notes elevated HbA1c, mild drop in Hemoglobin, and Hypertension. Continue Metformin BID after meals.",
        labs = listOf(
            LabResult("HbA1c", 8.2, "%", 4.0, 5.6, "↑"),
            LabResult("Hemoglobin", 11.4, "g/dL", 13.0, 17.0, "↓"),
            LabResult("BP Systolic", 146.0, "mmHg", 90.0, 120.0, "↑")
        )
    )
}

object ClearScriptSeed {
    val defaultPatient = MedicalGlossary.samplePatient.toSummary()
    val glossary = MedicalGlossary.terms
}

object QrGenerator {
    fun generateQrBitmap(content: String, sizePx: Int = 600): Bitmap {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }
}

fun buildQrBitmap(content: String, size: Int = 600): Bitmap {
    return QrGenerator.generateQrBitmap(content, size)
}

fun decodeQrPayload(raw: String): ParsedDoctorSummary? {
    return PatientProfile.fromQrPayload(raw)
}

data class PatientSummary(
    val name: String,
    val age: Int,
    val gender: String,
    val bloodGroup: String,
    val phoneNumber: String,
    val email: String,
    val allergies: String,
    val conditions: String,
    val medications: String,
    val medicalHistory: String,
    val emergencyContact: String,
    val noteText: String,
    val labs: List<LabResult>
) {
    fun encodeQrPayload(): String {
        val abnormalLabs = labs.filter { it.isAbnormal }
            .joinToString(", ") { "${it.name}:${it.value}${it.unit}(${it.flagLabel})" }
            .ifEmpty { "None" }

        return listOf(
            "CS1",
            "$name ($age yrs, $bloodGroup, Ph: $phoneNumber)",
            "ALLERGY:${allergies.ifEmpty { "None" }}",
            "COND:${conditions.ifEmpty { "None" }}",
            "MEDS:${medications.ifEmpty { "None" }}",
            "HISTORY:${medicalHistory.ifEmpty { "None" }}",
            "FLAGS:$abnormalLabs",
            "SOS:$emergencyContact"
        ).joinToString("|")
    }

    fun toProfile(base: PatientProfile): PatientProfile {
        return base.copy(
            name = name.trim().ifEmpty { base.name },
            age = age,
            bloodGroup = bloodGroup.trim().ifEmpty { base.bloodGroup },
            allergies = allergies.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            conditions = conditions.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            medications = medications.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            emergencyContact = emergencyContact.trim().ifEmpty { base.emergencyContact },
            recentNote = noteText,
            labs = labs
        )
    }
}

fun PatientProfile.toSummary() = PatientSummary(
    name = name,
    age = age,
    gender = "Male",
    bloodGroup = bloodGroup,
    phoneNumber = "+91 98450 12345",
    email = "ramesh.kumar@example.com",
    allergies = allergies.joinToString(", "),
    conditions = conditions.joinToString(", "),
    medications = medications.joinToString(", "),
    medicalHistory = "Type 2 Diabetes diagnosed in 2020. Appendectomy in 2015. Regular annual cardiac checkups.",
    emergencyContact = emergencyContact,
    noteText = recentNote,
    labs = labs
)
