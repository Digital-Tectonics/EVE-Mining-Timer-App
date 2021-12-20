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
import androidx.core.view.isVisible
import androidx.navigation.findNavController
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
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
    private lateinit var shipEntity: ShipEntity
    private val shipImage: ImageView
    private val techLevelImage: ImageView
    private val deleteButton: ImageView
    private var labelShipName: TextView
    private var bookmarkButton: ImageView

    constructor(context: Context) : this(context, null, null, null,null)
    constructor(context: Context, shipEntity: ShipEntity?, selectShipListener: OnClickListener?,
                editShipLister: OnClickListener?, sharedViewModel: SharedViewModel?) :
            super(context, null, 0) {
        val view = LayoutInflater.from(context).inflate(R.layout.view_ship_summary, this, true)
        techLevelImage = view.findViewById(R.id.imageTechLevel)
        labelShipName = view.findViewById(R.id.tvShipName)
        shipImage = view.findViewById(R.id.imgShipCard)
        deleteButton = view.findViewById(R.id.imgDelete)
        bookmarkButton = view.findViewById(R.id.imgBookmark)
        setViewData(shipEntity, selectShipListener, editShipLister, sharedViewModel)
    }

    /**
     * Set the Data displayed on the View
     * @param shipEntity [ShipEntity] optional
     * @param selectShipListener [OnClickListener] optional
     * @param editShipLister [OnClickListener] optional
     * @param sharedViewModel [SharedViewModel] optional
     */
    fun setViewData(
            shipEntity: ShipEntity?,
            selectShipListener: OnClickListener?,
            editShipLister: OnClickListener?,
            sharedViewModel: SharedViewModel?
    ) {
        shipEntity?.let {
            this.shipEntity = it
            labelShipName.text = shipEntity.shipName
            val shipRecourseId = when (shipEntity.itemId) {
                32880 -> R.drawable.item_32880
                17480 -> R.drawable.item_17480
                17478 -> R.drawable.item_17478
                17476 -> R.drawable.item_17476
                22544 -> R.drawable.item_22544
                22546 -> R.drawable.item_22546
                22548 -> R.drawable.item_22548
                42244 -> R.drawable.item_42244
                28606 -> R.drawable.item_28606
                33697 -> R.drawable.item_33697
                37135 -> R.drawable.item_37135
                else -> R.drawable.ic_eve_mining_timer
            }
            shipImage.setImageResource(shipRecourseId)
            techLevelImage.isVisible = when (shipEntity.itemId) {
                22544, 22546, 22548, 37135, 33697 -> true
                else -> false
            }
//            techLevelImage.isVisible = shipEntity.itemId == 22546
//            if (shipEntity.techLevel > 1) {
//                techLevelImage.isVisible = true
//            }

            if (selectShipListener != null) {
                setOnClickListener(selectShipListener)
            } else {
                setOnClickListener {
                    // Select Ship ClickListener
                    sharedViewModel?.setShipData(context, this.shipEntity)
                    sharedViewModel?.updateScreenId(R.id.nav_timer)
                    AnalyticsUtil.sendEvent(AnalyticsUtil.DOCK, "Select", shipEntity.shipName)
                    findNavController().navigate(R.id.action_dock_fragment_to_mining_timing_fragment)
                }
            }

            if (shipEntity.canDelete) {
                // TODO: Allow for deleting ships
                deleteButton.isVisible = true
            }
            // Edit Button Setup
            val buttonEdit = findViewById<ImageView>(R.id.imgEdit)
            if (editShipLister != null) {
                buttonEdit.setOnClickListener(editShipLister)
            } else {
                buttonEdit.setOnClickListener {
                    // Edit Ship ClickListener
                    sharedViewModel?.setShipData(ship = shipEntity)
                    sharedViewModel?.updateScreenId(R.id.nav_timer_setup)
                    AnalyticsUtil.sendEvent(AnalyticsUtil.DOCK, "Edit", shipEntity.shipName)
                    findNavController().navigate(R.id.action_dock_fragment_to_mining_setup_fragment)
                }
            }

            bookmarkButton.setOnClickListener {
                shipEntity.run {
                    shipEntity.isBookmarked = !shipEntity.isBookmarked
                    sharedViewModel?.bookmarkShip(
                            shipEntity.shipId,
                            shipEntity.isBookmarked
                    )
                    updateBookmarkStateDisplay()
                }
            }
            if (shipEntity.isBookmarked) {
                updateBookmarkStateDisplay()
            }
        }
    }

    private fun updateBookmarkStateDisplay() {
        if (shipEntity.isBookmarked) {
            bookmarkButton.setImageResource(R.drawable.ic_bookmark_black_24dp)
        } else {
            bookmarkButton.setImageResource(R.drawable.ic_bookmark_border_black_24dp)
        }
    }
}
