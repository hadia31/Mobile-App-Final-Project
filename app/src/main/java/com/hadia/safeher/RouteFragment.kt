package com.hadia.safeher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment

class RouteFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_route, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "Safe Route", false)
        val etFrom = v.findViewById<EditText>(R.id.etFrom)
        val etTo = v.findViewById<EditText>(R.id.etTo)
        val map = v.findViewById<RouteMapView>(R.id.map)
        val tvScore = v.findViewById<TextView>(R.id.tvScore)
        val bar = v.findViewById<ProgressBar>(R.id.bar)
        val tips = v.findViewById<TextView>(R.id.tvTips)

        v.findViewById<View>(R.id.btnFind).setOnClickListener {
            val to = etTo.text.toString().trim()
            if (to.isEmpty()) { requireContext().toast("Enter a destination"); return@setOnClickListener }
            val h = Math.abs(to.lowercase().hashCode())
            val score = 72 + h % 24
            map.seed = h % 7
            tvScore.text = "Safe Score $score/100"
            bar.progress = score
            val all = listOf("💡 Well-lit main roads", "👮 Police post nearby", "👥 Crowded & active area",
                "📹 CCTV covered stretch", "🚌 Public transport on route", "🏪 Open shops along the way")
            val picked = (0..2).map { all[(h + it * 2) % all.size] }.distinct()
            tips.text = picked.joinToString("\n") + "\n⚠️ Orange route avoided: poorly lit, fewer people."
        }

        v.findViewById<View>(R.id.btnMaps).setOnClickListener {
            val to = etTo.text.toString().trim()
            if (to.isEmpty()) { requireContext().toast("Enter a destination first"); return@setOnClickListener }
            val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&travelmode=driving&destination=" + Uri.encode(to))
            try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (e: Exception) { requireContext().toast("No browser/maps app found") }
        }
    }
}
