/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.content.res.AssetManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil

/**
 * WebActivity
 *
 * @author Daniel Randall on 9/22/18.
 */
class WebActivity : AppCompatActivity() {
    private lateinit var webBrowser: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_web)
        var destinationUrl = webpageUrl
        var destinationLabel = "Privacy Policy"

        Log.d(TAG, "Intent Extras: ${intent.extras}")
        val isDiscord = intent.getBooleanExtra("DISCORD", false)
        if (isDiscord) {
            destinationUrl = discordUrl
            destinationLabel = "Discord"
        }
        val isTwitch = intent.getBooleanExtra("TWITCH", false)
        if (isTwitch) {
            destinationUrl = twitchUrl
            destinationLabel = "Twitch"
        }
        AnalyticsUtil.sendEvent("WebActivity", AnalyticsUtil.DESTINATION, destinationLabel)

        webBrowser = findViewById(R.id.webView)
        webBrowser.loadUrl(destinationUrl) // Loads the Website to the Screen
        webBrowser.setLayerType(View.LAYER_TYPE_SOFTWARE, null) // Hardware accelerated canvas rendering is not supported in Chromium WebView

        webBrowser.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                view?.loadUrl(url)
                return true
            }
        }
//        webBrowser.loadUrl(destinationUrl)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            webBrowser.setRendererPriorityPolicy(
                    WebView.RENDERER_PRIORITY_IMPORTANT,
                    false
            )
        }
    }

    override fun getAssets(): AssetManager {
        return resources.assets
    }

    companion object {
        val TAG: String = WebActivity::class.java.simpleName
        private const val webpageUrl = "http://digital-tectonics.com/Eve-Miner-privacy_policy.html"
        private const val twitchUrl = "https://m.twitch.tv/digital_tectonics"
        private const val discordUrl = "https://discordapp.com/invite/tnvEKnS"
    }
}
