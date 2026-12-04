package com.calendar.importantdates.ui.theme

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.RadialGradient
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
        if (!dark) {
            drawLightGlass(canvas, radius)
            return
        }
        val fill = if (dark) {
            intArrayOf(0xA95A4D79.toInt(), 0x704A466E, 0xB24B416D.toInt())
        } else {
            intArrayOf(0xE5FFFFFF.toInt(), 0x9EFFFFFF.toInt(), 0xCDFFFFFF.toInt())
        }
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
            fill, floatArrayOf(0f, 0.46f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.shader = null

        // A broad specular glow simulates the soft reflections of curved glass.
        val glow = if (dark) 0x669D82D8 else 0xAFFFFFFF.toInt()
        paint.shader = RadialGradient(rect.left + rect.width() * 0.2f,
            rect.top - rect.height() * 0.1f,
            maxOf(rect.width(), rect.height()) * 0.87f,
            intArrayOf(glow, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.save()
        val clip = android.graphics.Path().apply { addRoundRect(rect, radius, radius, android.graphics.Path.Direction.CW) }
        canvas.clipPath(clip)
        canvas.drawRoundRect(rect, radius, radius, paint)
        canvas.restore()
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
            198f, 120f, false, paint)

        paint.style = Paint.Style.FILL
        paint.shader = null
    }

    /** Light-only material: luminous upper rim, airy translucent body, no hard arc artifacts. */
    private fun drawLightGlass(canvas: Canvas, radius: Float) {
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            rect.left, rect.top, rect.right, rect.bottom,
            intArrayOf(0xECFFFFFF.toInt(), 0xB6FFFFFF.toInt(), 0xD9F9F7FF.toInt()),
            floatArrayOf(0f, 0.54f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.shader = null

        // Broad pearly reflection, clipped to the rounded panel.
        val highlight = android.graphics.Path().apply {
            addRoundRect(rect, radius, radius, android.graphics.Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(highlight)
        paint.shader = RadialGradient(
            rect.left + rect.width() * 0.14f,
            rect.top - rect.height() * 0.28f,
            maxOf(rect.width(), rect.height()) * 1.2f,
            intArrayOf(0xDFFFFFFF.toInt(), 0x00FFFFFF),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.shader = null
        canvas.restore()

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.35f * density
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(rect, radius, radius, paint)
        // A softly tinted secondary rim establishes depth without an inset rectangle.
        paint.strokeWidth = 0.55f * density
        paint.color = Color.argb(69, Color.red(accent), Color.green(accent), Color.blue(accent))
        rect.inset(1.4f * density, 1.4f * density)
        canvas.drawRoundRect(rect, radius - 1.4f * density,
            radius - 1.4f * density, paint)
        paint.style = Paint.Style.FILL
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}