/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.constant.INVALID_ACTIVITY
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.adapter.SkuDetailsAdapter
import com.digital_tectonics.eveminingtimer.billingrepo3.localdb.AugmentedSkuDetails
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.viewmodels.BillingViewModel
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import kotlinx.android.synthetic.main.fragment_make_purchase.view.*

/**
 * MakePurchaseFragment
 *
 * @author Daniel Randall on 5/11/2019
 */
class MakePurchaseFragment : Fragment() {
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var billingViewModel: BillingViewModel

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)

        return inflater.inflate(R.layout.fragment_make_purchase, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated")
        sharedViewModel = activity?.run {
            ViewModelProvider(this).get(SharedViewModel::class.java)
        } ?: throw Exception(INVALID_ACTIVITY)

        val inappAdapter = object : SkuDetailsAdapter() {
            override fun onSkuDetailsClicked(item: AugmentedSkuDetails) {
                onPurchase(view, item)
            }
        }

        val subsAdapter = object : SkuDetailsAdapter() {
            override fun onSkuDetailsClicked(item: AugmentedSkuDetails) {
                onPurchase(view, item)
            }
        }
        attachAdapterToRecyclerView(view.inapp_inventory, inappAdapter)
        if (subsAdapter.itemCount > 0) {
            attachAdapterToRecyclerView(view.subs_inventory, subsAdapter)
        } else {
            view.findViewById<AppCompatTextView>(R.id.tvSubTitle).visibility = View.GONE
            view.subs_inventory.visibility = View.GONE
        }

        billingViewModel = ViewModelProvider(this).get(BillingViewModel::class.java)
        billingViewModel.inappSkuDetailsListLiveData.observe(viewLifecycleOwner, Observer {
            it?.let { inappAdapter.setSkuDetailsList(it) }
        })
        billingViewModel.subsSkuDetailsListLiveData.observe(viewLifecycleOwner, Observer {
            it?.let { subsAdapter.setSkuDetailsList(it) }
        })
    }

    private fun attachAdapterToRecyclerView(recyclerView: RecyclerView, skuAdapter: SkuDetailsAdapter) {
        with(recyclerView) {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = skuAdapter
        }
    }

    private fun onPurchase(view: View, item: AugmentedSkuDetails) {
        billingViewModel.makePurchase(activity as Activity, item)
        Log.d(TAG, "starting purchase flow for SkuDetail:\n $item")
        AnalyticsUtil.sendEvent("Purchase")
    }

    companion object {
        val TAG: String = MakePurchaseFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_store
    }
}
