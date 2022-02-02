/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.fragment.app.Fragment
import com.digital_tectonics.about.R

/**
 * AboutUtils
 *
 * @author Daniel Randall on 3/7/2020
 */

/**
 * Generates an email Company Intent
 *
 * @param companyEmail [String]
 * @param emailSubject [String] optional
 *
 * @return [Intent]
 */
fun createEmailCompanyIntent(companyEmail: String, emailSubject: String?): Intent {
    return Intent(
        Intent.ACTION_SENDTO,
        Uri.parse("mailto:$companyEmail")
    ).putExtra(Intent.EXTRA_SUBJECT, emailSubject)
}

fun Activity?.launchEmailActivity(companyEmail: String, emailSubject: String?) {
    this ?: return
    try {
        val intent = createEmailCompanyIntent(companyEmail, emailSubject)
        if (intent.resolveActivity(this.packageManager) != null) {
            startActivity(intent)
        }
    } catch (exception: ActivityNotFoundException) {
        Log.e("Email", "No Activity Found", exception)
    }
}

fun Fragment?.launchEmailActivity(companyEmail: String, emailSubject: String?) {
    this ?: return
    try {
        this.startActivity(createEmailCompanyIntent(companyEmail, emailSubject))
    } catch (exception: ActivityNotFoundException) {
        Log.e("Email", "No Activity Found", exception)
    }
}

fun Context?.getVersionName(): String {
    return this?.run {
        return try {
            val manager = this.packageManager
            val info = manager.getPackageInfo(this.packageName, 0)
            val version = info.versionName
            this.getString(R.string.about_version, version)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    } ?: ""
}
