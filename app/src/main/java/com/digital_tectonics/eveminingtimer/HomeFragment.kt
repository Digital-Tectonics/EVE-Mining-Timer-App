package com.digital_tectonics.eveminingtimer

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.ui.ShipSummaryView

/**
 * HomeFragment
 *
 * @author Daniel Randall on 6/16/18.
 */
class HomeFragment : Fragment() {
    companion object {
        val TAG: String = HomeFragment::class.java.simpleName
        val TITLE: Int? = R.string.action_home
        val Retriever: ShipData = ShipData(17478,"Retriever", 2, true, 1000, 60,
                22000, false, 0, null)
        val Orca: ShipData = ShipData(28606, "Orca", 0, false, 0,0,
                150000, true, 5, DroneData(33, 60f, 500))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        context?.let {
            val miningBarge = ShipSummaryView(it, Retriever)
            val orcaMiner = ShipSummaryView(it, Orca)
            val listShips = view.findViewById<LinearLayout>(R.id.listShips)
            listShips.addView(miningBarge)
            listShips.addView(orcaMiner)
        }
        return view
    }
}