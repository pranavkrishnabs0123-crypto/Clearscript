

package com.example.clearscript

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object WalletCardExporter {
    fun renderWalletCardBitmap(patient: PatientSummary, qrContent: String): Bitmap {
        val width = 1000
        val height = 560
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B57D0")
            textSize = 36f
            isFakeBoldText = true
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 28f
            isFakeBoldText = true
        }
        val alertPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B71C1C")
            textSize = 26f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#374151")
            textSize = 24f
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }

        canvas.drawRect(12f, 12f, width - 12f, height - 12f, borderPaint)
        canvas.drawText("CLEARSCRIPT • OFFLINE HEALTH CARD", 36f, 64f, headerPaint)
        canvas.drawText("${patient.name}  (${patient.age}y)  •  Blood: ${patient.bloodGroup}", 36f, 120f, boldPaint)
        canvas.drawText("Allergies: ${patient.allergies}", 36f, 170f, alertPaint)
        canvas.drawText("Conditions: ${patient.conditions}", 36f, 220f, bodyPaint)
        canvas.drawText("Meds: ${patient.medications}", 36f, 270f, bodyPaint)
        canvas.drawText("Emergency SOS: ${patient.emergencyContact}", 36f, 325f, boldPaint)
        canvas.drawText("Scan QR offline for 10s doctor summary", 36f, 505f, bodyPaint)

        val qrBitmap = buildQrBitmap(qrContent, size = 340)
        val destRect = Rect(620, 100, 960, 440)
        canvas.drawBitmap(qrBitmap, null, destRect, null)

        return bmp
    }

    fun shareWalletCard(context: Context, patient: PatientSummary, qrContent: String) {
        val cardBitmap = renderWalletCardBitmap(patient, qrContent)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "clearscript_wallet_card.png")
        FileOutputStream(file).use { out ->
            cardBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Offline Health Card"))
    }
}