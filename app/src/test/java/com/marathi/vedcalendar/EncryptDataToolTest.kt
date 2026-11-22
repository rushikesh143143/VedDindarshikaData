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

        val prefixes = listOf("calendar_data", "panchang_extras")
        val years = listOf(2026, 2027)

        for (prefix in prefixes) {
            for (year in years) {
                val jsonFile = File(dataDir, "${prefix}_$year.json")
                if (jsonFile.exists()) {
                    val jsonText = jsonFile.readText()
                    val encryptedBytes = CryptoManager.encrypt(jsonText)
                    val encFile = File(dataDir, "${prefix}_$year.enc")
                    encFile.writeBytes(encryptedBytes)
                    println("Successfully generated: ${encFile.name} (${encryptedBytes.size} bytes)")

                    // Verify decryption
                    val decrypted = CryptoManager.decrypt(encryptedBytes)
                    assert(decrypted.length == jsonText.length)
                    println("Verified decryption for ${prefix}_$year!")

                    // Copy to VedDindarshikaData repo
                    if (vedRepoDir.exists()) {
                        File(vedRepoDir, jsonFile.name).writeText(jsonText)
                        File(vedRepoDir, encFile.name).writeBytes(encryptedBytes)
                        println("Copied ${jsonFile.name} and ${encFile.name} to VedDindarshikaData")
                    }
                }
            }
        }
    }
}
