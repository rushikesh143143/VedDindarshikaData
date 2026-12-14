package com.marathi.vedcalendar.data.security

import android.content.Context
import android.os.Debug
import android.os.Process
import com.marathi.vedcalendar.BuildConfig
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.net.InetSocketAddress
import java.net.Socket

/**
 * वेद दिनदर्शिका - अँटी-रिव्हर्स इंजिनिअरिंग व ॲप सुरक्षा गार्ड
 * Anti-Reverse Engineering, Anti-Debugging, and Anti-Hooking security barrier.
 */
object SecurityGuard {

    @Volatile
    private var cachedTamperDetected: Boolean? = null

    @Volatile
    private var lastScanTimestampMs: Long = 0L

    private const val SCAN_CACHE_TTL_MS = 60_000L

    /**
     * Fast, non-blocking check safe to call during frequent decryption operations.
     * Heavy I/O checks (/proc/self/maps, Frida port) are cached and refreshed asynchronously.
     */
    fun isEnvironmentCompromised(context: Context? = null): Boolean {
        val debugger = !BuildConfig.DEBUG && isDebuggerAttached()
        if (debugger) return true
        val cached = cachedTamperDetected
        if (cached != null) return cached
        // Only run lightweight in-process checks lazily off the main thread; socket probe runs only in enforceIntegrityOrTerminate
        val isMainThread = try {
            android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
        } catch (_: Throwable) {
            false
        }
        if (!isMainThread) {
            val fastCheck = isTraceDebuggingActive() || isFridaMapsPresent() || isXposedDetected()
            cachedTamperDetected = fastCheck
            lastScanTimestampMs = System.currentTimeMillis()
            return fastCheck
        }
        return false
    }

    /**
     * Detects standard Android Java debuggers (JDWP).
     */
    fun isDebuggerAttached(): Boolean {
        return try {
            Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Detects native ptrace debugging (GDB, LLDB, IDA Pro, Frida ptrace)
     * by checking TracerPid in /proc/self/status.
     */
    fun isTraceDebuggingActive(): Boolean {
        return try {
            val statusFile = File("/proc/self/status")
            if (statusFile.exists() && statusFile.canRead()) {
                BufferedReader(FileReader(statusFile)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        if (line?.startsWith("TracerPid:") == true) {
                            val pidStr = line?.substringAfter(":")?.trim()
                            val pid = pidStr?.toIntOrNull() ?: 0
                            return pid > 0
                        }
                    }
                }
            }
            false
        } catch (_: Throwable) {
            false
        }
    }

    private fun isFridaMapsPresent(): Boolean {
        try {
            val mapsFile = File("/proc/self/maps")
            if (mapsFile.exists() && mapsFile.canRead()) {
                BufferedReader(FileReader(mapsFile)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        val lower = line?.lowercase() ?: ""
                        if (lower.contains("frida-agent") ||
                            lower.contains("frida-gadget") ||
                            lower.contains("libfrida") ||
                            lower.contains("gum-js-loop")
                        ) {
                            return true
                        }
                    }
                }
            }
        } catch (_: Throwable) {}
        return false
    }

    /**
     * Detects Frida instrumentation framework:
     * 1. Injected dynamic libraries in /proc/self/maps.
     * 2. Frida default server port (27042).
     */
    fun isFridaDetected(): Boolean {
        if (isFridaMapsPresent()) return true

        // 2. Check Frida default TCP port (only called from IO background scan)
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress("127.0.0.1", 27042), 50)
                return true
            }
        } catch (_: Throwable) {}

        return false
    }

    /**
     * Detects Xposed/LSPosed hooking frameworks in process classpath.
     */
    fun isXposedDetected(): Boolean {
        val xposedClasses = listOf(
            "de.robv.android.xposed.XposedBridge",
            "de.robv.android.xposed.XC_MethodHook",
            "com.saurik.substrate.MS\$MethodPointer"
        )
        for (clazz in xposedClasses) {
            try {
                Class.forName(clazz)
                return true
            } catch (_: ClassNotFoundException) {
                // Expected when clean
            } catch (_: Throwable) {}
        }
        return false
    }

    /**
     * Defensively terminates process if tampering or reverse engineering is identified in release builds.
     * Always call from a background IO thread.
     */
    fun enforceIntegrityOrTerminate(context: Context? = null) {
        val now = System.currentTimeMillis()
        if (cachedTamperDetected == null || now - lastScanTimestampMs > SCAN_CACHE_TTL_MS) {
            val compromised = (!BuildConfig.DEBUG && isDebuggerAttached()) ||
                isTraceDebuggingActive() ||
                isFridaDetected() ||
                isXposedDetected()
            cachedTamperDetected = compromised
            lastScanTimestampMs = now
        }
        if (!BuildConfig.DEBUG && cachedTamperDetected == true) {
            Process.killProcess(Process.myPid())
            System.exit(1)
        }
    }
}
