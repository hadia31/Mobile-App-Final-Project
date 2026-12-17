package com.hadia.safeher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class TimerFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_timer, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "Safety Timer", true)
        val tvTime = v.findViewById<TextView>(R.id.tvTime)
        val status = v.findViewById<TextView>(R.id.tvStatus)
        val start = v.findViewById<View>(R.id.btnStart)
        val safe = v.findViewById<View>(R.id.btnSafe)
        val app = requireContext().applicationContext

        fun fmt(ms: Long): String {
            val s2 = ms / 1000
            return String.format("%02d:%02d", s2 / 60, s2 % 60)
        }
        fun running(on: Boolean) {
            start.visibility = if (on) View.GONE else View.VISIBLE
            safe.visibility = if (on) View.VISIBLE else View.GONE
        }
        running(TimerState.running)

        TimerState.tickCb = { ms -> if (isAdded) { tvTime.text = fmt(ms); running(true) } }
        TimerState.doneCb = { st ->
            if (isAdded) { tvTime.text = "00:00"; running(false); status.text = "⏰ Time's up! Auto SOS: $st" }
        }

        start.setOnClickListener {
            val min = when (v.findViewById<RadioGroup>(R.id.rgTime).checkedRadioButtonId) {
                R.id.r10 -> 10L; R.id.r30 -> 30L; else -> 1L
            }
            status.text = "Timer running. Tap 'I'm Safe' when you arrive."
            tvTime.text = fmt(min * 60000)
            running(true)
            TimerState.start(app, min * 60000)
        }
        safe.setOnClickListener {
            TimerState.stop()
            running(false)
            tvTime.text = "00:00"
            status.text = "✅ Glad you're safe! Timer cancelled."
            val p = Store.lastLoc(app)
            Store.addHistory(app, "Safety Timer", "Checked in safe", p.first, p.second)
        }
    }

    override fun onDestroyView() {
        TimerState.tickCb = null
        TimerState.doneCb = null
        super.onDestroyView()
    }
}
