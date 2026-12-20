package com.example.komoora.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.content.Context
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.core.content.ContextCompat
import com.example.komoora.R
import com.example.komoora.data.model.PlaceApiModel
import com.example.komoora.databinding.ItemBookingHotelBinding

class BookingHotelAdapter(
    private val onBook: (PlaceApiModel) -> Unit
) : RecyclerView.Adapter<BookingHotelAdapter.HotelViewHolder>() {

    private val hotels = mutableListOf<PlaceApiModel>()

    class HotelViewHolder(val binding: ItemBookingHotelBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HotelViewHolder {
        val binding = ItemBookingHotelBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HotelViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HotelViewHolder, position: Int) {
        val hotel = hotels[position]
        with(holder.binding) {
            tvHotelName.text = hotel.nama
            tvHotelAddress.text = hotel.alamat
                ?.takeIf { it.isNotBlank() }
                ?: hotel.lokasiLabel
                ?: "Lokasi belum tersedia"

            tvHotelType.text = "PENGINAPAN"
            tvHotelDescription.text = hotel.deskripsi
                ?.takeIf { it.isNotBlank() }
                ?: "Lihat informasi lokasi dan buat rencana menginap."

            val context = root.context
            val candidates = listOf(
                hotel.imageName,
                when (hotel.slug) {
                    "bintang_flores_hotel" -> "hotelbintang"
                    "lucia_cottages" -> "hotellucia"
                    "casa_kandara" -> "hotelcasa"
                    "sylvia_hotel_premier_kupang" -> "hotelsylvia"
                    else -> ""
                }
            ).filter { it.isNotBlank() }

            var imageId = 0
            for (candidate in candidates) {
                imageId = context.resources.getIdentifier(
                    candidate,
                    "drawable",
                    context.packageName
                )
                if (imageId != 0) break
            }

            if (imageId != 0) {
                imgHotel.setImageResource(imageId)
                imgHotel.scaleType = ImageView.ScaleType.CENTER_CROP
                imgHotel.imageTintList = null
                imgHotel.setPadding(0, 0, 0, 0)
                imgHotel.setBackgroundColor(Color.TRANSPARENT)
            } else {
                imgHotel.setImageResource(R.drawable.ic_hotel)
                imgHotel.scaleType = ImageView.ScaleType.CENTER_INSIDE
                imgHotel.imageTintList =
                    ColorStateList.valueOf(Color.rgb(13, 58, 132))
                imgHotel.setPadding(
                    dp(context, 30), dp(context, 30),
                    dp(context, 30), dp(context, 30)
                )
                imgHotel.setBackgroundColor(Color.rgb(237, 244, 251))
            }

            // Adapter dapat mengubah background saat bind; pasang kembali outline rounded.
            imgHotel.background = ContextCompat.getDrawable(
                context,
                R.drawable.bg_booking_image_rounded
            )
            imgHotel.clipToOutline = true

            btnChooseHotel.setOnClickListener { onBook(hotel) }
            root.setOnClickListener { onBook(hotel) }
        }
    }

    override fun getItemCount(): Int = hotels.size

    fun submitHotels(data: List<PlaceApiModel>) {
        hotels.clear()
        hotels.addAll(data)
        notifyDataSetChanged()
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()
}
