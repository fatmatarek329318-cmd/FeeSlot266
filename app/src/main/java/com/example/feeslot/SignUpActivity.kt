package com.example.feeslot

import android.content.Intent
import android.database.sqlite.SQLiteConstraintException
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.example.feeslot.data.AppDb
import com.example.feeslot.data.User
import com.example.feeslot.databinding.ActivitySignupBinding

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.btnBack.setOnClickListener { finish() }
        b.tvLogin.setOnClickListener { finish() }

        b.btnCreate.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val uniId = b.etUniId.text.toString().trim()
            val email = b.etEmail.text.toString().trim().lowercase()
            val pw = b.etPassword.text.toString()
            val confirm = b.etConfirm.text.toString()
            when {
                name.isEmpty() || uniId.isEmpty() || email.isEmpty() || pw.isEmpty() -> toast(R.string.err_fill)
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> toast(R.string.err_email)
                pw.length < 8 -> toast(R.string.err_pw_len)
                pw != confirm -> toast(R.string.err_pw_match)
                else -> try {
                    val users = AppDb.get(this).users()
                    val role = if (email in Util.STAFF_EMAILS) "staff" else "student"
                    users.insert(User(fullName = name, universityId = uniId, email = email, passwordHash = Util.hash(pw), role = role))
                    // go straight into the app, no extra login
                    Session.save(this, users.byEmail(email)!!)
                    val target = if (role == "staff") StaffActivity::class.java else MainActivity::class.java
                    startActivity(Intent(this, target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                } catch (e: SQLiteConstraintException) {
                    toast(R.string.err_email_taken)
                }
            }
        }
    }
}
