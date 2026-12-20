package com.example.komoora.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.komoora.data.entity.LocalBookingEntity
import com.example.komoora.databinding.ItemMyBookingBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MyBookingAdapter(
    private val onCancel: (LocalBookingEntity) -> Unit
) : RecyclerView.Adapter<MyBookingAdapter.BookingViewHolder>() {

    private val items = mutableListOf<LocalBookingEntity>()
    private val dateFormatter = DateTimeFormatter.ofPattern(
        "dd MMM yyyy",
        Locale("id", "ID")
    )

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
            tvMyBookingAddress.text = booking.hotelAddress.ifBlank {
                "Lokasi belum tersedia"
            }

            val formattedCheckIn = formatDate(booking.checkIn)
            val formattedCheckOut = formatDate(booking.checkOut)
            tvMyBookingDates.text =
                "$formattedCheckIn – $formattedCheckOut · ${booking.nights} malam"

            tvMyBookingGuest.text =
                "${booking.guestName} · ${booking.guestCount} tamu"
            tvMyBookingPhone.text = "Kontak: ${booking.guestPhone}"

            val cancelled = booking.status.equals("Dibatalkan", ignoreCase = true)
            tvMyBookingStatus.text = if (cancelled) "DIBATALKAN" else "RENCANA"
            tvMyBookingStatus.setTextColor(
                ColorStateList.valueOf(
                    if (cancelled) Color.rgb(105, 115, 128)
                    else Color.rgb(27, 111, 168)
                )
            )
            tvMyBookingStatus.backgroundTintList = ColorStateList.valueOf(
                if (cancelled) Color.rgb(241, 243, 245)
                else Color.rgb(234, 243, 252)
            )

            btnCancelBooking.isVisible = !cancelled
            btnCancelBooking.setOnClickListener { onCancel(booking) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submitBookings(bookings: List<LocalBookingEntity>) {
        items.clear()
        items.addAll(bookings)
        notifyDataSetChanged()
    }

    private fun formatDate(value: String): String =
        runCatching { LocalDate.parse(value).format(dateFormatter) }
            .getOrDefault(value)
}
