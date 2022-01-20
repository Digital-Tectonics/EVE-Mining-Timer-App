/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat.getDrawable
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.ONE_MINUTES
import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND
import com.digital_tectonics.eveminingtimer.model.IceBeltTimer
import com.digital_tectonics.eveminingtimer.util.RemindersUtil

/**
 * IceBeltTimerAdapter
 *
 * @author Daniel Randall on 9/5/2020
 */
class IceBeltTimerAdapter(
    private var list: List<IceBeltTimer>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val systemName: HashMap<String, IceBeltTimer> = hashMapOf()

    override fun getItemCount(): Int = list.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val oreTypeInfoView = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_reminder, parent, false)

        return ReminderViewHolder(oreTypeInfoView)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ReminderViewHolder) {
            val item = list[position]
            holder.setContent(item)
            systemName[item.iceBeltSystemName] = item
        }
    }

    /**
     * For adding new content
     * @param newIceBeltTimer [IceBeltTimer]
     */
    fun updateContent(newIceBeltTimer: IceBeltTimer) {
        val newList = if (list.isNotEmpty()) {
            list as ArrayList
        } else {
            ArrayList()
        }
        if (!systemName.containsKey(newIceBeltTimer.iceBeltSystemName)) {
            newList.add(newIceBeltTimer)
        } else {
            val index = list.indexOf(systemName[newIceBeltTimer.iceBeltSystemName])
            newList[index] = newIceBeltTimer
        }
        list = newList
        notifyDataSetChanged()
    }

    class ReminderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val reminderTypeImage = view.findViewById<ImageView>(R.id.reminderTypeImage)
        private val reminderCharacterNameLabel =
            view.findViewById<TextView>(R.id.reminderCharacterNameLabel)
        private val reminderTimeDisplay = view.findViewById<TextView>(R.id.reminderTimeDisplay)

        fun setContent(iceBeltTimer: IceBeltTimer) {
//            val iconId = when (reminder.reminderType) {
//                1 -> {
//                    R.drawable.ic_moon_mining_24dp
//                }
//                else -> {
//                    R.drawable.ic_iceberg_24dp
//                }
//            }
            reminderTypeImage.setImageResource(R.drawable.ic_iceberg_24dp)
            reminderCharacterNameLabel.text = iceBeltTimer.iceBeltSystemName
            val remainingTime = iceBeltTimer.iceBeltAlarmDate - System.currentTimeMillis()
            reminderTimeDisplay.text = generateFormat(remainingTime)

            itemView.findViewById<ConstraintLayout>(R.id.innerLayout).background = getDrawable(
                this.itemView.context,
                when {
                    remainingTime <= 0 -> R.color.error_red
                    remainingTime <= 5 * ONE_MINUTES ->
                        R.color.orange
                    else -> R.color.dark_green
                }
            )

            itemView.setOnClickListener {
                setContent(
                    RemindersUtil.setIceBeltTimer(
                        itemView.context,
                        iceBeltTimer.iceBeltSystemName,
                        iceBeltTimer.iceBeltTimerBeltNumber
                    )
                )
            }
        }

        private fun generateFormat(timeLong: Long): String {
            val secondsRemaining = timeLong / ONE_SECOND
            val hoursUntilFinished = if (secondsRemaining < 3600) {
                0
            } else {
                (secondsRemaining / 3600L)
            }
            val minutesUntilFinished = if (secondsRemaining < 60) {
                0
            } else {
                (secondsRemaining % 3600 / 60)
            }
            val secondsInMinuteUntilFinished =
                secondsRemaining - minutesUntilFinished * 60 - hoursUntilFinished * 3600
            Log.d(
                TAG,
                "Time- Hours: $hoursUntilFinished, $minutesUntilFinished, $secondsInMinuteUntilFinished"
            )

            return itemView.context.getString(
                R.string.hh_colon_mm_time,
                numberAsString(hoursUntilFinished),
                numberAsString(minutesUntilFinished)
            )
        }

        private fun numberAsString(number: Long): String {
            val numberString = number.toString()
            return if (numberString.length == 2) numberString else "0$numberString".trim()
        }
    }

    companion object {
        val TAG: String = IceBeltTimerAdapter::class.java.simpleName
    }
}
