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
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.android.billingclient.api.*
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.adapter.ProductsAdapter
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.viewmodels.BillingViewModel
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel

import com.digital_tectonics.eveminingtimer.util.PrefUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * DonationFragment
 *
 * Questions: https://github.com/googlesamples/android-play-billing/blob/master/TrivialDriveKotlin/app/src/main/java/com/kotlin/trivialdrive/billingrepo/BillingRepository.kt
 *
 * @author Daniel Randall on 5/11/2019
 */
class DonationFragment : Fragment() {
    private val PLAY_STORE_SUBSCRIPTION_DEEPLINK_URL =
        "https://play.google.com/store/account/subscriptions?sku=%s&package=%s"

    private val sharedViewModel by activityViewModels<SharedViewModel>()
    private val billingViewModel by viewModels<BillingViewModel>()
    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            Log.d(TAG, "onPurchasesUpdated: $billingResult & $purchases")
            if (billingResult.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                Log.d(TAG, "ITEM_ALREADY_OWNED")
                // TODO: Add Purchase Analytics - for ITEM_ALREADY_OWNED
            }
            if (purchases != null) {
                Log.d(TAG, "Purchase: $purchases")
                AnalyticsUtil.sendEvent("Purchase", "Purchase Successful", purchases.toString())
                // TODO: Add Purchase Analytics
//                AnalyticsUtil.sendAnswersPurchase(purchases)
                purchases.forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        // Implement server verification
                        // If purchase token is OK, then unlock user access to the content
//                        acknowledgePurchase(purchase)
                        if (checkPurchaseForConsumption(purchase.originalJson)) {
                            consumePurchase(purchase.purchaseToken)
                        } else {
//                        if (!purchase.isAcknowledged) {
                            acknowledgePurchase(purchase.purchaseToken)
                        }
                    }
                    // TODO: Add PENDING Purchase State handling
                }
            }
        }

    private val consumeResponseListener = ConsumeResponseListener { billingResult, purchaseToken ->

    }

    private var billingClient: BillingClient? = null
    private lateinit var selectedIAPSkuDetails: SkuDetails

    private lateinit var donationTitle: TextView
    private lateinit var productsAdapter: ProductsAdapter
    private lateinit var rcvIAPList: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupBillingClient()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_donation, container, false)
        donationTitle = view.findViewById(R.id.tvTitle)
        rcvIAPList = view.findViewById(R.id.rcvProducts)
        rcvIAPList.setHasFixedSize(true)
        productsAdapter = ProductsAdapter {
            Log.d(TAG, "Product Selected: $it")
            selectedIAPSkuDetails = it
            val billingFlowParams = BillingFlowParams
                .newBuilder()
                .setSkuDetails(it)
                .build()
            val billingResult =
                billingClient?.launchBillingFlow(activity as Activity, billingFlowParams)
            if (billingResult?.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                Log.d(TAG, "ITEM_ALREADY_OWNED")
                checkPurchaseForConsumptionBySku(it.sku)
            }
        }

        rcvIAPList.adapter = productsAdapter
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
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases()
                .build()
        }

        billingClient?.startConnection(object : BillingClientStateListener {
            /**
             * This is the callback for when connection to the Play [BillingClient] has been successfully
             * established. It might make sense to get [SkuDetails] and [Purchases][Purchase] at this point.
             */
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                when (billingResult.responseCode) {
                    BillingClient.BillingResponseCode.OK -> {
                        // The BillingClient is ready. You can query purchases here.
                        Log.d(TAG, "onBillingSetupFinished successfully")
                        Log.d(TAG, "BILLING | startConnection | RESULT OK")
                        // TODO: Review if history needs to be accessed
//                        queryPurchaseHistoryAsync()
                        loadProducts()
                        billingClient?.queryPurchases(BillingClient.SkuType.INAPP)?.run {
                            for (purchase in this.purchasesList ?: emptyList()) {
                                if (checkPurchaseForConsumption(purchase.originalJson)) {
                                    val consumeParams = ConsumeParams.newBuilder()
                                            .setPurchaseToken(purchase.purchaseToken)
                                            .build()
                                    billingClient?.consumeAsync(consumeParams) { billingResultAfterConsumed, string ->
                                        //Talk to your server / local database to deliver the consumable to the user
                                    }
                                }
                            }
                        }
                    }
                    BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> {
                        //Some apps may choose to make decisions based on this knowledge.
                        Log.d(TAG, "BILLING_UNAVAILABLE: " + billingResult.debugMessage)
                        // TODO: Check to see if this is an emulator
                        if (billingResult.debugMessage.contains("billing API version 3")) {
                            Log.d(
                                TAG,
                                "Possible reason: Device does NOT have a signed in Google User"
                            )
                        }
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
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
                //                println("BILLING | onBillingServiceDisconnected | DISCONNECTED")
                AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "DISCONNECTED")
//                connectToPlayBillingService()
            }
        })
    }

//    private fun connectToPlayBillingService(): Boolean {
//        Log.d(TAG, "connectToPlayBillingService")
//        if (!billingClient?.isReady) {
//            billingClient?.startConnection(this)
//            return true
//        }
//        return false
//    }

    suspend fun querySkuDetails() {
        val params = SkuDetailsParams.newBuilder()
        params.setSkusList(skuList).setType(BillingClient.SkuType.INAPP)

        // leverage querySkuDetails Kotlin extension function
        val skuDetailsResult = withContext(Dispatchers.IO) {
            billingClient?.querySkuDetails(params.build())
        }

        // Process the result.
        Log.d(TAG, "skuDetailsResult: $skuDetailsResult")
    }

    private fun loadProducts() {
        Log.d(TAG, " loadProducts()")
        if (billingClient?.isReady == true) {
//            defaultScope.launch {
//                querySkuDetailsAsync()
////                refreshPurchases()
//            }
            AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "Loading Products")
            val params = SkuDetailsParams
                .newBuilder()
                .setSkusList(skuList)
                .setType(BillingClient.SkuType.INAPP)
                .build()
            billingClient?.querySkuDetailsAsync(params) { billingResult, skuDetailsList ->
                when (billingResult.responseCode) {
                    BillingClient.BillingResponseCode.OK -> {
                        Log.d(
                            TAG, "querySkuDetailsAsync, responseCode: ${billingResult.responseCode}"
                        )
                        AnalyticsUtil.sendEvent(
                            DONATION,
                            BILLING_CLIENT,
                            billingResult.responseCode.toString(),
                        )
                        Log.d(TAG, "SKU List: $skuDetailsList")
                        productsAdapter.submitList(skuDetailsList ?: listOf())
                    }
                    BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                        Log.d(TAG, "ITEM_ALREADY_OWNED")
//                        checkPurchaseForConsumption(it.sku)
                    }
                    else -> {
                        Log.d(
                            TAG,
                            "Can't querySkuDetailsAsync, responseCode: " + billingResult.responseCode
                        )
                        Log.e(TAG, billingResult.debugMessage)
                    }
                }
            }
        } else {
            AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "Not ready")
        }
    }

    private fun getPurchaseHistory() {

    }

    private fun acknowledgePurchase(purchaseToken: String) {
        val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()

        billingClient?.acknowledgePurchase(
            acknowledgePurchaseParams
        ) { billingResult ->
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    Log.d(TAG, "Purchase Acknowledged")
                    // Entitle User to Purchased Products
                    PrefUtil.setAppEntitlements(requireContext(), true)
                    donationTitle.setText(R.string.thank_you)
                }
                else -> {
                    Log.e(BILLING_CLIENT, "Failed to acknowledge purchase $billingResult")
                }
            }
        }
    }

    private fun checkPurchaseForConsumption(purchaseJSONString: String): Boolean {
        return checkPurchaseForConsumptionBySku(JSONObject(purchaseJSONString).getString("productId"))
    }

    private fun checkPurchaseForConsumptionBySku(sku: String): Boolean {
        return sku.startsWith("donation_")
    }

    private fun consumePurchase(purchaseToken: String) {
        Log.d(TAG, "consumePurchase()")
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()

        billingClient?.consumeAsync(
            params
        ) { billingResult, token ->
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    Log.d(TAG, "Purchase Consumed")
                    // Entitle User to Purchased Products
                    PrefUtil.setAppEntitlements(requireContext(), true)
                    donationTitle.setText(R.string.thank_you)
                }
                else -> {
                    Log.e("BillingClient", "Failed to consume purchase $billingResult")
                }
            }
        }
    }

    /* Billing Library v4 */

//    private fun combineTitleSkuAndIsPurchasedData(
//        result: MediatorLiveData<CharSequence>,
//        skuTitleLiveData: LiveData<String>,
//        isPurchasedLiveData: LiveData<Boolean>,
//        @NonNull sku: String
//    ) {
//        val skuTitle: String = skuTitleLiveData.getValue()
//        val isPurchased: Boolean = isPurchasedLiveData.getValue()
//        // don't emit until we have all of our data
//        if (null == skuTitle || null == isPurchased) {
//            return
//        }
//        if (isPurchased && (sku == TrivialDriveRepository.SKU_INFINITE_GAS_MONTHLY || sku == TrivialDriveRepository.SKU_INFINITE_GAS_YEARLY)) {
//            // add URL to the Play store to allow user to unsubscribe if the user already has
//            // purchased a subscription
//            val titleSpannable = SpannableString(skuTitle)
//            titleSpannable.setSpan(
//                URLSpan(
//                    String.format(
//                        PLAY_STORE_SUBSCRIPTION_DEEPLINK_URL,
//                        sku,
//                        requireContext().packageName
//                    )
//                ), 0, titleSpannable.length,
//                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
//            )
//            result.setValue(titleSpannable)
//        } else {
//            // empty SpannableString needs to be used to clear spannables
//            val titleSpannable = SpannableString(skuTitle)
//            result.setValue(titleSpannable)
//        }
//    }

    /**
     * Calls the billing client functions to query sku details for both the inapp and subscription
     * SKUs. SKU details are useful for displaying item names and price lists to the user, and are
     * required to make a purchase.
     */
    private suspend fun querySkuDetailsAsync() {
//        if (!knownInappSKUs.isNullOrEmpty()) {
//            val skuDetailsResult = billingClient.querySkuDetails(
//                SkuDetailsParams.newBuilder()
//                    .setType(BillingClient.SkuType.INAPP)
//                    .setSkusList(knownInappSKUs)
//                    .build()
//            )
//            onSkuDetailsResponse(skuDetailsResult.billingResult, skuDetailsResult.skuDetailsList)
//        }
//        if (!knownSubscriptionSKUs.isNullOrEmpty()) {
//            val skuDetailsResult = billingClient.querySkuDetails(
//                SkuDetailsParams.newBuilder()
//                    .setType(BillingClient.SkuType.SUBS)
//                    .setSkusList(knownSubscriptionSKUs)
//                    .build()
//            )
//            onSkuDetailsResponse(skuDetailsResult.billingResult, skuDetailsResult.skuDetailsList)
//        }
    }

    companion object {
        val TAG: String = DonationFragment::class.java.simpleName
        val TITLE: Int = R.string.action_donations

        // val skuList = listOf("no_more_ads_1.99")
        // TODO: RC this in the near future
        val skuList = listOf("donation_002", "donation_005", "donation_010", "donation_020")

        const val DONATION = "Donation"
        const val BILLING_CLIENT = "BillingClient"
        const val GOOGLE_PLAY_ERROR = "Google Play In-app Billing API version is less than 3"
    }
}
