package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.View
import com.digital_tectonics.eveminingtimer.R
import android.util.TypedValue

/**
 * CircleProgressView
 *
 * @author Daniel Randall on 2/12/19.
 */
class CircleProgressView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr)  {
    companion object {
        private val TAG: String = CircleProgressView::class.java.simpleName
    }
    private var viewBounds = RectF()
    private var backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progressPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progressSecondaryPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var linePaint = Paint()
    private var maxValue: Float = 100f
    private var progress: Int = 0
    private var primeSweepAngle: Float = 0f
    private var secondaryProgress: Int = 0
    private var secondSweepAngle: Float = 0f
    private var progressSections: Int = 3
    private val circleRotation: Float = 360f

    init {
        val strokeWidth = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 28f, resources.displayMetrics)
        Log.d(TAG, "StrokeWidth: $strokeWidth")
        backgroundPaint.color = resources.getColor(R.color.light_gray)
        backgroundPaint.strokeWidth = strokeWidth
        backgroundPaint.style = Paint.Style.STROKE
        linePaint.color = resources.getColor(R.color.purple)
        linePaint.strokeWidth = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2f, resources.displayMetrics)
        linePaint.isAntiAlias = true
        progressPaint.color = resources.getColor(R.color.blue)
        progressPaint.strokeWidth = strokeWidth
        progressPaint.style = Paint.Style.STROKE
        progressSecondaryPaint.color = resources.getColor(R.color.red)
        progressSecondaryPaint.strokeWidth = strokeWidth
        progressSecondaryPaint.style = Paint.Style.STROKE
    }

//    public override fun onSaveInstanceState(): Parcelable? {
//        super.onSaveInstanceState()
//        // Save current View's state here
//        return Bundle()
//    }
//
//    public override fun onRestoreInstanceState(state: Parcelable) {
//        super.onRestoreInstanceState(state)
//        // Restore View's state here
//    }

    override fun onDraw (canvas: Canvas) {
//        Log.d(TAG, "onDraw")
        viewBounds.set(backgroundPaint.strokeWidth, backgroundPaint.strokeWidth, width.toFloat() - backgroundPaint.strokeWidth, height.toFloat() - backgroundPaint.strokeWidth)
        canvas.drawArc(viewBounds, 270f, 360f, false, backgroundPaint)
        canvas.save()
        if (progress > 0) {
            canvas.drawArc(viewBounds, 270f, primeSweepAngle, false, progressPaint)
        }
        canvas.save()
        if (secondaryProgress > 0) {
            canvas.drawArc(viewBounds, 270f, secondSweepAngle, false, progressSecondaryPaint)
        }
        canvas.save()
        for(i in 1..progressSections) {
            canvas.drawLine(width / 2f - linePaint.strokeWidth / 2f, 8f, width / 2f - linePaint.strokeWidth / 2f, backgroundPaint.strokeWidth * 2f, linePaint)
            canvas.rotate(circleRotation / progressSections, width / 2f, height / 2f)
        }
        canvas.restore()
    }

    fun getMaxValue() : Int {
        return maxValue.toInt()
    }

    fun setMaxValue(value: Int) {
        maxValue = value.toFloat()
    }

    fun setMaxValue(value: Long) {
        maxValue = (value / 1000L).toFloat()
    }

    fun getProgress(): Int {
        return progress
    }

    fun setProgress(value: Int) {
        if (value > progress) {
            progress = value
            primeSweepAngle = (progress.toFloat() / maxValue) * circleRotation
            invalidate()
        }
        Log.d(TAG, "progress: $progress")
    }

    fun getSecondaryProgress(): Int {
        return secondaryProgress
    }

    fun setSecondaryProgress(value: Int) {
        if (value > secondaryProgress) {
            secondaryProgress = value
            secondSweepAngle = (secondaryProgress.toFloat() / maxValue) * circleRotation
            invalidate()
        }
        Log.d(TAG, "progress: $progress")
    }

    fun setSections(count : Int) {
        progressSections = if (count > 0) { count } else { 1 }
        invalidate()
    }

    fun getSections() : Int {
        return if (progressSections > 0) { progressSections } else { 1 }
    }

    fun softReset() {
        progress = 0
        primeSweepAngle = 0f
        secondaryProgress = 0
        secondSweepAngle = 0f
        invalidate()
        Log.d(TAG, "reset")
    }
}