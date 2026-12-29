package com.tveasy.app.update

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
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
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_update_glass, null, false)
        val titleView = view.findViewById<TextView>(R.id.updateTitle)
        val versionBadge = view.findViewById<TextView>(R.id.updateVersionBadge)
        val sizeView = view.findViewById<TextView>(R.id.updateSizeText)
        val notesView = view.findViewById<TextView>(R.id.updateNotesText)
        val dontShowCheckBox = view.findViewById<CheckBox>(R.id.checkDontShowAgain)
        val btnLater = view.findViewById<Button>(R.id.btnUpdateLater)
        val btnAction = view.findViewById<Button>(R.id.btnUpdateAction)

        val readyApk = app.updater.getReadyDownloadedApk(info)
        val sizeMb = (readyApk?.length() ?: info.asset.sizeBytes) / (1024.0 * 1024.0)
        val lang = app.prefs.language
        val isFa = lang.lowercase(Locale.ROOT).startsWith("fa")
        val targetDir = if (isFa) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        view.layoutDirection = targetDir
        notesView.layoutDirection = targetDir
        notesView.textDirection = if (isFa) View.TEXT_DIRECTION_RTL else View.TEXT_DIRECTION_LTR
        notesView.gravity = Gravity.START

        val headingColor = ContextCompat.getColor(context, R.color.glass_text_primary)
        val accentColor = ContextCompat.getColor(context, R.color.accent_primary)
        val codeBgColor = ContextCompat.getColor(context, R.color.bg_pill_subtle)
        val formattedNotes = ReleaseNotesFormatter.formatForTextView(
            rawNotes = info.notes,
            language = lang,
            headingColor = headingColor,
            boldColor = headingColor,
            codeBgColor = codeBgColor,
            codeTextColor = accentColor,
            density = context.resources.displayMetrics.density
        ).ifBlank { info.asset.name }

        titleView.text = context.getString(R.string.update_available_title, info.tagName)
        versionBadge.text = info.tagName
        sizeView.text = when {
            readyApk != null && sizeMb > 0.05 -> context.getString(R.string.update_ready_cached, sizeMb)
            sizeMb > 0.05 -> context.getString(R.string.update_size_mb, sizeMb)
            else -> info.asset.name
        }
        notesView.text = formattedNotes
        btnAction.setText(if (readyApk != null) R.string.update_install_only else R.string.update_download_install)

        val saveDismissPref = {
            if (dontShowCheckBox.isChecked) {
                app.prefs.dismissedUpdateTag = info.tagName
            }
        }

        val dialog = AlertDialog.Builder(context, R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setView(view)
            .setOnCancelListener { saveDismissPref() }
            .create()

        applyGlassWindow(dialog, context)

        btnLater.setOnClickListener {
            saveDismissPref()
            dialog.dismiss()
        }
        btnAction.setOnClickListener {
            dialog.dismiss()
            if (readyApk != null) {
                launchInstallerWithPermissionCheck(context, readyApk)
            } else {
                startDownloadWithProgress(context, scope, app, info)
            }
        }

        dialog.show()
        btnAction.post { btnAction.requestFocus() }
    }

    private fun startDownloadWithProgress(
        context: Context,
        scope: LifecycleCoroutineScope,
        app: TvEasyApp,
        info: ReleaseInfo
    ) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_update_progress_glass, null, false)
        val titleView = view.findViewById<TextView>(R.id.updateProgressTitle)
        val statusText = view.findViewById<TextView>(R.id.updateProgressStatus)
        val progressBar = view.findViewById<ProgressBar>(R.id.updateProgressBar)
        val btnCancel = view.findViewById<Button>(R.id.btnCancelDownload)

        titleView.text = info.tagName
        statusText.text = context.getString(R.string.update_downloading, 0, "0 MB", formatMb(info.asset.sizeBytes))
        progressBar.max = 100
        progressBar.progress = 0

        var downloadJob: Job? = null
        val dialog = AlertDialog.Builder(context, R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setView(view)
            .setCancelable(false)
            .create()

        applyGlassWindow(dialog, context)

        btnCancel.setOnClickListener {
            downloadJob?.cancel()
            dialog.dismiss()
        }
        dialog.show()

        downloadJob = scope.launch {
            val res = app.updater.downloadApk(info.asset.downloadUrl, info.tagName) { downloaded, total ->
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

    private fun applyGlassWindow(dialog: Dialog, context: Context) {
        val window = dialog.window ?: return
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val marginPx = (20 * context.resources.displayMetrics.density).toInt()
        window.decorView.setPadding(marginPx, marginPx, marginPx, marginPx)
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            val attrs = window.attributes
            attrs.blurBehindRadius = 32
            window.attributes = attrs
        }
    }

    private fun launchInstallerWithPermissionCheck(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            AlertDialog.Builder(context, R.style.ThemeOverlay_TvEasy_GlassDialog)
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
