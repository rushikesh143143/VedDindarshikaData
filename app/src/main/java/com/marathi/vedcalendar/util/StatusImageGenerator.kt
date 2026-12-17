package com.marathi.vedcalendar.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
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

    internal fun getTimeOfDayGreeting(
        hourOfDay: Int,
        isEnglish: Boolean = LanguageManager.isEnglish(),
        isHindi: Boolean = LanguageManager.isHindi()
    ): TimeOfDayGreeting {
        if (isEnglish) {
            return when (hourOfDay) {
                in 4..11 -> TimeOfDayGreeting(
                    cardFooter = "🌸 Good Morning! Wishing you a joyful and blessed day! 🌸",
                    shareMessage = "🙏 Good Morning! Wishing you a wonderful and auspicious day ahead."
                )
                in 12..16 -> TimeOfDayGreeting(
                    cardFooter = "☀️ Good Afternoon! May the rest of your day be peaceful and successful! ☀️",
                    shareMessage = "🙏 Good Afternoon! Wishing you a pleasant and productive rest of the day."
                )
                in 17..19 -> TimeOfDayGreeting(
                    cardFooter = "🌇 Good Evening! Wishing you a calm and joyful evening! 🌇",
                    shareMessage = "🙏 Good Evening! May your evening be serene, blessed, and joyful."
                )
                else -> TimeOfDayGreeting(
                    cardFooter = "🌙 Good Night! Wishing you peaceful sleep and sweet dreams! 🌙",
                    shareMessage = "🙏 Good Night! Wishing you a calm and restful night."
                )
            }
        }
        if (isHindi) {
            return when (hourOfDay) {
                in 4..11 -> TimeOfDayGreeting(
                    cardFooter = "🌸 शुभ प्रभात! आपका दिन मंगलमय और आनंददायी हो! 🌸",
                    shareMessage = "🙏 शुभ प्रभात! आपका आज का दिन आनंददायी व मंगलमय हो।"
                )
                in 12..16 -> TimeOfDayGreeting(
                    cardFooter = "☀️ शुभ दोपहर! आपका शेष दिन सुखद व सफल हो! ☀️",
                    shareMessage = "🙏 शुभ दोपहर! आपका शेष दिन सुखमय व सफल हो।"
                )
                in 17..19 -> TimeOfDayGreeting(
                    cardFooter = "🌇 शुभ संध्या! आपकी शाम शांत व आनंदमयी हो! 🌇",
                    shareMessage = "🙏 शुभ संध्या! आपकी शाम शांत, मंगलमय व आनंददायी हो।"
                )
                else -> TimeOfDayGreeting(
                    cardFooter = "🌙 शुभ रात्रि! शांत निद्रा व सुखद स्वप्नों की शुभकामनाएं! 🌙",
                    shareMessage = "🙏 शुभ रात्रि! आपकी रात्रि शांत व विश्रामदायक हो।"
                )
            }
        }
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
            val lang = LanguageManager.getSelectedLanguage(context)
            val primaryRes = AppIconManager.getStatusCardLogoRes(lang)
            val fallbackRes = AppIconManager.getStatusCardLogoFallbackRes(lang)
            val drawable = ContextCompat.getDrawable(context, primaryRes)
                ?: ContextCompat.getDrawable(context, fallbackRes)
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

    private fun prepareQrCtaLayout(context: Context, contentWidth: Int, titleColorHex: String): StaticLayout {
        val ctaTitlePaint = TextPaint().apply {
            color = Color.parseColor(titleColorHex)
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val ctaTitleText = context.getString(R.string.status_qr_cta_title)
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
        canvas.drawText(context.getString(R.string.status_qr_app_short), iconCenterX, iconTop + iconSize + 28f, iconCaptionPaint)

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
        canvas.drawText(context.getString(R.string.status_qr_cta_sub), ctaLeft, ctaSubY, ctaSubPaint)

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
        val lCtx = LanguageManager.wrapContext(context)
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = getTimeOfDayGreeting(currentHour, LanguageManager.isEnglish(context), LanguageManager.isHindi(context))

        // दैनिक पंचांग शेअर करताना इमेज व मजकुरामध्ये 'शुभेच्छुक' नाव दाखवायचे नाही
        val bitmap = renderDailyPanchangBitmap(
            context = lCtx,
            day = day,
            monthName = monthName,
            senderName = null,
            timeGreeting = timeGreeting
        )

        val finalShareText = buildDailyPanchangShareText(
            context = lCtx,
            day = day,
            monthName = monthName,
            timeGreeting = timeGreeting
        )

        dispatchShare(
            context = lCtx,
            bitmap = bitmap,
            fileName = "panchang_status.png",
            shareText = finalShareText,
            isWhatsAppOnly = isWhatsAppOnly
        )
    }

    internal fun buildDailyPanchangShareText(
        context: Context,
        day: CalendarDay,
        monthName: String,
        timeGreeting: TimeOfDayGreeting
    ): String {
        val lCtx = LanguageManager.wrapContext(context)
        val pkg = context.packageName.ifBlank { "com.marathi.vedcalendar" }
        val tithiLine = day.tithi?.takeIf { it.isNotBlank() } ?: ""
        return buildString {
            appendLine(lCtx.getString(R.string.status_header_title))
            appendLine("📅 ${day.dayMarathi} $monthName ${day.yearMarathi} (${day.dayOfWeek})")
            if (tithiLine.isNotEmpty()) {
                appendLine(lCtx.getString(R.string.status_share_tithi_prefix, tithiLine))
            }
            if (day.safeFestivals.isNotEmpty()) {
                appendLine(lCtx.getString(R.string.status_festival_line, day.safeFestivals.joinToString(", ")))
            }
            appendLine()
            appendLine(lCtx.getString(R.string.status_share_suvichar_label))
            appendLine("\"${day.suvichar}\"")
            appendLine()
            appendLine(timeGreeting.shareMessage)
            appendLine()
            appendLine(lCtx.getString(R.string.status_share_download_cta))
            append("https://play.google.com/store/apps/details?id=$pkg")
        }
    }

    internal fun renderDailyPanchangBitmap(
        context: Context,
        day: CalendarDay,
        monthName: String,
        senderName: String? = null,
        timeGreeting: TimeOfDayGreeting = getTimeOfDayGreeting(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    ): Bitmap {
        val lCtx = LanguageManager.wrapContext(context)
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
        val ctaTitleLayout = prepareQrCtaLayout(lCtx, contentWidth, "#7F1D1D")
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
        canvas.drawText(lCtx.getString(R.string.status_header_title), width / 2f, 122f, headerPaint)

        val subHeaderPaint = Paint().apply {
            color = Color.parseColor("#FDE68A")
            textSize = 31f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(lCtx.getString(R.string.status_subheader_title), width / 2f, 174f, subHeaderPaint)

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
            canvas.drawText(lCtx.getString(R.string.status_festivals_header), width / 2f, currentY + 46f, festHeaderPaint)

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
        val moonOrAbhijitLabel = if (!day.moonrise.isNullOrBlank()) {
            lCtx.getString(R.string.status_panchang_moonrise)
        } else {
            lCtx.getString(R.string.status_panchang_abhijit)
        }
        val moonOrAbhijitVal = day.moonrise?.takeIf { it.isNotBlank() } ?: day.abhijitMuhurat

        val panchangItems = listOf(
            lCtx.getString(R.string.status_panchang_sunrise_sunset) to lCtx.getString(R.string.status_panchang_sunrise_sunset_val, day.safeSunrise, day.safeSunset),
            lCtx.getString(R.string.status_panchang_nakshatra_rashi) to "$nakshatraText • ${day.displayRashi}",
            lCtx.getString(R.string.status_panchang_amritkaal) to day.amritKaal,
            lCtx.getString(R.string.status_panchang_rahukaal) to day.rahukaal,
            lCtx.getString(R.string.status_panchang_yoga_karana) to "$yogaText • $karanaText",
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
        canvas.drawText(lCtx.getString(R.string.status_suvichar_header), leftMargin + 34f, currentY + 46f, quoteHeaderPaint)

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
            canvas.drawText(lCtx.getString(R.string.status_sender_prefix, senderName.trim()), width / 2f, currentY + 56f, senderPaint)
            currentY += senderBoxHeight + 24f
        }

        // ७. Play Store QR कोड + अ‍ॅप आयकॉन + ठळक डाउनलोड संदेश कार्ड (पर्याय १)
        drawQrDownloadCard(
            canvas = canvas,
            context = lCtx,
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
        canvas.drawText(lCtx.getString(R.string.status_footer_app_name), width / 2f, height - 62f, wmPaint)

        return bitmap
    }

    /**
     * २. सण / उत्सव / जयंती व महापरिनिर्वाण विशेष बॅनर (आधुनिक 1728×2466 px, 32-bit ARGB_8888 कार्ड)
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
        userSentimentOverride: EventSentimentType? = null,
        portraitBitmap: Bitmap? = null
    ) {
        val lCtx = LanguageManager.wrapContext(context)
        val isEn = LanguageManager.isEnglish(context)
        val isHi = LanguageManager.isHindi(context)
        val honorific = EventHonorificEngine.analyze(festivalTitle, userSentimentOverride, isEn)
        val isTribute = honorific.sentimentType == EventSentimentType.TRIBUTE
        val isNational = honorific.sentimentType == EventSentimentType.NATIONAL_DAY
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = getTimeOfDayGreeting(currentHour, isEn, isHi)

        val salutationText = customSalutation ?: honorific.mangalacharan
        val finalGreeting = customGreeting?.takeIf { it.isNotBlank() } ?: honorific.defaultGreetingText

        val bitmap = renderFestivalBannerBitmap(
            context = lCtx,
            day = day,
            monthName = monthName,
            festivalTitle = festivalTitle,
            salutationText = salutationText,
            finalGreeting = finalGreeting,
            senderName = senderName,
            honorific = honorific,
            portraitBitmap = portraitBitmap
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
            packageName = context.packageName,
            isEnglish = isEn,
            isHindi = isHi
        )

        dispatchShare(
            context = lCtx,
            bitmap = bitmap,
            fileName = "festival_greeting.png",
            shareText = shareCaption,
            isWhatsAppOnly = isWhatsAppOnly
        )
    }

    internal fun formatTitleWithDanda(rawTitle: String): String {
        val core = rawTitle.trim()
            .trimStart('॥', '।', '|', '!', ' ')
            .trimEnd('॥', '।', '|', '!', ' ')
            .trim()
        return if (core.isEmpty()) "" else "॥ $core ॥"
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
        packageName: String,
        isEnglish: Boolean = LanguageManager.isEnglish(),
        isHindi: Boolean = LanguageManager.isHindi()
    ): String {
        val formattedTitle = formatTitleWithDanda(salutationText)
        return buildString {
            if (formattedTitle.isNotEmpty()) {
                appendLine(formattedTitle)
                appendLine()
            }
            appendLine(finalGreeting)
            appendLine()
            if (isEnglish) {
                appendLine("📅 Date: ${day.dayMarathi} $monthName ${day.yearMarathi} (${day.dayOfWeek})")
                val t = day.tithi?.takeIf { it.isNotBlank() }
                if (t != null) appendLine("✨ Tithi: $t")
                if (!senderName.isNullOrBlank()) {
                    val label = if (isTribute) "In Humble Tribute" else "Best Wishes from"
                    appendLine()
                    appendLine("$label: ${senderName.trim()}")
                }
                appendLine()
                appendLine(timeGreeting.shareMessage)
                appendLine()
                appendLine("📲 *Download now for accurate Panchang & Festivals:*")
                append("https://play.google.com/store/apps/details?id=$packageName")
            } else if (isHindi) {
                appendLine("📅 दिनांक: ${day.dayMarathi} $monthName ${day.yearMarathi} (${day.dayOfWeek})")
                val t = day.tithi?.takeIf { it.isNotBlank() }
                if (t != null) appendLine("✨ तिथि: $t")
                if (!senderName.isNullOrBlank()) {
                    val label = if (isTribute) "विनम्र श्रद्धांजलि" else "शुभेच्छुक"
                    appendLine()
                    appendLine("$label: ${senderName.trim()}")
                }
                appendLine()
                appendLine(timeGreeting.shareMessage)
                appendLine()
                appendLine("📲 *सटीक पंचांग व दिनविशेष के लिए तुरंत डाउनलोड करें:*")
                append("https://play.google.com/store/apps/details?id=$packageName")
            } else {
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
    }

    private fun loadBannerTypeface(context: Context, fontResId: Int, fallbackStyle: Int = Typeface.BOLD): Typeface {
        return try {
            ResourcesCompat.getFont(context, fontResId) ?: Typeface.create(Typeface.DEFAULT, fallbackStyle)
        } catch (_: Exception) {
            Typeface.create(Typeface.DEFAULT, fallbackStyle)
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
        portraitBitmap: Bitmap? = null
    ): Bitmap {
        val lCtx = LanguageManager.wrapContext(context)
        val isTribute = honorific.sentimentType == EventSentimentType.TRIBUTE
        val isNational = honorific.sentimentType == EventSentimentType.NATIONAL_DAY
        val hasSender = !senderName.isNullOrBlank()

        val tfExtraBold = loadBannerTypeface(lCtx, R.font.mukta_extrabold, Typeface.BOLD)
        val tfBold = loadBannerTypeface(lCtx, R.font.mukta_bold, Typeface.BOLD)
        val tfSemiBold = loadBannerTypeface(lCtx, R.font.mukta_semibold, Typeface.BOLD)

        val outW = 1728
        val outH = 2466
        val scale = 1.6f
        val lw = 1080f
        val lh = outH / scale // 1541.25f

        val bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)

        val bgColors = when {
            isTribute -> intArrayOf(Color.parseColor("#162E54"), Color.parseColor("#0D1C3A"), Color.parseColor("#060D1E"))
            isNational -> intArrayOf(Color.parseColor("#163062"), Color.parseColor("#0D1B3E"), Color.parseColor("#060E22"))
            else -> intArrayOf(Color.parseColor("#6E0D1B"), Color.parseColor("#4A0712"), Color.parseColor("#2B030A"))
        }
        canvas.drawRect(
            0f, 0f, lw, lh,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, lh, bgColors, floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
            }
        )
        canvas.drawRect(
            0f, 0f, lw, 860f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    lw / 2f, 434f, 520f,
                    Color.parseColor(if (isTribute || isNational) "#2660A5FA" else "#28FFD54F"),
                    Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
            }
        )

        // दुहेरी सुवर्ण बॉर्डर
        val goldPrimary = Color.parseColor("#D4AF37")
        val goldSoft = Color.parseColor("#66D4AF37")
        canvas.drawRoundRect(
            RectF(28f, 28f, lw - 28f, lh - 28f), 34f, 34f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = goldPrimary; style = Paint.Style.STROKE; strokeWidth = 3f }
        )
        canvas.drawRoundRect(
            RectF(42f, 42f, lw - 42f, lh - 42f), 26f, 26f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = goldSoft; style = Paint.Style.STROKE; strokeWidth = 1.6f }
        )

        // १. शीर्ष अ‍ॅप नाव
        canvas.drawText(
            lCtx.getString(R.string.status_header_title),
            lw / 2f,
            114f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E8C458")
                textSize = 48f
                typeface = tfExtraBold
                textAlign = Paint.Align.CENTER
                setShadowLayer(6f, 0f, 2f, Color.parseColor("#66000000"))
            }
        )

        // २. Oval आकारात तारीख • वार • तिथी (थोडी मोठी व ठळक बोल्ड अक्षरे)
        val tithiPart = day.tithi?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
        val datePillText = "${day.dayMarathi} $monthName ${day.yearMarathi} • ${day.dayOfWeek}$tithiPart"
        val dateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 33f
            typeface = tfExtraBold
            textAlign = Paint.Align.CENTER
        }
        val pillWidth = (dateTextPaint.measureText(datePillText) + 92f).coerceIn(520f, 960f)
        val pillTop = 156f
        val pillH = 68f
        val pillRect = RectF((lw - pillWidth) / 2f, pillTop, (lw + pillWidth) / 2f, pillTop + pillH)
        canvas.drawRoundRect(
            pillRect, 34f, 34f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#28FFFFFF") }
        )
        canvas.drawRoundRect(
            pillRect, 34f, 34f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#52FFFFFF"); style = Paint.Style.STROKE; strokeWidth = 1.6f }
        )
        canvas.drawText(datePillText, lw / 2f, pillTop + 44f, dateTextPaint)

        // ३. स्वच्छ गोलाकार मेडलियन पोर्ट्रेट फ्रेम (फुलांच्या कमानीशिवाय)
        val cx = lw / 2f
        val cy = 434f
        val radius = 152f

        canvas.drawCircle(
            cx, cy, radius + 18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(cx, cy, radius + 18f, Color.parseColor("#38FDE68A"), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            }
        )
        canvas.drawCircle(
            cx, cy, radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(cx, cy - 20f, radius, Color.parseColor("#FAF3E5"), Color.parseColor("#E3D5BE"), Shader.TileMode.CLAMP)
            }
        )

        val clipCircle = Path().apply { addCircle(cx, cy, radius - 3f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clipCircle)
        if (portraitBitmap != null) {
            drawCenterCroppedBitmap(canvas, portraitBitmap, cx, cy, radius - 3f)
        } else {
            drawCategoryFallbackEmblem(canvas, context, cx, cy, radius, honorific.sentimentType)
        }
        canvas.restore()

        canvas.drawCircle(
            cx, cy, radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = goldPrimary; style = Paint.Style.STROKE; strokeWidth = 5f }
        )

        // ४. लहान सोनेरी हेडर (बोल्ड; रिक्त असल्यास दाखवू नये, पण खालचा मजकूर सरकू नये)
        val topHeaderLine = salutationText.trim()
        if (topHeaderLine.isNotEmpty()) {
            canvas.drawText(
                topHeaderLine,
                lw / 2f,
                658f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E8C458")
                    textSize = if (topHeaderLine.length > 38) 29f else 35f
                    typeface = tfExtraBold
                    textAlign = Paint.Align.CENTER
                }
            )
        }

        // ५. मुख्य ठळक इव्हेंट नाव (अधिक बोल्ड व २ ओळींमध्ये स्पष्ट अंतर)
        val cleanTitle = EventHonorificEngine.cleanFestivalNameForBanner(festivalTitle)
        var titleSize = if (cleanTitle.length <= 24) 68f else 66f
        lateinit var titlePaint: TextPaint
        lateinit var titleLayout: StaticLayout
        while (true) {
            titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = titleSize
                typeface = tfExtraBold
                style = Paint.Style.FILL
                setShadowLayer(8f, 0f, 3f, Color.parseColor("#66000000"))
            }
            titleLayout = StaticLayout.Builder.obtain(cleanTitle, 0, cleanTitle.length, titlePaint, 940)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(-24f, 0.84f)
                .build()
            if (titleLayout.lineCount <= 2 || titleSize <= 46f) break
            titleSize -= 2f
        }
        val titleTop = if (titleLayout.lineCount == 1) 708f else 684f
        canvas.save()
        canvas.translate((lw - 940f) / 2f, titleTop)
        titleLayout.draw(canvas)
        canvas.restore()

        // ६. सुवर्ण डायमंड डिव्हायडर
        val dividerY = (titleTop + titleLayout.height + 34f).coerceAtLeast(if (titleLayout.lineCount == 1) 830f else 898f)
        drawGoldDiamondDivider(canvas, lw / 2f, dividerY, 350f)

        // ७. एकच भावपूर्ण संदेश (वाचनीय फॉन्टमध्ये, मध्यभागी संतुलित अंतरासह)
        val msgSize = when {
            finalGreeting.length > 130 -> 28f
            finalGreeting.length > 105 -> 31f
            else -> 35f
        }
        val msgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            textSize = msgSize
            typeface = tfSemiBold
        }
        val msgLayout = StaticLayout.Builder.obtain(finalGreeting, 0, finalGreeting.length, msgPaint, 880)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(8f, 1f)
            .build()
        val qrTop = 1280f
        val qrH = 172f
        val senderBoxH = if (hasSender) 172f else 0f
        val senderTop = qrTop - senderBoxH - (if (hasSender) 42f else 0f)
        val availableMsgTop = dividerY + 26f
        val availableMsgBottom = if (hasSender) senderTop - 26f else qrTop - 32f
        val msgTop = availableMsgTop + ((availableMsgBottom - availableMsgTop - msgLayout.height).coerceAtLeast(0f) / 2f)
        canvas.save()
        canvas.translate((lw - 880f) / 2f, msgTop)
        msgLayout.draw(canvas)
        canvas.restore()

        // ८. गोलाकार कोपरे असलेला ग्लास बॉक्स (विनम्र अभिवादक / शुभेच्छुक + बोल्ड युजर नाव)
        if (hasSender) {
            val senderRect = RectF(72f, senderTop, lw - 72f, senderTop + senderBoxH)
            canvas.drawRoundRect(
                senderRect, 48f, 48f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2AFFFFFF") }
            )
            canvas.drawRoundRect(
                senderRect, 48f, 48f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#56FFFFFF"); style = Paint.Style.STROKE; strokeWidth = 1.8f }
            )
            canvas.drawText(
                lCtx.getString(if (isTribute) R.string.status_banner_tribute_sender else R.string.status_banner_wish_sender),
                lw / 2f,
                senderTop + 56f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E8C458")
                    textSize = 29f
                    typeface = tfBold
                    textAlign = Paint.Align.CENTER
                }
            )
            val trimmedSender = senderName.trim()
            var senderNameSize = 52f
            val senderNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = senderNameSize
                typeface = tfExtraBold
                textAlign = Paint.Align.CENTER
            }
            while (senderNameSize > 30f && senderNamePaint.measureText(trimmedSender) > 840f) {
                senderNameSize -= 2f
                senderNamePaint.textSize = senderNameSize
            }
            canvas.drawText(trimmedSender, lw / 2f, senderTop + 128f, senderNamePaint)
        }

        // ९. तळाशी कॉम्पॅक्ट 1-Row Play Store QR + अ‍ॅप आयकॉन + मोठा बोल्ड CTA पट्टी
        drawCompactQrStrip(canvas, lCtx, 72f, lw - 72f, qrTop, qrH, tfBold, tfExtraBold)

        return bitmap
    }

    private fun drawCenterCroppedBitmap(canvas: Canvas, src: Bitmap, cx: Float, cy: Float, radius: Float) {
        val diameter = radius * 2f
        val scale = maxOf(diameter / src.width, diameter / src.height)
        val drawW = src.width * scale
        val drawH = src.height * scale
        val dst = RectF(cx - drawW / 2f, cy - drawH / 2f, cx + drawW / 2f, cy + drawH / 2f)
        canvas.drawBitmap(src, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawCategoryFallbackEmblem(
        canvas: Canvas,
        context: Context,
        cx: Float,
        cy: Float,
        radius: Float,
        sentimentType: EventSentimentType
    ) {
        when (sentimentType) {
            EventSentimentType.NATIONAL_DAY -> {
                val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1E3A8A")
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                }
                val rChakra = radius * 0.54f
                canvas.drawCircle(cx, cy, rChakra, navyPaint)
                canvas.drawCircle(cx, cy, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E3A8A") })
                val spokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E3A8A"); strokeWidth = 3f }
                for (i in 0 until 24) {
                    val rad = Math.toRadians(i * 15.0)
                    canvas.drawLine(
                        cx, cy,
                        cx + (Math.cos(rad) * rChakra).toFloat(),
                        cy + (Math.sin(rad) * rChakra).toFloat(),
                        spokePaint
                    )
                }
            }
            EventSentimentType.CELEBRATION -> {
                val ganesha = ContextCompat.getDrawable(context, R.drawable.ic_ganesha)
                if (ganesha != null) {
                    val pad = (radius * 0.62f).toInt()
                    ganesha.setBounds((cx - pad).toInt(), (cy - pad).toInt(), (cx + pad).toInt(), (cy + pad).toInt())
                    ganesha.draw(canvas)
                } else {
                    drawLotusAndFlame(canvas, cx, cy, radius)
                }
            }
            EventSentimentType.TRIBUTE -> {
                drawLotusAndFlame(canvas, cx, cy, radius)
            }
        }
    }

    private fun drawLotusAndFlame(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val petalFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C9A449") }
        val petalSoft = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5C77B") }
        val angles = listOf(-40f, -20f, 0f, 20f, 40f)
        angles.forEachIndexed { idx, ang ->
            canvas.save()
            canvas.rotate(ang, cx, cy + 28f)
            val oval = RectF(cx - 18f, cy - 36f, cx + 18f, cy + 32f)
            canvas.drawOval(oval, if (idx % 2 == 0) petalFill else petalSoft)
            canvas.restore()
        }
        val baseRect = RectF(cx - 56f, cy + 24f, cx + 56f, cy + 52f)
        canvas.drawRoundRect(baseRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8B5E1A") })
        val flamePath = Path().apply {
            moveTo(cx, cy - 68f)
            quadTo(cx + 22f, cy - 32f, cx, cy - 16f)
            quadTo(cx - 22f, cy - 32f, cx, cy - 68f)
            close()
        }
        canvas.drawPath(flamePath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") })
    }

    private fun drawGoldDiamondDivider(canvas: Canvas, cx: Float, y: Float, halfWidth: Float) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - halfWidth, y, cx + halfWidth, y,
                intArrayOf(Color.TRANSPARENT, Color.parseColor("#D4AF37"), Color.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
            )
            strokeWidth = 2f
        }
        canvas.drawLine(cx - halfWidth, y, cx - 16f, y, linePaint)
        canvas.drawLine(cx + 16f, y, cx + halfWidth, y, linePaint)

        val d = 7.5f
        val diamond = Path().apply {
            moveTo(cx, y - d); lineTo(cx + d, y); lineTo(cx, y + d); lineTo(cx - d, y); close()
        }
        canvas.drawPath(diamond, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8C458") })
    }

    private fun drawCompactQrStrip(
        canvas: Canvas,
        context: Context,
        left: Float,
        right: Float,
        top: Float,
        height: Float,
        tfBold: Typeface,
        tfExtraBold: Typeface
    ) {
        val rect = RectF(left, top, right, top + height)
        canvas.drawRoundRect(rect, 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

        val qrSize = 136
        val qrLeft = left + 20f
        val qrTop = top + (height - qrSize) / 2f
        val appPkg = context.packageName.ifBlank { "com.marathi.vedcalendar" }
        generateQrBitmap("https://play.google.com/store/apps/details?id=$appPkg", qrSize)?.let { qr ->
            canvas.drawBitmap(qr, qrLeft, qrTop, null)
        }

        val iconSize = 94
        val iconLeft = qrLeft + qrSize + 16f
        val iconTop = top + 20f
        val iconCx = iconLeft + iconSize / 2f
        val iconCy = iconTop + iconSize / 2f
        loadAppIconBitmap(context, iconSize)?.let { icon ->
            val clip = Path().apply { addCircle(iconCx, iconCy, iconSize / 2f, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clip)
            canvas.drawBitmap(icon, iconLeft, iconTop, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        canvas.drawCircle(
            iconCx, iconCy, iconSize / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D4AF37"); style = Paint.Style.STROKE; strokeWidth = 2.2f }
        )
        canvas.drawText(
            context.getString(R.string.status_qr_app_short),
            iconCx,
            iconTop + iconSize + 24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 16f
                typeface = tfBold
                textAlign = Paint.Align.CENTER
            }
        )

        val btnW = 198f
        val btnH = 54f
        val btnRight = right - 20f
        val btnLeft = btnRight - btnW
        val btnTop = top + (height - btnH) / 2f
        val btnRect = RectF(btnLeft, btnTop, btnRight, btnTop + btnH)
        canvas.drawRoundRect(
            btnRect, 12f, 12f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(btnLeft, btnTop, btnLeft, btnTop + btnH, Color.parseColor("#16A34A"), Color.parseColor("#15803D"), Shader.TileMode.CLAMP)
            }
        )
        canvas.drawText(
            "▶  Google Play Store",
            btnRect.centerX(),
            btnTop + 33.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 17.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
        )

        val ctaAreaLeft = iconLeft + iconSize + 14f
        val ctaAreaRight = btnLeft - 14f
        val maxCtaW = ctaAreaRight - ctaAreaLeft
        val ctaLine1 = context.getString(R.string.status_qr_line1)
        val ctaLine2 = context.getString(R.string.status_qr_line2)
        var ctaSize = 31f
        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = ctaSize
            typeface = tfExtraBold
            textAlign = Paint.Align.CENTER
        }
        while (ctaSize > 18f && (ctaPaint.measureText(ctaLine1) > maxCtaW || ctaPaint.measureText(ctaLine2) > maxCtaW)) {
            ctaSize -= 0.5f
            ctaPaint.textSize = ctaSize
        }
        val ctaCx = (ctaAreaLeft + ctaAreaRight) / 2f
        val ctaMidY = top + height / 2f
        canvas.drawText(ctaLine1, ctaCx, ctaMidY - 12f, ctaPaint)
        canvas.drawText(ctaLine2, ctaCx, ctaMidY + (ctaSize * 0.72f) + 10f, ctaPaint)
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
