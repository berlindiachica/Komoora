package com.example.komoora.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.komoora.data.entity.LocalBookingEntity
import com.example.komoora.databinding.ItemMyBookingBinding

class MyBookingAdapter(
    private val onCancel: (LocalBookingEntity) -> Unit
) : RecyclerView.Adapter<MyBookingAdapter.BookingViewHolder>() {

    private val items = mutableListOf<LocalBookingEntity>()

    class BookingViewHolder(val binding: ItemMyBookingBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemMyBookingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = items[position]
        with(holder.binding) {
            tvMyBookingHotel.text = booking.hotelName
            tvMyBookingDates.text = "${booking.checkIn} s.d. ${booking.checkOut} (${booking.nights} malam)"
            tvMyBookingGuest.text = "${booking.guestName} · ${booking.guestCount} tamu"
            tvMyBookingStatus.text = "Status: ${booking.status} (simulasi)"
            btnCancelBooking.isVisible = booking.status == "Rencana"
            btnCancelBooking.setOnClickListener { onCancel(booking) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submitBookings(bookings: List<LocalBookingEntity>) {
        items.clear()
        items.addAll(bookings)
        notifyDataSetChanged()
    }
}
