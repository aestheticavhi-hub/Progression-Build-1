package com.aviprogress.tracker

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private val prefs by lazy { getSharedPreferences("backup_settings", MODE_PRIVATE) }
    private val folderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                prefs.edit().putString("tree_uri", uri.toString()).apply()
                web.evaluateJavascript("window.onNativeBackupFolderSelected && window.onNativeBackupFolderSelected(true)", null)
                Toast.makeText(this, "Backup folder selected", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                web.evaluateJavascript("window.onNativeBackupFolderSelected && window.onNativeBackupFolderSelected(false)", null)
            }
        } else {
            web.evaluateJavascript("window.onNativeBackupFolderSelected && window.onNativeBackupFolderSelected(false)", null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(BackupBridge(), "AndroidBackup")
        web.loadUrl("file:///android_asset/index.html")
    }

    inner class BackupBridge {
        @JavascriptInterface fun chooseFolder() { runOnUiThread { folderPicker.launch(null) } }
        @JavascriptInterface fun saveBackup(payload: String): Boolean {
            return try {
                val uri = savedTree() ?: return false
                val dir = DocumentFile.fromTreeUri(this@MainActivity, uri) ?: return false
                val file = dir.findFile("progress-backup.json") ?: dir.createFile("application/json", "progress-backup.json") ?: return false
                contentResolver.openOutputStream(file.uri, "wt")?.use { it.write(payload.toByteArray(Charsets.UTF_8)) } ?: return false
                true
            } catch (_: Exception) { false }
        }
        @JavascriptInterface fun readBackup() {
            val result = try {
                val uri = savedTree()
                val dir = if (uri != null) DocumentFile.fromTreeUri(this@MainActivity, uri) else null
                val file = dir?.findFile("progress-backup.json")
                if (file != null) contentResolver.openInputStream(file.uri)?.bufferedReader()?.use { it.readText() } else null
            } catch (_: Exception) { null }
            val encoded = org.json.JSONObject.quote(result ?: "")
            runOnUiThread { web.evaluateJavascript("window.onNativeBackupRead && window.onNativeBackupRead($encoded)", null) }
        }
        @JavascriptInterface fun deleteBackup(): Boolean {
            return try {
                val uri = savedTree() ?: return false
                val dir = DocumentFile.fromTreeUri(this@MainActivity, uri) ?: return false
                dir.findFile("progress-backup.json")?.delete() ?: false
            } catch (_: Exception) { false }
        }
    }

    private fun savedTree(): Uri? = prefs.getString("tree_uri", null)?.let { Uri.parse(it) }
    @Deprecated("Deprecated in Java") override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
