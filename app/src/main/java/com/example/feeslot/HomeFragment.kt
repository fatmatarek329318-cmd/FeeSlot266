package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentHomeBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        val ctx = requireContext()
        val openNotifications = View.OnClickListener { startActivity(Intent(ctx, NotificationsActivity::class.java)) }
        val openBookings = View.OnClickListener { (activity as MainActivity).select(R.id.nav_bookings) }
        b.cardBook.setOnClickListener { startActivity(Intent(ctx, AvailableActivity::class.java)) }
        b.btnBell.setOnClickListener(openNotifications)
        b.cardNotif.setOnClickListener(openNotifications)
        b.cardBookings.setOnClickListener(openBookings)
        b.tvViewAll.setOnClickListener(openBookings)
    }

    override fun onResume() {
        super.onResume()
        val ctx = requireContext()
        val u = Session.user(ctx) ?: return
        b.tvHello.text = getString(R.string.hello_name, u.fullName.substringBefore(' '))
        val today = Util.today()
        val next = AppDb.get(ctx).bookings().forUser(u.id).firstOrNull { it.status == "Confirmed" && it.dateStr >= today }
        if (next == null) {
            b.cardUpcoming.visibility = View.GONE
            b.tvNoUpcoming.visibility = View.VISIBLE
        } else {
            b.cardUpcoming.visibility = View.VISIBLE
            b.tvNoUpcoming.visibility = View.GONE
            val p = Util.parts(ctx, next.dateStr)
            b.tvUpTime.text = Util.timeLabel(ctx, next.timeStr)
            b.tvUpDate.text = "${p.first}, ${p.second}"
            b.tvUpNo.text = getString(R.string.booking_no, next.bookingNo)
            Util.styleStatus(b.tvUpStatus, next.status)
            b.tvUpCountdown.text = when (val n = Util.daysUntil(next.dateStr)) { 0 -> getString(R.string.today); 1 -> getString(R.string.tomorrow); else -> getString(R.string.in_days, n.toString()) }
            b.cardUpcoming.setOnClickListener { startActivity(Intent(ctx, BookingDetailsActivity::class.java).putExtra("id", next.id)) }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
