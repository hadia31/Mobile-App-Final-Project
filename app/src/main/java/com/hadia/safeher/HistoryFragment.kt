package com.hadia.safeher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_history, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "History", true)
        v.findViewById<View>(R.id.btnClear).setOnClickListener {
            Store.clearHistory(requireContext()); render()
        }
        render()
    }

    private fun render() {
        val v = view ?: return
        val list = v.findViewById<LinearLayout>(R.id.list)
        list.removeAllViews()
        val items = Store.history(requireContext())
        v.findViewById<View>(R.id.tvEmpty).visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        val f = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        items.forEach { o ->
            val type = o.optString("type")
            val icon = when {
                type.contains("SOS") -> "🚨"
                type.contains("Timer") -> "⏱️"
                else -> "📍"
            }
            rowView(layoutInflater, list, icon, type,
                f.format(Date(o.optLong("t"))) + "\n" + o.optString("s"))
        }
    }
}
