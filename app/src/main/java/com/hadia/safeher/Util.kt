package com.hadia.safeher

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

fun Context.dp(n: Int) = (n * resources.displayMetrics.density).toInt()
fun Context.toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
fun Fragment.push(f: Fragment) = (requireActivity() as MainActivity).push(f)

fun Fragment.header(v: View, title: String, back: Boolean) {
    v.findViewById<TextView>(R.id.hdrTitle).text = title
    val b = v.findViewById<TextView>(R.id.hdrBack)
    if (back) b.setOnClickListener { parentFragmentManager.popBackStack() } else b.visibility = View.GONE
}

fun rowView(
    inf: LayoutInflater, parent: LinearLayout, icon: String, title: String, sub: String,
    b1: String? = null, a1: (() -> Unit)? = null, b2: String? = null, a2: (() -> Unit)? = null
) {
    val r = inf.inflate(R.layout.item_row, parent, false)
    r.findViewById<TextView>(R.id.tvIcon).text = icon
    r.findViewById<TextView>(R.id.tvTitle).text = title
    r.findViewById<TextView>(R.id.tvSub).text = sub
    if (b1 != null) r.findViewById<TextView>(R.id.btn1).apply {
        visibility = View.VISIBLE; text = b1; setOnClickListener { a1?.invoke() }
    }
    if (b2 != null) r.findViewById<TextView>(R.id.btn2).apply {
        visibility = View.VISIBLE; text = b2; setOnClickListener { a2?.invoke() }
    }
    parent.addView(r)
}
