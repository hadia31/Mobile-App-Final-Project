package com.hadia.safeher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment

class PlacesFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_places, c, false)

    private fun dial(n: String) =
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$n")))

    private fun search(q: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(q)))) }
        catch (e: Exception) {
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/" + Uri.encode(q)))) }
            catch (e2: Exception) { requireContext().toast("No maps app found") }
        }
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "Safe Places", true)
        v.findViewById<View>(R.id.btn15).setOnClickListener { dial("15") }
        v.findViewById<View>(R.id.btn1122).setOnClickListener { dial("1122") }
        val list = v.findViewById<LinearLayout>(R.id.list)
        val items = listOf(
            Triple("👮", "Police Station", "police station near me"),
            Triple("🏥", "Hospital", "hospital near me"),
            Triple("💊", "Pharmacy", "pharmacy near me"),
            Triple("🏨", "Safe Shelter / Hotel", "hotel near me")
        )
        items.forEach { (icon, title, q) ->
            rowView(layoutInflater, list, icon, title, "Open nearest on map", "Navigate", { search(q) })
        }
    }
}
