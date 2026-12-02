package com.calendar.importantdates.ui.theme

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.drawable.Drawable

/**
 * Pre-blurred ambient light backdrop. Glass cards tint this background without
 * blurring their foreground text or the Yandex ad view.
 */
class GlassBackdropDrawable(
    private val dark: Boolean,
    private val palette: Int
) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val backgrounds = arrayOf(
        intArrayOf(0xFFF1E7FD.toInt(), 0xFFF7EEF8.toInt()),
        intArrayOf(0xFFDFECFF.toInt(), 0xFFF5F9FF.toInt()),
        intArrayOf(0xFFDDF5F0.toInt(), 0xFFF3FAF9.toInt()),
        intArrayOf(0xFFE9EAEE.toInt(), 0xFFFAFAFC.toInt())
    )
    private val darkBackgrounds = arrayOf(
        intArrayOf(0xFF24182E.toInt(), 0xFF11111E.toInt()),
        intArrayOf(0xFF14283E.toInt(), 0xFF0B1324.toInt()),
        intArrayOf(0xFF10333A.toInt(), 0xFF081A23.toInt()),
        intArrayOf(0xFF242529.toInt(), 0xFF0D0E12.toInt())
    )
    private val accents = intArrayOf(0xFFA96BEC.toInt(), 0xFF73AFF3.toInt(),
        0xFF4FD7BF.toInt(), 0xFF9BA1AE.toInt())

    override fun draw(canvas: Canvas) {
        val b = bounds
        val width = b.width().toFloat()
        val height = b.height().toFloat()
        if (width <= 0f || height <= 0f) return
        val index = palette.coerceIn(0, 3)
        val colors = (if (dark) darkBackgrounds else backgrounds)[index]
        paint.shader = LinearGradient(0f, 0f, width, height, colors[0], colors[1], Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null
        val glow = accents[index]
        glow(canvas, width * 0.83f, height * 0.13f, width * 0.8f,
            glow, if (dark) 92 else 84)
        glow(canvas, width * 0.08f, height * 0.49f, width * 0.71f,
            if (dark) 0xFF6274FC.toInt() else 0xFF8DBEFF.toInt(), if (dark) 61 else 66)
        glow(canvas, width * 0.84f, height * 0.76f, width * 0.85f,
            if (index == 2) 0xFF91BAF5.toInt() else glow, if (dark) 65 else 63)
    }

    private fun glow(canvas: Canvas, x: Float, y: Float, radius: Float, color: Int, alpha: Int) {
        val center = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
        paint.shader = RadialGradient(x, y, radius,
            intArrayOf(center, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(x, y, radius, paint)
        paint.shader = null
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}
