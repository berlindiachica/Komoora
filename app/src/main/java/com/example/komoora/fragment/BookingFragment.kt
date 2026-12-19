package com.example.komoora.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.komoora.activity.BookingFormActivity
import com.example.komoora.activity.MyBookingsActivity
import com.example.komoora.adapter.BookingHotelAdapter
import com.example.komoora.data.api.RetrofitClient
import com.example.komoora.databinding.FragmentBookingBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class BookingFragment : Fragment() {
    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!
    private lateinit var hotelAdapter: BookingHotelAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        hotelAdapter = BookingHotelAdapter { hotel ->
            startActivity(Intent(requireContext(), BookingFormActivity::class.java).apply {
                putExtra(BookingFormActivity.EXTRA_HOTEL_ID, hotel.id)
                putExtra(BookingFormActivity.EXTRA_HOTEL_NAME, hotel.nama)
                putExtra(BookingFormActivity.EXTRA_HOTEL_ADDRESS, hotel.alamat)
            })
        }
        binding.rvBookingHotels.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = hotelAdapter
            isNestedScrollingEnabled = false
        }
        binding.btnMyBookings.setOnClickListener {
            startActivity(Intent(requireContext(), MyBookingsActivity::class.java))
        }
        binding.btnRetryHotels.setOnClickListener { loadHotels() }
        loadHotels()
    }

    private fun loadHotels() {
        val ui = _binding ?: return
        ui.progressHotels.isVisible = true
        ui.rvBookingHotels.isVisible = false
        ui.tvHotelMessage.isVisible = false
        ui.btnRetryHotels.isVisible = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val results = RetrofitClient.service.getTempatTerdekat(
                    apiKey = RetrofitClient.API_KEY,
                    wisataIdFilter = "eq.1"
                )
                val hotels = results.filter { it.tipe.equals("Hotel", ignoreCase = true) }
                hotelAdapter.submitHotels(hotels)
                _binding?.apply {
                    rvBookingHotels.isVisible = hotels.isNotEmpty()
                    tvHotelMessage.isVisible = hotels.isEmpty()
                    if (hotels.isEmpty()) {
                        tvHotelMessage.text = "Belum ada hotel yang tersedia pada katalog."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _binding?.apply {
                    tvHotelMessage.text = "Gagal memuat hotel. Periksa koneksi internet."
                    tvHotelMessage.isVisible = true
                    btnRetryHotels.isVisible = true
                }
            } finally {
                _binding?.progressHotels?.isVisible = false
            }
        }
    }

    override fun onDestroyView() {
        binding.rvBookingHotels.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
