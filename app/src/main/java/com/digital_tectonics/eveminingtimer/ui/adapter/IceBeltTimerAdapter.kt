/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat.getDrawable
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.ICE_BELT_RESPAWN_TIME
import com.digital_tectonics.eveminingtimer.constant.ONE_MINUTES
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.extension.generateFormattedTimeString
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
            view.findViewById<TextView>(R.id.reminderSystemNameLabel)
        private val reminderTimeDisplay = view.findViewById<TextView>(R.id.reminderTimeDisplay)
        private lateinit var updateIceBeltTimerDialog: AlertDialog
        private var inputViewValue: Long = ICE_BELT_RESPAWN_TIME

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
            itemView.findViewById<TextView>(R.id.reminderMiningLocationLabel).text =
                itemView.context.getString(
                    R.string.ice_belt_x,
                    iceBeltTimer.iceBeltTimerBeltNumber.coerceAtLeast(1),
                )
            val remainingTime = iceBeltTimer.iceBeltAlarmDate - System.currentTimeMillis()
            reminderTimeDisplay.text = remainingTime.generateFormattedTimeString()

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
                if (!::updateIceBeltTimerDialog.isInitialized) {
                    updateIceBeltTimerDialog = DialogUtil.createAlertDialogCustomView(
                        it.context,
                        R.string.set_a_reminder,
                        R.layout.dialog_manual_time,
                        R.string.set,
                    ) {
                        if (::updateIceBeltTimerDialog.isInitialized) {
                            setContent(
                                RemindersUtil.setIceBeltTimer(
                                    itemView.context,
                                    iceBeltTimer.iceBeltSystemName,
                                    iceBeltTimer.iceBeltTimerBeltNumber,
                                    timeInterval = inputViewValue,
                                )
                            )
                            updateIceBeltTimerDialog.dismiss()
                        }
                    }
                } else {
                    updateIceBeltTimerDialog.show()
                }

                val lengthDisplay =
                    updateIceBeltTimerDialog.findViewById<TextView>(R.id.reminderTimeDisplay)
                lengthDisplay?.text = reminderTimeDisplay.text
                updateIceBeltTimerDialog.findViewById<SeekBar>(R.id.seekBarTimeLength)?.apply {
                        progress = ((remainingTime.toFloat() / ICE_BELT_RESPAWN_TIME.toFloat()) * 100).toInt()
                        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                            override fun onProgressChanged(
                                seekBar: SeekBar?,
                                progress: Int,
                                fromUser: Boolean
                            ) {
                                inputViewValue = if (progress <= 0) {
                                    0L
                                } else {
                                    ICE_BELT_RESPAWN_TIME * progress / 100
                                }
                                lengthDisplay?.text = inputViewValue.generateFormattedTimeString()
                            }

                            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                        })
                    }
            }
        }
    }

    companion object {
        val TAG: String = IceBeltTimerAdapter::class.java.simpleName
    }
}
