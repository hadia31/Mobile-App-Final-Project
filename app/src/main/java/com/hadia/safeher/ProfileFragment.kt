package com.hadia.safeher

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_profile, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "Profile & Settings", false)
        val ctx = requireContext()
        val name = Store.name(ctx)
        v.findViewById<TextView>(R.id.pAvatar).text = name.take(1).uppercase()
        v.findViewById<TextView>(R.id.pName).text = name
        v.findViewById<TextView>(R.id.pEmail).text = Store.email(ctx)

        v.findViewById<View>(R.id.btnLogout).setOnClickListener {
            Store.setLoggedIn(ctx, false)
            startActivity(Intent(ctx, AuthActivity::class.java))
            requireActivity().finish()
        }
        render()
    }

    override fun onResume() { super.onResume(); render() }

    private fun granted(p: String) =
        ContextCompat.checkSelfPermission(requireContext(), p) == PackageManager.PERMISSION_GRANTED

    private fun render() {
        val v = view ?: return
        val ctx = requireContext()
        val list = v.findViewById<LinearLayout>(R.id.list)
        list.removeAllViews()
        rowView(layoutInflater, list, "🕘", "Emergency History", "View past SOS & timer events", "Open", { push(HistoryFragment()) })
        rowView(layoutInflater, list, "🏥", "Safe Places", "Helplines & nearby help", "Open", { push(PlacesFragment()) })
        val loc = granted(Manifest.permission.ACCESS_FINE_LOCATION)
        val sms = granted(Manifest.permission.SEND_SMS)
        rowView(layoutInflater, list, "📍", "Location permission", if (loc) "Granted ✅" else "Not granted ❌",
            if (loc) null else "Grant", { (requireActivity() as MainActivity).askPermissions() })
        rowView(layoutInflater, list, "💬", "SMS permission", if (sms) "Granted ✅ (SOS sends automatically)" else "Not granted ❌ (SMS app will open instead)",
            if (sms) null else "Grant", { (requireActivity() as MainActivity).askPermissions() })
        rowView(layoutInflater, list, "⚙️", "App settings", "Manage all permissions", "Open", {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName)))
        })
        rowView(layoutInflater, list, "ℹ️", "SafeHer v1.0", "Smart Personal Safety App — Hadia Javed")
    }
}
