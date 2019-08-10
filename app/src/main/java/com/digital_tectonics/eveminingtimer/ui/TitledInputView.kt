package com.digital_tectonics.eveminingtimer.ui

import android.content.Context
import android.content.res.ColorStateList
import androidx.constraintlayout.widget.ConstraintLayout
import android.text.InputType
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import com.digital_tectonics.eveminingtimer.R
import kotlinx.android.synthetic.main.input_titled.view.*

/**
 * TitledInputView
 *
 * @author Daniel Randall on 6/16/18.
 */
class TitledInputView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {
    private val TAG: String = TitledInputView::class.java.simpleName
    private var mValueDefault: String
    private var mTextColor: Int = resources.getColor(R.color.white)

    init {
        LayoutInflater.from(context).inflate(R.layout.input_titled, this, true)
        val attrs = context.theme.obtainStyledAttributes(attrs, R.styleable.TitledInputView, 0, 0)
        try {
            val mViewTitle = attrs.getString(R.styleable.TitledInputView_viewTitle)
            mValueDefault = attrs.getString(R.styleable.TitledInputView_valueDefault)
            val mInputType = attrs.getBoolean(R.styleable.TitledInputView_wholeNumbers, true)
            val mColorDisplay = attrs.getBoolean(R.styleable.TitledInputView_invertColors, false)
            tvTitle.text = mViewTitle
            etInput.setText(mValueDefault)
            if(!mInputType) {
                etInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            }
            etInput.setOnFocusChangeListener { view, b ->
                if(view.isFocused && tvTitle.currentTextColor != mTextColor) {
                    tvTitle.setTextColor(mTextColor)
                } else {
                    validateValue()
                }
            }
            if (mColorDisplay) {
                mTextColor = resources.getColor(R.color.black)
                tvTitle.setTextColor(mTextColor)
                etInput.setTextColor(mTextColor)
                // TODO: Set the Color Tint to change the underline color
                tvInputUnit.setTextColor(mTextColor)
            }
            val mValueUnits = attrs.getString(R.styleable.TitledInputView_valueUnit)
            if(mValueUnits != null) {
                tvInputUnit.text = mValueUnits
                tvInputUnit.visibility = View.VISIBLE
            }
        } finally {
            attrs.recycle();
        }
    }

    private fun validateValue() {
        if(etInput.text.toString() == "0" || etInput.text.toString().isEmpty() || etInput.text.length > 6) {
            etInput.setText(mValueDefault)
        }
    }

    fun updateInputValue(value: String) {
        etInput.setText(value)
    }

    fun setTitleColor(colorId: Int) {
        tvTitle.setTextColor(resources.getColor(colorId))
    }

    fun getEditText(): EditText {
        return etInput
    }

    fun getText(): String {
        validateValue()
        return etInput.text.toString()
    }

    fun getIntValue(): Int {
        validateValue()
        return etInput.text.toString().toInt()
    }

    fun getLongValue(): Long {
        validateValue()
        return (etInput.text.toString().toFloat() * 1000L).toLong()
    }
}