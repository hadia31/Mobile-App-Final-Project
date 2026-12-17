package com.hadia.safeher

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

class OnboardingActivity : AppCompatActivity() {
    private val slides = listOf(
        Triple("🗺️", "Safe Route", "Find the safest path with a live safety score before you travel."),
        Triple("🚨", "Instant SOS", "One tap alerts your trusted contacts with your live location."),
        Triple("🤖", "AI Assistant", "Get instant safety guidance anytime, right in your pocket.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        val pager = findViewById<ViewPager2>(R.id.pager)
        val dots = findViewById<TextView>(R.id.tvDots)
        val next = findViewById<TextView>(R.id.btnNext)
        pager.adapter = SlideAdapter(slides)

        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                dots.text = slides.indices.joinToString(" ") { if (it == position) "●" else "○" }
                next.text = if (position == slides.size - 1) "Get Started" else "Next"
            }
        })
        next.setOnClickListener {
            if (pager.currentItem < slides.size - 1) pager.currentItem += 1 else finishOnboarding()
        }
        findViewById<View>(R.id.btnSkip).setOnClickListener { finishOnboarding() }
    }

    private fun finishOnboarding() {
        Store.setOnboardDone(this)
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}

class SlideAdapter(private val items: List<Triple<String, String, String>>) :
    RecyclerView.Adapter<SlideAdapter.VH>() {
    class VH(v: View) : RecyclerView.ViewHolder(v)

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_onboarding, p, false))

    override fun onBindViewHolder(h: VH, i: Int) {
        h.itemView.findViewById<TextView>(R.id.obEmoji).text = items[i].first
        h.itemView.findViewById<TextView>(R.id.obTitle).text = items[i].second
        h.itemView.findViewById<TextView>(R.id.obDesc).text = items[i].third
    }

    override fun getItemCount() = items.size
}
