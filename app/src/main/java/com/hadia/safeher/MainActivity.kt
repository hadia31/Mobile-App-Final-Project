package com.hadia.safeher

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    lateinit var nav: BottomNavigationView

    private lateinit var shakeDetector: ShakeSosDetector
    private lateinit var voiceListener: VoiceSosListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        nav = findViewById(R.id.bottomNav)
        nav.setOnItemSelectedListener { item ->
            val f: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_map -> RouteFragment()
                R.id.nav_sos -> SosFragment()
                R.id.nav_contacts -> ContactsFragment()
                else -> ProfileFragment()
            }
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            supportFragmentManager.beginTransaction().replace(R.id.container, f).commit()
            true
        }
        if (savedInstanceState == null) nav.selectedItemId = R.id.nav_home
        askPermissions()

        shakeDetector = ShakeSosDetector(this) {
            triggerAutoSos("Shake SOS Detected!")
        }
        voiceListener = VoiceSosListener(this) {
            triggerAutoSos("Voice SOS ('Help/Bachao') Detected!")
        }
    }

    fun triggerAutoSos(reason: String) {
        runOnUiThread {
            Toast.makeText(this, "🚨 $reason", Toast.LENGTH_LONG).show()
            nav.selectedItemId = R.id.nav_sos
        }
    }

    override fun onResume() {
        super.onResume()
        shakeDetector.startListening()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            voiceListener.startListening()
        }
    }

    override fun onPause() {
        super.onPause()
        shakeDetector.stopListening()
        voiceListener.stopListening()
    }

    fun askPermissions() {
        val need = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.RECORD_AUDIO
        ).filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (need.isNotEmpty()) ActivityCompat.requestPermissions(this, need.toTypedArray(), 7)
    }

    fun push(f: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.container, f).addToBackStack(null).commit()
    }
}
