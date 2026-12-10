package com.example.feeslot

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.feeslot.data.AppDb
import com.example.feeslot.data.AppNotification
import com.example.feeslot.data.User
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun Context.toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()
fun Context.toast(m: Int) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()

object Session {
    private fun p(c: Context) = c.getSharedPreferences("feeslot", Context.MODE_PRIVATE)
    fun save(c: Context, u: User) = p(c).edit().putInt("uid", u.id).putString("role", u.role).apply()
    fun id(c: Context): Int = p(c).getInt("uid", 0)
    fun role(c: Context): String = p(c).getString("role", "student") ?: "student"
    fun clear(c: Context) = p(c).edit().clear().apply()
    fun user(c: Context): User? = if (id(c) == 0) null else AppDb.get(c).users().byId(id(c))
}

object Util {
    // Anyone who signs up with one of these emails becomes fee-office staff. Edit this list.
    val STAFF_EMAILS = setOf("fees@university.edu")

    // Seats per time slot (staff can change it from the Staff Dashboard)
    fun capacity(c: Context): Int = c.getSharedPreferences("settings", Context.MODE_PRIVATE).getInt("capacity", 10)
    fun setCapacity(c: Context, n: Int) = c.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putInt("capacity", n).apply()

    // Time slots are stored in English ("9:00 AM") and shown in the current language.
    val TIMES = listOf("9:00 AM", "10:00 AM", "11:00 AM", "2:00 PM", "3:00 PM", "4:00 PM")

    data class Day(val name: String, val short: String, val date: String, val label: String)

    fun hash(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    // ---------- language ----------
    fun isArabic(c: Context): Boolean = c.resources.configuration.locales[0].language == "ar"

    fun toggleLanguage(c: Context) {
        val tag = if (isArabic(c)) "en" else "ar"
        c.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putString("lang", tag).apply()
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    /** Context in the chosen language (used by the reminder receiver, which has no activity). */
    fun localized(c: Context): Context {
        val tag = c.getSharedPreferences("settings", Context.MODE_PRIVATE).getString("lang", null) ?: return c
        val cfg = Configuration(c.resources.configuration)
        cfg.setLocale(Locale.forLanguageTag(tag))
        return c.createConfigurationContext(cfg)
    }

    /** Current language, but always Latin digits (so booking numbers, times and IDs look the same everywhere). */
    private fun loc(c: Context): Locale =
        Locale.Builder().setLocale(c.resources.configuration.locales[0]).setUnicodeLocaleKeyword("nu", "latn").build()

    // ---------- dates ----------
    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())

    /** Next date of Saturday, Sunday, Monday, Tuesday (today counts if it matches). */
    fun upcomingDays(c: Context): List<Day> {
        val l = loc(c)
        val targets = listOf(Calendar.SATURDAY, Calendar.SUNDAY, Calendar.MONDAY, Calendar.TUESDAY)
        val now = Calendar.getInstance()
        val full = SimpleDateFormat("EEEE", l)
        val short = SimpleDateFormat("EEE", l)
        val iso = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val lbl = SimpleDateFormat("d MMM", l)
        return targets.map { t ->
            val cal = now.clone() as Calendar
            cal.add(Calendar.DAY_OF_YEAR, (t - now.get(Calendar.DAY_OF_WEEK) + 7) % 7)
            val d = cal.time
            Day(full.format(d), short.format(d), iso.format(d), lbl.format(d))
        }
    }

    private fun parse(date: String): Date = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(date)!!

    /** "2026-12-12" -> ("Sat", "12 Dec") in the current language */
    fun parts(c: Context, date: String): Pair<String, String> =
        SimpleDateFormat("EEE", loc(c)).format(parse(date)) to SimpleDateFormat("d MMM", loc(c)).format(parse(date))

    fun dayName(c: Context, date: String): String = SimpleDateFormat("EEEE", loc(c)).format(parse(date))

    fun dayLabel(c: Context, date: String): String = "${dayName(c, date)}, ${parts(c, date).second}"

    fun timeLabel(c: Context, t: String): String {
        val d = SimpleDateFormat("h:mm a", Locale.ENGLISH).parse(t) ?: return t
        return SimpleDateFormat("h:mm a", loc(c)).format(d)
    }

    fun whenLabel(c: Context, millis: Long): String = SimpleDateFormat("d MMM, h:mm a", loc(c)).format(Date(millis))

    fun daysUntil(date: String): Int {
        val f = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        return Math.round((f.parse(date)!!.time - f.parse(today())!!.time) / 86400000.0).toInt()
    }

    // ---------- notifications ----------
    fun addNotification(c: Context, uid: Int, type: String, bookingNo: String, dateStr: String = "", timeStr: String = "") {
        AppDb.get(c).notifications().insert(
            AppNotification(userId = uid, type = type, bookingNo = bookingNo, dateStr = dateStr, timeStr = timeStr, createdAt = System.currentTimeMillis())
        )
    }

    /** Title and message of a stored notification, in the language of [c]. */
    fun notifTexts(c: Context, type: String, no: String, date: String, time: String): Pair<String, String> = when (type) {
        "confirmed" -> c.getString(R.string.n_confirmed_t) to c.getString(R.string.n_confirmed_m, no)
        "reminder" -> c.getString(R.string.n_reminder_t) to c.getString(R.string.n_reminder_m, dayName(c, date), timeLabel(c, time))
        "cancelled" -> c.getString(R.string.n_cancelled_t) to c.getString(R.string.n_cancelled_m, no)
        "cancelled_staff" -> c.getString(R.string.n_cancelled_t) to c.getString(R.string.n_cancelled_staff_m, no)
        "completed" -> c.getString(R.string.n_completed_t) to c.getString(R.string.n_completed_m)
        else -> c.getString(R.string.n_noshow_t) to c.getString(R.string.n_noshow_m, no)
    }

    // ---------- UI helpers ----------
    fun styleStatus(tv: TextView, label: String) {
        val (bg, fg) = when (label) {
            "Confirmed" -> "#DFF3E6" to "#1E8E4F"
            "Completed" -> "#E6EEFA" to "#0B4FB3"
            "Cancelled", "No-show" -> "#FBE4E2" to "#B3261E"
            else -> "#FFF0D9" to "#9A5200" // Pending
        }
        tv.setText(
            when (label) {
                "Confirmed" -> R.string.st_confirmed
                "Completed" -> R.string.st_completed
                "Cancelled" -> R.string.st_cancelled
                "No-show" -> R.string.st_noshow
                else -> R.string.st_pending
            }
        )
        tv.setTextColor(Color.parseColor(fg))
        tv.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bg))
    }

    /** Fills a ChipGroup with the days and calls onSelect(index) when one is chosen (also once for the first). */
    fun dayChips(ctx: Context, g: ChipGroup, days: List<Day>, onSelect: (Int) -> Unit) {
        val ids = days.map { d ->
            val chip = LayoutInflater.from(ctx).inflate(R.layout.chip_day, g, false) as Chip
            chip.id = View.generateViewId()
            chip.text = "${d.short}, ${d.label}"
            g.addView(chip)
            chip.id
        }
        g.setOnCheckedStateChangeListener { _, checked ->
            val i = ids.indexOf(checked.firstOrNull())
            if (i >= 0) onSelect(i)
        }
        g.check(ids[0])
    }

    fun qr(text: String, size: Int = 600): Bitmap {
        val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) for (y in 0 until size) bmp.setPixel(x, y, if (m.get(x, y)) Color.BLACK else Color.WHITE)
        return bmp
    }
}
