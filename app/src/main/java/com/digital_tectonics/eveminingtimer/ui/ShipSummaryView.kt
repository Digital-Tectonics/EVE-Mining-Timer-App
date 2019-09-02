package com.digital_tectonics.eveminingtimer.ui

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.model.ShipData

/**
 * ShipCardView
 *
 * @author Daniel Randall on 9/1/2019
 */
class ShipSummaryView : ConstraintLayout {
    companion object {
        val TAG: String = ShipSummaryView::class.java.simpleName
    }
    private var shipData: ShipData? = null

    constructor(context: Context) : this(context, null)
    constructor(context: Context, shipData: ShipData?) : super(context, null, 0) {
        this.shipData = shipData
        val view = LayoutInflater.from(context).inflate(R.layout.view_ship_summary, this, false)
        view.findViewById<TextView>(R.id.tvShipName).text = shipData?.shipName
        when (shipData?.shipName) {
            "Retriever" ->  view.findViewById<ImageView>(R.id.imgShipCard).setImageResource(R.drawable.item_17478)
            "Orca" ->  view.findViewById<ImageView>(R.id.imgShipCard).setImageResource(R.drawable.item_28606)
        }

        // TODO: Research The addView Requirement
        addView(view)
    }
}