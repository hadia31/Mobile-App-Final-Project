package com.hadia.safeher

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment

class AssistantFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_assistant, c, false)

    override fun onViewCreated(v: View, s: Bundle?) {
        header(v, "AI Assistant", true)
        val chat = v.findViewById<LinearLayout>(R.id.chat)
        val scroll = v.findViewById<ScrollView>(R.id.chatScroll)
        val et = v.findViewById<EditText>(R.id.etMsg)

        fun bubble(text: String, user: Boolean) {
            val ctx = requireContext()
            val tv = TextView(ctx)
            tv.text = text
            tv.textSize = 15f
            tv.setPadding(ctx.dp(14), ctx.dp(10), ctx.dp(14), ctx.dp(10))
            tv.setTextColor(if (user) 0xFFFFFFFF.toInt() else 0xFF1F1B2E.toInt())
            tv.setBackgroundResource(if (user) R.drawable.bg_bubble_user else R.drawable.bg_bubble_bot)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.gravity = if (user) Gravity.END else Gravity.START
            lp.setMargins(if (user) ctx.dp(60) else 0, ctx.dp(5), if (user) 0 else ctx.dp(60), ctx.dp(5))
            chat.addView(tv, lp)
            scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
        }

        bubble("Hi ${Store.name(requireContext())} 💜 I'm your SafeHer assistant. Ask me things like:\n• someone is following me\n• travelling alone at night\n• taxi / ride safety\n• harassment", false)

        v.findViewById<View>(R.id.btnSend).setOnClickListener {
            val q = et.text.toString().trim()
            if (q.isEmpty()) return@setOnClickListener
            bubble(q, true)
            et.setText("")
            v.postDelayed({ if (isAdded) bubble(reply(q.lowercase()), false) }, 600)
        }
    }

    private fun reply(q: String): String = when {
        q.contains("follow") -> "If someone is following you:\n1. Don't go home — head to a crowded, lit place (shop, petrol pump, mosque).\n2. Call someone and talk loudly, or use Fake Call.\n3. Press SOS so your contacts get your live location.\n4. Call Police 15 if you feel in danger."
        q.contains("night") || q.contains("alone") -> "Travelling alone:\n• Start the Safety Timer before you leave.\n• Share live location with a trusted contact.\n• Stick to main, well-lit roads (check Safe Route).\n• Keep your phone charged and avoid headphones."
        q.contains("taxi") || q.contains("cab") || q.contains("ride") || q.contains("uber") || q.contains("careem") -> "Ride safety:\n• Check the plate & driver photo before getting in.\n• Sit behind the driver and share your trip with a contact.\n• Keep SafeHer SOS ready. If the route looks wrong, ask to stop in a busy place."
        q.contains("harass") || q.contains("tease") || q.contains("stalk") -> "I'm sorry you're facing this. You're not alone.\n• Note time, place and details; save screenshots/photos.\n• Tell a trusted person now.\n• Report to Police (15) — you can also file a complaint with FIA Cyber Crime for online harassment."
        q.contains("sos") || q.contains("help") || q.contains("danger") -> "Open the SOS tab and tap the big red button. You get 5 seconds to cancel; then your trusted contacts receive your live location. In an emergency also dial 15 (Police) or 1122 (Rescue)."
        q.contains("fake") || q.contains("call") -> "Use Home → Fake Call. Set a caller name and delay (5/10/30 sec). When it rings, answer and talk naturally — it's a great way to leave an uncomfortable situation."
        q.contains("hello") || q.contains("hi") || q.contains("salam") -> "Assalam o Alaikum! 😊 How can I help you stay safe today?"
        else -> "I can help with: being followed, travelling alone, rides/taxis, harassment, using SOS and Fake Call. Try asking one of those. In real danger, call 15 or 1122 immediately."
    }
}
