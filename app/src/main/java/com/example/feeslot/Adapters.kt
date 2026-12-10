package com.example.feeslot

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.feeslot.data.AppNotification
import com.example.feeslot.data.Booking
import com.example.feeslot.databinding.ItemBookingBinding
import com.example.feeslot.databinding.ItemNotificationBinding
import com.example.feeslot.databinding.ItemSlotBinding
import com.example.feeslot.databinding.ItemStaffBinding

data class Slot(val time: String, val left: Int)

class SlotAdapter(private val onBook: (Slot) -> Unit) : RecyclerView.Adapter<SlotAdapter.VH>() {
    private var items = listOf<Slot>()
    fun submit(l: List<Slot>) { items = l; notifyDataSetChanged() }
    class VH(val b: ItemSlotBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemSlotBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(h: VH, i: Int) {
        val s = items[i]
        val ctx = h.b.root.context
        h.b.tvTime.text = Util.timeLabel(ctx, s.time)
        if (s.left > 0) {
            h.b.tvSeats.text = ctx.getString(R.string.seats_left, s.left.toString())
            h.b.tvSeats.setTextColor(Color.parseColor("#1E8E4F"))
        } else {
            h.b.tvSeats.text = ctx.getString(R.string.full)
            h.b.tvSeats.setTextColor(Color.parseColor("#B3261E"))
        }
        h.b.btnBook.isEnabled = s.left > 0
        h.b.btnBook.setOnClickListener { onBook(s) }
    }
}

class BookingAdapter(private val onClick: (Booking) -> Unit) : RecyclerView.Adapter<BookingAdapter.VH>() {
    private var items = listOf<Booking>()
    fun submit(l: List<Booking>) { items = l; notifyDataSetChanged() }
    class VH(val b: ItemBookingBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemBookingBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(h: VH, i: Int) {
        val x = items[i]
        val ctx = h.b.root.context
        val p = Util.parts(ctx, x.dateStr)
        h.b.tvDay.text = p.first
        h.b.tvDateLbl.text = p.second
        h.b.tvTime.text = Util.timeLabel(ctx, x.timeStr)
        h.b.tvNo.text = ctx.getString(R.string.booking_no, x.bookingNo)
        Util.styleStatus(h.b.tvStatus, x.status)
        h.b.root.setOnClickListener { onClick(x) }
    }
}

class NotificationAdapter : RecyclerView.Adapter<NotificationAdapter.VH>() {
    private var items = listOf<AppNotification>()
    fun submit(l: List<AppNotification>) { items = l; notifyDataSetChanged() }
    class VH(val b: ItemNotificationBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemNotificationBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(h: VH, i: Int) {
        val n = items[i]
        val ctx = h.b.root.context
        val texts = Util.notifTexts(ctx, n.type, n.bookingNo, n.dateStr, n.timeStr)
        h.b.tvTitle.text = texts.first
        h.b.tvMsg.text = texts.second
        h.b.tvWhen.text = Util.whenLabel(ctx, n.createdAt)
    }
}

class StaffAdapter(private val onClick: (Booking) -> Unit) : RecyclerView.Adapter<StaffAdapter.VH>() {
    private var items = listOf<Booking>()
    fun submit(l: List<Booking>) { items = l; notifyDataSetChanged() }
    class VH(val b: ItemStaffBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemStaffBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(h: VH, i: Int) {
        val x = items[i]
        h.b.tvName.text = x.studentName
        h.b.tvId.text = "${x.universityId} • ${x.bookingNo}"
        h.b.tvTime.text = Util.timeLabel(h.b.root.context, x.timeStr)
        Util.styleStatus(h.b.tvStatus, if (x.status == "Confirmed") "Pending" else x.status)
        h.b.root.setOnClickListener { onClick(x) }
    }
}
