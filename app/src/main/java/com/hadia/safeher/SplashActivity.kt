package com.hadia.safeher

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        Handler(Looper.getMainLooper()).postDelayed({
            val next = when {
                !Store.onboardDone(this) -> OnboardingActivity::class.java
                !Store.loggedIn(this) -> AuthActivity::class.java
                else -> MainActivity::class.java
            }
            startActivity(Intent(this, next))
            finish()
        }, 1800)
    }
}
