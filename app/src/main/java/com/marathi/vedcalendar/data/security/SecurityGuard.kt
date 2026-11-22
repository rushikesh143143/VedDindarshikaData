package com.marathi.vedcalendar.data.security

import android.content.Context
import android.os.Debug
import android.os.Process
import android.util.Log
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

    private const val TAG = "SecurityGuard"

    /**
     * Checks if the runtime environment is under active reverse engineering,
     * debugging, or hooking inspection (Frida, Xposed, LLDB/GDB, IDA Pro).
     */
    fun isEnvironmentCompromised(context: Context? = null): Boolean {
        return isDebuggerAttached() || isTraceDebuggingActive() || isFridaDetected() || isXposedDetected()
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

    /**
     * Detects Frida instrumentation framework:
     * 1. Injected dynamic libraries in /proc/self/maps.
     * 2. Frida default server port (27042).
     */
    fun isFridaDetected(): Boolean {
        // 1. Inspect memory maps for frida agents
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
                            Log.w(TAG, "Dynamic injection artifact detected in maps")
                            return true
                        }
                    }
                }
            }
        } catch (_: Throwable) {}

        // 2. Check Frida default TCP port
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress("127.0.0.1", 27042), 50)
                Log.w(TAG, "Frida server port responded")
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
                Log.w(TAG, "Hooking framework class detected: $clazz")
                return true
            } catch (_: ClassNotFoundException) {
                // Expected when clean
            } catch (_: Throwable) {}
        }
        return false
    }

    /**
     * Defensively terminates process if tampering or reverse engineering is identified.
     */
    fun enforceIntegrityOrTerminate(context: Context? = null) {
        if (isEnvironmentCompromised(context)) {
            Log.e(TAG, "Security integrity violation detected. Terminating process.")
            Process.killProcess(Process.myPid())
            System.exit(1)
        }
    }
}
