package com.tbv.totalrecovery.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

/**
 * Adds rounded background to a View.
 */
class FocusView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private val transparentPaint = Paint()
    private val semiBlackPaint = Paint()
    private val path = Path()

    init {
        transparentPaint.color = Color.TRANSPARENT
        transparentPaint.strokeWidth = 10f

        semiBlackPaint.color = Color.TRANSPARENT
        semiBlackPaint.strokeWidth = 10f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        path.reset()

        path.addCircle(
            (canvas.width / 2).toFloat(),
            (canvas.height / 2).toFloat(),
            canvas.width * .8f / 2,
            Path.Direction.CW
        )

        path.fillType = Path.FillType.INVERSE_EVEN_ODD

        canvas.drawCircle(
            (canvas.width / 2).toFloat(),
            (canvas.height / 2).toFloat(),
            canvas.width * .8f / 2,
            transparentPaint
        )

        canvas.drawPath(path, semiBlackPaint)
        canvas.clipPath(path)
        canvas.drawColor(ContextCompat.getColor(context, android.R.color.white))
    }
}
