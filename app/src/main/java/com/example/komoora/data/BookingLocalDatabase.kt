package com.example.komoora.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.komoora.data.dao.LocalBookingDao
import com.example.komoora.data.entity.LocalBookingEntity

@Database(entities = [LocalBookingEntity::class], version = 1, exportSchema = false)
abstract class BookingLocalDatabase : RoomDatabase() {
    abstract fun bookingDao(): LocalBookingDao

    companion object {
        @Volatile
        private var instance: BookingLocalDatabase? = null

        fun getInstance(context: Context): BookingLocalDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BookingLocalDatabase::class.java,
                    "komoora_bookings_local.db"
                ).build().also { instance = it }
            }
    }
}
