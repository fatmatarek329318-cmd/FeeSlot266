package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.feeslot.data.AppDb
import com.example.feeslot.data.Booking
import com.example.feeslot.databinding.ActivityBookBinding

class BookActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val user = Session.user(this)
        if (user == null) { finish(); return }
        val b = ActivityBookBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.btnBack.setOnClickListener { finish() }

        val days = Util.upcomingDays(this)
        b.spDay.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, days.map { "${it.name} (${it.label})" })
        b.spTime.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Util.TIMES.map { Util.timeLabel(this, it) })
        b.spDay.setSelection(days.indexOfFirst { it.date == intent.getStringExtra("date") }.coerceAtLeast(0))
        b.spTime.setSelection(Util.TIMES.indexOf(intent.getStringExtra("time")).coerceAtLeast(0))
        b.etName.setText(user.fullName)
        b.etUniId.setText(user.universityId)

        b.btnBookNow.setOnClickListener {
            val d = days[b.spDay.selectedItemPosition]
            val t = Util.TIMES[b.spTime.selectedItemPosition]
            val db = AppDb.get(this).bookings()
            if (AppDb.get(this).closedDays().isClosed(d.date) > 0) { toast(R.string.err_day_closed); return@setOnClickListener }
            if (db.count(d.date, t) >= Util.capacity(this)) { toast(R.string.err_slot_full); return@setOnClickListener }
            if (db.userHas(user.id, d.date, t) > 0) { toast(R.string.err_already); return@setOnClickListener }

            val no = "FS" + (1000 + db.total() + 1)
            val bk = Booking(userId = user.id, studentName = user.fullName, universityId = user.universityId,
                dateStr = d.date, timeStr = t, bookingNo = no)
            val rowId = db.insert(bk).toInt()
            Reminders.schedule(this, bk.copy(id = rowId))
            Util.addNotification(this, user.id, "confirmed", no, d.date, t)
            startActivity(
                Intent(this, ConfirmationActivity::class.java)
                    .putExtra("date", d.date).putExtra("time", t).putExtra("no", no)
            )
            finish()
        }
    }
}
