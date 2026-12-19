package com.example.komoora.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hotel_bookings")
data class LocalBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hotelId: Long,
    val hotelName: String,
    val hotelAddress: String,
    val guestName: String,
    val guestPhone: String,
    val checkIn: String,
    val checkOut: String,
    val nights: Int,
    val guestCount: Int,
    val status: String = "Rencana",
    val createdAt: Long = System.currentTimeMillis()
)
