package com.digital_tectonics.eveminingtimer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.digital_tectonics.eveminingtimer.manager.CompanyDataManager
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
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
//        val animation = AnimationUtils.loadAnimation(this, R.anim.anim_about_card_show)
        val scroll_about = view.findViewById<ScrollView>(R.id.scroll_about)
//        scroll_about.startAnimation(animation)

        val tv_card_about_2_shop = view.findViewById<TextView>(R.id.tvCardAboutShop)
        val tv_card_about_2_email = view.findViewById<TextView>(R.id.tvCardAboutEmail)
        val tv_card_about_2_website = view.findViewById<TextView>(R.id.tvCardAboutWebsite)
        val tv_card_about_source_licenses = view.findViewById<TextView>(R.id.tvCardAboutSourceLicenses)
        tv_card_about_2_shop.setOnClickListener(this)
        tv_card_about_2_email.setOnClickListener(this)
        tv_card_about_2_website.setOnClickListener(this)
        tv_card_about_source_licenses.setOnClickListener(this)

        val fab = view.findViewById<FloatingActionButton>(R.id.fabAboutShare)
        fab.setOnClickListener(this)

//        val alphaAnimation = AlphaAnimation(0.0f, 1.0f)
//        alphaAnimation.duration = 300
//        alphaAnimation.startOffset = 600

        val tvAboutVersion =  view.findViewById<TextView>(R.id.tv_about_version)
//        tvAboutVersion.text = (context?.let { AppUtils.getVersionName(it) })
//        tvAboutVersion.startAnimation(alphaAnimation)

        return view
    }

    override fun onClick(view: View) {
        val intent = Intent()

        when (view.id) {
            R.id.tvCardAboutShop -> {
                intent.data = Uri.parse(AppConstants.APP_URL)
                intent.action = Intent.ACTION_VIEW
                startActivity(intent)
            }

            R.id.tvCardAboutEmail -> {
                CompanyDataManager.emailCompany(context)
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

            R.id.tvCardAboutWebsite -> {
                intent.data = Uri.parse(getString(R.string.company_website))
                intent.action = Intent.ACTION_VIEW
                startActivity(intent)
            }

            R.id.fabAboutShare -> {
                intent.action = Intent.ACTION_SEND
                intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.app_designed_by))
                intent.type = "text/plain"
                startActivity(Intent.createChooser(intent, getString(R.string.share_with)))
            }
        }
        AnalyticsUtil.sendAnswersEvent(TAG, "Destination", view.id.toString())
    }
}