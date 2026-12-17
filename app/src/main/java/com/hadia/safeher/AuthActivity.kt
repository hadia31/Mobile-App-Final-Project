package com.hadia.safeher

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class AuthActivity : AppCompatActivity() {
    private fun t(id: Int) = findViewById<EditText>(id).text.toString().trim()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)
        val login = findViewById<View>(R.id.loginPanel)
        val signup = findViewById<View>(R.id.signupPanel)
        val forgot = findViewById<View>(R.id.forgotPanel)
        fun show(v: View) {
            login.visibility = View.GONE; signup.visibility = View.GONE; forgot.visibility = View.GONE
            v.visibility = View.VISIBLE
        }
        findViewById<View>(R.id.tvToSignup).setOnClickListener { show(signup) }
        findViewById<View>(R.id.tvForgot).setOnClickListener { show(forgot) }
        findViewById<View>(R.id.tvToLogin1).setOnClickListener { show(login) }
        findViewById<View>(R.id.tvToLogin2).setOnClickListener { show(login) }

        findViewById<View>(R.id.btnLogin).setOnClickListener {
            val e = t(R.id.etLEmail); val p = t(R.id.etLPass)
            if (e.isEmpty() || p.isEmpty()) { toast("Enter email and password"); return@setOnClickListener }
            if (Store.login(this, e, p)) goHome() else toast("Wrong email/password (or no account yet — sign up first)")
        }

        findViewById<View>(R.id.btnSignup).setOnClickListener {
            val n = t(R.id.etSName); val e = t(R.id.etSEmail); val p = t(R.id.etSPass); val c = t(R.id.etSConfirm)
            when {
                n.isEmpty() -> toast("Enter your name")
                !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> toast("Enter a valid email")
                p.length < 6 -> toast("Password must be at least 6 characters")
                p != c -> toast("Passwords do not match")
                else -> { Store.register(this, n, e, p); goHome() }
            }
        }

        findViewById<View>(R.id.btnReset).setOnClickListener {
            val e = t(R.id.etFEmail); val p = t(R.id.etFPass)
            when {
                p.length < 6 -> toast("New password must be at least 6 characters")
                Store.resetPass(this, e, p) -> { toast("Password reset. Please login."); show(login) }
                else -> toast("No account found with this email")
            }
        }
    }

    private fun goHome() {
        Store.setLoggedIn(this, true)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
