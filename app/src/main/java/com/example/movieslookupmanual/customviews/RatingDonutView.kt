package com.example.movieslookupmanual.customviews

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.withTranslation
import com.example.movieslookupmanual.R
import java.util.Locale

class RatingDonutView @JvmOverloads constructor(
    context: Context, attributeSet: AttributeSet? = null
) : View(context, attributeSet) {
    private val oval = RectF()
    private var radius: Float = 0f
    private var centerX: Float = 0f
    private var centerY: Float = 0f
    private var stroke = 10f
    private var progress = 50
    private val digitSize = 45f

    init {
        // setting up our custom attributes
        val attrs =
            context.theme.obtainStyledAttributes(attributeSet, R.styleable.RatingDonutView, 0, 0)
        try {
            stroke = attrs.getDimension(
                R.styleable.RatingDonutView_stroke, stroke
            )
            progress = attrs.getInt(
                R.styleable.RatingDonutView_progress, progress
            ).coerceIn(0, 100)
        } finally {
            attrs.recycle()
        }
    }

    // animation variables
    private var progressAnimator: ValueAnimator? = null
    private var animatedProgress = progress.toFloat()

    // creating Paint objects once for each View instance
    private val digitPaint = Paint().apply {
        style = Paint.Style.FILL_AND_STROKE
        strokeWidth = 2f
        setShadowLayer(5f, 0f, 0f, Color.DKGRAY)
        textSize = digitSize
        typeface = Typeface.SANS_SERIF
        color = getPaintColor(progress)
        textAlign = Paint.Align.CENTER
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

    // all size recalculations here - only when needed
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

    // getting rating based paint color from resources
    private fun getPaintColor(progress: Int): Int {
        val colorRes = when (progress) {
            in 0..25 -> R.color.red_low_rating
            in 26..50 -> R.color.orange_average_rating
            in 51..75 -> R.color.yellow_ok_rating
            else -> R.color.green_high_rating
        }
        return ContextCompat.getColor(context, colorRes)
    }

    // drawing the circle and the rating-based open arc
    private fun drawRatingShape(canvas: Canvas) {
        canvas.withTranslation(centerX, centerY) {
            canvas.drawCircle(0f, 0f, radius, bgPaint)
            // drawing the progress bar considering the animation
            canvas.drawArc(oval, -90f, animatedProgress * 3.6f, false, strokePaint)
        }
    }

    private fun drawRatingDigits(canvas: Canvas) {
        // one digit after dot formatting for rating
        val ratingText = String.format(Locale.US, "%.1f", progress / 10f)
        // calculating the center vertically with Paint ascent and descent methods
        val textY = centerY - (digitPaint.ascent() + digitPaint.descent()) / 2f
        // drawing the aligned and formatted text (horizontal alignment already applied in the
        // Paint object)
        canvas.drawText(ratingText, centerX, textY, digitPaint)
    }

    // calling our own drawing methods
    override fun onDraw(canvas: Canvas) {
        drawRatingShape(canvas)
        drawRatingDigits(canvas)
    }

    // animated progress bar updating
    fun setProgress(newProgress: Int) {
        // adjusting within the range
        val validProgress = newProgress.coerceIn(0, 100)
        // checking for changes
        if (progress == validProgress) return
        // cancelling animation if already running
        progressAnimator?.cancel()
        // updating the progress bar if changed and painting with the right color
        progress = validProgress
        val newColor = getPaintColor(progress)
        strokePaint.color = newColor
        digitPaint.color = newColor
        // resetting the progress bar before the new animation
        animatedProgress = 0f
        invalidate()
        // setting up and starting the animation with a small delay
        progressAnimator = ValueAnimator.ofFloat(0f, progress.toFloat()).apply {
            startDelay = 300L
            duration = 1000L
            addUpdateListener {
                animatedProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }
}