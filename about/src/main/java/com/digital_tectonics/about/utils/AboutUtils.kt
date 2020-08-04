/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.utils

import android.content.Intent
import android.net.Uri

/**
 * AboutUtils
 *
 * @author Daniel Randall on 3/7/2020
 */
class AboutUtils {
    companion object {
        private val TAG: String = AboutUtils::class.java.simpleName

        fun emailCompanyIntent(companyEmail: String, emailSubject: String?): Intent {
            val intent = Intent(Intent.ACTION_SENDTO,
                    Uri.parse("mailto:$companyEmail"))
            intent.putExtra(Intent.EXTRA_SUBJECT, emailSubject)

            return intent
        }
    }
}
