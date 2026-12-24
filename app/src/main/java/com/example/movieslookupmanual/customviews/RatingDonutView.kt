package com.example.movieslookupmanual.customviews

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.movieslookupmanual.R
import kotlin.unaryMinus

class RatingDonutView @JvmOverloads constructor(
    context: Context, attributeSet: AttributeSet? = null
) : View(context, attributeSet) {
    private val oval = RectF()
    private var radius: Float = 0f
    private var centerX: Float = 0f
    private var centerY: Float = 0f
    private var stroke = 10f
    private var progress = 50
    private val digitSize = 60f

    init {
        //Получаем атрибуты и устанавливаем их в соответствующие поля
        val attrs =
            context.theme.obtainStyledAttributes(attributeSet, R.styleable.RatingDonutView, 0, 0)
        try {
            stroke = attrs.getDimension(
                R.styleable.RatingDonutView_stroke, stroke
            )
            progress = attrs.getInt(
                R.styleable.RatingDonutView_progress, progress
            )
        } finally {
            attrs.recycle()
        }
    }

    // creating Paint objects once for each View instance
    private val digitPaint = Paint().apply {
        style = Paint.Style.FILL_AND_STROKE
        strokeWidth = 2f
        setShadowLayer(5f, 0f, 0f, Color.DKGRAY)
        textSize = digitSize
        typeface = Typeface.SANS_SERIF
        color = getPaintColor(progress)
        isAntiAlias = true
    }
    private val strokePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        color = getPaintColor(progress)
        isAntiAlias = true
    }
    private val bgPaint = Paint().apply {
        style = Paint.Style.FILL
        color = Color.DKGRAY
        isAntiAlias = true
    }

    // size recalculations here
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        centerX = w / 2f
        centerY = h / 2f
        radius = minOf(w, h) / 2f

        val scale = radius * 0.8f
        oval.set(-scale, -scale, scale, scale)
    }

    // optimized onMeasure()
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val resolvedWidth = resolveSize(300, widthMeasureSpec)
        val resolvedHeight = resolveSize(300, heightMeasureSpec)
        setMeasuredDimension(resolvedWidth, resolvedHeight)
    }

    // getting rating based paint color
    private fun getPaintColor(progress: Int): Int {
            val colorRes = when (progress) {
            in 0..25 -> R.color.red_low_rating
            in 26..50 -> R.color.orange_average_rating
            in 51..75 -> R.color.yellow_ok_rating
            else -> R.color.green_high_rating
        }
        return ContextCompat.getColor(context, colorRes)
    }

    // drawing the circle and the open arc
    private fun drawRating(canvas: Canvas) {
        canvas.save()
        canvas.translate(centerX, centerY)
        canvas.drawCircle(0f, 0f, radius, bgPaint)
        canvas.drawArc(oval, -90f, progress * 3.6f, false, strokePaint)
        canvas.restore()
    }

    private fun drawText(canvas: Canvas) {
        //Форматируем текст, чтобы мы выводили дробное число с одной цифрой после точки
        val message = String.format("%.1f", progress / 10f)
        //Получаем ширину и высоту текста, чтобы компенсировать их при отрисовке, чтобы текст был
        //точно в центре
        val widths = FloatArray(message.length)
        digitPaint.getTextWidths(message, widths)
        var advance = 0f
        for (width in widths) advance += width
        //Рисуем наш текст
        canvas.drawText(message, centerX - advance / 2, centerY + advance / 4, digitPaint)
    }

    // calling our drawing methods
    override fun onDraw(canvas: Canvas) {
        drawRating(canvas)
        drawText(canvas)
    }

    fun setProgress(thisProgress: Int) {
        progress = thisProgress

        val newColor = getPaintColor(progress)
        strokePaint.color = newColor
        digitPaint.color = newColor

        invalidate()
    }
}