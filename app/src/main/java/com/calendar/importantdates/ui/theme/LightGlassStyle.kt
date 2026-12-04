package com.calendar.importantdates.ui.theme

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Consistent Lavender Frost controls. Intentionally a no-op in dark mode:
 * Midnight Violet keeps its approved v3.1 appearance.
 */
object LightGlassStyle {
    fun isLight(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) !=
            Configuration.UI_MODE_NIGHT_YES

    fun button(button: MaterialButton, density: Float) {
        if (!isLight(button.context)) return
        button.backgroundTintList = ColorStateList.valueOf(Color.argb(190, 255, 255, 255))
        button.strokeColor = ColorStateList.valueOf(Color.argb(232, 255, 255, 255))
        button.strokeWidth = (1.2f * density).toInt().coerceAtLeast(1)
        button.cornerRadius = (22f * density).toInt()
        button.elevation = 2.5f * density
    }

    fun fab(button: FloatingActionButton, density: Float) {
        if (!isLight(button.context)) return
        button.backgroundTintList = ColorStateList.valueOf(Color.argb(222, 248, 241, 255))
        button.elevation = 5f * density
        button.translationZ = 1.5f * density
        button.shapeAppearanceModel = button.shapeAppearanceModel.toBuilder()
            .setAllCornerSizes(23f * density)
            .build()
        button.scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
    }

    fun pressFeedback(view: View) {
        if (!isLight(view.context)) return
        view.isClickable = true
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(110L).start()
                }
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(160L).start()
                }
            }
            false
        }
    }
}
