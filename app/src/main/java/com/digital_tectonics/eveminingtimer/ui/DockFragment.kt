/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import androidx.lifecycle.lifecycleScope
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.MiningSetupFragment
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.ui.view.ShipSummaryView
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedViewModel = activity?.run {
            ViewModelProviders.of(this).get(SharedViewModel::class.java)

        } ?: throw Exception("Invalid Activity")

        lifecycleScope.launch {
//                localShipDb = withContext(Dispatchers.IO) { LocalShipDb.getDatabase(it, this) }
                localShipDb = LocalShipDb.getDatabase(requireContext(),this)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_dock, container, false)
        listShips = view.findViewById(R.id.listShips)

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
                        sharedViewModel.setShipData(toShipData(shipEntity))
                        (activity as MainActivity).setFragment(MiningSetupFragment(), MiningSetupFragment.TAG, R.id.nav_timer_setup)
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