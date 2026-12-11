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
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.databinding.InputTitledBinding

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

    private val ZERO = "0"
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
     * For [Long] the display will be divided by 1000L to display seconds
     */
    fun updateInputValue(value: Any) {
        if (value is Long) {
            etInput.setText((value / 1000L).toString())
        } else {
            etInput.setText(value.toString())
        }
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
        return try {
            etInput.text.toString().toInt()
        } catch (exception: java.lang.Exception) {
            Log.d(TitledInputView::class.java.simpleName, "Exception: $exception")
            // TODO: Improve this check
            // As some notation systems use commas check for them.
            if (etInput.text.contains(',')) {
                etInput.text.toString().replace(',', '.').toFloat().toInt()
            } else {
                etInput.text.toString().toFloat().toInt()
            }
        }
    }

    fun getLongValue(): Long {
        validateValue()
        return (etInput.text.toString().toFloat() * 1000L).toLong()
    }

    private fun validateValue() {
        if (etInput.text.toString() == ZERO || etInput.text.toString()
                .isEmpty() || etInput.text.length > 6
        ) {
            etInput.setText(valueDefault)
        }
    }
}
