/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.model.FeedbackOption
import com.digital_tectonics.eveminingtimer.ui.SupportFragment
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import java.lang.ref.WeakReference

/**
 * FeedbackAdapter
 *
 * @author Daniel Randall on 4/26/2020
 */
class FeedbackAdapter(
        private var list: List<FeedbackOption>,
        private val fragment: WeakReference<SupportFragment>
) : RecyclerView.Adapter<FeedbackAdapter.ViewHolder>() {
    companion object {
        val TAG: String = FeedbackAdapter::class.java.simpleName

        const val FEEDBACK = "Feedback"
        const val FEEDBACK_OPTION = "Feedback_option"
    }

    override fun getItemCount(): Int = list.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedbackAdapter.ViewHolder {
        val feedbackOptionView = LayoutInflater.from(parent.context)
                .inflate(R.layout.feedback_option_item, parent, false)
        val viewHolder = ViewHolder(feedbackOptionView)
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.feedbackOption.text = list[position].feedbackTitle
        holder.feedbackOption.setOnClickListener{
            fragment.get()?.hideFeedbackOptions(list[position].feedbackTitle)
            AnalyticsUtil.sendAnswersEvent(FEEDBACK, FEEDBACK_OPTION, list[position].feedbackTitle)
        }
    }

//    fun setData(data: List<FeedbackOption>) {
//        list = data
//        list.sortedBy { it.price }
//        notifyDataSetChanged()
//    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val feedbackOption: Button = view.findViewById(R.id.tvFeedbackOption)
    }
}