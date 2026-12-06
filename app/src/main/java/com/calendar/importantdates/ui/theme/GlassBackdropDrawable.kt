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
        intArrayOf(0xFFF7F3FF.toInt(), 0xFFF1E9FB.toInt()),
        intArrayOf(0xFFF4F9FF.toInt(), 0xFFE5EEFF.toInt()),
        intArrayOf(0xFFF4FCFA.toInt(), 0xFFE1F5F1.toInt()),
        intArrayOf(0xFFFAFAFC.toInt(), 0xFFE9ECF3.toInt())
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
        if (dark) {
            // Preserve the previously approved dark-theme lighting.
            val glow = accents[index]
            glow(canvas, width * 0.83f, height * 0.13f, width * 0.8f,
                glow, 92)
            glow(canvas, width * 0.08f, height * 0.49f, width * 0.71f,
                0xFF6274FC.toInt(), 61)
            glow(canvas, width * 0.84f, height * 0.76f, width * 0.85f,
                if (index == 2) 0xFF91BAF5.toInt() else glow, 65)
        } else {
            // Three very broad, pre-softened light pools behind translucent panels.
            val secondary = when (index) {
                1 -> 0xFFCFE5FF.toInt()
                2 -> 0xFFB7EAE4.toInt()
                3 -> 0xFFCBD2E0.toInt()
                else -> 0xFFE9DFFF.toInt()
            }
            glow(canvas, width * 0.84f, height * 0.15f, width * 1.12f,
                secondary, 164)
            glow(canvas, width * 0.08f, height * 0.47f, width * 1.2f,
                0xFFDDE8FF.toInt(), 123)
            glow(canvas, width * 0.78f, height * 0.83f, width * 1.05f,
                if (index == 0) 0xFFF5E5FA.toInt() else secondary, 113)
        }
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
