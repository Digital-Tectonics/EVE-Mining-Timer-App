/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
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
    val intent = Intent(Intent.ACTION_SENDTO,
        Uri.parse("mailto:$companyEmail"))
    intent.putExtra(Intent.EXTRA_SUBJECT, emailSubject)

    return intent
}

fun Activity?.launchEmailActivity(companyEmail: String, emailSubject: String?) {
    this ?: return
    val intent = createEmailCompanyIntent(companyEmail, emailSubject)
    if (intent.resolveActivity(this.packageManager) != null) {
        startActivity(intent)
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
