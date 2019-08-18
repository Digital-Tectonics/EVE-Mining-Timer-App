package com.digital_tectonics.eveminingtimer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.digital_tectonics.eveminingtimer.manager.CompanyDataManager
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * AboutFragment
 *
 * @author Daniel Randall on 8/8/2019
 */
class AboutFragment : Fragment(), View.OnClickListener {
    companion object {
        val TAG: String = AboutFragment::class.java.simpleName
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_about)
        }
        val view = inflater.inflate(R.layout.fragment_about, container, false)
        val animation = AnimationUtils.loadAnimation(context, R.anim.card_about_show)
        val scrollAbout = view.findViewById<ScrollView>(R.id.scroll_about)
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

        val fab = view.findViewById<FloatingActionButton>(R.id.fabAboutShare)
        fab.setOnClickListener(this)

//        val alphaAnimation = AlphaAnimation(0.0f, 1.0f)
//        alphaAnimation.duration = 300
//        alphaAnimation.startOffset = 600

        val tvAboutVersion = view.findViewById<TextView>(R.id.tvAboutVersion)
        tvAboutVersion.text = context?.let { PrefUtil.getVersionName(it) }
//        tvAboutVersion.startAnimation(alphaAnimation)

        return view
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.tvCardAboutShop -> {
                val intent = Intent()
                intent.data = Uri.parse(AppConstants.APP_URL)
                intent.action = Intent.ACTION_VIEW
                startActivity(intent)
            }

            R.id.tvCardAboutEmail -> {
                CompanyDataManager.emailCompany(context)
            }

            R.id.tvCardAboutWebsite -> {
                val intent = Intent()
                intent.data = Uri.parse(getString(R.string.company_website))
                intent.action = Intent.ACTION_VIEW
                startActivity(intent)
            }

            R.id.tvCardAboutPrivacyPolicy -> {
                val intent = Intent(context, WebActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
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
                val intent = Intent()
                intent.action = Intent.ACTION_SEND
                intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.app_designed_by))
                intent.type = "text/plain"
                startActivity(Intent.createChooser(intent, getString(R.string.share_with)))
            }
        }
        AnalyticsUtil.sendAnswersEvent(TAG, "Destination", view.id.toString())
    }
}