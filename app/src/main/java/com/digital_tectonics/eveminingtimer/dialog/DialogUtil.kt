/**
 * Created by Daniel Randall on 3/30/2019.
 *
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.dialog

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.google.android.play.core.review.ReviewManager

/**
 * DialogUtil
 *
 * @author Daniel Randall on 3/30/2019
 */
class DialogUtil {
    companion object {
        private val TAG: String = DialogUtil::class.java.simpleName
        const val USER_RATING_PROMPT = "UserRatingPrompt"
        const val USER_RATING_NOT_NOW = "UserRatingNotNow"

        const val WHATS_NEW_PROMPT = "WhatsNewPrompt"

        /**
         * NegativeButton is set to cancel and do nothing
         */
        fun createAlertDialogCustomView(
            context: Context, titleStringId: Int, customView: View,
            positiveButtonStringId: Int, positiveButtonListener: (DialogInterface, Int) -> Unit
        ) {
            val updateDialog = AlertDialog.Builder(context)
                .setTitle(titleStringId)
                .setView(customView)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(positiveButtonStringId, positiveButtonListener)
                .create()
            updateDialog.show()
        }

        /**
         * @param context [Context]
         * @param titleStringId [Int]
         */
        fun createAlertDialogCustomView(
            context: Context, titleStringId: Int, customViewId: Int,
            positiveButtonStringId: Int = 0,
            positiveButtonListener: View.OnClickListener
        ): AlertDialog {
            val customDialogBuilder = AlertDialog.Builder(context)
                .setTitle(titleStringId)
                .setView(customViewId)
                .setNegativeButton(android.R.string.cancel, null)
            if (positiveButtonStringId != 0) {
                customDialogBuilder.setPositiveButton(R.string.okay, null)
            }
            val customDialog = customDialogBuilder.create()
            customDialog.show()
            val positiveButton = customDialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener(positiveButtonListener)

            return customDialog
        }

        /**
         * NegativeButton is set to cancel and do nothing
         */
        fun createAlertDialog3OptionCustomView(
            context: Context, titleStringId: Int, customView: View,
            neutralButtonStringId: Int, neutralButtonListener: (DialogInterface, Int) -> Unit,
            positiveButtonStringId: Int, positiveButtonListener: (DialogInterface, Int) -> Unit
        ) {
            val updateDialog = AlertDialog.Builder(context)
                .setTitle(titleStringId)
                .setView(customView)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(neutralButtonStringId, neutralButtonListener)
                .setPositiveButton(positiveButtonStringId, positiveButtonListener)
                .create()
            updateDialog.show()
        }

        /**
         * Dialog for App Rating
         */
        fun showAppRatingDialog(activity: Activity, inAppReviewManager: ReviewManager) {
            val dialog = Dialog(activity)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setContentView(R.layout.dialog_user_review)
            val mainView = dialog.findViewById<ConstraintLayout>(R.id.dialogPrimaryLayout)
            mainView.setOnClickListener {
                val request = inAppReviewManager.requestReviewFlow()
                request.addOnCompleteListener { request ->
                    if (request.isSuccessful) {
                        val flow = inAppReviewManager.launchReviewFlow(activity, request.result)
                        flow.addOnCompleteListener { _ ->
                            // The flow has finished. The API does not indicate whether the user
                            // reviewed or not, or even whether the review dialog was shown. Thus, no
                            // matter the result, we continue our app flow.
                        }
                    } else {
                        launchGooglePlayStore(activity)
                    }
                }

                PrefUtil.setAppRatedDate(activity, System.currentTimeMillis().toString())
                AnalyticsUtil.sendEvent(USER_RATING_PROMPT, "Clicked", "Rate App")
                dialog.dismiss()
            }

            val notNow = dialog.findViewById<TextView>(R.id.tvNotNow)
            notNow.setOnClickListener { _ ->
                AnalyticsUtil.sendEvent(USER_RATING_NOT_NOW)
                dialog.dismiss()
            }

            dialog.setOnDismissListener { d ->
                AnalyticsUtil.sendEvent(USER_RATING_PROMPT)
            }

            dialog.show()
            PrefUtil.setAppRatingPromptDate(activity, System.currentTimeMillis().toString())
        }

        /**
         * Dialog for What's New
         */
        fun showWhatsNewDialog(context: Context) {
            val data = RemoteConfigManager.getWhatsNewData()
            val dialog = Dialog(context)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setContentView(R.layout.dialog_whats_new)
            val textWhatsNew = dialog.findViewById<TextView>(R.id.tvWhatsNewText)
            var whatsNewTextFormatted = ""
            Log.d(TAG, "Text Size: ${data.second.size}")
            when (data.second.size) {
                0 -> Unit
                1 -> whatsNewTextFormatted = data.second[0]
                else -> {
                    for (element in data.second) {
                        whatsNewTextFormatted += "* $element \n"
                    }
                }
            }

            textWhatsNew.text = whatsNewTextFormatted
            val labelGotIt = dialog.findViewById<TextView>(R.id.labelGotIt)
            labelGotIt.setOnClickListener { _ ->
//                AnalyticsUtil.sendEvent(WHATS_NEW_PROMPT)
                dialog.dismiss()
            }

            dialog.setOnDismissListener { d ->
//                AnalyticsUtil.sendEvent(WHATS_NEW_PROMPT)
            }

            dialog.show()
            AnalyticsUtil.sendEvent(WHATS_NEW_PROMPT)
            PrefUtil.setWhatsNewPromptVersion(context, data.first)
        }

        private fun launchGooglePlayStore(context: Context) {
            val uri = Uri.parse("market://details?id=" + context.packageName)
            val goToMarket = Intent(Intent.ACTION_VIEW, uri)
            // The following intent flags aid in counting with Play market backstack,
            // Pressing the back button, the user will be to taken back to our application.
            goToMarket.addFlags(
                Intent.FLAG_ACTIVITY_NO_HISTORY or
                    Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK
            )
            try {
                context.startActivity(goToMarket)
            } catch (e: ActivityNotFoundException) {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("http://play.google.com/store/apps/details?id=" + context.packageName)
                    )
                )
            }
        }
    }
}
