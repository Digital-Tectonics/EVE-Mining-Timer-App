package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import androidx.constraintlayout.widget.ConstraintLayout
import android.util.AttributeSet
import android.view.LayoutInflater
import com.digital_tectonics.eveminingtimer.R

/**
 * ColorSelectionView
 *
 * @author Daniel Randall on 2/12/19.
 */
class ColorSelectionView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {
    private val TAG: String = TitledInputView::class.java.simpleName

    init {
        LayoutInflater.from(context).inflate(R.layout.input_titled, this, true)

    }
}