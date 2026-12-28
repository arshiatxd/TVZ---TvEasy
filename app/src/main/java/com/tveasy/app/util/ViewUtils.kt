package com.tveasy.app.util

import android.graphics.Outline
import android.view.View
import android.view.ViewOutlineProvider

object ViewUtils {
    /**
     * Clips any ImageView (including Iran's Lion & Sun vector flag) to a crisp circle
     * on Android 8.0+ without allocating extra bitmap copies (zero RAM overhead).
     */
    fun applyCircleClip(view: View) {
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) {
                val size = minOf(v.width, v.height)
                val left = (v.width - size) / 2
                val top = (v.height - size) / 2
                outline.setOval(left, top, left + size, top + size)
            }
        }
        view.clipToOutline = true
    }
}
