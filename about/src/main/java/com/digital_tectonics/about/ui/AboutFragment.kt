/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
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
import com.digital_tectonics.about.utils.AboutDataManager
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * AboutFragment
 *
 * @author Daniel Randall on 8/8/2019
 */
class AboutFragment : Fragment(), View.OnClickListener {
    companion object {
        val TAG: String = AboutFragment::class.java.simpleName

        const val TEXT_PLAIN = "text/plain"
        const val ARG_COMPANY = "ARG_COMPANY"
        const val ARG_COMPANY_URL = "ARG_COMPANY_URL"
        const val ARG_VERSION = "VERSION"
        const val ARG_MARKET_URL = "URL"
        const val ARG_COMPANY_EMAIL = "ARG_COMPANY_EMAIL"
        const val ARG_COMPANY_EMAIL_SUBJECT = "ARG_COMPANY_EMAIL_SUBJECT"

        const val ALPHA_ANIMATION_DURATION = 300L
        const val ALPHA_ANIMATION_START_OFFSET = 600L
    }

    private var designedByText: String? = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_about, container, false)
        val animation = AnimationUtils.loadAnimation(context, R.anim.about_show_animation)
        val scrollAbout = view.findViewById<NestedScrollView>(R.id.scroll_about)
        scrollAbout.startAnimation(animation)

        val tvCardAboutShop = view.findViewById<TextView>(R.id.tvCardAboutShop)
        val tvCardAboutEmail = view.findViewById<TextView>(R.id.tvCardAboutEmail)
        val tvCardAboutYouTube = view.findViewById<TextView>(R.id.tvCardAboutYouTube)
        val tvCardGitHubLink = view.findViewById<TextView>(R.id.tvCardGitHubLink)
        val tvCardAboutWebsite = view.findViewById<TextView>(R.id.tvCardAboutWebsite)
        val tvCardAboutPrivacyPolicy = view.findViewById<TextView>(R.id.tvCardAboutPrivacyPolicy)
        val tvCardAboutSourceLicenses = view.findViewById<TextView>(R.id.tvCardAboutSourceLicenses)
        tvCardAboutShop.setOnClickListener(this)
        tvCardAboutEmail.setOnClickListener(this)
        tvCardAboutYouTube.setOnClickListener(this)
        tvCardGitHubLink.setOnClickListener(this)
        tvCardAboutWebsite.setOnClickListener(this)
        tvCardAboutPrivacyPolicy.setOnClickListener(this)
        tvCardAboutSourceLicenses.setOnClickListener(this)

        val appIconView = view.findViewById<ImageView>(R.id.imgCardAbout)
        appIconView.setImageDrawable(AboutDataManager.appIcon)
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAboutShare)
        fab.setOnClickListener(this)

        val alphaAnimation = AlphaAnimation(0.0f, 1.0f)
        alphaAnimation.duration = ALPHA_ANIMATION_DURATION
        alphaAnimation.startOffset = ALPHA_ANIMATION_START_OFFSET

        val tvAboutVersion = view.findViewById<TextView>(R.id.tvAboutVersion)
//        tvAboutVersion.text = arguments?.getString(ARG_VERSION)
        tvAboutVersion.text = AboutDataManager.version
        tvAboutVersion.startAnimation(alphaAnimation)

        val tvDesignedBy = view.findViewById<TextView>(R.id.tvDesignedBy)
        arguments?.getString(ARG_COMPANY)
        designedByText = if (arguments != null) {
            arguments?.getString(ARG_COMPANY)
        } else {
            AboutDataManager.companyName
        }
        tvDesignedBy.text = getString(R.string.app_designed_by_x, designedByText)

        return view
    }

    override fun onClick(view: View) {
        var selectedIntent = Intent()
        when (view.id) {
            R.id.tvCardAboutShop -> { // Rate App on Google Play Store
//                selectedIntent.data = Uri.parse(arguments?.getString(ARG_MARKET_URL))
                selectedIntent.data = Uri.parse(AboutDataManager.urlPlayStore)
                selectedIntent.action = Intent.ACTION_VIEW
            }

            R.id.tvCardAboutEmail -> {
                // TODO: More refactoring here to allow a better dynamic output
                selectedIntent = AboutDataManager.intentEmail
            }

            R.id.tvCardAboutYouTube -> {
                selectedIntent.data = Uri.parse(AboutDataManager.urlYouTube)
                selectedIntent.action = Intent.ACTION_VIEW
            }

            R.id.tvCardGitHubLink -> {
                Log.d(TAG, "URL: ${AboutDataManager.urlGitHub}")
                selectedIntent.data = Uri.parse(AboutDataManager.urlGitHub)
                selectedIntent.action = Intent.ACTION_VIEW
            }

            R.id.tvCardAboutWebsite -> {
//                selectedIntent.data = Uri.parse(arguments?.getString(ARG_COMPANY_URL))
                selectedIntent.data = Uri.parse(AboutDataManager.urlCompany)
                selectedIntent.action = Intent.ACTION_VIEW
            }

            R.id.tvCardAboutPrivacyPolicy -> {
//                val intent = Intent(context, WebActivity::class.java)
                selectedIntent = AboutDataManager.intentPrivacyPolicy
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
                selectedIntent.putExtra(Intent.EXTRA_TEXT, designedByText)
                selectedIntent.type = TEXT_PLAIN
                selectedIntent = Intent.createChooser(selectedIntent, getString(R.string.share_with))
            }
        }
        startActivity(selectedIntent)
        AboutDataManager.sendEvent(TAG, AboutDataManager.DESTINATION, view.tag.toString())
    }
}
