/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.BuildConfig
import com.digital_tectonics.eveminingtimer.constant.INVALID_ACTIVITY
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.ICE_BELT_RESPAWN_TIME
import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.model.IceBeltTimer
import com.digital_tectonics.eveminingtimer.ui.adapter.IceBeltTimerAdapter
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.util.RemindersUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.Gson

/**
 * IceBeltTimerFragment
 *
 * @author Daniel Randall on 7/31/2020
 */
class IceBeltTimerFragment : Fragment() {
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var iceBeltTimerList: RecyclerView
    private lateinit var iceBeltTimerListAdapter: IceBeltTimerAdapter
    private lateinit var iceBeltTimerListProgressBar: ProgressBar
    private lateinit var iceBeltListErrorMessage: TextView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var addNewIceBeltTimerDialog: AlertDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
        sharedViewModel = activity?.run {
            ViewModelProvider(this).get(SharedViewModel::class.java)
        } ?: throw Exception(INVALID_ACTIVITY)

        val storedIceBeltTimerHashSet = PrefUtil.getIceBeltTimerList(requireContext())
        val storeReminderList = ArrayList<IceBeltTimer>()
        val gson = Gson()
        storedIceBeltTimerHashSet.forEach {
            // Versions up to 1.1.8.6 could save reminders under names that can't be read back
            val iceBeltTimer: IceBeltTimer? = gson.fromJson(it, IceBeltTimer::class.java)
            @Suppress("SENSELESS_COMPARISON")
            if (iceBeltTimer != null && iceBeltTimer.iceBeltSystemName != null) {
                storeReminderList.add(iceBeltTimer)
            }
        }
        iceBeltTimerListAdapter = IceBeltTimerAdapter(storeReminderList)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_ice_belt_timer, container, false)
        iceBeltTimerList = view.findViewById(R.id.rcvIceBeltListView)
        iceBeltTimerListProgressBar = view.findViewById(R.id.iceBeltListProgressBar)
        iceBeltListErrorMessage = view.findViewById<TextView>(R.id.iceBeltListErrorMessage)
        fabAdd = view.findViewById(R.id.iceBeltAddTimerFab)

        val addReminderInputListener = View.OnClickListener {
            if (::addNewIceBeltTimerDialog.isInitialized) {
               val inputView =
                    addNewIceBeltTimerDialog.findViewById<TextInputEditText>(R.id.systemBeltInput)
                if (!inputView?.text.isNullOrBlank()) {
                    val inputString = inputView?.text.toString().replace("\n", "")
                    iceBeltTimerListAdapter.updateContent(
                        RemindersUtil.setIceBeltTimer(
                            context = context,
                            systemName = inputString,
                            timeInterval = if (BuildConfig.DEBUG) {
                                30 * ONE_SECOND
                            } else {
                                ICE_BELT_RESPAWN_TIME
                            }
                        )
                    )
                    if (iceBeltListErrorMessage.isVisible) {
                        iceBeltListErrorMessage.isVisible = false
                    }
                    addNewIceBeltTimerDialog.dismiss()
                    (activity as? MainActivity)?.requestNotificationPermission()
                } else {
                    // TODO: Add some error info
                    Log.d(TAG, "No Name Input Found")
                    addNewIceBeltTimerDialog.findViewById<TextInputLayout>(R.id.setupPilotReminderLayout)?.error = resources.getString(R.string.you_need_to_enter_a_name)
                }
            }
        }
        fabAdd.setOnClickListener {
            addNewIceBeltTimerDialog = DialogUtil.createAlertDialogCustomView(
                requireContext(),
                R.string.set_a_reminder,
                R.layout.dialog_reminder_input,
                R.string.set,
                addReminderInputListener
            )
            val positiveButton = addNewIceBeltTimerDialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val inputView =
                addNewIceBeltTimerDialog.findViewById<TextInputEditText>(R.id.systemBeltInput)
            inputView?.setOnKeyListener { view, keyCode, keyEvent ->
                Log.d(TAG, "Key: $keyCode")
                return@setOnKeyListener if (
                    keyCode == KeyEvent.KEYCODE_ENTER &&
                    keyEvent.action == KeyEvent.ACTION_UP
                ) {
                    Log.d(TAG, "Enter")
                    positiveButton.performClick()
                    true
                } else {
                    false
                }
            }
        }

        if (::iceBeltTimerListAdapter.isInitialized) {
            iceBeltTimerList.adapter = iceBeltTimerListAdapter
            iceBeltTimerListProgressBar.isVisible = false
            if (iceBeltTimerListAdapter.itemCount == 0) {
                iceBeltListErrorMessage.isVisible = true
            }
            fabAdd.isVisible = true
        }

        return view
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
        inflater.inflate(R.menu.menu_reminder, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_clear_reminders -> {
                PrefUtil.clearIceBeltTimerList(requireContext())
                iceBeltTimerListAdapter = IceBeltTimerAdapter(listOf())
                iceBeltTimerList.adapter = iceBeltTimerListAdapter
                iceBeltListErrorMessage.isVisible = true
            }
            R.id.action_remove_ads -> findNavController().navigate(R.id.support_fragment)
        }
        AnalyticsUtil.sendEvent("ReminderMenu", "Action", item.title.toString())

        return false
    }

    companion object {
        val TAG: String = IceBeltTimerFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_ice_belt_timer
    }
}
