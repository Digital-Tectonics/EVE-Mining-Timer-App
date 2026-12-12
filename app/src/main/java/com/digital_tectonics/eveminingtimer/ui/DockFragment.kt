/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.*
import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.ui.adapter.ShipsAdapter
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

/**
 * DockFragment
 *
 * @author Daniel Randall on 6/16/18.
 */
class DockFragment : Fragment() {
    companion object {
        val TAG: String = DockFragment::class.java.simpleName
        val TITLE: Int? = R.string.action_dock

        /** Window width (dp) that holds one set of the user's chosen dock columns */
        private const val PHONE_WIDTH_DP = 360
    }

    private val sharedViewModel by activityViewModels<SharedViewModel>()
    private lateinit var localShipDb: LocalShipDb
    private lateinit var shipsList: RecyclerView
    private lateinit var shipsAdapter: ShipsAdapter
    private lateinit var newShipFAB: ExtendedFloatingActionButton
    private var isTablet = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)

        isTablet = activity?.run {
            (this.application as EVEMiningTimerApplication).isTablet()
        } ?: false

        lifecycleScope.launch {
//                localShipDb = withContext(Dispatchers.IO) { LocalShipDb.getDatabase(it, this) }
            localShipDb = LocalShipDb.getDatabase(requireContext(), this)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_dock, container, false)
        shipsList = view.findViewById(R.id.rcvShipList)
        var columnCount = PrefUtil.getDockDisplay(context)
        if (columnCount == -1) {
            columnCount = 2
        }
        shipsList.layoutManager = GridLayoutManager(context, scaledColumns(columnCount))

        val instructionLabel = view.findViewById<TextView>(R.id.instructionLabel)
        context?.let {
            when {
                !PrefUtil.getDockInstructionDisplay(it) ||
                    !PrefUtil.getInstructionDisplay(it) -> instructionLabel.visibility = View.GONE
                else -> PrefUtil.setDockInstructionDisplay(it)
            }
        }
        newShipFAB = view.findViewById(R.id.newShipFAB)
        newShipFAB.isVisible = false // Temp
        newShipFAB.setOnClickListener {
            sharedViewModel.updateScreenId(R.id.nav_timer_setup)
            findNavController().navigate(R.id.action_dock_fragment_to_mining_setup_fragment)
        }

        val rcvScrollListener = object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, scrollX: Int, scrollY: Int) {
                super.onScrolled(recyclerView, scrollX, scrollY)
                if (scrollY > 0) {
                    newShipFAB.shrink();
                } else {
                    newShipFAB.extend();
                }
            }
        }
        shipsList.setOnScrollListener(rcvScrollListener)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (::localShipDb.isInitialized) {
            // Start a coroutine
            lifecycleScope.launch {
                // As localShipDb.populateDB() can be a bit slow on first populate
                while (localShipDb.shipDao().getShipEntityCount() < 1) {
                    delay(ONE_SECOND)
                }

                initShipsAdapter(localShipDb.shipDao().getShipsInOrderOfBookmarks())
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
        inflater.inflate(R.menu.menu_dock_display, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_huge_view -> updateLayoutManagerColumns(1)
            R.id.action_grid_view -> updateLayoutManagerColumns(2)
            R.id.action_remove_ads -> findNavController().navigate(R.id.support_fragment)
        }

        return false
    }

    private fun initShipsAdapter(list: List<ShipEntity>) {
        shipsAdapter = ShipsAdapter(list, WeakReference(sharedViewModel))
        shipsList.adapter = shipsAdapter
    }

    private fun updateLayoutManagerColumns(columns: Int) {
        shipsList.layoutManager = GridLayoutManager(context, scaledColumns(columns))
        AnalyticsUtil.sendEvent("Column $columns")
        PrefUtil.setDockDisplay(context, columns)
    }

    /**
     * The stored dock display is the column count for a phone-width window (1 = huge, 2 = grid).
     * Wider windows (tablets, landscape, foldables) repeat it so the ship cards stay a similar size.
     */
    private fun scaledColumns(phoneColumns: Int): Int {
        val widthMultiplier = (resources.configuration.screenWidthDp / PHONE_WIDTH_DP).coerceAtLeast(1)
        return phoneColumns * widthMultiplier
    }
}
