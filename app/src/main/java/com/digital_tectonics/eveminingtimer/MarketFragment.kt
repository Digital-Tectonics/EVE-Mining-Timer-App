package com.digital_tectonics.eveminingtimer

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.digital_tectonics.eveminingtimer.model.MarketObject
//import kotlinx.coroutines.*
//import kotlin.coroutines.CoroutineContext

/**
 * MarketFragment
 *
 * @author Daniel Randall on 4/23/2019
 */
class MarketFragment : Fragment() { // , CoroutineScope
    companion object {
        private val TAG: String = MarketFragment::class.java.simpleName
    }
//    private lateinit var job: Job
//
//    override val coroutineContext: CoroutineContext
//        get() = Dispatchers.Main + job
//
//
//    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
//        if (activity is MainActivity) {
//            (activity as MainActivity).setNavBarTitle(R.string.action_efficiency)
//        }
//        val view = inflater.inflate(R.layout.fragment_mining_efficiency, container, false)
//        job = Job()
//        return view
//    }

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