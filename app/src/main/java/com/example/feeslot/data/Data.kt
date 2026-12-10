package com.example.feeslot.data

import android.content.Context
import androidx.room.*

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val universityId: String,
    val email: String,
    val passwordHash: String,
    val role: String = "student" // "student" or "staff"
)

// status: Confirmed | Completed | Cancelled
@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val studentName: String,
    val universityId: String,
    val dateStr: String, // yyyy-MM-dd
    val timeStr: String,
    val bookingNo: String,
    val status: String = "Confirmed"
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val type: String, // confirmed | reminder | cancelled | cancelled_staff | completed | noshow
    val bookingNo: String = "",
    val dateStr: String = "",
    val timeStr: String = "",
    val createdAt: Long
)

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insert(u: User): Long
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1") fun byEmail(email: String): User?
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1") fun byId(id: Int): User?
    @Query("UPDATE users SET passwordHash = :h WHERE email = :email") fun updatePassword(email: String, h: String)
    @Query("UPDATE users SET fullName = :n WHERE id = :id") fun updateName(id: Int, n: String)
}

@Dao
interface BookingDao {
    @Insert fun insert(b: Booking): Long
    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1") fun byId(id: Int): Booking?
    @Query("SELECT COUNT(*) FROM bookings") fun total(): Int
    @Query("SELECT COUNT(*) FROM bookings WHERE dateStr = :d AND timeStr = :t AND status != 'Cancelled'") fun count(d: String, t: String): Int
    @Query("SELECT COUNT(*) FROM bookings WHERE userId = :uid AND dateStr = :d AND timeStr = :t AND status != 'Cancelled'") fun userHas(uid: Int, d: String, t: String): Int
    @Query("SELECT * FROM bookings WHERE userId = :uid ORDER BY dateStr, id") fun forUser(uid: Int): List<Booking>
    @Query("SELECT * FROM bookings WHERE dateStr = :d AND status != 'Cancelled' ORDER BY id") fun forDate(d: String): List<Booking>
    @Query("UPDATE bookings SET status = :s WHERE id = :id") fun setStatus(id: Int, s: String)
}

@Entity(tableName = "closed_days")
data class ClosedDay(@PrimaryKey val dateStr: String)

@Dao
interface ClosedDayDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun insert(d: ClosedDay)
    @Query("DELETE FROM closed_days WHERE dateStr = :d") fun delete(d: String)
    @Query("SELECT COUNT(*) FROM closed_days WHERE dateStr = :d") fun isClosed(d: String): Int
}

@Dao
interface NotificationDao {
    @Insert fun insert(n: AppNotification): Long
    @Query("SELECT * FROM notifications WHERE userId = :uid ORDER BY createdAt DESC") fun forUser(uid: Int): List<AppNotification>
}

@Database(entities = [User::class, Booking::class, AppNotification::class, ClosedDay::class], version = 3, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun users(): UserDao
    abstract fun bookings(): BookingDao
    abstract fun notifications(): NotificationDao
    abstract fun closedDays(): ClosedDayDao

    companion object {
        @Volatile private var instance: AppDb? = null

        fun get(c: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(c.applicationContext, AppDb::class.java, "feeslot.db")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries() // fine for a small student project
                .build()
                .also { instance = it }
        }

    }
}
