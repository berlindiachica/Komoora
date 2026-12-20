package com.example.komoora.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.komoora.adapter.MyBookingAdapter
import com.example.komoora.data.BookingLocalDatabase
import com.example.komoora.data.entity.LocalBookingEntity
import com.example.komoora.databinding.ActivityMyBookingsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyBookingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyBookingsBinding
    private lateinit var adapter: MyBookingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyBookingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackMyBookings.setOnClickListener { finish() }

        adapter = MyBookingAdapter { booking ->
            confirmCancellation(booking)
        }

        binding.rvMyBookings.layoutManager = LinearLayoutManager(this)
        binding.rvMyBookings.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadBookings()
    }

    private fun loadBookings() {
        lifecycleScope.launch {
            try {
                val bookings = withContext(Dispatchers.IO) {
                    BookingLocalDatabase.getInstance(applicationContext)
                        .bookingDao()
                        .getAll()
                }

                adapter.submitBookings(bookings)
                binding.tvMyBookingsCount.text = when (bookings.size) {
                    0 -> "Belum ada rencana yang tersimpan"
                    1 -> "1 rencana tersimpan di perangkat"
                    else -> "${bookings.size} rencana tersimpan di perangkat"
                }
                binding.emptyBookingsState.isVisible = bookings.isEmpty()
                binding.rvMyBookings.isVisible = bookings.isNotEmpty()
            } catch (e: Exception) {
                binding.tvMyBookingsCount.text = "Riwayat rencana belum dapat dimuat"
                binding.emptyBookingsState.isVisible = false
                Toast.makeText(
                    this@MyBookingsActivity,
                    "Gagal membaca riwayat rencana menginap",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun confirmCancellation(booking: LocalBookingEntity) {
        AlertDialog.Builder(this)
            .setTitle("Batalkan rencana?")
            .setMessage(
                "Rencana menginap di ${booking.hotelName} akan ditandai sebagai dibatalkan. " +
                    "Data ini hanya tersimpan di perangkat."
            )
            .setNegativeButton("Kembali", null)
            .setPositiveButton("Ya, batalkan") { _, _ ->
                lifecycleScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            BookingLocalDatabase.getInstance(applicationContext)
                                .bookingDao()
                                .cancel(booking.id)
                        }
                        loadBookings()
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MyBookingsActivity,
                            "Gagal membatalkan rencana",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }
}
