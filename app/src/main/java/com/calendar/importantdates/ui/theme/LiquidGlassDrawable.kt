package com.calendar.importantdates.ui.theme

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable

/**
 * Lightweight glass surface: layered translucency, a specular top edge and
 * contrasting borders. Keeps text and touch targets crisp.
 *
 * Deliberately NOT marketed as dynamic backdrop blur: for that effect a separate
 * behind-the-view blur pipeline is necessary; RenderEffect on the card itself
 * would also blur its text.
 */
class LiquidGlassDrawable(
    private val dark: Boolean,
    private val palette: Int,
    private val density: Float,
    private val cornerDp: Float = 28f
) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val accent = intArrayOf(0xFF9B64E8.toInt(), 0xFF448CE7.toInt(),
        0xFF13A99C.toInt(), 0xFF858B99.toInt())[palette.coerceIn(0, 3)]

    override fun draw(canvas: Canvas) {
        val bounds = bounds
        if (bounds.isEmpty) return
        val inset = 1f * density
        rect.set(bounds.left + inset, bounds.top + inset,
            bounds.right - inset, bounds.bottom - inset)
        val radius = cornerDp * density
        val fill = if (dark) {
            intArrayOf(0xB24C435F.toInt(), 0x704C425E, 0x955B5270.toInt())
        } else {
            intArrayOf(0xEAFFFFFF.toInt(), 0xB8FFFFFF.toInt(), 0xD4FFFFFF.toInt())
        }
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
            fill, floatArrayOf(0f, 0.46f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.shader = null

        // The bright rim is subtle on the dark palette, crisp on the light palette.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.15f * density
        paint.color = if (dark) 0x929F91C0.toInt() else Color.WHITE
        canvas.drawRoundRect(rect, radius, radius, paint)

        rect.inset(2.2f * density, 2.2f * density)
        paint.strokeWidth = 0.7f * density
        paint.color = if (dark) 0x356A6092 else 0x9AFFFFFF.toInt()
        canvas.drawRoundRect(rect, radius - 2f * density, radius - 2f * density, paint)

        // Restrained tint from the selected palette. Never tint readable text.
        paint.strokeWidth = 1f * density
        paint.color = Color.argb(if (dark) 65 else 42,
            Color.red(accent), Color.green(accent), Color.blue(accent))
        canvas.drawArc(rect.left, rect.top, rect.right, rect.bottom,
            200f, 105f, false, paint)

        paint.style = Paint.Style.FILL
        paint.shader = null
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}