package com.example.komoora.activity

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.komoora.adapter.NearbyAdapter
import com.example.komoora.data.DestinationData
import com.example.komoora.data.api.RetrofitClient
import com.example.komoora.databinding.ActivityDetailPageBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailPageBinding
    private val nearbyAdapter = NearbyAdapter()
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val destinationId = intent.getStringExtra("destination_id")
        val destination = DestinationData.findById(destinationId)
            ?: DestinationData.destinations.first()

        binding.imgDetailBackground.setImageResource(destination.imageResId)
        binding.tvDestinationName.text = destination.name
        binding.tvPrice.text = destination.price
        binding.tvLocation.text = destination.location
        binding.tvRating.text = destination.rating
        binding.tvDescription.text = destination.description

        binding.tvBack.setOnClickListener { finish() }
        binding.tvFavorite.setOnClickListener {
            isFavorite = !isFavorite
            binding.tvFavorite.imageTintList = ColorStateList.valueOf(
                if (isFavorite) Color.RED else Color.GRAY
            )
            binding.tvFavorite.contentDescription =
                if (isFavorite) "Hapus dari favorit" else "Tambahkan ke favorit"
        }

        binding.rvNearby.layoutManager = LinearLayoutManager(
            this, LinearLayoutManager.HORIZONTAL, false
        )
        binding.rvNearby.adapter = nearbyAdapter
        loadNearby(destination.name)
    }

    private fun loadNearby(destinationName: String) {
        binding.progressNearby.visibility = View.VISIBLE
        binding.tvNearbyEmpty.visibility = View.GONE
        binding.rvNearby.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val wisataList = RetrofitClient.service.getWisata(RetrofitClient.API_KEY)
                val nameToMatch = normalizeName(destinationName)
                val wisata = wisataList.firstOrNull {
                    normalizeName(it.nama) == nameToMatch
                }

                val nearby = if (wisata != null) {
                    RetrofitClient.service.getTempatTerdekat(
                        apiKey = RetrofitClient.API_KEY,
                        wisataIdFilter = "eq.${wisata.id}"
                    )
                } else {
                    emptyList()
                }

                nearbyAdapter.submitItems(nearby)
                binding.rvNearby.visibility = if (nearby.isEmpty()) View.GONE else View.VISIBLE
                binding.tvNearbyEmpty.text = if (wisata == null) {
                    "Data wisata ini belum tersedia di Supabase."
                } else {
                    "Belum ada rekomendasi untuk destinasi ini."
                }
                binding.tvNearbyEmpty.visibility = if (nearby.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                binding.tvNearbyEmpty.text =
                    "Rekomendasi gagal dimuat. Periksa koneksi internet."
                binding.tvNearbyEmpty.visibility = View.VISIBLE
            } finally {
                binding.progressNearby.visibility = View.GONE
            }
        }
    }

    private fun normalizeName(name: String): String {
        val normalized = name.trim().lowercase(Locale.ROOT)
        return when (normalized) {
            "komodo island" -> "pulau komodo"
            "waerebo village", "wae rebo village" -> "desa adat wae rebo"
            "labuan bajo lagoon" -> "labuan bajo"
            else -> normalized
        }
    }
}
