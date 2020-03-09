package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.util.AttributeSet

/**
 * FABDualAction
 *
 * @author Daniel Randall on 6/15/18.
 */
class FABDualAction : FloatingActionButton {
    private val TAG: String = FABDualAction::class.java.simpleName

    private var actionDisplayedState : Int = -1
    private var firstActionImageId : Int = 0
    private var secondActionImageId : Int = 0

    private lateinit var firstActionClickListener : OnClickListener
    private lateinit var secondActionClickListener : OnClickListener

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    fun setActionImages(first : Int, second : Int) {
        firstActionImageId = first
        secondActionImageId = second
        setImageDrawable(resources.getDrawable(firstActionImageId))
        actionDisplayedState = 0
    }

    fun getActionState(): Int {
        return actionDisplayedState
    }

    fun toggleFABAaction() {
        if(actionDisplayedState == 0) {
            actionDisplayedState = 1
            setImageDrawable(resources.getDrawable(secondActionImageId))
        } else if (actionDisplayedState == 1) {
            actionDisplayedState = 0
            setImageDrawable(resources.getDrawable(firstActionImageId))
        }
    }
}