package com.tveasy.app.ui.player

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.tveasy.app.R
import com.tveasy.app.network.StreamHeaderResolver

object ExternalPlayerLauncher {

    fun open(
        context: Context,
        url: String,
        title: String,
        userAgent: String? = null,
        referer: String? = null,
        cookie: String? = null
    ): Boolean {
        if (url.isBlank()) return false

        val headersList = mutableListOf<String>()
        if (!userAgent.isNullOrBlank()) {
            headersList.add("User-Agent")
            headersList.add(userAgent)
        }
        StreamHeaderResolver.resolveDefaultHeaders(url, referer).forEach { (k, v) ->
            headersList.add(k)
            headersList.add(v)
        }
        if (!cookie.isNullOrBlank()) {
            headersList.add("Cookie")
            headersList.add(cookie)
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse(url), "video/*")
            putExtra("title", title)
            putExtra("secure_uri", true)
            if (headersList.isNotEmpty()) {
                putExtra("headers", headersList.toTypedArray())
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            val chooser = Intent.createChooser(intent, context.getString(R.string.open_in_external_player)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.no_external_player, Toast.LENGTH_SHORT).show()
            false
        } catch (_: Exception) {
            Toast.makeText(context, R.string.no_external_player, Toast.LENGTH_SHORT).show()
            false
        }
    }
}
