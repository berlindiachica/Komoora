package com.example.komoora.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.komoora.data.entity.LocalBookingEntity

@Dao
interface LocalBookingDao {
    @Insert
    suspend fun insert(booking: LocalBookingEntity): Long

    @Query("SELECT * FROM hotel_bookings ORDER BY createdAt DESC, id DESC")
    suspend fun getAll(): List<LocalBookingEntity>

    @Query("UPDATE hotel_bookings SET status = 'Dibatalkan' WHERE id = :id AND status = 'Rencana'")
    suspend fun cancel(id: Long): Int
}
