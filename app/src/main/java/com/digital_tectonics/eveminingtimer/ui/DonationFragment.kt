/**
 * Copyright (C) 2019 Digital Tectonics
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
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.android.billingclient.api.*
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.adapter.ProductsAdapter
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel

/**
 * DonationFragment
 *
 * Questions: https://github.com/googlesamples/android-play-billing/blob/master/TrivialDriveKotlin/app/src/main/java/com/kotlin/trivialdrive/billingrepo/BillingRepository.kt
 *
 * @author Daniel Randall on 5/11/2019
 */
class DonationFragment : Fragment(), PurchasesUpdatedListener {
    companion object {
        val TAG: String = DonationFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_donations
//        val skuList = listOf("no_more_ads_1.99")
//        val skuList = listOf("donation_1.99","donation_4.99","donation_9.99","donation_19.99")
        // TODO: RC this in the near future
        val skuList = listOf("donation_002","donation_005","donation_010","donation_020")

        const val DONATION = "Donation"
        const val BILLING_CLIENT = "BillingClient"
        const val GOOGLE_PLAY_ERROR = "Google Play In-app Billing API version is less than 3"
    }
    private lateinit var sharedViewModel: SharedViewModel
    private var billingClient: BillingClient? = null
    private lateinit var donationTitle: TextView
    private lateinit var productsAdapter: ProductsAdapter
    private lateinit var rcvIAPList: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupBillingClient()
    }

    override fun onPurchasesUpdated(billingResult: BillingResult?, purchases: MutableList<Purchase>?) {
        Log.d(TAG, "onPurchasesUpdated: $billingResult & $purchases")
        if (purchases != null) {
            donationTitle.setText(R.string.thank_you)
            AnalyticsUtil.sendEvent("Purchase", "Purchase Successful", purchases.toString())
            // TODO: Add Purchase Analytics
//            AnalyticsUtil.sendAnswersPurchase(purchases)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
//        sharedViewModel = activity?.run {
//            ViewModelProvider(this).get(SharedViewModel::class.java)
//        } ?: throw Exception(AppConstants.INVALID_ACTIVITY)
        (activity as? MainActivity)?.setNavBarTitle(TITLE)

        val view = inflater.inflate(R.layout.fragment_donation, container, false)
        donationTitle = view.findViewById(R.id.tvTitle)
        rcvIAPList = view.findViewById(R.id.rcvProducts)
        initProductAdapter(listOf())
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AnalyticsUtil.sendEvent(DONATION, "View", "Created")
        loadProducts()
    }

    private fun setupBillingClient() {
        billingClient = context?.let {
            BillingClient
                    .newBuilder(it)
                    .enablePendingPurchases()
                    .setListener(this)
                    .build()
        }

        billingClient?.startConnection(object : BillingClientStateListener {
            /**
             * This is the callback for when connection to the Play [BillingClient] has been successfully
             * established. It might make sense to get [SkuDetails] and [Purchases][Purchase] at this point.
             */
            override fun onBillingSetupFinished(billingResult: BillingResult?) {
                when (billingResult?.responseCode) {
                    BillingClient.BillingResponseCode.OK -> {
                        Log.d(TAG, "onBillingSetupFinished successfully")
                        Log.d(TAG, "BILLING | startConnection | RESULT OK")
                        loadProducts()
//                        querySkuDetailsAsync(BillingClient.SkuType.INAPP, GameSku.INAPP_SKUS)
//                        querySkuDetailsAsync(BillingClient.SkuType.INAPP, GameSku.INAPP_SKUS)
//                        querySkuDetailsAsync(BillingClient.SkuType.SUBS, GameSku.SUBS_SKUS)
//                        queryPurchasesAsync()
                    }
                    BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> {
                        //Some apps may choose to make decisions based on this knowledge.
                        Log.d(TAG, "BILLING_UNAVAILABLE: " + billingResult.debugMessage)
                    }
                    else -> {
                        //do nothing. Someone else will connect it through retry policy.
                        //May choose to send to server though
                        Log.d(TAG, "Catch All: " + billingResult?.debugMessage)
                    }
                }
            }
            /**
             * This method is called when the app has inadvertently disconnected from the [BillingClient].
             * An attempt should be made to reconnect using a retry policy. Note the distinction between
             * [endConnection][BillingClient.endConnection] and disconnected:
             * - disconnected means it's okay to try reconnecting.
             * - endConnection means the [playStoreBillingClient] must be re-instantiated and then start
             *   a new connection because a [BillingClient] instance is invalid after endConnection has
             *   been called.
             **/
            override fun onBillingServiceDisconnected() {
//                println("BILLING | onBillingServiceDisconnected | DISCONNECTED")
                AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "DISCONNECTED")
//                connectToPlayBillingService()
            }
        })
    }

//    private fun connectToPlayBillingService(): Boolean {
//        Log.d(TAG, "connectToPlayBillingService")
//        if (!billingClient.isReady) {
//            billingClient.startConnection(this)
//            return true
//        }
//        return false
//    }

    private fun loadProducts() {
        if (billingClient?.isReady == true) {
            AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "Loading Products")
            val params = SkuDetailsParams
                    .newBuilder()
                    .setSkusList(skuList)
                    .setType(BillingClient.SkuType.INAPP)
                    .build()
            billingClient?.querySkuDetailsAsync(params) { billingResult, skuDetailsList ->
                when (billingResult.responseCode) {
                    BillingClient.BillingResponseCode.OK -> {
                        Log.d(TAG, "querySkuDetailsAsync, responseCode: " + billingResult.responseCode)
                        AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, billingResult.responseCode.toString())
                        initProductAdapter(skuDetailsList)
                    }
                    else -> {
                        Log.d(TAG, "Can't querySkuDetailsAsync, responseCode: " + billingResult.responseCode)
                        Log.e(TAG, billingResult.debugMessage)
                    }
                }
            }
        } else {
            AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "Not ready")
        }
    }

    private fun initProductAdapter(skuDetailsList: List<SkuDetails>) {
        if (skuDetailsList.isNotEmpty()) {
            Log.d(TAG, "SKU Update")
            productsAdapter.setData(skuDetailsList)
        } else {
            productsAdapter = ProductsAdapter(skuDetailsList) {
                val billingFlowParams = BillingFlowParams
                        .newBuilder()
                        .setSkuDetails(it)
                        .build()
                billingClient?.launchBillingFlow(activity, billingFlowParams)
            }
            rcvIAPList.adapter = productsAdapter
        }
    }
}
