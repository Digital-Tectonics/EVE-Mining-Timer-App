package com.digital_tectonics.eveminingtimer.dialog

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AlertDialog
import android.view.View
import android.widget.RatingBar
import android.widget.TextView
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import com.digital_tectonics.eveminingtimer.BuildConfig
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil

/**
 * dialogUtil
 *
 * @author Daniel Randall on 3/30/2019
 */
class DialogUtil {
    companion object {
        private val TAG: String = DialogUtil::class.java.simpleName

        /**
         * NegativeButton is set to cancel and do nothing
         */
        fun createAlertDialogCustomView(context: Context, titleStringId: Int, customView: View,
                                        positiveButtonStringId: Int, positiveButtonListener: (DialogInterface, Int) -> Unit) {
            val updateDialog = AlertDialog.Builder(context)
                    .setTitle(titleStringId)
                    .setView(customView)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(positiveButtonStringId, positiveButtonListener)
                    .create()
            updateDialog.show()
        }

        /**
         * NegativeButton is set to cancel and do nothing
         */
        fun createAlertDialog3OptionCustomView(context: Context, titleStringId: Int, customView: View,
                                               neutralButtonStringId: Int, neutralButtonListener: (DialogInterface, Int) -> Unit,
                                               positiveButtonStringId: Int, positiveButtonListener: (DialogInterface, Int) -> Unit) {
            val updateDialog = AlertDialog.Builder(context)
                    .setTitle(titleStringId)
                    .setView(customView)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setNeutralButton(neutralButtonStringId, neutralButtonListener)
                    .setPositiveButton(positiveButtonStringId, positiveButtonListener)
                    .create()
            updateDialog.show()
        }

        fun showAppRatingDialog(context: Context) {
            val dialog = Dialog(context)
            dialog.setContentView(R.layout.dialog_user_review)
            val ratingBar = dialog.findViewById<RatingBar>(R.id.rbRate)
            ratingBar.setOnTouchListener { v, event ->
                launchGooglePlayStore(context)
                PrefUtil.setAppRatedDate(context,  System.currentTimeMillis().toString())
                AnalyticsUtil.sendAnswersEvent("UserRatingPrompt", "Clicked", "Rate App")
                dialog.dismiss()
                false
            }

            val notNow = dialog.findViewById<TextView>(R.id.tvNotNow)
            notNow.setOnClickListener { _ ->
                AnalyticsUtil.sendAnswersEvent("UserRatingPrompt", "Clicked", "Not Now")
                dialog.dismiss()
            }

            dialog.setOnDismissListener { d ->
                AnalyticsUtil.sendAnswersEvent("UserRatingPrompt", "Dialog", "Dismissed")
            }

            dialog.show()
            PrefUtil.setAppRatingPromptDate(context, System.currentTimeMillis().toString())
        }

        private fun launchGooglePlayStore(context: Context) {
            val uri = Uri.parse("market://details?id=" + context.packageName)
            val goToMarket = Intent(Intent.ACTION_VIEW, uri)
            // The following intent flags aid in counting with Play market backstack,
            // Pressing the back button, the user will be to taken back to our application.
            goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or
                    Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            try {
                context.startActivity(goToMarket)
            } catch (e: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/apps/details?id=" + context.packageName)))
            }
        }
    }
}