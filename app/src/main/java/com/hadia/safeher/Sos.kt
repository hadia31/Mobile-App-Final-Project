package com.hadia.safeher

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

object Sos {
    fun trigger(ctx: Context, type: String, done: (String) -> Unit) {
        val c = ctx.applicationContext
        LocHelper.fetch(c) { lat, lng, live ->
            val contacts = Store.contacts(c)
            val msg = "🚨 SOS from ${Store.name(c)}! I need help. My location: ${LocHelper.link(lat, lng)}"
            var status: String
            if (contacts.isEmpty()) {
                status = "No trusted contacts saved — add contacts first"
            } else {
                val canSms = ContextCompat.checkSelfPermission(c, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
                status = if (canSms) {
                    try {
                        val sm: SmsManager = if (Build.VERSION.SDK_INT >= 31) c.getSystemService(SmsManager::class.java)
                        else SmsManager.getDefault()
                        contacts.forEach { sm.sendMultipartTextMessage(it.phone, null, sm.divideMessage(msg), null, null) }
                        "Alert sent to ${contacts.size} contact(s)" + if (live) "" else " (approx. location)"
                    } catch (e: Exception) { openSmsApp(c, contacts, msg) }
                } else openSmsApp(c, contacts, msg)
            }
            Store.addHistory(c, type, status, lat, lng)
            done(status)
        }
    }

    fun openSmsApp(c: Context, contacts: List<Contact>, msg: String): String {
        return try {
            val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + contacts.joinToString(";") { it.phone }))
            i.putExtra("sms_body", msg)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            c.startActivity(i)
            "SMS app opened — press send"
        } catch (e: Exception) { "Could not open SMS app" }
    }
}
