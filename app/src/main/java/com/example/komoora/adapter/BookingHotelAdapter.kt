package com.example.komoora.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.komoora.R
import com.example.komoora.data.model.TempatTerdekatModel
import com.example.komoora.databinding.ItemBookingHotelBinding

class BookingHotelAdapter(
    private val onBook: (TempatTerdekatModel) -> Unit
) : RecyclerView.Adapter<BookingHotelAdapter.HotelViewHolder>() {

    private val hotels = mutableListOf<TempatTerdekatModel>()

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
            val context = root.context
            val imageId = hotel.imageName?.let {
                context.resources.getIdentifier(it, "drawable", context.packageName)
            } ?: 0
            if (imageId != 0) {
                imgHotel.setImageResource(imageId)
                imgHotel.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
            } else {
                imgHotel.setImageResource(R.drawable.ic_booking)
                imgHotel.scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
            }
            btnChooseHotel.setOnClickListener { onBook(hotel) }
            root.setOnClickListener { onBook(hotel) }
        }
    }

    override fun getItemCount(): Int = hotels.size

    fun submitHotels(data: List<TempatTerdekatModel>) {
        hotels.clear()
        hotels.addAll(data)
        notifyDataSetChanged()
    }
}
