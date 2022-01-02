/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R

/**
 * MarketFragment
 *
 * @author Daniel Randall on 4/23/2019
 */
class MarketFragment : Fragment() { // , CoroutineScope
    companion object {
        private val TAG: String = MarketFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_market
    }
//    private lateinit var job: Job
//
//    override val coroutineContext: CoroutineContext
//        get() = Dispatchers.Main + job
//
//
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_mining_efficiency, container, false)
//        job = Job()
        return view
    }

//    override fun onDestroy() {
//        job.cancel()
//        super.onDestroy()
//    }
//
//    private fun showLoading() {}
//
//    private fun showData(data: ArrayList<MarketObject>) {}
//
//    private fun loadData() = GlobalScope.launch(Dispatchers.Main) {
//        view.showLoading() // ui thread
//
//        val task = async(Dispatchers.Default) { dataProvider.loadData("Task") }
//        val result = task.await() // non ui thread, suspend until finished
//
//        view.showData(result) // ui thread
//    }
}
