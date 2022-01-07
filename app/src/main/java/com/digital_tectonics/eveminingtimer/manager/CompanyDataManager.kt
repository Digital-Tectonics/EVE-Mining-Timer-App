/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.digital_tectonics.eveminingtimer.R

/**
 * CompanyDataManager
 *
 * @author Daniel Randall on 8/10/2019
 */
@Deprecated("Will look to reuse for EVE Corps")
class CompanyDataManager {
    companion object {
        val TAG: String = CompanyDataManager::class.java.simpleName

        /**
         * Attempts to have the user email the company
         * TODO: Add Analytics to this
         */
        fun emailCompany(context: Context?) {
            val intent = emailCompanyIntent(context)

            try {
                context?.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, context?.getString(R.string.about_email_app_not_found), Toast.LENGTH_SHORT)
                        .show()
            }
        }

        /**
         * Sets up the intent for an email to be sent to the company
         */
        fun emailCompanyIntent(context: Context?): Intent {
            val intent = Intent(Intent.ACTION_SENDTO,
                    Uri.parse("mailto:" + context?.getString(R.string.company_email)))
            intent.putExtra(Intent.EXTRA_SUBJECT, context?.getString(R.string.about_email_intent))

            return intent
        }
    }
}
