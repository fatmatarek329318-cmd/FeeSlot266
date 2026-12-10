package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.ActivityAvailableBinding

class AvailableActivity : AppCompatActivity() {
    private lateinit var b: ActivityAvailableBinding
    private lateinit var days: List<Util.Day>
    private var sel = 0
    private val adapter = SlotAdapter { slot ->
        startActivity(
            Intent(this, BookActivity::class.java)
                .putExtra("date", days[sel].date)
                .putExtra("time", slot.time)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityAvailableBinding.inflate(layoutInflater)
        setContentView(b.root)
        days = Util.upcomingDays(this)
        b.btnBack.setOnClickListener { finish() }
        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter
        Util.dayChips(this, b.chips, days) { sel = it; load() }
    }

    override fun onResume() { super.onResume(); load() }

    private fun load() {
        if (!::days.isInitialized) return
        val d = days[sel].date
        val closed = AppDb.get(this).closedDays().isClosed(d) > 0
        b.tvClosed.visibility = if (closed) View.VISIBLE else View.GONE
        if (closed) { adapter.submit(emptyList()); return }
        val db = AppDb.get(this).bookings()
        val cap = Util.capacity(this)
        adapter.submit(Util.TIMES.map { Slot(it, cap - db.count(d, it)) })
    }
}
