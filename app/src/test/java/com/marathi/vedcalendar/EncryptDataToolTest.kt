package com.marathi.vedcalendar

import com.marathi.vedcalendar.data.security.CryptoManager
import org.junit.Test
import java.io.File

class EncryptDataToolTest {

    @Test
    fun encryptAllJsonFiles() {
        val dataDir = File("../data").takeIf { it.exists() } ?: File("data").takeIf { it.exists() } ?: File("D:/MyProjects/MarathiCalendar/data")
        val vedRepoDir = File("D:/MyProjects/VedDindarshikaData")
        println("Encrypting data in: ${dataDir.absolutePath}")

        val prefixes = listOf("calendar_data", "panchang_extras", "panchang_data")
        val years = listOf(2026, 2027)

        for (prefix in prefixes) {
            for (year in years) {
                val jsonFile = File(dataDir, "${prefix}_$year.json")
                if (jsonFile.exists()) {
                    var jsonText = jsonFile.readText()
                    if (jsonText.contains("\"isChaturthi\"")) {
                        jsonText = jsonText.lines().filter { !it.contains("\"isChaturthi\"") }.joinToString("\n")
                        jsonFile.writeText(jsonText)
                        println("Stripped isChaturthi from ${jsonFile.name}")
                    }
                    val encryptedBytes = CryptoManager.encrypt(jsonText)
                    val encFile = File(dataDir, "${prefix}_$year.enc")
                    encFile.writeBytes(encryptedBytes)
                    println("Successfully generated: ${encFile.name} (${encryptedBytes.size} bytes)")

                    // Verify decryption
                    val decrypted = CryptoManager.decrypt(encryptedBytes)
                    assert(decrypted.length == jsonText.length)
                    println("Verified decryption for ${prefix}_$year!")

                    // Copy only encrypted file to VedDindarshikaData repo (keep raw json private)
                    if (vedRepoDir.exists()) {
                        File(vedRepoDir, encFile.name).writeBytes(encryptedBytes)
                        println("Copied secure ${encFile.name} to VedDindarshikaData")
                    }
                }
            }
        }
    }
}
