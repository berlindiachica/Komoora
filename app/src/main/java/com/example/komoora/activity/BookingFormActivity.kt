package com.example.komoora.activity

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class BookingFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingFormBinding
    private var checkIn: LocalDate? = null
    private var checkOut: LocalDate? = null
    private var hotelId: Long = -1L
    private lateinit var hotelName: String
    private lateinit var hotelAddress: String

    private val dateFormatter = DateTimeFormatter.ofPattern(
        "EEE, dd MMM yyyy",
        Locale("id", "ID")
    )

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
        binding.btnCheckIn.setOnClickListener { selectDate(isCheckIn = true) }
        binding.btnCheckOut.setOnClickListener { selectDate(isCheckIn = false) }
        binding.btnSaveBooking.setOnClickListener { validateAndConfirm() }
        binding.btnCheckHotelOnline.setOnClickListener { openHotelPricesOnline() }

        updateDateSummary()
    }

    private fun openHotelPricesOnline() {
        val guests = binding.etGuestCount.text?.toString()?.toIntOrNull()?.coerceIn(1, 20) ?: 2
        val checkInText = checkIn?.toString().orEmpty()
        val checkOutText = checkOut?.toString().orEmpty()
        val query = buildString {
            append(hotelName)
            append(" harga kamar booking hotel")
            if (checkInText.isNotBlank() && checkOutText.isNotBlank()) {
                append(" check in ")
                append(checkInText)
                append(" check out ")
                append(checkOutText)
            }
            append(" ")
            append(guests)
            append(" tamu")
        }
        val url = android.net.Uri.parse("https://www.google.com/search")
            .buildUpon()
            .appendQueryParameter("q", query)
            .build()
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url))
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Browser tidak ditemukan. Coba buka browser secara manual.",
                Toast.LENGTH_LONG
            ).show()
        }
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
        binding.btnCheckIn.text = checkIn?.let {
            "Check-in\n${it.format(dateFormatter)}"
        } ?: "Pilih check-in"

        binding.btnCheckOut.text = checkOut?.let {
            "Check-out\n${it.format(dateFormatter)}"
        } ?: "Pilih check-out"

        val from = checkIn
        val to = checkOut
        val valid = from != null && to != null && to.isAfter(from)

        binding.tvNights.isVisible = valid
        if (valid) {
            binding.tvNights.text =
                "Durasi menginap: ${ChronoUnit.DAYS.between(from, to)} malam"
        }
    }

    private fun validateAndConfirm() {
        val guestName = binding.etGuestName.text?.toString()?.trim().orEmpty()
        val phoneInput = binding.etGuestPhone.text?.toString()?.trim().orEmpty()
        val guestPhone = phoneInput.filter { it.isDigit() }
        val guestCount = binding.etGuestCount.text?.toString()?.toIntOrNull()
        val from = checkIn
        val to = checkOut

        binding.etGuestName.error = null
        binding.etGuestPhone.error = null
        binding.etGuestCount.error = null

        when {
            guestName.length < 2 -> {
                binding.etGuestName.error = "Masukkan nama lengkap"
                binding.etGuestName.requestFocus()
            }
            guestPhone.length !in 8..15 -> {
                binding.etGuestPhone.error = "Nomor telepon harus 8–15 digit"
                binding.etGuestPhone.requestFocus()
            }
            guestCount == null || guestCount !in 1..20 -> {
                binding.etGuestCount.error = "Jumlah tamu harus 1–20"
                binding.etGuestCount.requestFocus()
            }
            from == null || to == null || !to.isAfter(from) ||
                from.isBefore(LocalDate.now()) -> {
                Toast.makeText(
                    this,
                    "Pilih tanggal check-in dan check-out yang valid",
                    Toast.LENGTH_LONG
                ).show()
            }
            else -> showSaveConfirmation(
                guestName = guestName,
                guestPhone = guestPhone,
                guestCount = guestCount,
                from = from,
                to = to
            )
        }
    }

    private fun showSaveConfirmation(
        guestName: String,
        guestPhone: String,
        guestCount: Int,
        from: LocalDate,
        to: LocalDate
    ) {
        val nights = ChronoUnit.DAYS.between(from, to).toInt()
        val message = buildString {
            append("Hotel: $hotelName\n")
            append("Check-in: ${from.format(dateFormatter)}\n")
            append("Check-out: ${to.format(dateFormatter)}\n")
            append("Durasi: $nights malam\n")
            append("Pemesan: $guestName\n")
            append("Jumlah tamu: $guestCount\n\n")
            append("Rencana ini hanya disimpan di perangkat. Belum ada reservasi resmi.")
        }

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi rencana")
            .setMessage(message)
            .setNegativeButton("Periksa lagi", null)
            .setPositiveButton("Simpan rencana") { _, _ ->
                saveBooking(
                    guestName = guestName,
                    guestPhone = guestPhone,
                    guestCount = guestCount,
                    from = from,
                    to = to,
                    nights = nights
                )
            }
            .show()
    }

    private fun saveBooking(
        guestName: String,
        guestPhone: String,
        guestCount: Int,
        from: LocalDate,
        to: LocalDate,
        nights: Int
    ) {
        binding.btnSaveBooking.isEnabled = false
        binding.btnSaveBooking.text = "Menyimpan..."

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    BookingLocalDatabase.getInstance(applicationContext)
                        .bookingDao()
                        .insert(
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
                    "Rencana menginap berhasil disimpan",
                    Toast.LENGTH_LONG
                ).show()
                startActivity(
                    Intent(this@BookingFormActivity, MyBookingsActivity::class.java)
                )
                finish()
            } catch (e: Exception) {
                binding.btnSaveBooking.isEnabled = true
                binding.btnSaveBooking.text = "Simpan rencana menginap"
                Toast.makeText(
                    this@BookingFormActivity,
                    "Gagal menyimpan rencana. Silakan coba kembali.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
