package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.ActivityForgotBinding

// Demo flow: there is no mail server, so after checking the email exists
// we go straight to the "new password" screen.
class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityForgotBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.btnBack.setOnClickListener { finish() }
        b.tvBack.setOnClickListener { finish() }
        b.btnSend.setOnClickListener {
            val email = b.etEmail.text.toString().trim().lowercase()
            if (AppDb.get(this).users().byEmail(email) == null) {
                toast(R.string.err_no_account)
            } else {
                startActivity(Intent(this, ResetPasswordActivity::class.java).putExtra("email", email))
            }
        }
    }
}
