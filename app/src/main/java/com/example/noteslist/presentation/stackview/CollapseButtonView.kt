package com.example.noteslist.presentation.stackview

import com.example.noteslist.presentation.ext.dp
import com.example.noteslist.presentation.ext.sp
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.example.noteslist.R
import kotlin.math.ceil

class CollapseButtonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var text: String = context.getString(R.string.collapse_button)
        set(value) {
            field = value
            requestLayout()
            invalidate()
        }

    private val verticalPadding = dp(10f)
    private val cornerRadius = dp(14f)

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFEFF3F8.toInt()
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFF2C3A4B.toInt()
        textSize = sp(14f)
        isFakeBoldText = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)

        val textHeight = ceil(textPaint.fontMetrics.bottom - textPaint.fontMetrics.top).toInt()
        val desiredHeight = (verticalPadding * 2 + textHeight).toInt()

        setMeasuredDimension(
            resolveSize(width, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRoundRect(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            cornerRadius,
            cornerRadius,
            backgroundPaint
        )

        val baseline =
            height / 2f - (textPaint.fontMetrics.ascent + textPaint.fontMetrics.descent) / 2f
        val textWidth = textPaint.measureText(text)

        canvas.drawText(
            text,
            (width - textWidth) / 2f,
            baseline,
            textPaint
        )
    }
}