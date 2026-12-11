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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.digital_tectonics.eveminingtimer.constant.GITHUB_URL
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
        // Apps are drawn behind the system bars from Android 15
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        var destinationUrl = webpageUrl
        var destinationLabel = PRIVACY_POLICY

        Log.d(TAG, "Intent Extras: ${intent.extras}")
        when (intent.getStringExtra(DESTINATION_KEY)) {
            TWITCH -> {
                destinationUrl = twitchUrl
                destinationLabel = TWITCH
            }
            ISSUE -> {
                destinationUrl = githubIssueUrl
                destinationLabel = "GitHub Issue"
            }
            else -> Unit
        }

        AnalyticsUtil.sendEvent(TAG, AnalyticsUtil.DESTINATION, destinationLabel)
        Log.d(TAG, destinationUrl)
        webBrowser = findViewById(R.id.webView)
        webBrowser.loadUrl(destinationUrl) // Loads the Website to the Screen
        webBrowser.setLayerType(View.LAYER_TYPE_SOFTWARE, null) // Hardware accelerated canvas rendering is not supported in Chromium WebView

        webBrowser.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String): Boolean {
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

        const val DESTINATION_KEY = "destination_key"
        const val PRIVACY_POLICY = "Privacy Policy"
        const val YOUTUBE = "YouTube"
        const val TWITCH = "Twitch"
        const val ISSUE = "issue_key"

        private const val webpageUrl = "http://digital-tectonics.com/Eve-Miner-privacy_policy.html"
        private const val twitchUrl = "https://m.twitch.tv/digital_tectonics"
        private const val githubIssueUrl = "$GITHUB_URL/issues"
    }
}
