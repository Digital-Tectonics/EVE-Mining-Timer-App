/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.digital_tectonics.eveminingtimer.AppConstants
import com.digital_tectonics.eveminingtimer.EVEMiningTimerApplication
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.ui.view.ShipSummaryView
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

/**
 * DockFragment
 *
 * @author Daniel Randall on 6/16/18.
 */
class DockFragment : Fragment() {
    companion object {
        val TAG: String = DockFragment::class.java.simpleName
        val TITLE: Int? = R.string.action_dock
        val Retriever: ShipData = ShipData(17478,"Retriever", 2, true, 1000, 60000,
                22000, false, 0, null)
        val Orca: ShipData = ShipData(28606, "Orca", 0, false, 0,0,
                150000, true, 5, DroneData(33000, 60f, 500))
    }
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var localShipDb: LocalShipDb
    private lateinit var listShips: LinearLayout
    private lateinit var newShipFAB: ExtendedFloatingActionButton
    private var isTablet = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedViewModel = activity?.run {
            ViewModelProvider(this).get(SharedViewModel::class.java)
        } ?: throw Exception(AppConstants.INVALID_ACTIVITY)

        isTablet = activity?.run {
            (this.application as EVEMiningTimerApplication).isTablet()
        } ?: false

        lifecycleScope.launch {
//                localShipDb = withContext(Dispatchers.IO) { LocalShipDb.getDatabase(it, this) }
                localShipDb = LocalShipDb.getDatabase(requireContext(),this)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(TITLE)
        }
        val view = inflater.inflate(R.layout.fragment_dock, container, false)
        val shipScrollView = view.findViewById<NestedScrollView>(R.id.shipScrollView)
        listShips = shipScrollView.findViewById(R.id.listShips)
        val instructionLabel = view.findViewById<TextView>(R.id.instructionLabel)
        context?.let {
            when {
                !PrefUtil.getDockInstructionDisplay(it) ||
                !PrefUtil.getInstructionDisplay(it) -> instructionLabel.visibility = View.GONE
                else -> PrefUtil.setDockInstructionDisplay(it)
            }
        }
        newShipFAB = view.findViewById(R.id.newShipFAB)
        newShipFAB.visibility = View.GONE // Temp
        newShipFAB.setOnClickListener {
            (activity as MainActivity).setFragment(R.id.nav_timer_setup)
            findNavController().navigate(R.id.action_dock_fragment_to_mining_setup_fragment)
        }

        shipScrollView.setOnScrollChangeListener { v: NestedScrollView?, scrollX: Int, scrollY: Int, oldScrollX: Int, oldScrollY: Int ->
            if (scrollY > 0) {
                newShipFAB.shrink();
            } else {
                newShipFAB.extend();
            }
        }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (::localShipDb.isInitialized) {
            // Start a coroutine
            lifecycleScope.launch {
                localShipDb.shipDao().getShipsInOrderOfBookmarks().forEach {
                    addShipToDock(it)
                }
            }
        }
    }

    private fun addShipToDock(shipEntity: ShipEntity) {
        this.context?.let {
            val miningShipView = ShipSummaryView(it, shipEntity,
                    View.OnClickListener {
                        // Select Ship ClickListener
                        sharedViewModel.setShipData(toShipData(shipEntity))
                        (activity as MainActivity).setFragment(R.id.nav_timer)
                        AnalyticsUtil.sendAnswersEvent(AnalyticsUtil.DOCK, "Select", shipEntity.shipName)
                        findNavController().navigate(R.id.action_dock_fragment_to_mining_timing_fragment)
                    },
                    View.OnClickListener {
                        // Edit Ship ClickListener
                        sharedViewModel.setShipData(toShipData(shipEntity))
                        (activity as MainActivity).setFragment(R.id.nav_timer_setup)
                        AnalyticsUtil.sendAnswersEvent(AnalyticsUtil.DOCK, "Edit", shipEntity.shipName)
                        findNavController().navigate(R.id.action_dock_fragment_to_mining_setup_fragment)
                    },
                    sharedViewModel
            )
            listShips.addView(miningShipView)
        }
    }

    private fun toShipData(ship: ShipEntity): ShipData {
        val droneData = if (ship.isDroneMining && ship.droneCycleTime != null &&
                ship.droneYieldSize != null && ship.droneSpeed != null) {
            DroneData(ship.droneCycleTime!!, ship.droneYieldSize!!, ship.droneSpeed!!)
        } else {
            null
        }

        return ShipData(ship.itemId, ship.shipName, ship.laserCount,
                ship.isIceMining, ship.laserYieldVolume, ship.laserCycleTime,
                ship.cargoHoldVolume, ship.isDroneMining, ship.droneCount,
                droneData)
    }
}