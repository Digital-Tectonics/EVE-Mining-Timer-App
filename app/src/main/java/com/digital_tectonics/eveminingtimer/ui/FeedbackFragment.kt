/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.about.utils.createEmailCompanyIntent
import com.digital_tectonics.eveminingtimer.*
import com.digital_tectonics.eveminingtimer.constant.INVALID_ACTIVITY
import com.digital_tectonics.eveminingtimer.manager.CompanyDataManager
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.model.FeedbackOption
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.digital_tectonics.eveminingtimer.ui.adapter.FeedbackAdapter
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import kotlinx.android.synthetic.main.fragment_feedback.*
import java.lang.ref.WeakReference

/**
 * FeedbackFragment
 *
 * @author Daniel Randall on 5/16/2020
 */
class FeedbackFragment : Fragment() {
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var tvThankYou: TextView
    private lateinit var titleFeedbackList: TextView
    private lateinit var feedbackList: RecyclerView
    private lateinit var feedbackAdapter: FeedbackAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_feedback, container, false)
        view.findViewById<Button>(R.id.btnEmailFeedback)
            .setOnClickListener {
                val emailIntent = createEmailCompanyIntent(
                    getString(R.string.company_email),
                    getString(R.string.about_email_intent),
                )
                startActivity(emailIntent)
            }
        view.findViewById<Button>(R.id.btnReportIssueFeedback)
            .setOnClickListener {
                val intent = Intent(context, WebActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.putExtra(WebActivity.DESTINATION_KEY, WebActivity.ISSUE)
                startActivity(intent)
            }
        tvThankYou = view.findViewById(R.id.tvThankYou)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedViewModel = activity?.run {
            ViewModelProvider(this).get(SharedViewModel::class.java)
        } ?: throw Exception(INVALID_ACTIVITY)

        val isFeedbackPollShown = RemoteConfigManager.getBoolean(FirebaseKey.FEEDBACK_POLL_SHOWN)
        Log.d(TAG, "Firebase Feedback: $isFeedbackPollShown")
//        val isFeedbackPollShown = true // FOR TESTING ONLY
        if (isFeedbackPollShown && !sharedViewModel.hasGivenFeedback) {
            // TODO: Populate the poll remotely
            titleFeedbackList = view.findViewById(R.id.tvFeedbackListTitle)
            titleFeedbackList.visibility = View.VISIBLE
            feedbackList = view.findViewById(R.id.rcvFeedbackList)
            initFeedbackAdapter(generateFeedbackOptionList())
            rcvFeedbackList.visibility = View.VISIBLE
            val comingSoonText = view.findViewById<TextView>(R.id.tvUpcoming)
            comingSoonText.visibility = View.GONE
        } else {
            val missingSomethingText = view.findViewById<TextView>(R.id.tvMissingSomething)
            missingSomethingText.visibility = View.GONE
        }
    }

    /**
     * Hide the Feedback Options
     * @param option [String] default empty
     */
    fun hideFeedbackOptions(option: String? = "") {
        if (::titleFeedbackList.isInitialized) {
            if (option != null && !option.isBlank()) {
                titleFeedbackList.text = option
            } else {
                titleFeedbackList.visibility = View.GONE
            }
        }
        feedbackList.visibility = View.GONE
        tvThankYou.visibility = View.VISIBLE
        sharedViewModel.hasGivenFeedback()
    }

    private fun initFeedbackAdapter(list: List<FeedbackOption>) {
        feedbackAdapter = FeedbackAdapter(list, WeakReference(this))
        feedbackList.adapter = feedbackAdapter
    }

    /**
     * This is for testing
     */
    private fun generateFeedbackOptionList(): List<FeedbackOption> {
        val list = ArrayList<FeedbackOption>()
//        list.add(FeedbackOption("Ice Belt Spawn Timer"))

//        list.add(FeedbackOption("Link Ore Type"))
//        list.add(FeedbackOption("Ore Market Data"))
        list.add(FeedbackOption("EVE News"))
        list.add(FeedbackOption("Moon Mining Timer"))
        list.add(FeedbackOption("Add More Ships to Dock"))
        list.add(FeedbackOption("Record Mining Amount for Session"))
        list.add(FeedbackOption("More Languages Support"))
        list.add(FeedbackOption("InApp Corp Advertisements"))
//        list.add(FeedbackOption("Rorqual Mining"))

        return list
    }

    companion object {
        val TAG: String = FeedbackFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_feedback
    }
}
