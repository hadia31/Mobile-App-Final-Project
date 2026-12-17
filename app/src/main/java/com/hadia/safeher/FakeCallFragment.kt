package com.hadia.safeher

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class FakeCallFragment : Fragment() {
    private val h = Handler(Looper.getMainLooper())

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_fakecall, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "Fake Call", true)
        val info = v.findViewById<TextView>(R.id.tvInfo)
        v.findViewById<View>(R.id.btnStart).setOnClickListener {
            val name = v.findViewById<EditText>(R.id.etName).text.toString().ifBlank { "Mom" }
            val num = v.findViewById<EditText>(R.id.etNum).text.toString()
            val sec = when (v.findViewById<RadioGroup>(R.id.rgDelay).checkedRadioButtonId) {
                R.id.rb10 -> 10; R.id.rb30 -> 30; else -> 5
            }
            val app = requireContext().applicationContext
            info.text = "📲 $name will call in $sec seconds — keep SafeHer open"
            h.removeCallbacksAndMessages(null)
            h.postDelayed({
                val i = Intent(app, FakeCallActivity::class.java)
                i.putExtra("name", name); i.putExtra("num", num)
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                app.startActivity(i)
            }, sec * 1000L)
        }
    }

    override fun onDestroyView() { super.onDestroyView() }
}
