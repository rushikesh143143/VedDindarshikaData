package com.example.marathicalendar.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.marathicalendar.R
import com.example.marathicalendar.domain.model.CalendarDay
import java.io.File
import java.io.FileOutputStream

object StatusImageGenerator {

    fun generateAndShareStatus(
        context: Context,
        day: CalendarDay,
        monthName: String
    ) {
        val width = 1080
        val height = 1500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // १. पार्श्वभूमी (Deep Royal Navy Blue Gradient)
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.parseColor("#143474"),
                Color.parseColor("#091736"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // २. सुशोभित बॉर्डर (Golden Border)
        val borderPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            style = Paint.Style.STROKE
            strokeWidth = 6f
            isAntiAlias = true
        }
        val borderRect = RectF(30f, 30f, width - 30f, height - 30f)
        canvas.drawRoundRect(borderRect, 24f, 24f, borderPaint)

        // ३. हेडर (वेद दिनदर्शिका)
        val headerPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            textSize = 50f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_header_title), width / 2f, 110f, headerPaint)

        val subHeaderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 32f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_subheader_title), width / 2f, 165f, subHeaderPaint)

        // ४. मध्यभागी तारीख कार्ड
        val cardPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val cardRect = RectF(60f, 210f, width - 60f, 560f)
        canvas.drawRoundRect(cardRect, 20f, 20f, cardPaint)

        val dateNumberPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            textSize = 150f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(day.dayMarathi, width / 2f, 370f, dateNumberPaint)

        val dateMonthPaint = Paint().apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("$monthName ${day.yearMarathi}", width / 2f, 440f, dateMonthPaint)

        val dayTithiPaint = Paint().apply {
            color = Color.parseColor("#38BDF8")
            textSize = 36f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val tithiText = "${day.dayOfWeek}  •  ${day.tithi ?: ""}"
        canvas.drawText(tithiText, width / 2f, 505f, dayTithiPaint)

        // ५. सण व उत्सव (Festivals)
        var currentY = 620f
        if (day.safeFestivals.isNotEmpty()) {
            val festHeaderPaint = Paint().apply {
                color = Color.parseColor("#F59E0B")
                textSize = 36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText(context.getString(R.string.status_festivals_header), width / 2f, currentY, festHeaderPaint)
            currentY += 50f

            val festItemPaint = Paint().apply {
                color = Color.parseColor("#FEF08A")
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val festStr = day.safeFestivals.take(3).joinToString("  |  ")
            canvas.drawText(festStr, width / 2f, currentY, festItemPaint)
            currentY += 70f
        }

        // ६. पंचांग व शुभ मुहूर्त कार्ड
        val muhuratCard = RectF(60f, currentY, width - 60f, currentY + 160f)
        val muhuratBgPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            isAntiAlias = true
        }
        canvas.drawRoundRect(muhuratCard, 16f, 16f, muhuratBgPaint)

        val infoTextPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 30f
            isAntiAlias = true
        }
        val sunriseLabel = context.getString(R.string.detail_sunrise)
        val sunsetLabel = context.getString(R.string.detail_sunset)
        val amritLabel = context.getString(R.string.detail_amrit_kaal_label)
        val rahuLabel = context.getString(R.string.detail_rahukaal_label)
        canvas.drawText("🌅 $sunriseLabel: ${day.safeSunrise}    🌇 $sunsetLabel: ${day.safeSunset}", 90f, currentY + 55f, infoTextPaint)
        canvas.drawText("🟢 $amritLabel: ${day.amritKaal}", 90f, currentY + 105f, infoTextPaint)
        canvas.drawText("🔴 $rahuLabel: ${day.rahukaal}", 90f, currentY + 145f, infoTextPaint)
        currentY += 210f

        // ७. आजचा सुविचार
        val quoteBg = RectF(60f, currentY, width - 60f, currentY + 230f)
        val quoteBgPaint = Paint().apply {
            color = Color.parseColor("#1E3A8A")
            isAntiAlias = true
        }
        canvas.drawRoundRect(quoteBg, 16f, 16f, quoteBgPaint)

        val quoteHeaderPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_suvichar_header), 90f, currentY + 55f, quoteHeaderPaint)

        val quoteTextPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 32f
            isAntiAlias = true
        }
        val quoteLayout = StaticLayout.Builder.obtain(
            "\"${day.suvichar}\"",
            0,
            "\"${day.suvichar}\"".length,
            quoteTextPaint,
            width - 200
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

        canvas.save()
        canvas.translate(90f, currentY + 80f)
        quoteLayout.draw(canvas)
        canvas.restore()

        currentY += 270f

        // ८. फुटर संदेश
        val footerPaint = Paint().apply {
            color = Color.parseColor("#38BDF8")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_footer_greeting), width / 2f, currentY + 40f, footerPaint)

        val wmPaint = Paint().apply {
            color = Color.parseColor("#94A3B8")
            textSize = 24f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_footer_app_name), width / 2f, currentY + 85f, wmPaint)

        // फाईल सेव्ह करून शेअर करणे
        try {
            val cachePath = File(context.cacheDir, "images").apply { mkdirs() }
            val file = File(cachePath, "panchang_status.png")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val festLine = if (day.safeFestivals.isNotEmpty()) {
                context.getString(R.string.status_festival_line, day.safeFestivals.joinToString(", "))
            } else ""

            val shareText = String.format(
                context.getString(R.string.status_share_template),
                day.dayMarathi,
                monthName,
                day.yearMarathi,
                day.dayOfWeek,
                day.tithi ?: "",
                festLine,
                day.suvichar
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, context.getString(R.string.status_share_chooser_title))
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            android.util.Log.e("StatusShare", "Failed to share image", e)
        }
    }
}
