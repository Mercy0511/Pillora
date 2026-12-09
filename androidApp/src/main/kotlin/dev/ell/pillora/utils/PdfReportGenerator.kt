package dev.ell.pillora.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.water.WaterEntry
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    fun generateAndSharePdf(
        context: Context,
        medicines: List<Medicine>,
        waterEntries: List<WaterEntry>,
    ) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint()
            val textPaint = Paint()

            // Header Background
            paint.color = Color.parseColor("#005640")
            canvas.drawRect(0f, 0f, 595f, 90f, paint)

            // Header Title
            textPaint.color = Color.WHITE
            textPaint.textSize = 24f
            textPaint.isFakeBoldText = true
            canvas.drawText("PILLORA MEDICAL & HEALTH REPORT", 30f, 50f, textPaint)

            textPaint.textSize = 12f
            textPaint.isFakeBoldText = false
            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            canvas.drawText("Generated on: ${dateFormat.format(Date())}", 30f, 75f, textPaint)

            // Active Medicines Section
            textPaint.color = Color.parseColor("#17263D")
            textPaint.textSize = 16f
            textPaint.isFakeBoldText = true
            canvas.drawText("1. ACTIVE MEDICATIONS SCHEDULE", 30f, 130f, textPaint)

            var yOffset = 160f
            textPaint.textSize = 12f
            textPaint.isFakeBoldText = false

            if (medicines.isEmpty()) {
                canvas.drawText("No active medicines registered.", 40f, yOffset, textPaint)
                yOffset += 30f
            } else {
                medicines.forEachIndexed { idx, med ->
                    if (yOffset > 750f) return@forEachIndexed

                    textPaint.isFakeBoldText = true
                    textPaint.color = Color.parseColor("#005640")
                    canvas.drawText("${idx + 1}. ${med.name} (${med.dosage}) - ${med.type}", 40f, yOffset, textPaint)

                    textPaint.isFakeBoldText = false
                    textPaint.color = Color.DKGRAY
                    yOffset += 18f
                    canvas.drawText("    Time: ${med.reminderTime} | Instructions: ${med.foodInstruction} | Stock: ${med.stock} remaining", 40f, yOffset, textPaint)

                    if (med.warningNotes.isNotBlank()) {
                        yOffset += 16f
                        textPaint.color = Color.RED
                        canvas.drawText("    Warning / Note: ${med.warningNotes}", 40f, yOffset, textPaint)
                    }

                    yOffset += 24f
                }
            }

            // Hydration Log Section
            yOffset += 10f
            textPaint.color = Color.parseColor("#17263D")
            textPaint.textSize = 16f
            textPaint.isFakeBoldText = true
            canvas.drawText("2. HYDRATION & WATER INTAKE LOG", 30f, yOffset, textPaint)

            yOffset += 30f
            textPaint.textSize = 12f
            textPaint.isFakeBoldText = false
            textPaint.color = Color.DKGRAY

            val totalWater = waterEntries.sumOf { it.amountMl }
            canvas.drawText("Total Recorded Water: $totalWater ml across ${waterEntries.size} entries", 40f, yOffset, textPaint)

            // Footer
            paint.color = Color.parseColor("#E0FAF0")
            canvas.drawRect(0f, 800f, 595f, 842f, paint)

            textPaint.color = Color.parseColor("#005640")
            textPaint.textSize = 10f
            canvas.drawText("Pillora Offline Health Companion - Personal Health Record", 150f, 822f, textPaint)

            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, "Pillora_Doctor_Report.pdf")
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Share Doctor PDF Report"))
            Toast.makeText(context, "PDF Report Generated! 📄", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(context, "PDF Export error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
