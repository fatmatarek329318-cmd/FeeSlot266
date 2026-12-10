package com.example.feeslot

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.ActivityBookingDetailsBinding

class BookingDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityBookingDetailsBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.btnBack.setOnClickListener { finish() }

        val dao = AppDb.get(this).bookings()
        val x = dao.byId(intent.getIntExtra("id", 0))
        if (x == null) { finish(); return }

        b.ivQr.setImageBitmap(Util.qr("FEESLOT|${x.bookingNo}|${x.universityId}"))
        b.tvNo.text = x.bookingNo
        b.tvDay.text = Util.dayLabel(this, x.dateStr)
        b.tvTime.text = Util.timeLabel(this, x.timeStr)
        b.tvName.text = "${x.studentName} (${x.universityId})"
        Util.styleStatus(b.tvStatus, x.status)

        val canCancel = x.status == "Confirmed" && x.dateStr >= Util.today()
        b.btnCancel.visibility = if (canCancel) View.VISIBLE else View.GONE
        b.btnCancel.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.cancel_q)
                .setMessage(getString(R.string.cancel_msg, x.bookingNo, Util.dayName(this, x.dateStr), Util.timeLabel(this, x.timeStr)))
                .setPositiveButton(R.string.cancel_confirm) { _, _ ->
                    dao.setStatus(x.id, "Cancelled")
                    Reminders.cancel(this, x.id)
                    Util.addNotification(this, x.userId, "cancelled", x.bookingNo, x.dateStr, x.timeStr)
                    toast(R.string.booking_cancelled)
                    finish()
                }
                .setNegativeButton(R.string.keep, null)
                .show()
        }
    }
}
