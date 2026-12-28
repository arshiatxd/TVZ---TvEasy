package com.tveasy.app.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.lifecycle.LifecycleCoroutineScope
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

object UpdateDialogController {

    fun showUpdateAvailable(
        context: Context,
        scope: LifecycleCoroutineScope,
        app: TvEasyApp,
        info: ReleaseInfo
    ) {
        val sizeMb = info.asset.sizeBytes / (1024.0 * 1024.0)
        val previewNotes = info.notes
            .lineSequence()
            .take(10)
            .joinToString("\n")
            .take(600)

        val message = buildString {
            if (sizeMb > 0.05) {
                append(context.getString(R.string.update_size_mb, sizeMb))
                append("\n\n")
            }
            if (previewNotes.isNotBlank()) {
                append(previewNotes)
            }
        }.ifBlank { info.asset.name }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val scrollView = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        val msgView = TextView(context).apply {
            text = message
            textSize = 14f
        }
        scrollView.addView(msgView)
        val dontShowCheckBox = CheckBox(context).apply {
            text = context.getString(R.string.update_dont_show_again)
            isChecked = false
            isFocusable = true
            setPadding(8, 20, 8, 8)
        }
        container.addView(scrollView)
        container.addView(dontShowCheckBox)

        val saveDismissPref = {
            if (dontShowCheckBox.isChecked) {
                app.prefs.dismissedUpdateTag = info.tagName
            }
        }

        AlertDialog.Builder(context)
            .setTitle(context.getString(R.string.update_available_title, info.tagName))
            .setView(container)
            .setPositiveButton(R.string.update_download_install) { _, _ ->
                startDownloadWithProgress(context, scope, app, info)
            }
            .setNegativeButton(R.string.update_later) { _, _ ->
                saveDismissPref()
            }
            .setOnCancelListener {
                saveDismissPref()
            }
            .show()
    }

    private fun startDownloadWithProgress(
        context: Context,
        scope: LifecycleCoroutineScope,
        app: TvEasyApp,
        info: ReleaseInfo
    ) {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 24)
        }
        val statusText = TextView(context).apply {
            text = context.getString(R.string.update_downloading, 0, "0 MB", formatMb(info.asset.sizeBytes))
            textSize = 14f
        }
        val progressBar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progress = 0
            setPadding(0, 16, 0, 0)
        }
        container.addView(statusText)
        container.addView(progressBar)

        var downloadJob: Job? = null
        val dialog = AlertDialog.Builder(context)
            .setTitle(info.tagName)
            .setView(container)
            .setCancelable(false)
            .setNegativeButton(R.string.cancel) { _, _ -> downloadJob?.cancel() }
            .create()
        dialog.show()

        downloadJob = scope.launch {
            val res = app.updater.downloadApk(info.asset.downloadUrl) { downloaded, total ->
                val effectiveTotal = if (total > 0L) total else info.asset.sizeBytes
                val pct = if (effectiveTotal > 0L) {
                    ((downloaded * 100L) / effectiveTotal).toInt().coerceIn(0, 100)
                } else {
                    0
                }
                scope.launch(Dispatchers.Main) {
                    if (dialog.isShowing) {
                        progressBar.isIndeterminate = effectiveTotal <= 0L
                        progressBar.progress = pct
                        statusText.text = context.getString(
                            R.string.update_downloading,
                            pct,
                            formatMb(downloaded),
                            formatMb(effectiveTotal)
                        )
                    }
                }
            }

            withContext(Dispatchers.Main) {
                if (dialog.isShowing) dialog.dismiss()
                res.onSuccess { file ->
                    launchInstallerWithPermissionCheck(context, file)
                }.onFailure {
                    Toast.makeText(context, R.string.update_download_failed, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun launchInstallerWithPermissionCheck(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            AlertDialog.Builder(context)
                .setTitle(R.string.update_permission_title)
                .setMessage(R.string.update_permission_msg)
                .setPositiveButton(R.string.update_open_settings) { _, _ ->
                    try {
                        val settingsIntent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(settingsIntent)
                    } catch (_: Exception) {
                        Toast.makeText(context, R.string.update_download_failed, Toast.LENGTH_SHORT).show()
                    }
                }
                .setNeutralButton(R.string.update_install_now) { _, _ ->
                    openPackageInstaller(context, apkFile)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
            return
        }
        openPackageInstaller(context, apkFile)
    }

    private fun openPackageInstaller(context: Context, apkFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, R.string.update_download_failed, Toast.LENGTH_LONG).show()
        }
    }

    private fun formatMb(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}
