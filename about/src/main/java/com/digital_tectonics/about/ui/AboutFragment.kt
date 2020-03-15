/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.ui

import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import com.digital_tectonics.about.R
import com.digital_tectonics.about.utils.AboutUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * AboutFragment
 *
 * @author Daniel Randall on 8/8/2019
 */
class AboutFragment : Fragment(), View.OnClickListener {
    companion object {
        val TAG: String = AboutFragment::class.java.simpleName
        const val ARG_COMPANY = "ARG_COMPANY"
        const val ARG_COMPANY_URL = "ARG_COMPANY_URL"
        const val ARG_VERSION = "VERSION"
        const val ARG_MARKET_URL = "URL"
        const val ARG_COMPANY_EMAIL = "ARG_COMPANY_EMAIL"
        const val ARG_COMPANY_EMAIL_SUBJECT = "ARG_COMPANY_EMAIL_SUBJECT"

        /**
         * TODO: Reduce the required inputs
         */
        fun newInstance(appIcon: Drawable?, companyName: String, urlCompany: String, version: String?, urlMarket: String,
                        privacyPolicyIntent: Intent, emailIntent: Intent, analytics: FirebaseAnalytics?): AboutFragment {
            val fragment = AboutFragment()

            fragment.setAppIcon(appIcon)
            fragment.intentPrivacyPolicy = privacyPolicyIntent
            fragment.intentEmail = emailIntent
            val bundle = Bundle().apply {
                putString(ARG_COMPANY, companyName)
                putString(ARG_COMPANY_URL, urlCompany)
                putString(ARG_VERSION, version)
                putString(ARG_MARKET_URL, urlMarket)
            }
            fragment.arguments = bundle

            fragment.analyticsInstance = analytics

            return fragment
        }

        fun newInstance(appIcon: Drawable?, companyName: String, urlCompany: String, version: String?,
                        urlMarket: String, privacyPolicyIntent: Intent, emailAddress: String,
                        emailSubject: String, analytics: FirebaseAnalytics?): AboutFragment {
            val fragment = AboutFragment()

            fragment.setAppIcon(appIcon)
            fragment.intentPrivacyPolicy = privacyPolicyIntent
            fragment.intentEmail = AboutUtils.emailCompanyIntent(emailAddress, emailSubject)
            val bundle = Bundle().apply {
                putString(ARG_COMPANY, companyName)
                putString(ARG_COMPANY_URL, urlCompany)
                putString(ARG_VERSION, version)
                putString(ARG_MARKET_URL, urlMarket)
                putString(ARG_COMPANY_EMAIL, emailAddress)
            }
            fragment.arguments = bundle

            fragment.analyticsInstance = analytics

            return fragment
        }
    }
    private var appIcon: Drawable? = null
    var intentPrivacyPolicy: Intent = Intent()
    var intentEmail: Intent = Intent()
    var analyticsInstance: FirebaseAnalytics? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_about, container, false)
        val animation = AnimationUtils.loadAnimation(context, R.anim.about_show_animation)
        val scrollAbout = view.findViewById<NestedScrollView>(R.id.scroll_about)
        scrollAbout.startAnimation(animation)

        val tvCardAboutShop = view.findViewById<TextView>(R.id.tvCardAboutShop)
        val tvCardAboutEmail = view.findViewById<TextView>(R.id.tvCardAboutEmail)
        val tvCardAboutWebsite = view.findViewById<TextView>(R.id.tvCardAboutWebsite)
        val tvCardAboutPrivacyPolicy = view.findViewById<TextView>(R.id.tvCardAboutPrivacyPolicy)
        val tvCardAboutSourceLicenses = view.findViewById<TextView>(R.id.tvCardAboutSourceLicenses)
        tvCardAboutShop.setOnClickListener(this)
        tvCardAboutEmail.setOnClickListener(this)
        tvCardAboutWebsite.setOnClickListener(this)
        tvCardAboutPrivacyPolicy.setOnClickListener(this)
        tvCardAboutSourceLicenses.setOnClickListener(this)

        val appIconView = view.findViewById<ImageView>(R.id.imgCardAbout)
        appIconView.setImageDrawable(appIcon)
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAboutShare)
        fab.setOnClickListener(this)

        val alphaAnimation = AlphaAnimation(0.0f, 1.0f)
        alphaAnimation.duration = 300
        alphaAnimation.startOffset = 600

        val tvAboutVersion = view.findViewById<TextView>(R.id.tvAboutVersion)
        tvAboutVersion.text = arguments?.getString(ARG_VERSION)
        tvAboutVersion.startAnimation(alphaAnimation)

        val tvDesignedBy = view.findViewById<TextView>(R.id.tvDesignedBy)
        tvDesignedBy.text = getString(R.string.app_designed_by_x, arguments?.getString(ARG_COMPANY))

        return view
    }

    override fun onClick(view: View) {
        var selectedIntent = Intent()
        when (view.id) {
            R.id.tvCardAboutShop -> { // Rate App on Google Play Store
                selectedIntent.data = Uri.parse(arguments?.getString(ARG_MARKET_URL))
                selectedIntent.action = Intent.ACTION_VIEW
            }

            R.id.tvCardAboutEmail -> {
                // TODO: More refactoring here to allow a better dynamic output
                selectedIntent = intentEmail
            }

            R.id.tvCardAboutWebsite -> {
                selectedIntent.data = Uri.parse(arguments?.getString(ARG_COMPANY_URL))
                selectedIntent.action = Intent.ACTION_VIEW
            }

            R.id.tvCardAboutPrivacyPolicy -> {
//                val intent = Intent(context, WebActivity::class.java)
                selectedIntent = intentPrivacyPolicy
                selectedIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

//            R.id.tvCardAboutSourceLicenses -> {
//                val dialog = Dialog(this, R.style.DialogFullscreenWithTitle)
//                dialog.setTitle(getString(R.string.about_source_licenses))
//                dialog.setContentView(R.layout.dialog_source_licenses)
//                val webView = dialog.findViewById(R.id.web_source_licenses)
//                webView.loadUrl("file:///android_asset/open_source_license.html")
//                val btn_source_licenses_close = dialog.findViewById(R.id.btn_source_licenses_close)
//                btn_source_licenses_close.setOnClickListener({ v -> dialog.dismiss() })
//                dialog.show()
//            }

            R.id.fabAboutShare -> {
                selectedIntent.action = Intent.ACTION_SEND
                selectedIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.app_designed_by_x, arguments?.getString(ARG_COMPANY)))
                selectedIntent.type = "text/plain"
                selectedIntent = Intent.createChooser(selectedIntent, getString(R.string.share_with))
            }
        }
        startActivity(selectedIntent)
        val bundle = Bundle()
        bundle.putString("Destination", view.id.toString())
        analyticsInstance?.logEvent(TAG, bundle)
    }

    /**
     * Set the App Icon to be displayed on this Fragment
     */
    fun setAppIcon(icon: Drawable?) {
        this.appIcon = icon
    }
}