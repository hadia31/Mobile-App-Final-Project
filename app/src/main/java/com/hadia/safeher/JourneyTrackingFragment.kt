package com.hadia.safeher

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.Locale

class JourneyTrackingFragment : Fragment() {

    private var journeyTimer: CountDownTimer? = null
    private val durationMillis = 15 * 60 * 1000L // 15 Minutes

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_journey_tracking, c, false)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(v: View, s: Bundle?) {
        // Aapki app ka apna header with Back button
        header(v, "Live Journey Tracking", true)

        val webView = v.findViewById<WebView>(R.id.liveMapWebView)
        val tvBadge = v.findViewById<TextView>(R.id.tvLiveBadge)
        val tvTimer = v.findViewById<TextView>(R.id.tvJourneyTimer)
        val btnStart = v.findViewById<View>(R.id.btnStartJourney)
        val btnReached = v.findViewById<View>(R.id.btnReachedSafely)
        val btnSos = v.findViewById<View>(R.id.btnJourneySos)

        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()

        // Aapke LocHelper se real-time GPS location fetch karke map par dikhana
        LocHelper.fetch(requireActivity()) { lat, lng, _ ->
            tvBadge.text = "● Live GPS Active"
            webView.loadUrl("https://google.com")
        }

        btnStart.setOnClickListener {
            btnStart.visibility = View.GONE
            btnReached.visibility = View.VISIBLE
            requireContext().toast("Journey Mode Started! Live tracking active.")

            LocHelper.fetch(requireActivity()) { lat, lng, _ ->
                Store.addHistory(requireContext(), "Journey Started", "15 min safety timer active", lat, lng)
            }

            journeyTimer = object : CountDownTimer(durationMillis, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val minutes = (millisUntilFinished / 1000) / 60
                    val seconds = (millisUntilFinished / 1000) % 60
                    tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                }

                override fun onFinish() {
                    tvTimer.text = "00:00"
                    (activity as? MainActivity)?.triggerAutoSos("Journey Timer Expired!")
                }
            }.start()
        }

        btnReached.setOnClickListener {
            journeyTimer?.cancel()
            tvTimer.text = "15:00"
            btnReached.visibility = View.GONE
            btnStart.visibility = View.VISIBLE
            requireContext().toast("Alhamdulillah! Safe arrival confirmed.")

            LocHelper.fetch(requireActivity()) { lat, lng, _ ->
                Store.addHistory(requireContext(), "Reached Safely", "Journey completed safely", lat, lng)
            }
        }

        btnSos.setOnClickListener {
            (activity as? MainActivity)?.triggerAutoSos("Journey Instant SOS!")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        journeyTimer?.cancel()
    }
}
