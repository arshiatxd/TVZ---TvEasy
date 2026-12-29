package com.tveasy.app.ui.common

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.tveasy.app.R

object TvEasyDropdown {

    fun show(
        anchor: View,
        labels: List<String>,
        selectedIndex: Int = -1,
        onSelected: (Int) -> Unit
    ) {
        if (labels.isEmpty()) return
        val ctx = anchor.context
        val d = ctx.resources.displayMetrics.density
        val minW = (176 * d).toInt().coerceAtLeast(anchor.width)
        val maxW = (ctx.resources.displayMetrics.widthPixels * 0.72f).toInt()
        val widthPx = minW.coerceAtMost(maxW)

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (6 * d).toInt()
            setPadding(pad, pad, pad, pad)
        }
        val scroll = ScrollView(ctx).apply {
            background = ContextCompat.getDrawable(ctx, R.drawable.bg_dropdown_menu)
            elevation = 12f * d
            isVerticalScrollBarEnabled = false
            clipToOutline = true
            addView(container)
        }

        val maxH = (320 * d).toInt()
        val popup = PopupWindow(
            scroll,
            widthPx,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = true
            isFocusable = true
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            elevation = 14f * d
            if (labels.size > 7) height = maxH
        }

        val inflater = LayoutInflater.from(ctx)
        val accent = ContextCompat.getColor(ctx, R.color.accent_primary)
        val primary = ContextCompat.getColor(ctx, R.color.text_primary)
        val isRtl = anchor.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
        scroll.layoutDirection = if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        container.layoutDirection = scroll.layoutDirection

        labels.forEachIndexed { idx, label ->
            val row = inflater.inflate(R.layout.item_dropdown_option, container, false)
            val tv = row.findViewById<TextView>(R.id.dropdownOptionLabel)
            val dot = row.findViewById<View>(R.id.dropdownOptionDot)
            val active = idx == selectedIndex
            tv.text = label
            tv.setTextColor(if (active) accent else primary)
            tv.setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
            dot.visibility = if (active) View.VISIBLE else View.GONE
            row.isFocusable = true
            row.isClickable = true
            row.isSelected = active
            row.setOnClickListener {
                popup.dismiss()
                onSelected(idx)
            }
            container.addView(row)
        }

        popup.showAsDropDown(anchor, 0, (6 * d).toInt())
    }
}
