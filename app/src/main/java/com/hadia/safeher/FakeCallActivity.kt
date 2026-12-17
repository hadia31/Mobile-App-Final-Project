package com.hadia.safeher

import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import android.os.SystemClock
import android.os.Vibrator
import android.view.View
import android.view.WindowManager
import android.widget.Chronometer
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FakeCallActivity : AppCompatActivity() {
    private var ring: Ringtone? = null
    private var vib: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_fakecall)
        findViewById<TextView>(R.id.fcName).text = intent.getStringExtra("name") ?: "Mom"
        findViewById<TextView>(R.id.fcNum).text = intent.getStringExtra("num") ?: ""

        try {
            ring = RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
            ring?.play()
        } catch (e: Exception) { }
        try {
            vib = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vib?.vibrate(longArrayOf(0, 700, 700), 0)
        } catch (e: Exception) { }

        val timer = findViewById<Chronometer>(R.id.fcTimer)
        val answer = findViewById<View>(R.id.btnAnswer)
        findViewById<View>(R.id.btnDecline).setOnClickListener { stopRing(); finish() }
        answer.setOnClickListener {
            stopRing()
            findViewById<TextView>(R.id.fcStatus).text = "Call in progress"
            answer.visibility = View.GONE
            timer.visibility = View.VISIBLE
            timer.base = SystemClock.elapsedRealtime()
            timer.start()
        }
    }

    private fun stopRing() {
        try { ring?.stop() } catch (e: Exception) { }
        try { vib?.cancel() } catch (e: Exception) { }
    }

    override fun onDestroy() { stopRing(); super.onDestroy() }
}
