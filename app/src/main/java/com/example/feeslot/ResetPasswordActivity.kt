package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.ActivityResetBinding

class ResetPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val email = intent.getStringExtra("email") ?: Session.user(this)?.email
        if (email == null) { finish(); return }

        val b = ActivityResetBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.btnBack.setOnClickListener { finish() }
        b.btnReset.setOnClickListener {
            val p = b.etNew.text.toString()
            val c = b.etConfirm.text.toString()
            when {
                p.length < 8 -> toast(R.string.err_pw_len)
                p != c -> toast(R.string.err_pw_match)
                else -> {
                    AppDb.get(this).users().updatePassword(email, Util.hash(p))
                    toast(R.string.pw_updated)
                    if (Session.id(this) != 0) {
                        finish()
                    } else {
                        startActivity(Intent(this, LoginActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                    }
                }
            }
        }
    }
}
