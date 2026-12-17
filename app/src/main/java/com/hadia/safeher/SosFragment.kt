package com.hadia.safeher

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class SosFragment : Fragment() {
    private var timer: CountDownTimer? = null

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_sos, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "Emergency SOS", false)
        val big = v.findViewById<TextView>(R.id.btnSosBig)
        val count = v.findViewById<TextView>(R.id.tvCount)
        val cancel = v.findViewById<View>(R.id.btnCancel)
        val status = v.findViewById<TextView>(R.id.tvStatus)

        big.setOnClickListener {
            if (timer != null) return@setOnClickListener
            cancel.visibility = View.VISIBLE
            status.text = ""
            timer = object : CountDownTimer(5000, 1000) {
                override fun onTick(ms: Long) {
                    val sec = ms / 1000 + 1
                    big.text = "$sec"
                    count.text = "Sending alert in ${sec}s…"
                }
                override fun onFinish() {
                    timer = null
                    big.text = "SOS"
                    cancel.visibility = View.GONE
                    count.text = "Getting location & sending…"
                    Sos.trigger(requireContext().applicationContext, "SOS Alert") { st ->
                        if (isAdded) { count.text = ""; status.text = "✅ $st" }
                    }
                }
            }.start()
        }
        cancel.setOnClickListener {
            timer?.cancel(); timer = null
            big.text = "SOS"; count.text = ""
            cancel.visibility = View.GONE
            status.text = "Cancelled — no alert was sent."
        }
    }

    override fun onDestroyView() {
        timer?.cancel(); timer = null
        super.onDestroyView()
    }
}
