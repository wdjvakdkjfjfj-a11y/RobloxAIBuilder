
package com.roblox.aibuilder

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.*

class AuraView(
    context: Context,
    private val bubbleMode: Boolean = false
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progress = 0f
    private val animator = ValueAnimator.ofFloat(0f, 360f)

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        animator.duration = 5000
        animator.repeatCount = ValueAnimator.INFINITE
        animator.interpolator = LinearInterpolator()
        animator.addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
        animator.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.38f
        val angle = progress

        drawRing(canvas, cx, cy, radius, 7f, angle)
        drawRing(canvas, cx, cy, radius * 0.78f, 4f, -angle * 1.4f)
        drawTrails(canvas, cx, cy, radius, angle)

        if (bubbleMode) {
            drawRipples(canvas, cx, cy, radius, angle)
        }
    }

    private fun drawRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        stroke: Float,
        rotation: Float
    ) {
        val colors = intArrayOf(
            Color.TRANSPARENT,
            Color.CYAN,
            Color.BLUE,
            Color.MAGENTA,
            Color.TRANSPARENT
        )

        val shader = SweepGradient(cx, cy, colors, null)
        paint.shader = shader
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.ROUND
        paint.maskFilter = BlurMaskFilter(stroke * 2.5f, BlurMaskFilter.Blur.NORMAL)

        canvas.save()
        canvas.rotate(rotation, cx, cy)
        canvas.drawCircle(cx, cy, radius, paint)
        canvas.restore()

        paint.maskFilter = null
        paint.shader = null
    }

    private fun drawTrails(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        angle: Float
    ) {
        val path = Path()
        path.addCircle(cx, cy, radius, Path.Direction.CW)
        val measure = PathMeasure(path, false)

        for (i in 0..2) {
            val distance = (
                (angle / 360f + i / 3f) % 1f
            ) * measure.length

            val position = FloatArray(2)
            measure.getPosTan(distance, position, null)

            paint.color = when (i) {
                0 -> Color.CYAN
                1 -> Color.MAGENTA
                else -> Color.BLUE
            }

            paint.style = Paint.Style.FILL
            paint.maskFilter = BlurMaskFilter(
                12f, BlurMaskFilter.Blur.NORMAL
            )
            canvas.drawCircle(
                position[0], position[1], 8f, paint
            )
            paint.maskFilter = null
        }
    }

    private fun drawRipples(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        angle: Float
    ) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.CYAN

        for (i in 0..1) {
            val phase = (angle / 360f + i * 0.5f) % 1f
            val rippleRadius = radius * (0.8f + phase * 0.5f)
            paint.alpha = ((1f - phase) * 180).toInt()

            canvas.drawCircle(
                cx, cy, rippleRadius, paint
            )
        }
        paint.alpha = 255
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }
}
