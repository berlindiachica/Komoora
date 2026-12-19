package com.example.komoora.activity

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.komoora.data.BookingLocalDatabase
import com.example.komoora.data.entity.LocalBookingEntity
import com.example.komoora.databinding.ActivityBookingFormBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class BookingFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBookingFormBinding
    private var checkIn: LocalDate? = null
    private var checkOut: LocalDate? = null
    private var hotelId: Long = -1L
    private lateinit var hotelName: String
    private lateinit var hotelAddress: String

    companion object {
        const val EXTRA_HOTEL_ID = "hotel_id"
        const val EXTRA_HOTEL_NAME = "hotel_name"
        const val EXTRA_HOTEL_ADDRESS = "hotel_address"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hotelId = intent.getLongExtra(EXTRA_HOTEL_ID, -1L)
        hotelName = intent.getStringExtra(EXTRA_HOTEL_NAME).orEmpty()
        hotelAddress = intent.getStringExtra(EXTRA_HOTEL_ADDRESS).orEmpty()
        if (hotelId <= 0L || hotelName.isBlank()) {
            Toast.makeText(this, "Data hotel tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.tvBookingHotel.text = hotelName
        binding.tvBookingAddress.text = hotelAddress
        binding.btnBackBooking.setOnClickListener { finish() }
        binding.btnCheckIn.setOnClickListener { selectDate(true) }
        binding.btnCheckOut.setOnClickListener { selectDate(false) }
        binding.btnSaveBooking.setOnClickListener { saveBooking() }
        updateDateSummary()
    }

    private fun selectDate(isCheckIn: Boolean) {
        val today = LocalDate.now()
        val minimumDate = if (isCheckIn) today else (checkIn ?: today).plusDays(1)
        val current = (if (isCheckIn) checkIn else checkOut) ?: minimumDate
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val chosen = LocalDate.of(year, month + 1, day)
                if (isCheckIn) {
                    checkIn = chosen
                    if (checkOut?.isAfter(chosen) != true) checkOut = null
                } else {
                    checkOut = chosen
                }
                updateDateSummary()
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        ).apply {
            datePicker.minDate = minimumDate.atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli()
        }.show()
    }

    private fun updateDateSummary() {
        binding.btnCheckIn.text = checkIn?.toString() ?: "Pilih check-in"
        binding.btnCheckOut.text = checkOut?.toString() ?: "Pilih check-out"
        val from = checkIn
        val to = checkOut
        val valid = from != null && to != null && to.isAfter(from)
        binding.tvNights.isVisible = valid
        if (valid) {
            binding.tvNights.text = "${ChronoUnit.DAYS.between(from, to)} malam"
        }
    }

    private fun saveBooking() {
        val guestName = binding.etGuestName.text?.toString()?.trim().orEmpty()
        val guestPhone = binding.etGuestPhone.text?.toString()?.trim().orEmpty()
        val guestCount = binding.etGuestCount.text?.toString()?.toIntOrNull()
        val from = checkIn
        val to = checkOut

        when {
            guestName.length < 2 -> binding.etGuestName.error = "Isi nama pemesan"
            !guestPhone.matches(Regex("""\+?[0-9]{8,15}""")) ->
                binding.etGuestPhone.error = "Isi nomor HP 8–15 digit"
            guestCount == null || guestCount !in 1..20 ->
                binding.etGuestCount.error = "Jumlah tamu harus 1–20"
            from == null || to == null || !to.isAfter(from) || from.isBefore(LocalDate.now()) ->
                Toast.makeText(this, "Pilih tanggal check-in dan check-out yang valid", Toast.LENGTH_LONG).show()
            else -> {
                val nights = ChronoUnit.DAYS.between(from, to).toInt()
                binding.btnSaveBooking.isEnabled = false
                lifecycleScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            BookingLocalDatabase.getInstance(applicationContext).bookingDao().insert(
                                LocalBookingEntity(
                                    hotelId = hotelId,
                                    hotelName = hotelName,
                                    hotelAddress = hotelAddress,
                                    guestName = guestName,
                                    guestPhone = guestPhone,
                                    checkIn = from.toString(),
                                    checkOut = to.toString(),
                                    nights = nights,
                                    guestCount = guestCount
                                )
                            )
                        }
                        Toast.makeText(
                            this@BookingFormActivity,
                            "Rencana booking tersimpan di perangkat (simulasi)",
                            Toast.LENGTH_LONG
                        ).show()
                        startActivity(Intent(this@BookingFormActivity, MyBookingsActivity::class.java))
                        finish()
                    } catch (e: Exception) {
                        binding.btnSaveBooking.isEnabled = true
                        Toast.makeText(this@BookingFormActivity, "Gagal menyimpan rencana booking", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
