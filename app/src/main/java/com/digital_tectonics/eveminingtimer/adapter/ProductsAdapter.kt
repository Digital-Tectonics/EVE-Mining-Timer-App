/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer.adapter

import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.billingclient.api.SkuDetails
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.inflate
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil

/**
 * ProductsAdapter
 *
 * @author Daniel Randall on 5/11/2019
 */
class ProductsAdapter(private val onProductClicked: (SkuDetails) -> Unit) :
    ListAdapter<SkuDetails, ProductsAdapter.RowHolder>(DiffCallback) {

    companion object {
        val TAG: String = ProductsAdapter::class.java.simpleName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductsAdapter.RowHolder {
        return RowHolder(parent.inflate(R.layout.product_item, false))
    }

    override fun onBindViewHolder(holder: RowHolder, position: Int) =
        holder.bindData(getItem(position))

    private object DiffCallback : DiffUtil.ItemCallback<SkuDetails>() {
        override fun areItemsTheSame(oldItem: SkuDetails, newItem: SkuDetails): Boolean {
            return oldItem.sku == newItem.sku
        }

        override fun areContentsTheSame(oldItem: SkuDetails, newItem: SkuDetails): Boolean {
            return oldItem == newItem
        }
    }

    inner class RowHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val iapName: TextView = view.findViewById(R.id.tvIAPName)
        private val iapPrice: TextView = view.findViewById(R.id.tvIAPPrice)

        fun bindData(skuDetails: SkuDetails) {
            Log.d("RowHolder", "SkuDetails: $skuDetails")
            iapName.setText(R.string.donation)
            iapPrice.text = skuDetails.price

            itemView.setOnClickListener {
                onProductClicked(skuDetails)
                AnalyticsUtil.sendEvent("Donation", "Clicked", skuDetails.title)
            }
        }
    }
}
