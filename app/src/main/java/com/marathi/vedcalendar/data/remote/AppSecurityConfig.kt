package com.marathi.vedcalendar.data.remote

/**
 * वेद दिनदर्शिका - सुरक्षित नेटवर्क एन्डपॉइंट्स व कूटबद्ध (Obfuscated & Encrypted) सुरक्षा कॉन्फिगरेशन
 * हे हार्डकोडेड Plaintext URLs APK रिव्हर्स इंजिनिअरिंग व स्ट्रिंग स्कॅनिंगपासून सुरक्षित ठेवते.
 */
object AppSecurityConfig {
    private const val MASK_KEY: Byte = 0x5A

    private fun decodeEndpoint(obfuscatedBase64: String): String {
        return try {
            val bytes = decodeBase64Safe(obfuscatedBase64)
            val decoded = ByteArray(bytes.size) { i ->
                (bytes[i].toInt() xor MASK_KEY.toInt()).toByte()
            }
            String(decoded, Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }

    private fun decodeBase64Safe(str: String): ByteArray {
        val table = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val clean = str.replace("\n", "").replace("\r", "").trim().trimEnd('=')
        var bitBuf = 0
        var bitCount = 0
        val out = ArrayList<Byte>(clean.length * 3 / 4)
        for (c in clean) {
            val idx = table.indexOf(c)
            if (idx >= 0) {
                bitBuf = (bitBuf shl 6) or idx
                bitCount += 6
                if (bitCount >= 8) {
                    bitCount -= 8
                    out.add(((bitBuf shr bitCount) and 0xFF).toByte())
                }
            }
        }
        return out.toByteArray()
    }

    // 1. प्राथमिक GitHub डेटा रिपॉझिटरी एन्डपॉइंट
    val PRIMARY_DATA_RAW_URL: String by lazy {
        decodeEndpoint("Mi4uKilgdXUoOy10PTMuMi84Lyk/KDk1NC4/NC50OTU3dSgvKTIzMT8pMmtuaWtuaXUMPz4eMzQ+OygpMjMxOx47LjsaNzszNHU=")
    }

    // 2. सेकंडरी CDN डेटा एन्डपॉइंट (jsDelivr)
    val BASE_DATA_CDN_URL: String by lazy {
        decodeEndpoint("Mi4uKilgdXU5PjR0MCk+PzYzLCh0ND8udT0ydSgvKTIzMT8pMmtuaWtuaXUMPz4eMzQ+OygpMjMxOx47LjsaNzszNHU=")
    }

    // 3. व्हर्जन चेक एन्डपॉइंट (Live Fastly CDN with nocache)
    val DATA_VERSION_CHECK_URL: String by lazy {
        decodeEndpoint("Mi4uKilgdXU8OykuNiN0MCk+PzYzLCh0ND8udT0ydSgvKTIzMT8pMmtuaWtuaXUMPz4eMzQ+OygpMjMxOx47LjsaNzszNHUsPygpMzU0dDApNTRlNDU5OzkyP2c=")
    }

    // 4. IBJA अधिकृत सोने दर एन्डपॉइंट
    val IBJA_GOLD_URL: String by lazy {
        decodeEndpoint("Mi4uKilgdXUzODA7dzsqM3QsPyg5PzZ0OyoqdTY7Lj8pLg==")
    }

    // 5. IBJA अधिकृत चांदी दर एन्डपॉइंट
    val IBJA_SILVER_URL: String by lazy {
        decodeEndpoint("Mi4uKilgdXUzODA7dzsqM3QsPyg5PzZ0OyoqdSkzNiw/KHU2Oy4/KS4=")
    }

    // 6. जागतिक थेट सोने भाव (XAU/INR)
    val GLOBAL_SPOT_GOLD_URL: String by lazy {
        decodeEndpoint("Mi4uKilgdXU7KjN0PTU2Pnc7KjN0OTU3dSooMzk/dQIbD3UTFAg=")
    }

    // 7. जागतिक थेट चांदी भाव (XAG/INR)
    val GLOBAL_SPOT_SILVER_URL: String by lazy {
        decodeEndpoint("Mi4uKilgdXU7KjN0PTU2Pnc7KjN0OTU3dSooMzk/dQIbHXUTFAg=")
    }
}
