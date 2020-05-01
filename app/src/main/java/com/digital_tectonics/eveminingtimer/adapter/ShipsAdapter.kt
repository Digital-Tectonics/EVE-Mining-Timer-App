/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.ui.view.ShipSummaryView
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import java.lang.ref.WeakReference

/**
 * FeedbackAdapter
 *
 * @author Daniel Randall on 4/26/2020
 */
class ShipsAdapter(
        private var list: List<ShipEntity>,
        private var sharedViewModel: WeakReference<SharedViewModel>
) : RecyclerView.Adapter<ShipsAdapter.ViewHolder>() {

    companion object {
        val TAG: String = ShipsAdapter::class.java.simpleName
    }

    override fun getItemCount(): Int = list.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShipsAdapter.ViewHolder {
        val feedbackOptionView = ShipSummaryView(parent.context)
//                LayoutInflater.from(parent.context)
//                .inflate(R.layout.ship_entity_item, parent, false)

        val viewHolder = ViewHolder(feedbackOptionView)
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.view.setViewData(
                list[position],
                null,
                null,
                sharedViewModel.get()
        )
    }

//    fun setData(data: List<FeedbackOption>) {
//        list = data
//        list.sortedBy { it.price }
//        notifyDataSetChanged()
//    }

    class ViewHolder(view: ShipSummaryView) : RecyclerView.ViewHolder(view) {
        val view = view
    }
}