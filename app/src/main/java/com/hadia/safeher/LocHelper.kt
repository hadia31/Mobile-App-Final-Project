package com.hadia.safeher

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat

/** Never fails: live GPS -> last known -> saved location -> default. */
object LocHelper {
    fun hasPerm(c: Context) =
        ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun fetch(ctx: Context, cb: (Double, Double, Boolean) -> Unit) {
        val c = ctx.applicationContext
        val h = Handler(Looper.getMainLooper())
        var done = false
        var listener: LocationListener? = null
        val lm = c.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        fun finish(lat: Double, lng: Double, live: Boolean) {
            if (done) return
            done = true
            h.removeCallbacksAndMessages(null)
            try { listener?.let { lm.removeUpdates(it) } } catch (e: Exception) { }
            Store.saveLoc(c, lat, lng)
            cb(lat, lng, live)
        }

        if (!hasPerm(c)) {
            val p = Store.lastLoc(c); finish(p.first, p.second, false); return
        }

        var best: Location? = null
        for (p in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)) {
            try {
                val l = lm.getLastKnownLocation(p)
                if (l != null && (best == null || l.time > best!!.time)) best = l
            } catch (e: Exception) { }
        }
        val known = best
        if (known != null && System.currentTimeMillis() - known.time < 5 * 60 * 1000) {
            finish(known.latitude, known.longitude, true); return
        }

        listener = object : LocationListener {
            override fun onLocationChanged(l: Location) { finish(l.latitude, l.longitude, true) }
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            @Deprecated("old API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }
        for (p in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            try {
                if (lm.isProviderEnabled(p)) lm.requestLocationUpdates(p, 0L, 0f, listener, Looper.getMainLooper())
            } catch (e: Exception) { }
        }
        h.postDelayed({
            val k = known
            if (k != null) finish(k.latitude, k.longitude, true)
            else { val p = Store.lastLoc(c); finish(p.first, p.second, false) }
        }, 7000)
    }

    fun link(lat: Double, lng: Double) = "https://maps.google.com/?q=$lat,$lng"
}
