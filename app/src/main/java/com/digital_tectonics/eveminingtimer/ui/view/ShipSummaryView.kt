/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel

/**
 * ShipCardView
 *
 * @author Daniel Randall on 9/1/2019
 */
class ShipSummaryView : ConstraintLayout {
    companion object {
        val TAG: String = ShipSummaryView::class.java.simpleName
    }
    private var shipEntity: ShipEntity? = null
    private var bookmarkButton: ImageView

    constructor(context: Context) : this(context, null, null, null,null)
    constructor(context: Context, shipEntity: ShipEntity?, SelectShipListener: OnClickListener?,
                editShipLister: OnClickListener?, sharedViewModel: SharedViewModel?) :
            super(context, null, 0) {
        this.shipEntity = shipEntity
        val view = LayoutInflater.from(context).inflate(R.layout.view_ship_summary, this, true)
        view.findViewById<TextView>(R.id.tvShipName).text = shipEntity?.shipName
        val shipImage = view.findViewById<ImageView>(R.id.imgShipCard)
        when (shipEntity?.itemId) {
            32880 -> shipImage.setImageResource(R.drawable.item_32880)
            17478 -> shipImage.setImageResource(R.drawable.item_17478)
            17476 -> shipImage.setImageResource(R.drawable.item_17476)
            42244 -> shipImage.setImageResource(R.drawable.item_42244)
            28606 -> shipImage.setImageResource(R.drawable.item_28606)
        }

        view.setOnClickListener(SelectShipListener)
        if (shipEntity?.canDelete == true) {
            // TODO: Allow for deleting ships
        }
        // Edit Button Setup
        view.findViewById<ImageView>(R.id.imgEdit).setOnClickListener(editShipLister)
        bookmarkButton = view.findViewById(R.id.imgBookmark)
        bookmarkButton.setOnClickListener {
            shipEntity?.run {
                shipEntity.isBookmarked = !shipEntity.isBookmarked
                sharedViewModel?.bookmarkShip(
                        shipEntity.shipId,
                        shipEntity.isBookmarked
                )
                updateBookmarkStateDisplay()
            }
        }
        if (shipEntity?.isBookmarked == true) {
            updateBookmarkStateDisplay()
        }
        // TODO: Research The addView Requirement
//        addView(view)
    }

    private fun updateBookmarkStateDisplay() {
        if (shipEntity?.isBookmarked == true) {
            bookmarkButton.setImageResource(R.drawable.ic_bookmark_black_24dp)
        } else {
            bookmarkButton.setImageResource(R.drawable.ic_bookmark_border_black_24dp)
        }
    }
}