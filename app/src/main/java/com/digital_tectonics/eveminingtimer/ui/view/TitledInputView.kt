/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import androidx.constraintlayout.widget.ConstraintLayout
import android.text.InputType
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.databinding.InputTitledBinding
import com.digital_tectonics.eveminingtimer.util.InputFormat

/**
 * TitledInputView
 *
 * @author Daniel Randall on 6/16/18.
 */
class TitledInputView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {

    private val binding = InputTitledBinding.inflate(LayoutInflater.from(context), this, true)
    private val tvTitle get() = binding.tvTitle
    private val etInput get() = binding.etInput
    private val tvInputUnit get() = binding.tvInputUnit

    private var valueDefault: String
    private var textColor: Int = resources.getColor(R.color.white)
    private var valueCanBeZero: Boolean = false

    init {
        val attrs = context.theme.obtainStyledAttributes(attrs, R.styleable.TitledInputView, 0, 0)
        try {
            val viewTitle = attrs.getString(R.styleable.TitledInputView_viewTitle)
            valueDefault = if (attrs.getInt(R.styleable.TitledInputView_valueDefault, -1) >= 0) {
                attrs.getInt(R.styleable.TitledInputView_valueDefault, -1).toString()
            } else {
                attrs.getString(R.styleable.TitledInputView_valueDefault) ?: ""
            }
            val inputType = attrs.getBoolean(R.styleable.TitledInputView_wholeNumbers, true)
            val colorDisplay = attrs.getBoolean(R.styleable.TitledInputView_invertColors, false)
            tvTitle.text = viewTitle
            etInput.setText(valueDefault)
            if (!inputType) {
                etInput.inputType =
                    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            }
            etInput.setOnFocusChangeListener { view, _ ->
                if (view.isFocused && tvTitle.currentTextColor != textColor) {
                    tvTitle.setTextColor(textColor)
                } else {
                    validateValue()
                }
            }
            if (colorDisplay) {
                textColor = resources.getColor(R.color.black)
                tvTitle.setTextColor(textColor)
                etInput.setTextColor(textColor)
                // TODO: Set the Color Tint to change the underline color
                tvInputUnit.setTextColor(textColor)
            }
            val mValueUnits = attrs.getString(R.styleable.TitledInputView_valueUnit)
            if (mValueUnits != null) {
                tvInputUnit.text = mValueUnits
                tvInputUnit.visibility = View.VISIBLE
            }
            val attrCanBeZero = attrs.getBoolean(R.styleable.TitledInputView_canBeZero, false)
            if (attrCanBeZero) {
                valueCanBeZero = true
            }
        } finally {
            attrs.recycle();
        }
    }

    override fun setEnabled(enabled: Boolean) {
        etInput.isEnabled = enabled
    }

    /**
     * For [Long] the display will be in seconds
     */
    fun updateInputValue(value: Any) {
        etInput.setText(InputFormat.toDisplay(value))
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
        return getDoubleValue().toInt()
    }

    fun getFloatValue(): Float {
        return getDoubleValue().toFloat()
    }

    /**
     * @return the input as milliseconds
     */
    fun getLongValue(): Long {
        validateValue()
        return InputFormat.secondsToMilliseconds(etInput.text.toString()) ?: 0L
    }

    private fun getDoubleValue(): Double {
        validateValue()
        return InputFormat.toDouble(etInput.text.toString()) ?: 0.0
    }

    private fun validateValue() {
        val value = InputFormat.toDouble(etInput.text.toString())
        if (value == null || (value == 0.0 && !valueCanBeZero) || etInput.text.length > MAX_LENGTH) {
            etInput.setText(valueDefault)
        }
    }

    companion object {
        private const val MAX_LENGTH = 9
    }
}
