/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.android.billingclient.api.SkuDetails
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil

/**
 * ProductsAdapter
 *
 * @author Daniel Randall on 5/11/2019
 */
class ProductsAdapter(private var list: List<SkuDetails>, private val onProductClicked: (SkuDetails) -> Unit) :
        RecyclerView.Adapter<ProductsAdapter.ViewHolder>() {
    companion object {
        val TAG: String = ProductsAdapter::class.java.simpleName
    }

    override fun getItemCount(): Int = list.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductsAdapter.ViewHolder {
        val cardView = LayoutInflater.from(parent.context).inflate(R.layout.product_item, parent, false) as CardView
        val viewHolder = ViewHolder(cardView)
        cardView.setOnClickListener {
            onProductClicked(list[viewHolder.adapterPosition])
            AnalyticsUtil.sendAnswersEvent("Donation", "Clicked", list[viewHolder.adapterPosition].title)
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.iapName.setText(R.string.donation)
        holder.iapPrice.text = list[position].price
    }

    fun setData(data: List<SkuDetails>) {
        list = data
        list.sortedBy { it.price }
        notifyDataSetChanged()
    }

    class ViewHolder(view: CardView) : RecyclerView.ViewHolder(view) {
        val iapName: TextView = view.findViewById(R.id.tvIAPName)
        val iapPrice: TextView = view.findViewById(R.id.tvIAPPrice)
    }
}