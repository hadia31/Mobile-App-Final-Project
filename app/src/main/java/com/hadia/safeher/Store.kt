package com.hadia.safeher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Contact(val name: String, val phone: String, val relation: String)

object Store {
    private fun sp(c: Context) = c.getSharedPreferences("safeher", Context.MODE_PRIVATE)

    fun onboardDone(c: Context) = sp(c).getBoolean("onb", false)
    fun setOnboardDone(c: Context) = sp(c).edit().putBoolean("onb", true).apply()
    fun loggedIn(c: Context) = sp(c).getBoolean("in", false)
    fun setLoggedIn(c: Context, v: Boolean) = sp(c).edit().putBoolean("in", v).apply()

    fun register(c: Context, name: String, email: String, pass: String) {
        sp(c).edit().putString("name", name).putString("email", email.lowercase())
            .putString("pass", pass).putBoolean("in", true).apply()
    }

    fun login(c: Context, email: String, pass: String): Boolean =
        sp(c).getString("email", null) == email.lowercase() && sp(c).getString("pass", null) == pass

    fun resetPass(c: Context, email: String, pass: String): Boolean {
        if (sp(c).getString("email", null) != email.lowercase()) return false
        sp(c).edit().putString("pass", pass).apply()
        return true
    }

    fun name(c: Context): String = sp(c).getString("name", "User") ?: "User"
    fun email(c: Context): String = sp(c).getString("email", "") ?: ""

    fun contacts(c: Context): MutableList<Contact> {
        val out = mutableListOf<Contact>()
        try {
            val a = JSONArray(sp(c).getString("contacts", "[]"))
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                out.add(Contact(o.getString("n"), o.getString("p"), o.getString("r")))
            }
        } catch (e: Exception) { }
        return out
    }

    fun saveContacts(c: Context, list: List<Contact>) {
        val a = JSONArray()
        list.forEach { a.put(JSONObject().put("n", it.name).put("p", it.phone).put("r", it.relation)) }
        sp(c).edit().putString("contacts", a.toString()).apply()
    }

    fun addHistory(c: Context, type: String, status: String, lat: Double, lng: Double) {
        try {
            val old = JSONArray(sp(c).getString("hist", "[]"))
            val n = JSONArray()
            n.put(JSONObject().put("t", System.currentTimeMillis()).put("type", type)
                .put("s", status).put("lat", lat).put("lng", lng))
            for (i in 0 until minOf(old.length(), 49)) n.put(old.get(i))
            sp(c).edit().putString("hist", n.toString()).apply()
        } catch (e: Exception) { }
    }

    fun history(c: Context): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        try {
            val a = JSONArray(sp(c).getString("hist", "[]"))
            for (i in 0 until a.length()) out.add(a.getJSONObject(i))
        } catch (e: Exception) { }
        return out
    }

    fun clearHistory(c: Context) = sp(c).edit().putString("hist", "[]").apply()

    fun saveLoc(c: Context, lat: Double, lng: Double) =
        sp(c).edit().putString("loc", "$lat,$lng").apply()

    // Default = Kahuta area, used only if GPS has never worked
    fun lastLoc(c: Context): Pair<Double, Double> {
        val s = sp(c).getString("loc", null)?.split(",")
        return try {
            if (s != null && s.size == 2) Pair(s[0].toDouble(), s[1].toDouble()) else Pair(33.5946, 73.3896)
        } catch (e: Exception) { Pair(33.5946, 73.3896) }
    }
}
