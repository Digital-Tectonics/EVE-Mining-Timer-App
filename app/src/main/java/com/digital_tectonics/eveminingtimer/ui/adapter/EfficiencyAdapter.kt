/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.adapter

import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.inflate
import com.digital_tectonics.eveminingtimer.interfaces.IRowClickListener
import com.digital_tectonics.eveminingtimer.model.MiningObject

/**
 * EfficiencyAdapter
 *
 * @author Daniel Randall on 4/5/2019
 */
class EfficiencyAdapter(
        private var rowClickListener: IRowClickListener,
        private var oreData: ArrayList<MiningObject>
) : RecyclerView.Adapter<EfficiencyAdapter.RowHolder>()  {

    private var selectedRow = 0 // By default the first Row is selected

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder {
        val inflatedView = parent.inflate(R.layout.row_miningobject_selection, false)
        return RowHolder(inflatedView)
    }

    override fun getItemCount() = oreData.size

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val itemData = oreData[position]
        holder.bindData(itemData, position, this)
        if (selectedRow == position) {
            holder.setSelectedStatus(true)
        } else {
            holder.setSelectedStatus(false)
        }
    }

    fun updateSelectedRow(dataIndex: Int) {
        rowClickListener.selectedRow(oreData[dataIndex])
        val previousSelectedIndex = selectedRow
        selectedRow = dataIndex
        notifyItemChanged(previousSelectedIndex)
        notifyItemChanged(selectedRow)
    }

    class RowHolder(v: View) : RecyclerView.ViewHolder(v), View.OnClickListener {
        private val TAG: String = RowHolder::class.java.simpleName
        private var view: View = v
        private lateinit var data: MiningObject
        private var dataIndex = 0
        private lateinit var adapter: EfficiencyAdapter //TODO: Make this to be a weak reference

        init {
            v.setOnClickListener(this)
        }

        fun bindData(data: MiningObject, dataIndex: Int, adapter: EfficiencyAdapter) {
            this.data = data
            view.findViewById<TextView>(R.id.tvMiningObjectName).text = data.name
            view.findViewById<TextView>(R.id.tvMiningObjectSize).text = view.context.getString(R.string.x_m3, data.cargoSize)
            this.dataIndex = dataIndex
            this.adapter = adapter
        }

        fun setSelectedStatus(isSelected: Boolean) {
            // Lets TalkBack announce the selected ore, as the check mark is only visual
            view.isSelected = isSelected
            if (isSelected) {
                view.findViewById<ImageView>(R.id.ivSelected).visibility = View.VISIBLE
            } else {
                view.findViewById<ImageView>(R.id.ivSelected).visibility = View.GONE
            }
        }

        override fun onClick(v: View) {
            Log.d(TAG, "Clicked: $dataIndex")
            adapter.updateSelectedRow(dataIndex)
        }

        companion object {
            val TAG: String = EfficiencyAdapter::class.java.simpleName
        }
    }
}
