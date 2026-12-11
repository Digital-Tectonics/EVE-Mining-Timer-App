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
import com.digital_tectonics.eveminingtimer.util.PrefUtil

/**
 * DonationFragment
 *
 * Questions: https://github.com/googlesamples/android-play-billing/blob/master/TrivialDriveKotlin/app/src/main/java/com/kotlin/trivialdrive/billingrepo/BillingRepository.kt
 *
 * @author Daniel Randall on 5/11/2019
 */
class DonationFragment : Fragment() {
    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            Log.d(TAG, "onPurchasesUpdated: $billingResult & $purchases")
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    if (!purchases.isNullOrEmpty()) {
                        AnalyticsUtil.sendEvent(
                            "Purchase", "Purchase Successful", purchases.flatMap { it.products }.toString()
                        )
                        purchases.forEach(::handlePurchase)
                    }
                }
                // A previous donation was not consumed, so it can't be bought again until it is
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> consumeOwnedDonations()
                else -> Log.d(TAG, "Purchase not completed: ${billingResult.debugMessage}")
            }
        }

    private var billingClient: BillingClient? = null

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
        productsAdapter = ProductsAdapter(::launchPurchase)

        rcvIAPList.adapter = productsAdapter
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AnalyticsUtil.sendEvent(DONATION, "View", "Created")
        loadProducts()
    }

    override fun onDestroy() {
        billingClient?.endConnection()
        billingClient = null
        super.onDestroy()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient
            .newBuilder(requireContext())
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
            )
            .enableAutoServiceReconnection()
            .build()

        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "onBillingSetupFinished successfully")
                    onUi { loadProducts() }
                    consumeOwnedDonations()
                } else {
                    Log.d(TAG, "Billing setup ${billingResult.responseCode}: ${billingResult.debugMessage}")
                }
            }

            // The client reconnects by itself, see enableAutoServiceReconnection()
            override fun onBillingServiceDisconnected() {
                AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "DISCONNECTED")
            }
        })
    }

    private fun loadProducts() {
        Log.d(TAG, " loadProducts()")
        if (billingClient?.isReady != true) {
            AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "Not ready")
            return
        }
        AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, "Loading Products")
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productIdList.map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            })
            .build()
        billingClient?.queryProductDetailsAsync(params) { billingResult, result ->
            AnalyticsUtil.sendEvent(DONATION, BILLING_CLIENT, billingResult.responseCode.toString())
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(TAG, "Products: ${result.productDetailsList}, unfetched: ${result.unfetchedProductList}")
                onUi { productsAdapter.submitList(result.productDetailsList) }
            } else {
                Log.e(TAG, "Can't load products ${billingResult.responseCode}: ${billingResult.debugMessage}")
            }
        }
    }

    private fun launchPurchase(productDetails: ProductDetails) {
        Log.d(TAG, "Product Selected: $productDetails")
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
        productDetails.oneTimePurchaseOfferDetails?.offerToken?.let { productParams.setOfferToken(it) }
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams.build()))
            .build()
        billingClient?.launchBillingFlow(requireActivity(), billingFlowParams)
    }

    /**
     * Donations left over from an interrupted purchase are consumed, or Google Play refunds them
     */
    private fun consumeOwnedDonations() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient?.queryPurchasesAsync(params) { _, purchases ->
            purchases.filter(::isDonation).forEach(::handlePurchase)
        }
    }

    /**
     * A pending purchase (such as a cash payment) is handled when Google Play reports it as paid
     */
    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        if (isDonation(purchase)) {
            consumePurchase(purchase.purchaseToken)
        } else if (!purchase.isAcknowledged) {
            acknowledgePurchase(purchase.purchaseToken)
        }
    }

    private fun isDonation(purchase: Purchase): Boolean =
        purchase.products.any { it.startsWith("donation_") }

    private fun acknowledgePurchase(purchaseToken: String) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()
        billingClient?.acknowledgePurchase(params) { onPurchaseFinished(it) }
    }

    private fun consumePurchase(purchaseToken: String) {
        Log.d(TAG, "consumePurchase()")
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()
        billingClient?.consumeAsync(params) { billingResult, _ -> onPurchaseFinished(billingResult) }
    }

    private fun onPurchaseFinished(billingResult: BillingResult) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            onUi {
                // Entitle User to Purchased Products
                PrefUtil.setAppEntitlements(requireContext(), true)
                donationTitle.setText(R.string.thank_you)
            }
        } else {
            Log.e(BILLING_CLIENT, "Failed to finish purchase $billingResult")
        }
    }

    /**
     * Billing callbacks can arrive on any thread, and after the screen has gone
     */
    private fun onUi(action: () -> Unit) {
        activity?.runOnUiThread {
            if (view != null) action()
        }
    }

    companion object {
        val TAG: String = DonationFragment::class.java.simpleName
        val TITLE: Int = R.string.action_donations

        // TODO: RC this in the near future
        val productIdList = listOf("donation_002", "donation_005", "donation_010", "donation_020")

        const val DONATION = "Donation"
        const val BILLING_CLIENT = "BillingClient"
    }
}
