package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.feeslot.data.AppDb
import com.example.feeslot.data.Booking
import com.example.feeslot.data.ClosedDay
import com.example.feeslot.databinding.ActivityStaffBinding

class StaffActivity : AppCompatActivity() {
    private lateinit var b: ActivityStaffBinding
    private lateinit var days: List<Util.Day>
    private var sel = 0
    private val adapter = StaffAdapter { askAction(it) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val u = Session.user(this)
        if (u == null || u.role != "staff") {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        b = ActivityStaffBinding.inflate(layoutInflater)
        setContentView(b.root)
        days = Util.upcomingDays(this)
        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter
        b.btnLogout.setOnClickListener {
            Session.clear(this)
            startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        }
        b.etSearch.doAfterTextChanged { load() }
        b.btnSeats.setOnClickListener { askSeats() }
        b.btnClose.setOnClickListener { toggleClosed() }
        Util.dayChips(this, b.chips, days) { sel = it; load() }
    }

    private fun load() {
        if (!::days.isInitialized) return
        val d = days[sel]
        val all = AppDb.get(this).bookings().forDate(d.date)
        val q = b.etSearch.text.toString().trim().lowercase()
        val list = if (q.isEmpty()) all else all.filter {
            it.studentName.lowercase().contains(q) || it.universityId.lowercase().contains(q) || it.bookingNo.lowercase().contains(q)
        }
        val closed = AppDb.get(this).closedDays().isClosed(d.date) > 0
        b.btnClose.setText(if (closed) R.string.reopen_day else R.string.close_day)
        b.tvSub.text = getString(if (closed) R.string.appts_for_closed else R.string.appts_for, d.name, d.label)
        b.tvTotal.text = all.size.toString()
        b.tvDone.text = all.count { it.status == "Completed" }.toString()
        b.tvPending.text = all.count { it.status == "Confirmed" }.toString()
        adapter.submit(list)
        b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun askAction(x: Booking) {
        if (x.status != "Confirmed") return
        AlertDialog.Builder(this)
            .setTitle("${x.studentName} · ${x.bookingNo}")
            .setItems(arrayOf(getString(R.string.mark_done), getString(R.string.mark_noshow), getString(R.string.cancel_booking))) { _, which ->
                when (which) {
                    0 -> update(x, "Completed", "completed")
                    1 -> update(x, "No-show", "noshow")
                    else -> update(x, "Cancelled", "cancelled_staff")
                }
            }
            .show()
    }

    private fun update(x: Booking, status: String, notifType: String) {
        AppDb.get(this).bookings().setStatus(x.id, status)
        Reminders.cancel(this, x.id)
        Util.addNotification(this, x.userId, notifType, x.bookingNo, x.dateStr, x.timeStr)
        load()
    }

    private fun askSeats() {
        val pad = (24 * resources.displayMetrics.density).toInt()
        val et = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(Util.capacity(this@StaffActivity).toString())
            setPadding(pad, pad / 2, pad, pad / 2)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.seats_title)
            .setView(et)
            .setPositiveButton(R.string.save) { _, _ ->
                val n = et.text.toString().toIntOrNull()
                if (n == null || n < 1 || n > 200) toast(R.string.err_seats)
                else { Util.setCapacity(this, n); toast(getString(R.string.seats_saved, n.toString())) }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun toggleClosed() {
        val dao = AppDb.get(this).closedDays()
        val date = days[sel].date
        if (dao.isClosed(date) > 0) dao.delete(date) else dao.insert(ClosedDay(date))
        load()
    }
}
