package com.phantomvault

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var status: TextView
    private lateinit var results: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
        }
        val title = TextView(this).apply {
            text = "PHANTOM VAULT"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 15f
            text = "Storage access has not been checked."
            setPadding(0, 24, 0, 16)
        }
        val permissionButton = Button(this).apply {
            text = "Grant all-files access"
            setOnClickListener { openPermissionSettings() }
        }
        val scanButton = Button(this).apply {
            text = "Scan accessible shared files"
            setOnClickListener { scanFiles() }
        }
        results = TextView(this).apply {
            textSize = 13f
            setPadding(0, 16, 0, 16)
        }
        val scroll = ScrollView(this).apply { addView(results) }
        root.addView(title)
        root.addView(status)
        root.addView(permissionButton)
        root.addView(scanButton)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        refreshPermissionStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshPermissionStatus()
    }

    private fun hasFileAccess(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()

    private fun refreshPermissionStatus() {
        status.text = if (hasFileAccess()) "Access granted. You can scan shared storage."
        else "Permission required. Android will open its special app-access settings."
    }

    private fun openPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            Toast.makeText(this, "This Android version does not require this special permission.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun scanFiles() {
        if (!hasFileAccess()) {
            Toast.makeText(this, "Grant storage access first.", Toast.LENGTH_LONG).show()
            openPermissionSettings()
            return
        }
        status.text = "Scanning shared storage…"
        results.text = ""
        executor.execute {
            val found = mutableListOf<String>()
            var totalBytes = 0L
            val storageRoot = Environment.getExternalStorageDirectory()
            fun walk(dir: File) {
                val children = try { dir.listFiles() } catch (_: SecurityException) { null } ?: return
                for (file in children) {
                    val path = file.absolutePath
                    if (path.contains("/Android/data/") || path.contains("/Android/obb/")) continue
                    try {
                        if (file.isDirectory) walk(file)
                        else if (file.isFile && file.canRead()) {
                            found.add(path)
                            totalBytes += file.length()
                        }
                    } catch (_: SecurityException) { }
                }
            }
            walk(storageRoot)
            runOnUiThread {
                status.text = "Scan complete: ${found.size} accessible files • ${formatBytes(totalBytes)}"
                results.text = found.take(300).joinToString("\n") +
                    if (found.size > 300) "\n… and ${found.size - 300} more" else ""
            }
        }
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "${bytes} B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format("%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format("%.1f MB", mb)
        return String.format("%.2f GB", mb / 1024.0)
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
