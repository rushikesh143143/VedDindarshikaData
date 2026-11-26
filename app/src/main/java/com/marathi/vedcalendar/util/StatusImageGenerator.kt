package com.marathi.vedcalendar.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import java.io.File
import java.io.FileOutputStream

object StatusImageGenerator {

    /**
     * १. पंचांग, सुविचार व सण स्टेटस इमेज जनरेटर (Personalized Daily Panchang Status)
     */
    fun generateAndShareStatus(
        context: Context,
        day: CalendarDay,
        monthName: String,
        senderName: String? = null,
        isWhatsAppOnly: Boolean = false
    ) {
        val hasSender = !senderName.isNullOrBlank()
        val width = 1080

        // ५. सण व उत्सव (Festivals - Multi-event Safe Dynamic Layout: Handles 1 to 8+ festivals)
        val hasFestivals = day.safeFestivals.isNotEmpty()
        val festItemPaint = TextPaint().apply {
            color = Color.parseColor("#FEF08A")
            // ८ सण असतील तरी अतिशय सुंदर व स्पष्ट दिसण्यासाठी डायनॅमिक फॉन्ट
            textSize = if (day.safeFestivals.size > 5) 26f else if (day.safeFestivals.size > 3) 29f else 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val festStr = day.safeFestivals.joinToString("  •  ")
        val festLayout = if (hasFestivals) {
            StaticLayout.Builder.obtain(
                festStr,
                0,
                festStr.length,
                festItemPaint,
                width - 160
            ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        } else null

        val festSectionHeight = if (festLayout != null) (festLayout.height + 70f) else 0f

        // ७. आजचा सुविचार Layout (Pre-calculate for dynamic height)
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

        val quoteCardHeight = 90f + quoteLayout.height + 40f

        // सर्व घटक (८ सण, सुविचार, मुहूर्त, शुभेच्छुक) सामावून घेणारी डायनॅमिक अचूक उंची
        val totalNeededHeight = 620f + festSectionHeight + 210f + quoteCardHeight + (if (hasSender) 140f else 0f) + 160f
        val height = maxOf(if (hasSender) 1620 else 1500, totalNeededHeight.toInt())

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

        // ५. सण व उत्सव रेखाटणे (Dynamic StaticLayout for up to 8 festivals)
        var currentY = 620f
        if (festLayout != null) {
            val festHeaderPaint = Paint().apply {
                color = Color.parseColor("#F59E0B")
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText(context.getString(R.string.status_festivals_header), width / 2f, currentY, festHeaderPaint)
            currentY += 40f

            canvas.save()
            canvas.translate(80f, currentY)
            festLayout.draw(canvas)
            canvas.restore()
            currentY += festLayout.height + 25f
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
        val quoteBg = RectF(60f, currentY, width - 60f, currentY + quoteCardHeight)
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

        canvas.save()
        canvas.translate(90f, currentY + 80f)
        quoteLayout.draw(canvas)
        canvas.restore()

        currentY += quoteCardHeight + 35f

        // ८. शुभेच्छुक बॅनर (Personalized Sender Name Badge)
        if (hasSender) {
            val senderBg = RectF(60f, currentY, width - 60f, currentY + 95f)
            val senderBgPaint = Paint().apply {
                shader = LinearGradient(
                    60f, currentY, width - 60f, currentY + 95f,
                    Color.parseColor("#B45309"),
                    Color.parseColor("#F59E0B"),
                    Shader.TileMode.CLAMP
                )
                isAntiAlias = true
            }
            canvas.drawRoundRect(senderBg, 16f, 16f, senderBgPaint)

            val senderPaint = Paint().apply {
                color = Color.WHITE
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText("शुभेच्छुक: $senderName", width / 2f, currentY + 60f, senderPaint)
            currentY += 120f
        }

        // ९. फुटर संदेश (Anchored at Bottom)
        val footerPaint = Paint().apply {
            color = Color.parseColor("#38BDF8")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_footer_greeting), width / 2f, height - 85f, footerPaint)

        val wmPaint = Paint().apply {
            color = Color.parseColor("#94A3B8")
            textSize = 24f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(context.getString(R.string.status_footer_app_name), width / 2f, height - 45f, wmPaint)

        // फाईल सेव्ह करून शेअर करणे
        dispatchShare(
            context = context,
            bitmap = bitmap,
            fileName = "panchang_status.png",
            shareText = String.format(
                context.getString(R.string.status_share_template),
                day.dayMarathi,
                monthName,
                day.yearMarathi,
                day.dayOfWeek,
                day.tithi ?: "",
                if (day.safeFestivals.isNotEmpty()) context.getString(R.string.status_festival_line, day.safeFestivals.joinToString(", ")) else "",
                day.suvichar
            ) + (if (hasSender) "\n\nशुभेच्छुक: $senderName" else ""),
            isWhatsAppOnly = isWhatsAppOnly
        )
    }

    /**
     * २. सण / उत्सव / जयंती व महापरिनिर्वाण विशेष बॅनर (Personalized Festival & Memorial Banner)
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

        val width = 1080

        // ४. सण / महापुरुषाचे नाव
        val festNamePaint = TextPaint().apply {
            color = Color.parseColor("#FEF08A")
            textSize = if (festivalTitle.length > 32) 42f else if (festivalTitle.length > 20) 48f else 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val festTitleLayout = StaticLayout.Builder.obtain(
            festivalTitle,
            0,
            festivalTitle.length,
            festNamePaint,
            width - 200
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

        // आदरार्थी मुख्य ओळ (उदा. "यांच्या जयंतीनिमित्त हार्दिक शुभेच्छा!" किंवा "यांच्या महापरिनिर्वाण दिनानिमित्त विनम्र अभिवादन!")
        val salutationText = customSalutation?.takeIf { it.isNotBlank() } ?: honorific.bannerHeaderLine
        val salutationPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = if (salutationText.length > 35) 34f else 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val salutationLayout = StaticLayout.Builder.obtain(
            salutationText,
            0,
            salutationText.length,
            salutationPaint,
            width - 200
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

        val finalGreeting = customGreeting?.takeIf { it.isNotBlank() } ?: honorific.defaultGreetingText

        val msgPaint = TextPaint().apply {
            color = Color.parseColor("#F8FAFC")
            textSize = 34f
            isAntiAlias = true
        }
        val msgLayout = StaticLayout.Builder.obtain(
            finalGreeting,
            0,
            finalGreeting.length,
            msgPaint,
            width - 220
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

        val titleY = 220f
        val wishY = titleY + festTitleLayout.height + 25f
        val dateBadgeTop = wishY + salutationLayout.height + 35f
        val bannerBottom = dateBadgeTop + 140f

        val greetingCardTop = bannerBottom + 35f
        val greetingCardHeight = 95f + msgLayout.height + 45f
        val greetingCardBottom = greetingCardTop + greetingCardHeight
        val senderCardTop = greetingCardBottom + 35f
        val senderSectionHeight = if (!senderName.isNullOrBlank()) 175f else 50f
        val calculatedHeight = senderCardTop + senderSectionHeight + 110f
        val height = maxOf(1500, calculatedHeight.toInt())

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // १. भव्य पार्श्वभूमी (Tribute: Deep Royal Navy / Celebration: Deep Crimson Maroon / National: Tri-color Navy)
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                honorific.bgGradientStart.toInt(),
                honorific.bgGradientEnd.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // २. सुवर्ण दुहेरी पारंपरिक बॉर्डर (Double Golden Ornamental Border)
        val outerBorderPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            style = Paint.Style.STROKE
            strokeWidth = 8f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 28f, 28f, outerBorderPaint)

        val innerBorderPaint = Paint().apply {
            color = Color.parseColor("#F59E0B")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 20f, 20f, innerBorderPaint)

        // ३. शुभ प्रतीक व मंगलाचरण (॥ पावन स्मृतीस शतशः प्रणाम ॥ / ॥ जय भवानी • जय शिवाजी ॥ / ॥ श्री गणेशाय नमः ॥)
        val shubhPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(honorific.mangalacharan, width / 2f, 115f, shubhPaint)

        // मध्यवर्ती सण बॅनर कार्ड (Auspicious / Memorial Glowing Card)
        val bannerCard = RectF(70f, 170f, width - 70f, bannerBottom)
        val bannerBgPaint = Paint().apply {
            val startC = if (isTribute) Color.parseColor("#1E3A8A") else if (isNational) Color.parseColor("#1E3A8A") else Color.parseColor("#991B1B")
            val endC = if (isTribute) Color.parseColor("#0F172A") else if (isNational) Color.parseColor("#172554") else Color.parseColor("#7F1D1D")
            shader = LinearGradient(70f, 170f, width - 70f, bannerBottom, startC, endC, Shader.TileMode.CLAMP)
            isAntiAlias = true
        }
        canvas.drawRoundRect(bannerCard, 24f, 24f, bannerBgPaint)

        val bannerBorder = Paint().apply {
            color = Color.parseColor("#FDE047")
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawRoundRect(bannerCard, 24f, 24f, bannerBorder)

        // सणाचे किंवा महापुरुषाचे नाव
        canvas.save()
        canvas.translate(100f, titleY)
        festTitleLayout.draw(canvas)
        canvas.restore()

        // आदरार्थी सदिच्छा / अभिवादन ओळ
        canvas.save()
        canvas.translate(100f, wishY)
        salutationLayout.draw(canvas)
        canvas.restore()

        // दिनांक व तिथी बॅज
        val dateBadge = RectF(120f, dateBadgeTop, width - 120f, dateBadgeTop + 105f)
        val dateBgPaint = Paint().apply {
            color = if (isTribute) Color.parseColor("#1E293B") else if (isNational) Color.parseColor("#1E3A8A") else Color.parseColor("#B91C1C")
            isAntiAlias = true
        }
        canvas.drawRoundRect(dateBadge, 14f, 14f, dateBgPaint)

        val dateTextPaint = Paint().apply {
            color = Color.parseColor("#FFD54F")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("${day.dayMarathi} $monthName ${day.yearMarathi} • ${day.dayOfWeek}", width / 2f, dateBadgeTop + 45f, dateTextPaint)

        val tithiBadgePaint = Paint().apply {
            color = Color.WHITE
            textSize = 28f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(day.tithi ?: "", width / 2f, dateBadgeTop + 85f, tithiBadgePaint)

        // ६. शुभेच्छा / आदरांजली संदेश (Blessing / Tribute Message Card)
        val greetingCard = RectF(70f, greetingCardTop, width - 70f, greetingCardBottom)
        val greetingBgPaint = Paint().apply {
            color = if (isTribute) Color.parseColor("#0F172A") else Color.parseColor("#260808")
            isAntiAlias = true
        }
        canvas.drawRoundRect(greetingCard, 20f, 20f, greetingBgPaint)

        val diyaIconPaint = Paint().apply {
            color = Color.parseColor("#F59E0B")
            textSize = 36f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val headerIconText = if (isTribute) "🌸  पावन स्मृतीस शतशः प्रणाम  🌸" else if (isNational) "🇮🇳  जय हिंद • वंदे मातरम्  🇮🇳" else "🪔  शुभं भवतु  🪔"
        canvas.drawText(headerIconText, width / 2f, greetingCardTop + 55f, diyaIconPaint)

        canvas.save()
        canvas.translate(110f, greetingCardTop + 95f)
        msgLayout.draw(canvas)
        canvas.restore()

        // ७. शुभेच्छुक / विनम्र अभिवादक पट्टी
        var currentY = senderCardTop
        if (!senderName.isNullOrBlank()) {
            val senderCard = RectF(70f, currentY, width - 70f, currentY + 140f)
            val senderBgPaint = Paint().apply {
                val startC = if (isTribute) Color.parseColor("#1E3A8A") else Color.parseColor("#D97706")
                val endC = if (isTribute) Color.parseColor("#3B82F6") else Color.parseColor("#F59E0B")
                shader = LinearGradient(70f, currentY, width - 70f, currentY + 140f, startC, endC, Shader.TileMode.CLAMP)
                isAntiAlias = true
            }
            canvas.drawRoundRect(senderCard, 20f, 20f, senderBgPaint)

            val senderLabelPaint = Paint().apply {
                color = if (isTribute) Color.WHITE else Color.parseColor("#78350F")
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val senderBadgeText = if (isTribute) "विनम्र अभिवादक" else "शुभेच्छुक"
            canvas.drawText(senderBadgeText, width / 2f, currentY + 45f, senderLabelPaint)

            val senderNamePaint = Paint().apply {
                color = Color.WHITE
                textSize = 44f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText(senderName, width / 2f, currentY + 105f, senderNamePaint)
            currentY += 175f
        } else {
            currentY += 50f
        }

        // ८. फुटर
        val wmPaint = Paint().apply {
            color = Color.parseColor("#D1D5DB")
            textSize = 26f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("॥ वेद मराठी दिनदर्शिका व पंचांग २०२६ ॥", width / 2f, currentY + 60f, wmPaint)

        // फाईल सेव्ह करून शेअर करणे
        val symbolEmoji = if (isTribute) "🌸" else if (isNational) "🇮🇳" else "🪔"
        val shareCaption = """
            $symbolEmoji $salutationText $symbolEmoji
            
            $finalGreeting
            
            तारीख: ${day.dayMarathi} $monthName ${day.yearMarathi} (${day.dayOfWeek})
            तिथी: ${day.tithi ?: ""}
            ${if (!senderName.isNullOrBlank()) "\n${if (isTribute) "विनम्र अभिवादक" else "शुभेच्छुक"}: $senderName\n" else ""}
            वेद दिनदर्शिका ॲप डाउनलोड करा:
            https://play.google.com/store/apps/details?id=${context.packageName}
        """.trimIndent()

        dispatchShare(
            context = context,
            bitmap = bitmap,
            fileName = "festival_greeting.png",
            shareText = shareCaption,
            isWhatsAppOnly = isWhatsAppOnly
        )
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
