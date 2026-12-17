package com.hadia.safeher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

class ContactsFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_contacts, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "Trusted Contacts", false)
        v.findViewById<View>(R.id.btnAdd).setOnClickListener { addDialog() }
        v.findViewById<View>(R.id.btnShareAll).setOnClickListener {
            val all = Store.contacts(requireContext())
            if (all.isEmpty()) requireContext().toast("Add a contact first")
            else shareTo(all.map { it.phone })
        }
        // NAYA BUTTON: Live Tracking & Journey Mode open karne ke liye
        v.findViewById<View>(R.id.btnJourneyMode).setOnClickListener {
            (activity as? MainActivity)?.push(JourneyTrackingFragment())
        }
        render()
    }

    private fun render() {
        val v = view ?: return
        val ctx = requireContext()
        val list = v.findViewById<LinearLayout>(R.id.list)
        list.removeAllViews()
        val contacts = Store.contacts(ctx)
        v.findViewById<View>(R.id.tvEmpty).visibility = if (contacts.isEmpty()) View.VISIBLE else View.GONE
        contacts.forEachIndexed { idx, c ->
            rowView(layoutInflater, list, "👤", c.name, "${c.phone} · ${c.relation}",
                "📍 Share", { shareTo(listOf(c.phone)) },
                "🗑", {
                    val l = Store.contacts(ctx)
                    if (idx < l.size) { l.removeAt(idx); Store.saveContacts(ctx, l) }
                    render()
                })
        }
    }

    private fun addDialog() {
        val dv = layoutInflater.inflate(R.layout.dialog_contact, null)
        AlertDialog.Builder(requireContext())
            .setTitle("Add Trusted Contact")
            .setView(dv)
            .setPositiveButton("Save") { _, _ ->
                val n = dv.findViewById<EditText>(R.id.dName).text.toString().trim()
                val p = dv.findViewById<EditText>(R.id.dPhone).text.toString().trim()
                val r = dv.findViewById<EditText>(R.id.dRel).text.toString().trim().ifBlank { "Contact" }
                val digits = p.filter { it.isDigit() }
                if (n.isEmpty() || digits.length < 10) {
                    requireContext().toast("Enter a name and a valid phone number (10+ digits)")
                } else {
                    val l = Store.contacts(requireContext())
                    l.add(Contact(n, p, r))
                    Store.saveContacts(requireContext(), l)
                    render()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun shareTo(phones: List<String>) {
        val act = requireActivity()
        act.toast("Getting your location…")
        LocHelper.fetch(act) { lat, lng, live ->
            val msg = "📍 My live location (${Store.name(act)}): ${LocHelper.link(lat, lng)}"
            Store.addHistory(act, "Location Shared", "Sent to ${phones.size} contact(s)", lat, lng)
            try {
                val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phones.joinToString(";")))
                i.putExtra("sms_body", msg)
                act.startActivity(i)
            } catch (e: Exception) { act.toast("Could not open SMS app") }
        }
    }
}
