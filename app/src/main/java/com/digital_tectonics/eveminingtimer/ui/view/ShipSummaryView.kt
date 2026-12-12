/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import android.util.Log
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
 * ShipSummaryView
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

    constructor(context: Context) : this(context, null, null, null, null)
    constructor(
        context: Context, shipEntity: ShipEntity?, selectShipListener: OnClickListener?,
        editShipLister: OnClickListener?, sharedViewModel: SharedViewModel?
    ) :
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
        sharedViewModel: SharedViewModel?,
    ) {
        shipEntity?.let {
            this.shipEntity = it
            labelShipName.text = shipEntity.shipName
            val shipDrawableId = resources.getIdentifier(
                "item_${shipEntity.itemId}",
                "drawable",
                context.packageName,
            )

            if (shipDrawableId != 0) {
                Log.d(TAG, "ItemId: ${shipEntity.itemId}, thing: $shipDrawableId")
                shipImage.setImageResource(shipDrawableId)
            } else {
                shipImage.setImageResource(R.drawable.ic_eve_mining_timer)
            }

            techLevelImage.isVisible = shipEntity.techLevel > 1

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
            deleteButton.contentDescription =
                context.getString(R.string.delete_ship_x, shipEntity.shipName)
            // Edit Button Setup
            val buttonEdit = findViewById<ImageView>(R.id.imgEdit)
            buttonEdit.contentDescription =
                context.getString(R.string.edit_ship_x, shipEntity.shipName)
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
            // Always refresh, as a recycled card may still show the previous ship's bookmark
            updateBookmarkStateDisplay()
        }
    }

    private fun updateBookmarkStateDisplay() {
        if (shipEntity.isBookmarked) {
            bookmarkButton.setImageResource(R.drawable.ic_bookmark_black_24dp)
            bookmarkButton.contentDescription =
                context.getString(R.string.remove_bookmark_ship_x, shipEntity.shipName)
        } else {
            bookmarkButton.setImageResource(R.drawable.ic_bookmark_border_black_24dp)
            bookmarkButton.contentDescription =
                context.getString(R.string.bookmark_ship_x, shipEntity.shipName)
        }
    }
}
