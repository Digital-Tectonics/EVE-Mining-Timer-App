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
class CompanyDataManager {
    companion object {
        val TAG: String = CompanyDataManager::class.java.simpleName

        fun emailCompany(context: Context?) {
            val intent = Intent(Intent.ACTION_SENDTO)
            intent.data = Uri.parse("mailto:") // only email apps should handle this
            intent.putExtra(Intent.EXTRA_EMAIL, context?.getString(R.string.company_email))
            intent.putExtra(Intent.EXTRA_SUBJECT, context?.getString(R.string.about_email_intent))
            //intent.putExtra(Intent.EXTRA_TEXT, "Hello,");

            try {
                context!!.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, context?.getString(R.string.about_not_found_email), Toast.LENGTH_SHORT)
                        .show()
            }
        }

        fun emailCompanyIntent(context: Context?) : Intent {
            val intent = Intent(Intent.ACTION_SENDTO)
            intent.data = Uri.parse("mailto:") // only email apps should handle this
            intent.putExtra(Intent.EXTRA_EMAIL, context?.getString(R.string.company_email))
            intent.putExtra(Intent.EXTRA_SUBJECT, context?.getString(R.string.about_email_intent))

            return intent
        }
    }
}