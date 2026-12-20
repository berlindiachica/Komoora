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
import com.example.komoora.data.PlaceRepository
import com.example.komoora.databinding.FragmentBookingBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class BookingFragment : Fragment() {

    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!
    private lateinit var hotelAdapter: BookingHotelAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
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
                putExtra(
                    BookingFormActivity.EXTRA_HOTEL_ADDRESS,
                    hotel.alamat?.takeIf { it.isNotBlank() }
                        ?: hotel.lokasiLabel?.takeIf { it.isNotBlank() }
                        ?: "Lokasi belum tersedia"
                )
            })
        }

        binding.rvBookingHotels.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = hotelAdapter
            isNestedScrollingEnabled = true
            setHasFixedSize(false)
        }

        binding.btnMyBookings.setOnClickListener {
            startActivity(Intent(requireContext(), MyBookingsActivity::class.java))
        }
        binding.btnRetryHotels.setOnClickListener { loadHotels() }

        loadHotels()
    }

    private fun loadHotels() {
        val currentBinding = _binding ?: return
        currentBinding.progressHotels.isVisible = true
        currentBinding.rvBookingHotels.isVisible = false
        currentBinding.tvHotelMessage.isVisible = false
        currentBinding.btnRetryHotels.isVisible = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hotels = PlaceRepository().getHotels()
                hotelAdapter.submitHotels(hotels)

                _binding?.apply {
                    rvBookingHotels.isVisible = hotels.isNotEmpty()
                    tvHotelMessage.isVisible = hotels.isEmpty()
                    if (hotels.isEmpty()) {
                        tvHotelMessage.text =
                            "Belum ada data hotel aktif pada katalog Komoora."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _binding?.apply {
                    tvHotelMessage.text =
                        "Hotel belum dapat dimuat. Periksa koneksi atau coba kembali."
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
