package com.example.fish_edible_test


import android.content.Context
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
    type: String,               // "fish" or "prawn"
    name: String,               // Fish/Prawn Name
    date: String,               // 2025-11-25
    day: String,                // Tuesday
    time: String,               // 10:45 AM
    totalScore: String,         // "18"
    statement: String,          // Extra notes
    result: String,             // "Fresh" / "Not Fresh"
    selections: String = "",    // Assessment parameters
    imageUri: String? = null    // Captured image URI
) {
    try {
        val title =
            if (type.lowercase() == "fish") "Fish Assessment Report"
            else "Prawn Assessment Report"

        // Create a unique filename with timestamp
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Assessment_${timeStamp}.pdf"
        
        // Create the PDF directory if it doesn't exist
        val pdfDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Assessments")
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

        // ---------- DETAILS BOX ----------
        canvas.drawRect(40f, y.toFloat(), 555f, (y + 200).toFloat(), paint.apply { style = android.graphics.Paint.Style.STROKE })

        y += 40
        paint.style = android.graphics.Paint.Style.FILL

        canvas.drawText("Name: $name", 60f, y.toFloat(), paint)
        y += 30

        canvas.drawText("Date: $date", 60f, y.toFloat(), paint)
        canvas.drawText("Day: $day", 260f, y.toFloat(), paint)
        canvas.drawText("Time: $time", 420f, y.toFloat(), paint)
        
        y += 30
        

            // ---------- CLEAN SIMPLE PARAMETER TABLE ----------
        // ---------- CLEAN SIMPLE PARAMETER TABLE ----------
        if (selections.isNotEmpty()) {

            val params = selections.split(",")

            paint.textSize = 16f
            paint.isFakeBoldText = true
            canvas.drawText("Assessment Parameters:", 60f, y.toFloat(), paint)
            paint.isFakeBoldText = false
            y += 30

            // Header Row
            paint.isFakeBoldText = true
            canvas.drawText("Parameter", 60f, y.toFloat(), paint)
            canvas.drawText("Selected Value", 240f, y.toFloat(), paint)
            canvas.drawText("Score", 460f, y.toFloat(), paint)
            paint.isFakeBoldText = false

            y += 10
            canvas.drawLine(60f, y.toFloat(), 535f, y.toFloat(), paint)
            y += 25

            val rowSpacing = 30

            for (item in params) {

                val parts = item.split("=")

                if (parts.size == 2) {
                    val paramId = parts[0].toIntOrNull()
                    val selectedIndex = parts[1].toIntOrNull()

                    if (paramId != null) {

                        val paramName = getParameterName(paramId, type)

                        // Get selected value or NA
                        val selectedValue =
                            if (selectedIndex != null)
                                getParameterValue(paramId, selectedIndex, type)
                            else
                                "NA"

                        // Score = selectedIndex + 1 else NA
                        val scoreText =
                            if (selectedIndex != null) (selectedIndex + 1).toString()
                            else "NA"

                        // Column 1 - Parameter
                        canvas.drawText(paramName, 60f, y.toFloat(), paint)

                        // Column 2 - Selected
                        canvas.drawText(selectedValue, 240f, y.toFloat(), paint)

                        // Column 3 - Score
                        canvas.drawText(scoreText, 460f, y.toFloat(), paint)

                        // Row separator
                        paint.color = 0xFFDDDDDD.toInt()
                        canvas.drawLine(60f, (y + 8).toFloat(), 535f, (y + 8).toFloat(), paint)
                        paint.color = android.graphics.Color.BLACK

                        y += rowSpacing

                        // Page break
                        if (y > 720) {
                            pdf.finishPage(page)
                            page = pdf.startPage(
                                PdfDocument.PageInfo.Builder(595, 842, pdf.pages.size + 1).create()
                            )
                            canvas = page.canvas
                            y = 60
                        }
                    }
                }
            }

            y += 20
        }



        y += 50



        // Total Score Box
        canvas.drawRect(40f, y.toFloat(), 555f, (y + 60).toFloat(), paint.apply { style = android.graphics.Paint.Style.STROKE })
        paint.style = android.graphics.Paint.Style.FILL
        y += 40
        canvas.drawText("Total Score: $totalScore", 60f, y.toFloat(), paint)

        //this line
        // Result Box (GREEN / RED) immediately after Total Score
        val resultColor = if (result.lowercase() == "fresh") 0xFF4CAF50.toInt() else 0xFFF44336.toInt()
        paint.color = resultColor
        canvas.drawRect(40f, y.toFloat(), 555f, (y + 60).toFloat(), paint)

        paint.color = android.graphics.Color.WHITE
        paint.isFakeBoldText = true
        y += 40
        canvas.drawText(result.uppercase(), 250f, y.toFloat(), paint)

        paint.color = android.graphics.Color.BLACK
        paint.isFakeBoldText = false

        y += 50  // space before ima
        // Captured Image (if available) - smaller and on first page
        // ---- LOAD IMAGE FROM INTERNAL STORAGE ----
        // Total Score Box
        canvas.drawText("ImageUri: $imageUri", 60f, y.toFloat(), paint)
        y += 20




        if (imageUri != null) {
                    try {
                        val inputStream = context.contentResolver.openInputStream(Uri.parse(imageUri))
                        if(inputStream != null){
                        val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                        inputStream.close()
                        if (bitmap != null) {
                            paint.isFakeBoldText = true
                            canvas.drawText("Captured Image:", 60f, y.toFloat(), paint)
                            paint.isFakeBoldText = false
                            y += 25

                            val maxWidth = 180f
                            val maxHeight = 180f
                            val ratio = bitmap.width.toFloat() / bitmap.height

                            val width: Int
                            val height: Int

                            if (ratio > 1) {
                                width = maxWidth.toInt()
                                height = (width / ratio).toInt()
                            } else {
                                height = maxHeight.toInt()
                                width = (height * ratio).toInt()
                            }

                            val x = (595 - width) / 2f
                            val scaled = android.graphics.Bitmap.createScaledBitmap(bitmap, width, height, true)
                            canvas.drawBitmap(scaled, x, y.toFloat(), paint)
                            y += height + 20
                        } }else {
                            canvas.drawText("Error loading image", 60f, y.toFloat(), paint)
                        }
                    } catch (e: Exception) {
                        canvas.drawText("Error loading image", 60f, y.toFloat(), paint)
                        e.printStackTrace()


                    }
        }



        // Additional Notes Box (only if there are notes)
        if (statement.isNotBlank() && statement != "No notes") {
            // Check if we have enough space for the notes section
            if (y > 650) {  // Near bottom of page
                // Start a new page
                pdf.finishPage(page)
                val newPage = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pdf.pages.size + 1).create())
                canvas = newPage.canvas
                y = 60
            }
            
            y += 20
            canvas.drawRect(40f, y.toFloat(), 555f, (y + 120).toFloat(), paint.apply { style = android.graphics.Paint.Style.STROKE })
            paint.style = android.graphics.Paint.Style.FILL
            y += 25
            paint.isFakeBoldText = true
            canvas.drawText("Additional Notes:", 60f, y.toFloat(), paint)
            paint.isFakeBoldText = false

            // Split the notes into multiple lines if needed
            val notesLines = statement.chunked(80)  // Split into lines of max 80 characters
            y += 30
            
            notesLines.forEach { line ->
                // Check if we need a new page
                if (y > 750) {  // Near bottom of page
                    pdf.finishPage(page)
                    val newPage = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pdf.pages.size + 1).create())
                    canvas = newPage.canvas
                    y = 60
                }
                canvas.drawText(line, 60f, y.toFloat(), paint)
                y += 20
            }
            
            y += 10  // Add some space after the notes
        }

        // Footer
        paint.textSize = 12f
        y += 100
        canvas.drawText(
            "Report generated on: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())}",
            50f,
            y.toFloat(),
            paint
        )
        y += 20
        canvas.drawText("FishEdible – Smart Marine Food Assessment System", 50f, y.toFloat(), paint)

        pdf.finishPage(page)

        // ----- SAVE PDF -----
        try {
            FileOutputStream(pdfFile).use { outputStream ->
                pdf.writeTo(outputStream)
                pdf.close()
            }
            
            // Notify the system about the new file for it to appear in Downloads
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(pdfFile.absolutePath),
                arrayOf("application/pdf"),
                null
            )
            
            // Show success message
            Toast.makeText(context, "PDF saved to ${pdfFile.absolutePath}", Toast.LENGTH_LONG).show()
            
            // Share the PDF
            sharePDF(context, pdfFile)
            
        } catch (e: Exception) {
            e.printStackTrace()
            // Try to show a more specific error message
            val errorMsg = when (e) {
                is SecurityException -> "Permission denied. Please check storage permissions."
                is java.io.FileNotFoundException -> "Could not create PDF file. Storage might be full or unavailable."
                else -> "Error saving PDF: ${e.message}"
            }
            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
        }

    } catch (e: Exception) {
        Toast.makeText(context, "Error generating PDF: ${e.message}", Toast.LENGTH_LONG).show()
        e.printStackTrace()
    }
}

private fun getParameterName(paramId: Int, type: String): String {
    return when (type.lowercase()) {
        "fish" -> when (paramId) {
            1 -> "Appearance"
            2 -> "Eyes"
            3 -> "Gills"
            4 -> "Skin/Scales"
            5 -> "Texture"
            6 -> "Odor"
            else -> "Parameter $paramId"
        }
        "prawn" -> when (paramId) {
            1 -> "Appearance"
            2 -> "Head/Shell"
            3 -> "Texture"
            4 -> "Odor"
            else -> "Parameter $paramId"
        }
        else -> "Parameter $paramId"
    }
}

private fun getParameterValue(paramId: Int, value: Int, type: String): String {
    return when (type.lowercase()) {
        "fish" -> when (paramId) {
            1 -> when (value) {
                0 -> "Shiny, bright, natural color"
                1 -> "Slightly dull color"
                2 -> "Dull, discolored"
                else -> "Unknown"
            }
            2 -> when (value) {
                0 -> "Clear, bright, bulging"
                1 -> "Slightly sunken, slightly cloudy"
                2 -> "Sunken, cloudy, grayish"
                else -> "Unknown"
            }
            // Add more parameter value mappings as needed
            else -> "Score: $value"
        }
        "prawn" -> when (paramId) {
            1 -> when (value) {
                0 -> "Translucent, shiny, natural color"
                1 -> "Slightly opaque"
                2 -> "Opaque, discolored"
                else -> "Unknown"
            }
            // Add more prawn parameter value mappings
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

        // Grant temporary read permission to the content URI
        val shareIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            type = "application/pdf"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Grant read permission to all apps that can handle the intent
        val resInfoList = context.packageManager.queryIntentActivities(shareIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        for (resolveInfo in resInfoList) {
            val packageName = resolveInfo.activityInfo.packageName
            context.grantUriPermission(packageName, uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Create and start the chooser
        val chooserIntent = android.content.Intent.createChooser(shareIntent, "Share PDF")
        chooserIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooserIntent)

    } catch (e: Exception) {
        e.printStackTrace()
        // If sharing fails, try to open the file directly
        try {
            val viewIntent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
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

