package com.hadia.safeher

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_home, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        val ctx = requireContext()
        val name = Store.name(ctx)
        v.findViewById<TextView>(R.id.tvHello).text = "Hello, $name 👋"
        v.findViewById<TextView>(R.id.tvAvatar).text = name.take(1).uppercase()
        v.findViewById<View>(R.id.btnSosCard).setOnClickListener {
            (requireActivity() as MainActivity).nav.selectedItemId = R.id.nav_sos
        }

        val grid = v.findViewById<LinearLayout>(R.id.grid)
        val tiles = listOf(
            Tile("🗺️", "Safe Route", "Safest path + score") { (requireActivity() as MainActivity).nav.selectedItemId = R.id.nav_map },
            Tile("🏥", "Safe Places", "Police, hospital, helplines") { push(PlacesFragment()) },
            Tile("📞", "Fake Call", "Escape any situation") { push(FakeCallFragment()) },
            Tile("⏱️", "Safety Timer", "Auto SOS if you're late") { push(TimerFragment()) },
            Tile("🤖", "AI Assistant", "Safety advice, 24/7") { push(AssistantFragment()) },
            Tile("🕘", "History", "Past SOS & timers") { push(HistoryFragment()) }
        )
        tiles.chunked(2).forEach { pair ->
            val row = LinearLayout(ctx)
            row.orientation = LinearLayout.HORIZONTAL
            pair.forEach { t ->
                val tv = layoutInflater.inflate(R.layout.item_tile, row, false)
                tv.findViewById<TextView>(R.id.tileEmoji).text = t.emoji
                tv.findViewById<TextView>(R.id.tileTitle).text = t.title
                tv.findViewById<TextView>(R.id.tileSub).text = t.sub
                tv.setOnClickListener { t.action() }
                val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(ctx.dp(6), ctx.dp(6), ctx.dp(6), ctx.dp(6))
                row.addView(tv, lp)
            }
            grid.addView(row)
        }
    }

    override fun onResume() {
        super.onResume()
        val v = view ?: return
        val ctx = requireContext()
        val loc = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val sms = ContextCompat.checkSelfPermission(ctx, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        val n = minOf(Store.contacts(ctx).size, 3)
        val score = 40 + (if (loc) 15 else 0) + (if (sms) 15 else 0) + n * 10
        v.findViewById<CircleScoreView>(R.id.score).score = score
        val tips = mutableListOf<String>()
        if (n < 3) tips.add("add ${3 - n} more trusted contact(s)")
        if (!loc) tips.add("allow location")
        if (!sms) tips.add("allow SMS")
        v.findViewById<TextView>(R.id.tvScoreHint).text =
            if (tips.isEmpty()) "You're fully protected ✅" else "To reach 100: " + tips.joinToString(", ")
    }
}

data class Tile(val emoji: String, val title: String, val sub: String, val action: () -> Unit)
