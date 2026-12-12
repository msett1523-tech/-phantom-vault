package com.phantomvault

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var results: TextView
    private var phoneBVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
        }
        setContentView(root)
        if (intent?.data != null) handleIncomingLink(intent) else showHome()
    }

    override fun onResume() {
        super.onResume()
        if (phoneBVisible && ::status.isInitialized) refreshPermissionStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingLink(intent)
    }

    private fun handleIncomingLink(incoming: Intent?) {
        val data = incoming?.data ?: return
        if (data.scheme == "phantomvault" && data.host == "join") {
            val code = data.getQueryParameter("code").orEmpty()
            showPhoneB(code)
        }
    }

    private fun heading(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 25f
        gravity = Gravity.CENTER
        setPadding(0, 12, 0, 22)
    }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        setOnClickListener { action() }
    }

    private fun showHome() {
        phoneBVisible = false
        root.removeAllViews()
        root.addView(heading("PHANTOM VAULT"))
        root.addView(TextView(this).apply {
            text = "Choose this phone's role"
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        })
        root.addView(button("PHONE A  •  RECEIVE FILES") { showPhoneA() })
        root.addView(button("PHONE B  •  SEND FILES") { showPhoneB("") })
        root.addView(TextView(this).apply {
            text = "Phone A creates an invitation. Phone B opens that invitation.\n\nTransfer and secure pairing are not active in this prototype yet."
            textSize = 14f
            setPadding(4, 28, 4, 0)
        })
    }

    private fun showPhoneA() {
        root.removeAllViews()
        root.addView(heading("PHONE A — RECEIVER"))
        val info = TextView(this).apply {
            text = "Create an invitation and share it to Phone B."
            textSize = 15f
            setPadding(0, 8, 0, 18)
        }
        root.addView(info)
        status = TextView(this).apply {
            text = "Receiver is not connected."
            textSize = 15f
            setPadding(0, 14, 0, 14)
        }
        root.addView(status)
        root.addView(button("CREATE INVITE LINK") {
            val code = UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
            val link = "phantomvault://join?code=$code"
            status.text = "Invitation created: $code\nShare this link with Phone B."
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "PHANTOM VAULT invitation")
                putExtra(Intent.EXTRA_TEXT, "Open this PHANTOM VAULT invitation on Phone B:\n$link\nCode: $code")
            }
            startActivity(Intent.createChooser(send, "Share invitation"))
        })
        root.addView(button("BACK") { showHome() })
    }

    private fun showPhoneB(inviteCode: String) {
        phoneBVisible = true
        root.removeAllViews()
        root.addView(heading("PHONE B — SOURCE"))
        root.addView(TextView(this).apply {
            text = "This scanner checks accessible shared files on this phone. File access is requested before scanning. No files are transferred in this prototype."
            textSize = 15f
            setPadding(0, 4, 0, 16)
        })
        val codeInput = EditText(this).apply {
            hint = "Invitation code"
            setSingleLine(true)
            setText(inviteCode)
        }
        root.addView(codeInput)
        status = TextView(this).apply {
            text = if (inviteCode.isBlank()) "No invitation received yet." else "Invitation code received: $inviteCode\nPairing server and transfer are not implemented yet."
            textSize = 14f
            setPadding(0, 10, 0, 14)
        }
        root.addView(status)
        root.addView(button("CHECK INVITATION") {
            val code = codeInput.text.toString().trim()
            status.text = if (code.isBlank()) "Enter the invitation code from Phone A."
            else "Code entered: $code\nThe real device pairing/transfer service is the next development step."
        })
        root.addView(button("OLD PHOTOS SCANNER") { startScanAfterPermissionCheck() })
        root.addView(button("OPEN PERMISSION SETTINGS") { openPermissionSettings() })
        results = TextView(this).apply { textSize = 12f; setPadding(0, 12, 0, 12) }
        val scroll = ScrollView(this).apply { addView(results) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("BACK") { showHome() })
        refreshPermissionStatus()
    }

    private fun hasFileAccess(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()

    private fun refreshPermissionStatus() {
        if (::status.isInitialized) status.text = if (hasFileAccess()) {
            "Storage permission: READY.\nTap OLD PHOTOS SCANNER to begin."
        } else {
            "Storage permission: NOT GRANTED.\nTap OLD PHOTOS SCANNER for guided permission setup."
        }
    }

    private fun startScanAfterPermissionCheck() {
        if (hasFileAccess()) {
            scanFiles()
        } else {
            status.text = "Permission is required before scanning. On the Android settings screen, enable Allow access to manage all files for PHANTOM VAULT. Then return here and tap OLD PHOTOS SCANNER again."
            openPermissionSettings()
        }
    }

    private fun openPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:$packageName")))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else Toast.makeText(this, "This Android version does not require this special permission.", Toast.LENGTH_SHORT).show()
    }

    private fun scanFiles() {
        if (!hasFileAccess()) {
            status.text = "Storage permission is not enabled yet. Tap OLD PHOTOS SCANNER to open the permission setup."
            return
        }
        status.text = "Scanning shared storage…"
        results.text = ""
        executor.execute {
            val found = mutableListOf<String>()
            var totalBytes = 0L
            fun walk(dir: File) {
                val children = try { dir.listFiles() } catch (_: SecurityException) { null } ?: return
                for (file in children) {
                    if (file.path.contains("/Android/data/") || file.path.contains("/Android/obb/")) continue
                    try {
                        if (file.isDirectory) walk(file)
                        else if (file.isFile && file.canRead()) { found.add(file.absolutePath); totalBytes += file.length() }
                    } catch (_: SecurityException) { }
                }
            }
            walk(Environment.getExternalStorageDirectory())
            runOnUiThread {
                status.text = "Scan complete: ${found.size} files • ${formatBytes(totalBytes)}"
                results.text = found.take(300).joinToString("\n") + if (found.size > 300) "\n… and ${found.size - 300} more" else ""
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
