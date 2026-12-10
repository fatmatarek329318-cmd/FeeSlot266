package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.feeslot.databinding.ActivityConfirmationBinding

class ConfirmationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityConfirmationBinding.inflate(layoutInflater)
        setContentView(b.root)
        val date = intent.getStringExtra("date") ?: ""
        val time = intent.getStringExtra("time") ?: ""
        b.tvDay.text = Util.dayLabel(this, date)
        b.tvTime.text = Util.timeLabel(this, time)
        b.tvNo.text = intent.getStringExtra("no")
        b.btnOk.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
            finish()
        }
    }
}
