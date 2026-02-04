package com.example.fish_edible_test

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

fun generateAssessmentPDF(
    context: Context,
    type: String,           // "fish" or "prawn"
    name: String,           // Fish/Prawn Name
    date: String,           // 2025-11-25
    day: String,            // Tuesday
    time: String,           // 10:45 AM
    totalScore: String,     // "18"
    statement: String,      // Extra notes
    result: String,         // "Fresh" / "Not Fresh"
    selections: String = "",// Assessment parameters "1=0,2=3,..."
    imageUri: String? = null// Captured image URI (stored string)
) {
    try {
        val title =
            if (type.lowercase() == "fish") "Fish Assessment Report"
            else "Prawn Assessment Report"

        // Create a unique filename with timestamp
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Assessment_${timeStamp}.pdf"

        // Create the PDF directory if it doesn't exist
        val pdfDir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "Assessments"
        )
        if (!pdfDir.exists()) {
            pdfDir.mkdirs()
        }

        val pdfFile = File(pdfDir, fileName)

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = pdf.startPage(pageInfo)
        var canvas = page.canvas

        val paint = android.graphics.Paint().apply {
            textSize = 20f
            isAntiAlias = true
        }

        var y = 60

        // ---------- TITLE ----------
        paint.textSize = 26f
        paint.isFakeBoldText = true
        canvas.drawText(title, 50f, y.toFloat(), paint)

        y += 40

        paint.textSize = 16f
        paint.isFakeBoldText = false

        val boxLeft = 40f
        val boxRight = 555f

        // ---------- BIG CONTENT BOX (details + image + table + score + result) ----------
        val boxTop = y.toFloat()

        paint.style = android.graphics.Paint.Style.FILL

        // Details
        y += 20
        canvas.drawText("Name: $name", boxLeft + 20f, y.toFloat(), paint)
        y += 30

        canvas.drawText("Date: $date", boxLeft + 20f, y.toFloat(), paint)
        canvas.drawText("Day: $day", boxLeft + 220f, y.toFloat(), paint)
        canvas.drawText("Time: $time", boxLeft + 380f, y.toFloat(), paint)

        y += 30

        // ---------- IMAGE SECTION (just under details) ----------
        if (!imageUri.isNullOrEmpty()) {
            try {
                val inputStream =
                    context.contentResolver.openInputStream(Uri.parse(imageUri))
                val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (bitmap != null) {
                    paint.isFakeBoldText = true
                    canvas.drawText("Captured Image:", boxLeft + 20f, y.toFloat(), paint)
                    paint.isFakeBoldText = false
                    y += 25

                    val maxWidth = 180f
                    val maxHeight = 180f
                    val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()

                    val width: Int
                    val height: Int

                    if (ratio > 1) {
                        width = maxWidth.toInt()
                        height = (width / ratio).toInt()
                    } else {
                        height = maxHeight.toInt()
                        width = (height * ratio).toInt()
                    }

                    val scaled = android.graphics.Bitmap.createScaledBitmap(
                        bitmap,
                        width,
                        height,
                        true
                    )

                    // Draw image under the label
                    canvas.drawBitmap(
                        scaled,
                        boxLeft + 20f,
                        y.toFloat(),
                        paint
                    )

                    y += height + 20
                }
            } catch (e: Exception) {
                // If image fails, just skip it – do not print error text in PDF
                y += 20
            }
        }

        // ---------- PARAMETER TABLE ----------
        if (selections.isNotEmpty()) {

            val params = selections.split(",")

            paint.textSize = 16f
            paint.isFakeBoldText = true
            canvas.drawText("Assessment Parameters:", boxLeft + 20f, y.toFloat(), paint)
            paint.isFakeBoldText = false
            y += 30

// Column positions
            val colParamX = boxLeft + 20f     // Parameter
            val colValueX = boxLeft + 200f    // Selected Value
            val colScoreX = boxLeft + 420f    // Score

// ---- TABLE HEADER ----
            paint.isFakeBoldText = true
            canvas.drawText("Parameter", colParamX, y.toFloat(), paint)
            canvas.drawText("Selected Value", colValueX, y.toFloat(), paint)
            canvas.drawText("Score", colScoreX, y.toFloat(), paint)
            paint.isFakeBoldText = false

            y += 25
            canvas.drawLine(boxLeft + 20f, y.toFloat(), boxRight - 20f, y.toFloat(), paint)
            y += 20

            val rowSpacing = 40

// ---- TABLE ROWS ----
            for (item in params) {
                val parts = item.split("=")
                if (parts.size == 2) {
                    val paramId = parts[0].toIntOrNull()
                    val selectedIndex = parts[1].toIntOrNull()

                    if (paramId != null) {
                        val paramName = getParameterName(paramId, type)
                        val selectedValue =
                            if (selectedIndex != null)
                                getParameterValue(paramId, selectedIndex, type)
                            else "NA"

                        val scoreText = selectedIndex?.toString() ?: "NA"

                        canvas.drawText(paramName, colParamX, y.toFloat(), paint)

                        // WRAPPED selectedValue column
                        val usedHeight = drawWrappedText(
                            canvas,
                            selectedValue,
                            colValueX,
                            y.toFloat(),
                            200f,
                            paint
                        )

                        canvas.drawText(scoreText, colScoreX, y.toFloat(), paint)

                        // adjust row height based on wrapped content
                        y += maxOf(30, usedHeight)

                        canvas.drawLine(
                            boxLeft + 20f,
                            y.toFloat(),
                            boxRight - 20f,
                            y.toFloat(),
                            paint
                        )
                        y += 10
                    }
                }
            }

        }

        // ---------- TOTAL SCORE (inside same box) ----------
        y += 20
        paint.style = android.graphics.Paint.Style.FILL
        paint.isFakeBoldText = true
        canvas.drawText("Total Score:", boxLeft + 20f, y.toFloat(), paint)
        paint.isFakeBoldText = false
        canvas.drawText(totalScore, boxLeft + 160f, y.toFloat(), paint)

        y += 30

        // ---------- RESULT BOX (GREEN / RED, inside same box) ----------
        val resultColor =
            if (result.lowercase() == "fresh") 0xFF4CAF50.toInt()
            else 0xFFF44336.toInt()

        val resultTop = y.toFloat()
        val resultHeight = 40f
        val resultBottom = resultTop + resultHeight

        paint.color = resultColor
        paint.style = android.graphics.Paint.Style.FILL
        canvas.drawRect(boxLeft, resultTop, boxRight, resultBottom, paint)

        // Center the text horizontally in the result bar
        paint.color = android.graphics.Color.WHITE
        paint.isFakeBoldText = true
        paint.textSize = 18f
        val resultText = result.uppercase()
        val textWidth = paint.measureText(resultText)
        val resultTextX = (boxLeft + boxRight - textWidth) / 2f
        val resultTextY = resultTop + resultHeight / 2f + 6f  // approx vertical centering
        canvas.drawText(resultText, resultTextX, resultTextY, paint)

        // Reset for rest of content
        paint.isFakeBoldText = false
        paint.color = android.graphics.Color.BLACK
        paint.textSize = 16f

        y = (resultBottom + 20f).toInt()

        // ---------- DRAW OUTER BOX AROUND EVERYTHING ABOVE ----------
        val boxBottom = y.toFloat()
        paint.style = android.graphics.Paint.Style.STROKE
        canvas.drawRect(boxLeft, boxTop, boxRight, boxBottom, paint)
        paint.style = android.graphics.Paint.Style.FILL

        // ---------- ADDITIONAL NOTES (outside box) ----------
        // ---------- ADDITIONAL NOTES (outside box) ----------
        if (statement.trim().isNotEmpty() && statement != "No notes") {

            // Page break safety
            if (y > 600) {
                pdf.finishPage(page)
                page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pdf.pages.size + 1).create())
                canvas = page.canvas
                y = 60
            }

            y += 20
            paint.style = android.graphics.Paint.Style.STROKE
            canvas.drawRect(40f, y.toFloat(), 555f, (y + 150).toFloat(), paint)

            paint.style = android.graphics.Paint.Style.FILL
            y += 35
            paint.isFakeBoldText = true
            canvas.drawText("Additional Notes:", 60f, y.toFloat(), paint)
            paint.isFakeBoldText = false

            y += 30
            val notesLines = statement.chunked(70)

            for (line in notesLines) {

                // Page break inside block
                if (y > 780) {
                    pdf.finishPage(page)
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pdf.pages.size + 1).create())
                    canvas = page.canvas
                    y = 60
                }

                canvas.drawText(line, 60f, y.toFloat(), paint)
                y += 22
            }
        }



        // Finish page
        pdf.finishPage(page)

        // ----- SAVE PDF -----
        try {
            FileOutputStream(pdfFile).use { outputStream ->
                pdf.writeTo(outputStream)
                pdf.close()
            }

            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(pdfFile.absolutePath),
                arrayOf("application/pdf"),
                null
            )

            Toast.makeText(
                context,
                "PDF saved to ${pdfFile.absolutePath}",
                Toast.LENGTH_LONG
            ).show()

            sharePDF(context, pdfFile)
        } catch (e: Exception) {
            e.printStackTrace()
            val errorMsg = when (e) {
                is SecurityException ->
                    "Permission denied. Please check storage permissions."
                is java.io.FileNotFoundException ->
                    "Could not create PDF file. Storage might be full or unavailable."
                else ->
                    "Error saving PDF: ${e.message}"
            }
            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
        }

    } catch (e: Exception) {
        Toast.makeText(context, "Error generating PDF: ${e.message}", Toast.LENGTH_LONG).show()
        e.printStackTrace()
    }
}

private fun drawWrappedText(
    canvas: Canvas,
    text: String,
    x: Float,
    y: Float,
    maxWidth: Float,
    paint: Paint
): Int {
    var currY = y
    val words = text.split(" ")
    var line = ""

    for (word in words) {
        val testLine = if (line.isEmpty()) word else "$line $word"
        val lineWidth = paint.measureText(testLine)

        if (lineWidth > maxWidth) {
            canvas.drawText(line, x, currY, paint)
            currY += 22
            line = word
        } else {
            line = testLine
        }
    }

    canvas.drawText(line, x, currY, paint)

    return (currY - y).toInt() + 22
}


private fun getParameterName(paramId: Int, type: String): String {
    return when (type.lowercase()) {
        "fish" -> when (paramId) {
            1 -> "Skin"
            2 -> "Bloodspot on gill cover"
            3 -> "Stiffness"
            4 -> "Belly"
            5 -> "Smell"
            6 -> "Eyes Clarity"
            7 -> "Eyes Shape"
            8 -> "Gills Colour"
            9 -> "Gills Smell"
            else -> "Parameter $paramId"
        }

        "prawn" -> when (paramId) {
            1 -> "Stiffness"
            2 -> "Exoskeleton"
            3 -> "Smell"
            4 -> "Gills Colour"
            5 -> "Eyes Colour"
            else -> "Parameter $paramId"
        }

        else -> "Parameter $paramId"
    }
}

private fun getParameterValue(paramId: Int, value: Int, type: String): String {
    return when (type.lowercase()) {
        "fish" -> when (paramId) {
            1 -> when (value) {
                0 -> "Bright,Shining"
                1 -> "Bright"
                2 -> "Dull"
                else -> "Unknown"
            }

            2 -> when (value) {
                0 -> "None"
                1 -> "Small, 10-30%"
                2 -> "Big, 30-50%"
                3 -> "Very big, 50-100%"
                else -> "Unknown"
            }

            3 -> when (value) {
                0 -> "Stiff, in rigor mortis"
                1 -> "Elastic"
                2 -> "Firm"
                3 -> "Soft"
                else -> "Unknown"
            }

            4 -> when (value) {
                0 -> "Firm"
                1 -> "Soft"
                2 -> "Belly burst"
                else -> "Unknown"
            }

            5 -> when (value) {
                0 -> "Fresh, seaweed/metallic"
                1 -> "Neutral"
                2 -> "Musty/sour"
                3 -> "Stale meat/rancid"
                else -> "Unknown"
            }

            6 -> when (value) {
                0 -> "Clear"
                1 -> "Cloudy"
                else -> "Unknown"
            }

            7 -> when (value) {
                0 -> "Normal"
                1 -> "Plain"
                2 -> "Sunken"
                else -> "Unknown"
            }

            8 -> when (value) {
                0 -> "Characteristic,red"
                1 -> "Faded,discoloured"
                else -> "Unknown"
            }

            9 -> when (value) {
                0 -> "Fresh, seaweed/metallic"
                1 -> "Neutral"
                2 -> "Sweaty/slightly rancid"
                3 -> "Sour stink/stale, rancid"
                else -> "Unknown"
            }

            else -> "Score: $value"
        }

        "prawn" -> when (paramId) {
            1 -> when (value) {
                0 -> "Stiff"
                1 -> "Elastic"
                2 -> "Soft"
                3 -> "Very soft"
                else -> "Unknown"
            }

            2 -> when (value) {
                0 -> "Hard"
                1 -> "Soft (normal pigmentation)"
                2 -> "Blackened & very soft"
                3 -> "Broken carapace & blackened body"
                else -> "Unknown"
            }

            3 -> when (value) {
                0 -> "Fresh seaweed"
                1 -> "Neutral"
                2 -> "Musky"
                3 -> "Stale meat"
                else -> "Unknown"
            }

            4 -> when (value) {
                0 -> "Whitish cream"
                2 -> "Light brown"
                3 -> "Blackened"
                else -> "Unknown"
            }
            5 -> when (value) {
                0 -> "Clear"
                2 -> "Blackened"
                else -> "Unknown"
            }

            else -> "Score: $value"
        }

        else -> "Score: $value"
    }
}

private fun sharePDF(context: Context, file: File) {
    try {
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val shareIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            type = "application/pdf"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val resInfoList = context.packageManager.queryIntentActivities(
            shareIntent,
            android.content.pm.PackageManager.MATCH_DEFAULT_ONLY
        )
        for (resolveInfo in resInfoList) {
            val packageName = resolveInfo.activityInfo.packageName
            context.grantUriPermission(
                packageName,
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        val chooserIntent =
            android.content.Intent.createChooser(shareIntent, "Share PDF")
        chooserIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooserIntent)

    } catch (e: Exception) {
        e.printStackTrace()
        try {
            val viewIntent =
                android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.provider",
                        file
                    )
                    setDataAndType(uri, "application/pdf")
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(viewIntent)
        } catch (e: android.content.ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No PDF viewer app found. Please install a PDF viewer app.",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Error opening PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
