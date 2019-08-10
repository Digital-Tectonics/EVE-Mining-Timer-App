package com.digital_tectonics.eveminingtimer

import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import androidx.appcompat.app.AppCompatActivity
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent

/**
 * OnboardingActivity
 *
 * @author Daniel Randall on 6/16/18.
 */
class OnboardingActivity : AppCompatActivity() {
    companion object {
        private val TAG: String = OnboardingActivity::class.java.simpleName
        private val ONBOARDING = "onboarding"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        if (!BuildConfig.DEBUG) {
            Answers.getInstance().logCustom(CustomEvent("Opened App")
                    .putCustomAttribute("AppUsage", "Opened"))
        }
        val preferences = PreferenceManager.getDefaultSharedPreferences(baseContext)
        if (preferences.contains(ONBOARDING)) {
            launchMainActivity()
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
    }

    private fun launchMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}