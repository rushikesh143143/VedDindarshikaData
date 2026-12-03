package com.marathi.vedcalendar.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

internal data class TimeOfDayGreeting(
    val cardFooter: String,
    val shareMessage: String
)

object StatusImageGenerator {

    internal fun getTimeOfDayGreeting(hourOfDay: Int): TimeOfDayGreeting {
        return when (hourOfDay) {
            in 4..11 -> TimeOfDayGreeting(
                cardFooter = "🌸 शुभ प्रभात! आपला दिवस मंगलमय व आनंदाचा जावो! 🌸",
                shareMessage = "🙏 शुभ प्रभात! आपला आजचा दिवस आनंददायी व मंगलमय जावो."
            )
            in 12..16 -> TimeOfDayGreeting(
                cardFooter = "☀️ शुभ दुपार! आपला उर्वरित दिवस सुखकर व यशस्वी जावो! ☀️",
                shareMessage = "🙏 शुभ दुपार! आपला उर्वरित दिवस सुखकर व यशस्वी जावो."
            )
            in 17..19 -> TimeOfDayGreeting(
                cardFooter = "🌇 शुभ संध्याकाळ! आपली सायंकाळ शांत व आनंददायी जावो! 🌇",
                shareMessage = "🙏 शुभ संध्याकाळ! आपली सायंकाळ शांत, मंगलमय व आनंददायी जावो."
            )
            else -> TimeOfDayGreeting(
                cardFooter = "🌙 शुभ रात्री! शांत निद्रा व सुखद स्वप्नांच्या शुभेच्छा! 🌙",
                shareMessage = "🙏 शुभ रात्री! आपली रात्र शांत व विश्रांतीची जावो."
            )
        }
    }

    internal fun generateQrBitmap(content: String, sizePx: Int): Bitmap? {
        return try {
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val pixels = IntArray(sizePx * sizePx)
            val darkColor = Color.parseColor("#0F172A")
            for (y in 0 until sizePx) {
                val offset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[offset + x] = if (bitMatrix[x, y]) darkColor else Color.WHITE
                }
            }
            Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            }
        } catch (e: Exception) {
            android.util.Log.e("StatusShare", "Failed to generate QR bitmap", e)
            null
        }
    }

    private fun loadAppIconBitmap(context: Context, sizePx: Int): Bitmap? {
        return try {
            val drawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher_round)
                ?: ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
                ?: return null
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val iconCanvas = Canvas(bmp)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(iconCanvas)
            bmp
        } catch (e: Exception) {
            android.util.Log.e("StatusShare", "Failed to load app icon", e)
            null
        }
    }

    private fun prepareQrCtaLayout(contentWidth: Int, titleColorHex: String): StaticLayout {
        val ctaTitlePaint = TextPaint().apply {
            color = Color.parseColor(titleColorHex)
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val ctaTitleText = "अचूक पंचांग व दिनविशेषांसाठी लगेच डाउनलोड करा!"
        // Available width: contentWidth(920) - leftPad(20) - qr(166) - gap(18) - gap(16) - icon(124) - rightPad(22) = 554
        return StaticLayout.Builder.obtain(
            ctaTitleText,
            0,
            ctaTitleText.length,
            ctaTitlePaint,
            (contentWidth - 366).coerceAtLeast(360)
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
    }

    private fun computeQrCardHeight(ctaTitleLayout: StaticLayout): Float {
        return maxOf(216f, 28f + ctaTitleLayout.height + 24f + 14f + 38f + 22f)
    }

    private fun drawQrDownloadCard(
        canvas: Canvas,
        context: Context,
        leftMargin: Float,
        rightMargin: Float,
        topY: Float,
        cardHeight: Float,
        ctaTitleLayout: StaticLayout,
        borderColorHex: String = "#F59E0B",
        accentTextColorHex: String = "#7F1D1D"
    ) {
        val qrCardRect = RectF(leftMargin, topY, rightMargin, topY + cardHeight)
        val qrCardBgPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }
        canvas.drawRoundRect(qrCardRect, 22f, 22f, qrCardBgPaint)

        val qrCardBorderPaint = Paint().apply {
            color = Color.parseColor(borderColorHex)
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawRoundRect(qrCardRect, 22f, 22f, qrCardBorderPaint)

        // डावीकडे Play Store QR कोड
        val qrSize = 166
        val qrLeft = leftMargin + 20f
        val qrTop = topY + (cardHeight - qrSize) / 2f
        val qrFrameRect = RectF(qrLeft - 4f, qrTop - 4f, qrLeft + qrSize + 4f, qrTop + qrSize + 4f)
        val qrFramePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(qrFrameRect, 12f, 12f, qrFramePaint)

        val appPkg = context.packageName.ifBlank { "com.marathi.vedcalendar" }
        val playStoreUrl = "https://play.google.com/store/apps/details?id=$appPkg"
        val qrBitmap = generateQrBitmap(playStoreUrl, qrSize)
        if (qrBitmap != null) {
            canvas.drawBitmap(qrBitmap, qrLeft, qrTop, null)
        }

        // उजवीकडे गोलाकार अ‍ॅप आयकॉन + अ‍ॅप नाव (पर्याय १)
        val iconSize = 124
        val iconLeft = rightMargin - 22f - iconSize
        val iconTop = topY + 26f
        val iconCenterX = iconLeft + iconSize / 2f
        val iconCenterY = iconTop + iconSize / 2f
        val iconRadius = iconSize / 2f

        val appIconBitmap = loadAppIconBitmap(context, iconSize)
        if (appIconBitmap != null) {
            val clipPath = Path().apply {
                addCircle(iconCenterX, iconCenterY, iconRadius, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(appIconBitmap, iconLeft, iconTop, null)
            canvas.restore()
        }
        val iconBorderPaint = Paint().apply {
            color = Color.parseColor(borderColorHex)
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            isAntiAlias = true
        }
        canvas.drawCircle(iconCenterX, iconCenterY, iconRadius, iconBorderPaint)

        val iconCaptionPaint = Paint().apply {
            color = Color.parseColor(accentTextColorHex)
            textSize = 19.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("वेद दिनदर्शिका", iconCenterX, iconTop + iconSize + 28f, iconCaptionPaint)

        // मध्यभागी ठळक डाउनलोड संदेश + Google Play बॅज
        val ctaLeft = qrLeft + qrSize + 18f
        canvas.save()
        canvas.translate(ctaLeft, topY + 24f)
        ctaTitleLayout.draw(canvas)
        canvas.restore()

        val ctaSubY = topY + 30f + ctaTitleLayout.height + 24f
        val ctaSubPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 21.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("QR स्कॅन करा • मोफत मराठी ॲप", ctaLeft, ctaSubY, ctaSubPaint)

        val badgeTop = ctaSubY + 14f
        val badgeRect = RectF(ctaLeft, badgeTop, ctaLeft + 248f, badgeTop + 38f)
        val badgeBgPaint = Paint().apply {
            color = Color.parseColor("#15803D")
            isAntiAlias = true
        }
        canvas.drawRoundRect(badgeRect, 10f, 10f, badgeBgPaint)

        val badgeTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("▶ Google Play Store", badgeRect.centerX(), badgeTop + 26f, badgeTextPaint)
    }

    /**
     * १. पंचांग, सुविचार व दिनविशेष स्टेटस इमेज जनरेटर (डिझाइन १: रॉयल मराठमोळी मरून-सोनेरी)
     */
    fun generateAndShareStatus(
        context: Context,
        day: CalendarDay,
        monthName: String,
        senderName: String? = null,
        isWhatsAppOnly: Boolean = false
    ) {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = getTimeOfDayGreeting(currentHour)

        val bitmap = renderDailyPanchangBitmap(
            context = context,
            day = day,
            monthName = monthName,
            senderName = senderName,
            timeGreeting = timeGreeting
        )

        val rawShareText = String.format(
            context.getString(R.string.status_share_template),
            day.dayMarathi,
            monthName,
            day.yearMarathi,
            day.dayOfWeek,
            day.tithi ?: "",
            if (day.safeFestivals.isNotEmpty()) context.getString(R.string.status_festival_line, day.safeFestivals.joinToString(", ")) else "",
            day.suvichar,
            timeGreeting.shareMessage
        ).replace("\n\n\n", "\n\n")

        val finalShareText = if (!senderName.isNullOrBlank()) {
            "$rawShareText\n\nशुभेच्छुक: ${senderName.trim()}"
        } else {
            rawShareText
        }

        dispatchShare(
            context = context,
            bitmap = bitmap,
            fileName = "panchang_status.png",
            shareText = finalShareText,
            isWhatsAppOnly = isWhatsAppOnly
        )
    }

    internal fun renderDailyPanchangBitmap(
        context: Context,
        day: CalendarDay,
        monthName: String,
        senderName: String? = null,
        timeGreeting: TimeOfDayGreeting = getTimeOfDayGreeting(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    ): Bitmap {
        val hasSender = !senderName.isNullOrBlank()
        val width = 1080
        val leftMargin = 80f
        val rightMargin = width - 80f
        val contentWidth = (rightMargin - leftMargin).toInt() // 920

        // १. आजचे दिनविशेष Layout (Universal for festivals, Ekadashi, Mahaparinirvan Din, Punyatithi)
        val hasDinvishesh = day.safeFestivals.isNotEmpty()
        val festItemPaint = TextPaint().apply {
            color = Color.parseColor("#FEF08A")
            textSize = if (day.safeFestivals.size > 5) 26f else if (day.safeFestivals.size > 3) 29f else 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val festStr = day.safeFestivals.joinToString("  •  ")
        val festLayout = if (hasDinvishesh) {
            StaticLayout.Builder.obtain(
                festStr,
                0,
                festStr.length,
                festItemPaint,
                contentWidth - 60
            ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        } else null
        val dinBoxHeight = if (festLayout != null) (70f + festLayout.height + 24f) else 0f

        // २. पंचांग २×३ ग्रिड उंची
        val panchangTileHeight = 104f
        val panchangGap = 14f
        val panchangOuterPad = 18f
        val panchangBoxHeight = panchangOuterPad * 2 + (panchangTileHeight * 3) + (panchangGap * 2) // 376f

        // ३. आजचा सुविचार Layout
        val quoteTextPaint = TextPaint().apply {
            color = Color.parseColor("#FFFBEB")
            textSize = 30f
            isAntiAlias = true
        }
        val quoteDisplayText = "“${day.suvichar}”"
        val quoteLayout = StaticLayout.Builder.obtain(
            quoteDisplayText,
            0,
            quoteDisplayText.length,
            quoteTextPaint,
            contentWidth - 76
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        val quoteBoxHeight = 68f + quoteLayout.height + 24f

        // ४. शुभेच्छुक पट्टी उंची
        val senderBoxHeight = if (hasSender) 88f else 0f
        val senderSpacing = if (hasSender) 24f else 0f

        // ५. QR कोड + अ‍ॅप आयकॉन + डाउनलोड संदेश कार्ड उंची
        val ctaTitleLayout = prepareQrCtaLayout(contentWidth, "#7F1D1D")
        val qrCardHeight = computeQrCardHeight(ctaTitleLayout)

        // ६. वेळेनुसार शुभेच्छा फुटर Layout
        val footerWishPaint = TextPaint().apply {
            color = Color.parseColor("#7DD3FC")
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val footerWishLayout = StaticLayout.Builder.obtain(
            timeGreeting.cardFooter,
            0,
            timeGreeting.cardFooter.length,
            footerWishPaint,
            contentWidth
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

        val heroTop = 216f
        val heroHeight = 360f
        var calcY = heroTop + heroHeight + 24f
        if (hasDinvishesh) calcY += dinBoxHeight + 24f
        calcY += panchangBoxHeight + 24f
        calcY += quoteBoxHeight + 24f
        calcY += senderBoxHeight + senderSpacing
        calcY += qrCardHeight + 30f
        calcY += footerWishLayout.height + 104f

        val height = maxOf(1580, calcY.toInt())
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // पार्श्वभूमी (Royal Maroon-Crimson Gradient + Top Golden Radial Glow)
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(
                    Color.parseColor("#6E0D1B"),
                    Color.parseColor("#4A0712"),
                    Color.parseColor("#2B030A")
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val glowPaint = Paint().apply {
            shader = RadialGradient(
                width / 2f, 240f, 520f,
                Color.parseColor("#28FFD54F"),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 760f, glowPaint)

        // दुहेरी सुवर्ण पारंपरिक बॉर्डर
        val outerBorderPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            style = Paint.Style.STROKE
            strokeWidth = 6f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 32f, 32f, outerBorderPaint)

        val innerBorderPaint = Paint().apply {
            color = Color.parseColor("#8CFFDF6B")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 22f, 22f, innerBorderPaint)

        // १. हेडर (॥ वेद दिनदर्शिका ॥)
        val headerPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            setShadowLayer(6f, 0f, 3f, Color.parseColor("#66000000"))
        }
        canvas.drawText(context.getString(R.string.status_header_title), width / 2f, 122f, headerPaint)

        val subHeaderPaint = Paint().apply {
            color = Color.parseColor("#FDE68A")
            textSize = 31f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_subheader_title), width / 2f, 174f, subHeaderPaint)

        // २. मध्यभागी क्रीम तारीख कार्ड (Elevated Cream Card + Crimson-Amber Top Ribbon)
        val heroRect = RectF(leftMargin, heroTop, rightMargin, heroTop + heroHeight)
        val heroBgPaint = Paint().apply {
            shader = LinearGradient(
                leftMargin, heroTop, leftMargin, heroTop + heroHeight,
                Color.parseColor("#FFFDF5"),
                Color.parseColor("#FEF3C7"),
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawRoundRect(heroRect, 28f, 28f, heroBgPaint)

        val ribbonRect = RectF(leftMargin, heroTop, rightMargin, heroTop + 76f)
        val ribbonPath = Path().apply {
            addRoundRect(
                ribbonRect,
                floatArrayOf(28f, 28f, 28f, 28f, 0f, 0f, 0f, 0f),
                Path.Direction.CW
            )
        }
        val ribbonPaint = Paint().apply {
            shader = LinearGradient(
                leftMargin, heroTop, rightMargin, heroTop,
                intArrayOf(
                    Color.parseColor("#991B1B"),
                    Color.parseColor("#B45309"),
                    Color.parseColor("#991B1B")
                ),
                null,
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawPath(ribbonPath, ribbonPaint)

        val heroBorderPaint = Paint().apply {
            color = Color.parseColor("#F59E0B")
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(heroRect, 28f, 28f, heroBorderPaint)

        val ribbonTextPaint = Paint().apply {
            color = Color.parseColor("#FEF08A")
            textSize = 33f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val tithiLabel = day.tithi?.takeIf { it.isNotBlank() } ?: ""
        val ribbonLabel = if (tithiLabel.isNotBlank()) "${day.dayOfWeek}  •  $tithiLabel" else day.dayOfWeek
        canvas.drawText(ribbonLabel, width / 2f, heroTop + 49f, ribbonTextPaint)

        val dateNumberPaint = Paint().apply {
            color = Color.parseColor("#7F1D1D")
            textSize = 165f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(day.dayMarathi, width / 2f, heroTop + 244f, dateNumberPaint)

        val dateMonthPaint = Paint().apply {
            color = Color.parseColor("#9A3412")
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("$monthName ${day.yearMarathi}", width / 2f, heroTop + 318f, dateMonthPaint)

        var currentY = heroTop + heroHeight + 24f

        // ३. आजचे दिनविशेष बॉक्स (Universal Header)
        if (festLayout != null) {
            val dinRect = RectF(leftMargin, currentY, rightMargin, currentY + dinBoxHeight)
            val dinBgPaint = Paint().apply {
                color = Color.parseColor("#24FFF3C7")
                isAntiAlias = true
            }
            canvas.drawRoundRect(dinRect, 22f, 22f, dinBgPaint)

            val dinBorderPaint = Paint().apply {
                color = Color.parseColor("#80FDE047")
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                isAntiAlias = true
            }
            canvas.drawRoundRect(dinRect, 22f, 22f, dinBorderPaint)

            val festHeaderPaint = Paint().apply {
                color = Color.parseColor("#FBBF24")
                textSize = 33f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText(context.getString(R.string.status_festivals_header), width / 2f, currentY + 46f, festHeaderPaint)

            canvas.save()
            canvas.translate(leftMargin + 30f, currentY + 68f)
            festLayout.draw(canvas)
            canvas.restore()

            currentY += dinBoxHeight + 24f
        }

        // ४. विस्तृत पंचांग २×३ ग्रिड बॉक्स
        val panchangRect = RectF(leftMargin, currentY, rightMargin, currentY + panchangBoxHeight)
        val panchangOuterBg = Paint().apply {
            color = Color.parseColor("#8C140408")
            isAntiAlias = true
        }
        canvas.drawRoundRect(panchangRect, 22f, 22f, panchangOuterBg)

        val panchangOuterStroke = Paint().apply {
            color = Color.parseColor("#4DFFD54F")
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        canvas.drawRoundRect(panchangRect, 22f, 22f, panchangOuterStroke)

        val tileBgPaint = Paint().apply {
            color = Color.parseColor("#12FFFFFF")
            isAntiAlias = true
        }
        val tileLabelPaint = Paint().apply {
            color = Color.parseColor("#FCD34D")
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val tileValuePaint = Paint().apply {
            color = Color.parseColor("#F8FAFC")
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val tileWidth = (contentWidth - panchangOuterPad * 2 - panchangGap) / 2f
        val nakshatraText = day.displayNakshatra.ifBlank { "-" }
        val yogaText = day.displayYoga.ifBlank { "-" }
        val karanaText = day.displayKarana.ifBlank { "-" }
        val moonOrAbhijitLabel = if (!day.moonrise.isNullOrBlank()) "🌙 चंद्रोदय" else "🕰️ अभिजित मुहूर्त"
        val moonOrAbhijitVal = day.moonrise?.takeIf { it.isNotBlank() } ?: day.abhijitMuhurat

        val panchangItems = listOf(
            "🌅 सूर्योदय / सूर्यास्त" to "${day.safeSunrise} ते ${day.safeSunset}",
            "⭐ नक्षत्र / चंद्ररास" to "$nakshatraText • ${day.displayRashi}",
            "🟢 अमृत काळ" to day.amritKaal,
            "🔴 राहुकाळ" to day.rahukaal,
            "✨ योग / करण" to "$yogaText • $karanaText",
            moonOrAbhijitLabel to moonOrAbhijitVal
        )

        panchangItems.forEachIndexed { index, (lbl, value) ->
            val row = index / 2
            val col = index % 2
            val tileLeft = leftMargin + panchangOuterPad + col * (tileWidth + panchangGap)
            val tileTop = currentY + panchangOuterPad + row * (panchangTileHeight + panchangGap)
            val tileRect = RectF(tileLeft, tileTop, tileLeft + tileWidth, tileTop + panchangTileHeight)
            canvas.drawRoundRect(tileRect, 14f, 14f, tileBgPaint)

            canvas.drawText(lbl, tileLeft + 18f, tileTop + 40f, tileLabelPaint)
            tileValuePaint.textSize = when {
                value.length > 22 -> 22f
                value.length > 17 -> 24f
                else -> 27f
            }
            canvas.drawText(value, tileLeft + 18f, tileTop + 80f, tileValuePaint)
        }

        currentY += panchangBoxHeight + 24f

        // ५. आजचा सुविचार कार्ड (Golden Left Accent Bar)
        val quoteRect = RectF(leftMargin, currentY, rightMargin, currentY + quoteBoxHeight)
        val quoteBgPaint = Paint().apply {
            shader = LinearGradient(
                leftMargin, currentY, rightMargin, currentY + quoteBoxHeight,
                Color.parseColor("#59B45309"),
                Color.parseColor("#8C7F1D1D"),
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawRoundRect(quoteRect, 20f, 20f, quoteBgPaint)

        val quoteClipPath = Path().apply {
            addRoundRect(quoteRect, 20f, 20f, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(quoteClipPath)
        val accentBarPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            isAntiAlias = true
        }
        canvas.drawRect(leftMargin, currentY, leftMargin + 10f, currentY + quoteBoxHeight, accentBarPaint)
        canvas.restore()

        val quoteHeaderPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_suvichar_header), leftMargin + 34f, currentY + 46f, quoteHeaderPaint)

        canvas.save()
        canvas.translate(leftMargin + 34f, currentY + 66f)
        quoteLayout.draw(canvas)
        canvas.restore()

        currentY += quoteBoxHeight + 24f

        // ६. शुभेच्छुक बॅनर (जर नाव दिले असेल तर)
        if (hasSender) {
            val senderRect = RectF(leftMargin, currentY, rightMargin, currentY + senderBoxHeight)
            val senderBgPaint = Paint().apply {
                shader = LinearGradient(
                    leftMargin, currentY, rightMargin, currentY,
                    intArrayOf(
                        Color.parseColor("#B45309"),
                        Color.parseColor("#F59E0B"),
                        Color.parseColor("#B45309")
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                isAntiAlias = true
            }
            canvas.drawRoundRect(senderRect, 18f, 18f, senderBgPaint)

            val senderPaint = Paint().apply {
                color = Color.WHITE
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText("शुभेच्छुक: ${senderName.trim()}", width / 2f, currentY + 56f, senderPaint)
            currentY += senderBoxHeight + 24f
        }

        // ७. Play Store QR कोड + अ‍ॅप आयकॉन + ठळक डाउनलोड संदेश कार्ड (पर्याय १)
        drawQrDownloadCard(
            canvas = canvas,
            context = context,
            leftMargin = leftMargin,
            rightMargin = rightMargin,
            topY = currentY,
            cardHeight = qrCardHeight,
            ctaTitleLayout = ctaTitleLayout,
            borderColorHex = "#F59E0B",
            accentTextColorHex = "#7F1D1D"
        )

        // ८. वेळेनुसार डायनॅमिक शुभेच्छा फुटर + अ‍ॅप नाव
        val footerTop = height - (footerWishLayout.height + 100f)
        canvas.save()
        canvas.translate(leftMargin, footerTop)
        footerWishLayout.draw(canvas)
        canvas.restore()

        val wmPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 23f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_footer_app_name), width / 2f, height - 62f, wmPaint)

        return bitmap
    }

    /**
     * २. सण / उत्सव / जयंती व महापरिनिर्वाण विशेष बॅनर (स्टाइल १A + पर्याय १ QR व अ‍ॅप आयकॉन)
     */
    fun generateAndShareFestivalBanner(
        context: Context,
        day: CalendarDay,
        monthName: String,
        festivalTitle: String,
        customGreeting: String? = null,
        senderName: String? = null,
        isWhatsAppOnly: Boolean = false,
        customSalutation: String? = null,
        userSentimentOverride: EventSentimentType? = null
    ) {
        val honorific = EventHonorificEngine.analyze(festivalTitle, userSentimentOverride)
        val isTribute = honorific.sentimentType == EventSentimentType.TRIBUTE
        val isNational = honorific.sentimentType == EventSentimentType.NATIONAL_DAY
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = getTimeOfDayGreeting(currentHour)

        val salutationText = customSalutation?.takeIf { it.isNotBlank() } ?: honorific.bannerHeaderLine
        val finalGreeting = customGreeting?.takeIf { it.isNotBlank() } ?: honorific.defaultGreetingText

        val bitmap = renderFestivalBannerBitmap(
            context = context,
            day = day,
            monthName = monthName,
            festivalTitle = festivalTitle,
            salutationText = salutationText,
            finalGreeting = finalGreeting,
            senderName = senderName,
            honorific = honorific,
            timeGreeting = timeGreeting
        )

        val shareCaption = buildFestivalShareCaption(
            salutationText = salutationText,
            finalGreeting = finalGreeting,
            day = day,
            monthName = monthName,
            senderName = senderName,
            isTribute = isTribute,
            isNational = isNational,
            timeGreeting = timeGreeting,
            packageName = context.packageName
        )

        dispatchShare(
            context = context,
            bitmap = bitmap,
            fileName = "festival_greeting.png",
            shareText = shareCaption,
            isWhatsAppOnly = isWhatsAppOnly
        )
    }

    internal fun buildFestivalShareCaption(
        salutationText: String,
        finalGreeting: String,
        day: CalendarDay,
        monthName: String,
        senderName: String?,
        isTribute: Boolean,
        isNational: Boolean,
        timeGreeting: TimeOfDayGreeting,
        packageName: String
    ): String {
        val symbolEmoji = if (isTribute) "🌸" else if (isNational) "🇮🇳" else "🪔"
        return buildString {
            appendLine("$symbolEmoji $salutationText $symbolEmoji")
            appendLine()
            appendLine(finalGreeting)
            appendLine()
            appendLine("📅 तारीख: ${day.dayMarathi} $monthName ${day.yearMarathi} (${day.dayOfWeek})")
            appendLine("✨ तिथी: ${day.tithi ?: ""}")
            if (!senderName.isNullOrBlank()) {
                val label = if (isTribute) "विनम्र अभिवादक" else "शुभेच्छुक"
                appendLine()
                appendLine("$label: ${senderName.trim()}")
            }
            appendLine()
            appendLine(timeGreeting.shareMessage)
            appendLine()
            appendLine("📲 *अचूक पंचांग व दिनविशेषांसाठी लगेच डाउनलोड करा:*")
            append("https://play.google.com/store/apps/details?id=$packageName")
        }
    }

    internal fun renderFestivalBannerBitmap(
        context: Context,
        day: CalendarDay,
        monthName: String,
        festivalTitle: String,
        salutationText: String,
        finalGreeting: String,
        senderName: String? = null,
        honorific: EventHonorificInfo = EventHonorificEngine.analyze(festivalTitle),
        timeGreeting: TimeOfDayGreeting = getTimeOfDayGreeting(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    ): Bitmap {
        val isTribute = honorific.sentimentType == EventSentimentType.TRIBUTE
        val isNational = honorific.sentimentType == EventSentimentType.NATIONAL_DAY
        val hasSender = !senderName.isNullOrBlank()

        val width = 1080
        val leftMargin = 80f
        val rightMargin = width - 80f
        val contentWidth = (rightMargin - leftMargin).toInt() // 920

        val accentBorderHex = if (isTribute) "#60A5FA" else "#F59E0B"
        val outerBorderHex = if (isTribute) "#93C5FD" else "#FFD54F"
        val innerBorderHex = if (isTribute) "#7393C5FD" else "#8CFFDF6B"
        val titleTextHex = if (isTribute || isNational) "#0F172A" else "#7F1D1D"
        val salutationTextHex = if (isTribute || isNational) "#1E3A8A" else "#9A3412"
        val ctaTitleHex = if (isTribute || isNational) "#1E3A8A" else "#7F1D1D"

        // १. सण / महापुरुषाचे नाव Layout
        val festNamePaint = TextPaint().apply {
            color = Color.parseColor(titleTextHex)
            textSize = when {
                festivalTitle.length > 36 -> 44f
                festivalTitle.length > 22 -> 52f
                else -> 62f
            }
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val festTitleLayout = StaticLayout.Builder.obtain(
            festivalTitle,
            0,
            festivalTitle.length,
            festNamePaint,
            contentWidth - 64
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

        // २. आदरार्थी शुभेच्छा / अभिवादन ओळ Layout
        val salutationPaint = TextPaint().apply {
            color = Color.parseColor(salutationTextHex)
            textSize = if (salutationText.length > 42) 32f else 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val salutationLayout = StaticLayout.Builder.obtain(
            salutationText,
            0,
            salutationText.length,
            salutationPaint,
            contentWidth - 64
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

        val heroTop = 216f
        val ribbonHeight = 76f
        val heroHeight = ribbonHeight + 36f + festTitleLayout.height + 16f + salutationLayout.height + 36f

        // ३. सदिच्छा / आदरांजली संदेश Layout
        val msgPaint = TextPaint().apply {
            color = Color.parseColor("#FFFBEB")
            textSize = 32f
            isAntiAlias = true
        }
        val msgLayout = StaticLayout.Builder.obtain(
            finalGreeting,
            0,
            finalGreeting.length,
            msgPaint,
            contentWidth - 76
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        val msgBoxHeight = 82f + msgLayout.height + 30f

        // ४. शुभेच्छुक / अभिवादक कार्ड उंची
        val senderBoxHeight = if (hasSender) 128f else 0f
        val senderSpacing = if (hasSender) 24f else 0f

        // ५. QR कोड + अ‍ॅप आयकॉन कार्ड
        val ctaTitleLayout = prepareQrCtaLayout(contentWidth, ctaTitleHex)
        val qrCardHeight = computeQrCardHeight(ctaTitleLayout)

        // ६. वेळेनुसार फुटर
        val footerWishPaint = TextPaint().apply {
            color = Color.parseColor("#7DD3FC")
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val footerWishLayout = StaticLayout.Builder.obtain(
            timeGreeting.cardFooter,
            0,
            timeGreeting.cardFooter.length,
            footerWishPaint,
            contentWidth
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

        val calcY = heroTop + heroHeight + 24f + msgBoxHeight + 24f +
            senderBoxHeight + senderSpacing + qrCardHeight + 30f + footerWishLayout.height + 104f
        val height = maxOf(1540, calcY.toInt())

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // पार्श्वभूमी Gradient (Celebration: Royal Maroon / Tribute: Deep Royal Navy / National: Navy)
        val bgColors = when {
            isTribute -> intArrayOf(
                Color.parseColor("#0F234B"),
                Color.parseColor("#0A1736"),
                Color.parseColor("#060D21")
            )
            isNational -> intArrayOf(
                Color.parseColor("#163A82"),
                Color.parseColor("#0C1F4D"),
                Color.parseColor("#060F26")
            )
            else -> intArrayOf(
                Color.parseColor("#6E0D1B"),
                Color.parseColor("#4A0712"),
                Color.parseColor("#2B030A")
            )
        }
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                bgColors,
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val glowPaint = Paint().apply {
            shader = RadialGradient(
                width / 2f, 240f, 520f,
                Color.parseColor(if (isTribute) "#2638BDF8" else "#28FFD54F"),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 760f, glowPaint)

        // दुहेरी पारंपरिक बॉर्डर
        val outerBorderPaint = Paint().apply {
            color = Color.parseColor(outerBorderHex)
            style = Paint.Style.STROKE
            strokeWidth = 6f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 32f, 32f, outerBorderPaint)

        val innerBorderPaint = Paint().apply {
            color = Color.parseColor(innerBorderHex)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 22f, 22f, innerBorderPaint)

        // शीर्ष मंगलाचरण + ॥ वेद दिनदर्शिका ॥
        val mangalPaint = Paint().apply {
            color = Color.parseColor(if (isTribute) "#FDE68A" else "#FFD54F")
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(honorific.mangalacharan, width / 2f, 118f, mangalPaint)

        val brandSubPaint = Paint().apply {
            color = Color.parseColor(if (isTribute) "#BAE6FD" else "#FDE68A")
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_header_title), width / 2f, 168f, brandSubPaint)

        // मध्यवर्ती क्रीम हिरो कार्ड (स्टाइल १A)
        val heroRect = RectF(leftMargin, heroTop, rightMargin, heroTop + heroHeight)
        val heroBgPaint = Paint().apply {
            shader = LinearGradient(
                leftMargin, heroTop, leftMargin, heroTop + heroHeight,
                Color.parseColor(if (isTribute) "#F8FAFC" else "#FFFDF5"),
                Color.parseColor(if (isTribute) "#EFF6FF" else "#FEF3C7"),
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawRoundRect(heroRect, 28f, 28f, heroBgPaint)

        val ribbonRect = RectF(leftMargin, heroTop, rightMargin, heroTop + ribbonHeight)
        val ribbonPath = Path().apply {
            addRoundRect(
                ribbonRect,
                floatArrayOf(28f, 28f, 28f, 28f, 0f, 0f, 0f, 0f),
                Path.Direction.CW
            )
        }
        val ribbonColors = if (isTribute || isNational) {
            intArrayOf(Color.parseColor("#1E3A8A"), Color.parseColor("#1D4ED8"), Color.parseColor("#1E3A8A"))
        } else {
            intArrayOf(Color.parseColor("#991B1B"), Color.parseColor("#B45309"), Color.parseColor("#991B1B"))
        }
        val ribbonPaint = Paint().apply {
            shader = LinearGradient(leftMargin, heroTop, rightMargin, heroTop, ribbonColors, null, Shader.TileMode.CLAMP)
            isAntiAlias = true
        }
        canvas.drawPath(ribbonPath, ribbonPaint)

        val heroBorderPaint = Paint().apply {
            color = Color.parseColor(accentBorderHex)
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(heroRect, 28f, 28f, heroBorderPaint)

        val ribbonTextPaint = Paint().apply {
            color = Color.parseColor(if (isTribute) "#E0F2FE" else "#FEF08A")
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val tithiPart = day.tithi?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
        canvas.drawText(
            "${day.dayMarathi} $monthName ${day.yearMarathi} • ${day.dayOfWeek}$tithiPart",
            width / 2f,
            heroTop + 48f,
            ribbonTextPaint
        )

        val festY = heroTop + ribbonHeight + 36f
        canvas.save()
        canvas.translate(leftMargin + 32f, festY)
        festTitleLayout.draw(canvas)
        canvas.restore()

        val salY = festY + festTitleLayout.height + 16f
        canvas.save()
        canvas.translate(leftMargin + 32f, salY)
        salutationLayout.draw(canvas)
        canvas.restore()

        var currentY = heroTop + heroHeight + 24f

        // शुभेच्छा / आदरांजली संदेश कार्ड
        val msgRect = RectF(leftMargin, currentY, rightMargin, currentY + msgBoxHeight)
        val msgBgPaint = Paint().apply {
            val startC = if (isTribute || isNational) Color.parseColor("#661E3A8A") else Color.parseColor("#59B45309")
            val endC = if (isTribute || isNational) Color.parseColor("#990F172A") else Color.parseColor("#8C7F1D1D")
            shader = LinearGradient(leftMargin, currentY, rightMargin, currentY + msgBoxHeight, startC, endC, Shader.TileMode.CLAMP)
            isAntiAlias = true
        }
        canvas.drawRoundRect(msgRect, 20f, 20f, msgBgPaint)

        val msgStrokePaint = Paint().apply {
            color = Color.parseColor(if (isTribute) "#6693C5FD" else "#73FDE047")
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        canvas.drawRoundRect(msgRect, 20f, 20f, msgStrokePaint)

        val msgClipPath = Path().apply { addRoundRect(msgRect, 20f, 20f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(msgClipPath)
        val msgBarPaint = Paint().apply { color = Color.parseColor(outerBorderHex) }
        canvas.drawRect(leftMargin, currentY, leftMargin + 10f, currentY + msgBoxHeight, msgBarPaint)
        canvas.restore()

        val msgHeaderPaint = Paint().apply {
            color = Color.parseColor(if (isTribute) "#FDE68A" else "#FFD54F")
            textSize = 33f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val headerIconText = when {
            isTribute -> "🌸  पावन स्मृतीस शतशः प्रणाम  🌸"
            isNational -> "🇮🇳  जय हिंद • वंदे मातरम्  🇮🇳"
            else -> "🪔  शुभं भवतु  🪔"
        }
        canvas.drawText(headerIconText, width / 2f, currentY + 52f, msgHeaderPaint)

        canvas.save()
        canvas.translate(leftMargin + 38f, currentY + 80f)
        msgLayout.draw(canvas)
        canvas.restore()

        currentY += msgBoxHeight + 24f

        // शुभेच्छुक / विनम्र अभिवादक कार्ड
        if (hasSender) {
            val senderRect = RectF(leftMargin, currentY, rightMargin, currentY + senderBoxHeight)
            val senderColors = if (isTribute) {
                intArrayOf(Color.parseColor("#1E3A8A"), Color.parseColor("#2563EB"), Color.parseColor("#1E3A8A"))
            } else {
                intArrayOf(Color.parseColor("#B45309"), Color.parseColor("#F59E0B"), Color.parseColor("#B45309"))
            }
            val senderBgPaint = Paint().apply {
                shader = LinearGradient(leftMargin, currentY, rightMargin, currentY, senderColors, null, Shader.TileMode.CLAMP)
                isAntiAlias = true
            }
            canvas.drawRoundRect(senderRect, 20f, 20f, senderBgPaint)

            val senderLabelPaint = Paint().apply {
                color = Color.parseColor(if (isTribute) "#DBEAFE" else "#FEF3C7")
                textSize = 25f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val senderBadgeText = if (isTribute) "विनम्र अभिवादक" else "शुभेच्छुक"
            canvas.drawText(senderBadgeText, width / 2f, currentY + 42f, senderLabelPaint)

            val senderNamePaint = Paint().apply {
                color = Color.WHITE
                textSize = 42f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText(senderName?.trim() ?: "", width / 2f, currentY + 98f, senderNamePaint)
            currentY += senderBoxHeight + 24f
        }

        // Play Store QR कोड + अ‍ॅप आयकॉन कार्ड (पर्याय १)
        drawQrDownloadCard(
            canvas = canvas,
            context = context,
            leftMargin = leftMargin,
            rightMargin = rightMargin,
            topY = currentY,
            cardHeight = qrCardHeight,
            ctaTitleLayout = ctaTitleLayout,
            borderColorHex = accentBorderHex,
            accentTextColorHex = ctaTitleHex
        )

        // वेळेनुसार डायनॅमिक शुभेच्छा फुटर + अ‍ॅप नाव
        val footerTop = height - (footerWishLayout.height + 100f)
        canvas.save()
        canvas.translate(leftMargin, footerTop)
        footerWishLayout.draw(canvas)
        canvas.restore()

        val wmPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 23f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_footer_app_name), width / 2f, height - 62f, wmPaint)

        return bitmap
    }

    private fun dispatchShare(
        context: Context,
        bitmap: Bitmap,
        fileName: String,
        shareText: String,
        isWhatsAppOnly: Boolean
    ) {
        try {
            val cachePath = File(context.cacheDir, "images").apply { mkdirs() }
            val file = File(cachePath, fileName)
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (isWhatsAppOnly) {
                    val pm = context.packageManager
                    val hasNormalWa = try { pm.getPackageInfo("com.whatsapp", 0); true } catch (_: Exception) { false }
                    val hasBusinessWa = try { pm.getPackageInfo("com.whatsapp.w4b", 0); true } catch (_: Exception) { false }
                    if (hasNormalWa) {
                        setPackage("com.whatsapp")
                    } else if (hasBusinessWa) {
                        setPackage("com.whatsapp.w4b")
                    }
                }
            }

            val chooser = Intent.createChooser(shareIntent, context.getString(R.string.status_share_chooser_title))
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            android.util.Log.e("StatusShare", "Failed to share image", e)
        }
    }
}
