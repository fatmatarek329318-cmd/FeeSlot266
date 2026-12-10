package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.FragmentBookingsBinding

class BookingsFragment : Fragment() {
    private var _b: FragmentBookingsBinding? = null
    private val b get() = _b!!
    private var showCurrent = true
    private val adapter = BookingAdapter {
        startActivity(Intent(requireContext(), BookingDetailsActivity::class.java).putExtra("id", it.id))
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentBookingsBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        b.toggle.addOnButtonCheckedListener { _, id, checked ->
            if (checked) { showCurrent = id == R.id.btnCurrent; load() }
        }
        b.toggle.check(R.id.btnCurrent)
    }

    override fun onResume() { super.onResume(); load() }

    private fun load() {
        val ctx = requireContext()
        val u = Session.user(ctx) ?: return
        val today = Util.today()
        val all = AppDb.get(ctx).bookings().forUser(u.id)
        val list = if (showCurrent) all.filter { it.status == "Confirmed" && it.dateStr >= today }
        else all.filter { !(it.status == "Confirmed" && it.dateStr >= today) }.reversed()
        adapter.submit(list)
        b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
