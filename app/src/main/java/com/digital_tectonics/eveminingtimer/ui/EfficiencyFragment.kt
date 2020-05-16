/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.content.res.XmlResourceParser
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.interfaces.IRowClickListener
import com.digital_tectonics.eveminingtimer.model.MiningObject
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import kotlin.math.floor

/**
 * EfficiencyFragment
 *
 * @author Daniel Randall on 11/16/18.
 */
class EfficiencyFragment : Fragment(), IRowClickListener {
    private lateinit var tvOreType: TextView
    private lateinit var tvOreUnitSize: TextView
    private lateinit var tvEfficiencyScore: TextView
    private lateinit var rcvMiningObjects: RecyclerView
    private lateinit var linearLayoutManager: LinearLayoutManager
    private var oreData: ArrayList<MiningObject> = ArrayList()
    private lateinit var selectedMiningObject: MiningObject

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_efficiency)
        }
        val view = inflater.inflate(R.layout.fragment_mining_efficiency, container, false)

        val resourceParser = resources.getXml(R.xml.orelist)
        var eventType = -1
        // Loop through the XML data
        while (eventType !== XmlResourceParser.END_DOCUMENT) {
            if (eventType === XmlResourceParser.START_TAG) {
                val itemType = resourceParser.getName()
                if (itemType == "ore") {
                    val oreName = resourceParser.getAttributeValue(null, "name")
                    val oreSize = resourceParser.getAttributeValue(null, "size")
                    Log.d(TAG, "Ore Data: $oreName & $oreSize")
                    oreData.add(MiningObject(oreName, oreSize))
                }
            }
            /*
                The method next() advances the parser to the next event. The int value returned from
                next determines the current parser state and is identical to the value returned
                from following calls to getEventType ().

                The following event types are seen by next()
                    START_TAG
                        An XML start tag was read.
                    TEXT
                        Text content was read; the text content can be retrieved using the getText()
                        method. (when in validating mode next() will not report ignorable
                        whitespace, use nextToken() instead)
                    END_TAG
                        An end tag was read
                    END_DOCUMENT
                        No more events are available
            */
            eventType = resourceParser.next()
        }
        // TODO: Get From Prefs
        selectedMiningObject = oreData.first()

        tvOreType = view.findViewById(R.id.tvOreType)
        tvOreUnitSize = view.findViewById(R.id.tvOreSize)
        tvEfficiencyScore = view.findViewById(R.id.tvEfficiencyScore)
        rcvMiningObjects = view.findViewById(R.id.rcvMiningObjectslist)

        val rowClickListener: IRowClickListener = this
        linearLayoutManager = LinearLayoutManager(context)
        rcvMiningObjects.layoutManager = linearLayoutManager
        rcvMiningObjects.adapter = RecyclerAdapter(rowClickListener, oreData)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        updateSelectedMiningObjectType(selectedMiningObject)
    }

    override fun selectedRow(objectType: MiningObject) {
        updateSelectedMiningObjectType(objectType)
    }

    private fun updateSelectedMiningObjectType(objectType: MiningObject) {
        tvOreType.text = objectType.name
        tvOreUnitSize.text = getString(R.string.x_m3, objectType.cargoSize)
        activity?.baseContext?.let {
            val nonTimingData = PrefUtil.getMiningNonTimeData(it)
            if (objectType.cargoSize.toFloat() > 0) {
                tvEfficiencyScore.text = getString(R.string.x_percent, (floor(nonTimingData[1] / objectType.cargoSize.toDouble()) * objectType.cargoSize.toDouble() / nonTimingData[1] * 100).toString())
            }
        }
    }

    companion object {
        val TAG: String = EfficiencyFragment::class.java.simpleName
    }
}
