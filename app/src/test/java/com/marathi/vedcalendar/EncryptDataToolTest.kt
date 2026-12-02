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

        val prefixes = listOf("calendar_data", "panchang_data", "vivah_muhurt", "chaturthi", "ekadashi", "govt_holidays")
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

                    val dashDataDir = File("../dashboard/data").takeIf { it.exists() } ?: File("dashboard/data").takeIf { it.exists() } ?: File("D:/MyProjects/MarathiCalendar/dashboard/data")
                    if (prefix in setOf("vivah_muhurt", "chaturthi", "ekadashi", "govt_holidays") && dashDataDir.exists()) {
                        File(dashDataDir, encFile.name).writeBytes(encryptedBytes)
                        println("Copied ${encFile.name} to dashboard/data")
                    }

                    // Copy only encrypted file to VedDindarshikaData repo (keep raw json private)
                    if (vedRepoDir.exists()) {
                        File(vedRepoDir, encFile.name).writeBytes(encryptedBytes)
                        println("Copied secure ${encFile.name} to VedDindarshikaData")
                    }
                }
            }
        }

        // आरती डेटा एन्क्रिप्ट करणे
        val aartiJsonFile = File(dataDir, "aarti_data.json")
        if (aartiJsonFile.exists()) {
            val aartiText = aartiJsonFile.readText()
            val encBytes = CryptoManager.encrypt(aartiText)
            val encFile = File(dataDir, "aarti_data.enc")
            encFile.writeBytes(encBytes)
            println("Successfully generated: ${encFile.name} (${encBytes.size} bytes)")

            val dashDataDir = File("../dashboard/data").takeIf { it.exists() } ?: File("dashboard/data").takeIf { it.exists() } ?: File("D:/MyProjects/MarathiCalendar/dashboard/data")
            if (dashDataDir.exists()) {
                File(dashDataDir, "aarti_data.enc").writeBytes(encBytes)
                println("Copied ${encFile.name} to dashboard/data")
            }
            if (vedRepoDir.exists()) {
                File(vedRepoDir, "aarti_data.enc").writeBytes(encBytes)
                println("Copied secure ${encFile.name} to VedDindarshikaData")
            }
        }
    }
}
