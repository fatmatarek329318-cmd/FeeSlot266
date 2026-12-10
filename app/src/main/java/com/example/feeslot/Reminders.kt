package com.example.feeslot

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.feeslot.data.AppDb
import com.example.feeslot.data.Booking
import java.text.SimpleDateFormat
import java.util.Locale

/** Schedules a phone notification 24h before the appointment (or 1h before if it is too close). */
object Reminders {
    private fun pending(ctx: Context, id: Int): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, id, Intent(ctx, ReminderReceiver::class.java).putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun schedule(ctx: Context, b: Booking) {
        val appt = SimpleDateFormat("yyyy-MM-dd h:mm a", Locale.ENGLISH).parse("${b.dateStr} ${b.timeStr}")?.time ?: return
        val now = System.currentTimeMillis()
        var at = appt - 24L * 60 * 60 * 1000
        if (at <= now) at = appt - 60L * 60 * 1000
        if (at <= now) return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(ctx, b.id))
    }

    fun cancel(ctx: Context, id: Int) {
        (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending(ctx, id))
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getIntExtra("id", 0)
        val b = AppDb.get(ctx).bookings().byId(id) ?: return
        if (b.status != "Confirmed") return
        Util.addNotification(ctx, b.userId, "reminder", b.bookingNo, b.dateStr, b.timeStr)

        val lc = Util.localized(ctx) // chosen app language
        val msg = Util.notifTexts(lc, "reminder", b.bookingNo, b.dateStr, b.timeStr).second
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel("reminders", lc.getString(R.string.channel_name), NotificationManager.IMPORTANCE_HIGH))
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val open = PendingIntent.getActivity(ctx, id, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, "reminders")
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(lc.getString(R.string.reminder_push_title))
            .setContentText(msg)
            .setStyle(NotificationCompat.BigTextStyle().bigText(msg))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        nm.notify(id, n)
    }
}
