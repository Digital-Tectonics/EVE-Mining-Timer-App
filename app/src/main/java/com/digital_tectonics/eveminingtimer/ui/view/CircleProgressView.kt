/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.View
import com.digital_tectonics.eveminingtimer.R

/**
 * CircleProgressView
 *
 * @author Daniel Randall on 2/12/19.
 */
class CircleProgressView : View {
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

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(
            context: Context,
            attrs: AttributeSet? = null,
            defStyleAttr: Int = 0
    ) : super(context, attrs, defStyleAttr) {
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

    override fun onDraw(canvas: Canvas) {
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
        for (i in 1..progressSections) {
            canvas.drawLine(width / 2f - linePaint.strokeWidth / 2f, 8f, width / 2f - linePaint.strokeWidth / 2f, backgroundPaint.strokeWidth * 2f, linePaint)
            canvas.rotate(circleRotation / progressSections, width / 2f, height / 2f)
        }
        canvas.restore()
    }

    /**
     * @return [Int] max value of progress
     */
    fun getMaxValue(): Int {
        return maxValue.toInt()
    }

    /**
     * Set the maximum value for the progress that can be displayed
     * @param value [Int]
     */
    fun setMaxValue(value: Int) {
        maxValue = value.toFloat()
    }

    /**
     * Set maximum value for the progress that can be displayed
     * @param value [Long]
     */
    fun setMaxValue(value: Long) {
        maxValue = (value / 1000L).toFloat()
    }

    /**
     * Get the current Primary progress
     * @return [Int]
     */
    fun getProgress(): Int {
        return progress
    }

    /**
     * Set the Primary progress for display
     * @param value [Int]
     */
    fun setProgress(value: Int) {
        if (value > progress) {
            progress = value
            primeSweepAngle = (progress.toFloat() / maxValue) * circleRotation
            invalidate()
        }
//        Log.d(TAG, "progress: $progress")
    }

    /**
     * Get the current Secondary progress
     * @return [Int]
     */
    fun getSecondaryProgress(): Int {
        return secondaryProgress
    }

    /**
     * Set the Secondary progress for display
     * @param value [Int]
     */
    fun setSecondaryProgress(value: Int) {
        if (value > secondaryProgress) {
            secondaryProgress = value
            secondSweepAngle = (secondaryProgress.toFloat() / maxValue) * circleRotation
            invalidate()
        }
        Log.d(TAG, "progress: $progress")
    }

    /**
     * Set the number of displayed Sections
     * @param count [Int] default is 1
     */
    fun setSections(count: Int) {
        progressSections = if (count > 0) {
            count
        } else {
            1
        }
        invalidate()
    }

    /**
     * Get the number of displayed Sections
     * @return [Int] default is 1
     */
    fun getSections(): Int {
        return if (progressSections > 0) {
            progressSections
        } else {
            1
        }
    }

    /**
     * Clears all progress, both Primary and Secondary
     */
    fun softReset() {
        progress = 0
        primeSweepAngle = 0f
        secondaryProgress = 0
        secondSweepAngle = 0f
        invalidate()
        Log.d(TAG, "reset")
    }

    /**
     * To reduce value setting within the onDraw method
     * TODO: Further testing as this is not working on the first draw of the view.
     */
    private fun reDraw() {
        viewBounds.set(
                backgroundPaint.strokeWidth,
                backgroundPaint.strokeWidth,
                width.toFloat() - backgroundPaint.strokeWidth,
                height.toFloat() - backgroundPaint.strokeWidth
        )
        invalidate()
    }

    companion object {
        private val TAG: String = CircleProgressView::class.java.simpleName
    }
}
