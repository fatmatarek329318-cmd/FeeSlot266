package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val current = Session.user(this)
        if (current != null) { route(current.role); return }

        val b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnLogin.setOnClickListener {
            val email = b.etEmail.text.toString().trim().lowercase()
            val pw = b.etPassword.text.toString()
            val u = AppDb.get(this).users().byEmail(email)
            if (u == null || u.passwordHash != Util.hash(pw)) {
                toast(R.string.err_login)
            } else {
                Session.save(this, u)
                route(u.role)
            }
        }
        b.tvLang.setOnClickListener { Util.toggleLanguage(this) }
        b.tvForgot.setOnClickListener { startActivity(Intent(this, ForgotPasswordActivity::class.java)) }
        b.tvSignUp.setOnClickListener { startActivity(Intent(this, SignUpActivity::class.java)) }
    }

    private fun route(role: String) {
        val target = if (role == "staff") StaffActivity::class.java else MainActivity::class.java
        startActivity(Intent(this, target))
        finish()
    }
}
