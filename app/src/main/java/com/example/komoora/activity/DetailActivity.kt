package com.example.komoora.activity

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.komoora.R
import com.example.komoora.adapter.NearbyAdapter
import com.example.komoora.data.DestinationData
import com.example.komoora.data.CatalogFallbackData
import com.example.komoora.data.KategoriItemModel
import com.example.komoora.data.PlaceRepository
import com.example.komoora.data.model.PlaceApiModel
import com.example.komoora.data.model.TempatTerdekatModel
import com.example.komoora.activity.BookingFormActivity
import com.example.komoora.data.api.RetrofitClient
import com.example.komoora.databinding.ActivityDetailPageBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailPageBinding
    private val nearbyAdapter = NearbyAdapter { item ->
        item.slug?.takeIf { it.isNotBlank() }?.let { slug ->
            startActivity(Intent(this, DetailActivity::class.java).putExtra("destination_id", slug))
        }
    }
    private var isFavorite = false
    private var currentPlace: PlaceApiModel? = null
    private var currentName: String = ""
    private var currentLocation: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Katalog mobile.places belum menyediakan harga dan rating terverifikasi.
        // Sembunyikan kedua bagian agar tidak menampilkan placeholder "Belum tersedia".
        binding.layoutPriceInfo.visibility = View.GONE
        binding.layoutRatingInfo.visibility = View.GONE

        val destinationId = intent.getStringExtra("destination_id")
        val localDestination = DestinationData.findById(destinationId)
        val fallbackItem = CatalogFallbackData.findBySlug(destinationId)

        if (localDestination != null) {
            currentName = localDestination.name
            currentLocation = localDestination.location
            binding.imgDetailBackground.setImageResource(localDestination.imageResId)
            binding.tvDestinationName.text = localDestination.name
            binding.tvPrice.text = localDestination.price
            binding.tvLocation.text = localDestination.location
            binding.tvRating.text = localDestination.rating
            binding.tvDescription.text = localDestination.description
        } else if (fallbackItem != null) {
            currentName = fallbackItem.name
            currentLocation = fallbackItem.description
            showFallbackDetail(fallbackItem)
        } else {
            binding.tvDestinationName.text = "Memuat destinasi..."
            binding.tvLocation.text = "Memuat informasi lokasi"
            binding.tvDescription.text = "Informasi destinasi sedang dimuat dari katalog Komoora."
            binding.tvPrice.text = "Belum tersedia"
            binding.tvRating.text = "—"
        }

        binding.tvBack.setOnClickListener { finish() }
        binding.tvFavorite.setOnClickListener {
            isFavorite = !isFavorite
            binding.tvFavorite.imageTintList = ColorStateList.valueOf(
                if (isFavorite) Color.RED else Color.GRAY
            )
            binding.tvFavorite.contentDescription =
                if (isFavorite) "Hapus dari favorit" else "Tambahkan ke favorit"
        }

        binding.btnOpenMaps.setOnClickListener { openCurrentLocationInMaps() }
        binding.btnBookHotel.setOnClickListener { openHotelBooking() }
        binding.btnBookHotel.visibility = View.GONE

        binding.rvNearby.layoutManager = LinearLayoutManager(
            this, LinearLayoutManager.HORIZONTAL, false
        )
        binding.rvNearby.adapter = nearbyAdapter

        if (!destinationId.isNullOrBlank()) {
            loadPlaceFromSupabase(destinationId)
        }
    }

    private fun loadPlaceFromSupabase(slug: String) {
        lifecycleScope.launch {
            try {
                val place = PlaceRepository().getPlaceBySlug(slug)
                if (place == null) {
                    val localDestination = DestinationData.findById(slug)
                    val fallbackItem = CatalogFallbackData.findBySlug(slug)
                    when {
                        localDestination != null -> loadNearby(localDestination.name, localDestination.location)
                        fallbackItem != null -> {
                            showFallbackDetail(fallbackItem)
                            loadNearby(fallbackItem.name, fallbackItem.description)
                        }
                        else -> showDetailUnavailable()
                    }
                    return@launch
                }

                currentPlace = place
                currentName = place.nama
                currentLocation = place.alamat?.takeIf { it.isNotBlank() } ?: place.lokasiLabel.orEmpty()
                binding.btnBookHotel.visibility =
                    if (place.kind.equals("hotel", ignoreCase = true)) View.VISIBLE else View.GONE
                binding.tvDestinationName.text = place.nama
                binding.tvLocation.text = place.lokasiLabel
                    ?: place.alamat
                    ?: "Lokasi belum tersedia"
                binding.tvDescription.text = expandDescription(place)
                binding.tvPrice.text = "Belum tersedia"
                binding.tvRating.text = "—"

                val imageId = resources.getIdentifier(
                    place.imageName,
                    "drawable",
                    packageName
                )
                if (imageId != 0) {
                    binding.imgDetailBackground.background = null
                    binding.imgDetailBackground.imageTintList = null
                    binding.imgDetailBackground.setImageResource(imageId)
                } else {
                    val iconId = when (place.kind) {
                        "hotel" -> R.drawable.ic_hotel
                        "culinary" -> R.drawable.ic_culinary
                        "culture" -> R.drawable.ic_culture
                        "souvenir" -> R.drawable.ic_souvenir
                        else -> R.drawable.ic_nature
                    }
                    binding.imgDetailBackground.setBackgroundColor(
                        Color.rgb(13, 58, 132)
                    )
                    binding.imgDetailBackground.imageTintList =
                        ColorStateList.valueOf(Color.WHITE)
                    binding.imgDetailBackground.setImageResource(iconId)
                }

                loadNearby(place.nama, place.lokasiLabel ?: place.alamat.orEmpty(), place.slug)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (DestinationData.findById(slug) == null) {
                    val fallbackItem = CatalogFallbackData.findBySlug(slug)
                    if (fallbackItem != null) {
                        showFallbackDetail(fallbackItem)
                    } else {
                        showDetailUnavailable()
                    }
                }
            }
        }
    }

    private fun expandDescription(place: PlaceApiModel): String {
        val category = when (place.kind.lowercase(Locale.ROOT)) {
            "hotel" -> "penginapan"
            "culinary" -> "kuliner khas"
            "culture" -> "warisan budaya"
            "souvenir" -> "produk kerajinan dan oleh-oleh"
            else -> "destinasi wisata"
        }
        val base = place.deskripsi?.trim().orEmpty()
        val context = when (place.kind.lowercase(Locale.ROOT)) {
            "hotel" -> "Sebagai bagian dari layanan pariwisata, penginapan berperan sebagai tempat beristirahat bagi wisatawan yang menjelajahi NTT. Periksa fasilitas, tipe kamar, kebijakan, dan harga langsung kepada penyedia sebelum memesan."
            "culinary" -> "Kuliner merupakan bagian penting dari identitas daerah. Bahan pangan, cara pengolahan, dan penyajian makanan mencerminkan kebiasaan serta kekayaan budaya masyarakat setempat."
            "culture" -> "Warisan budaya ini menjadi sarana untuk mengenal nilai, tradisi, pengetahuan, dan kehidupan masyarakat NTT. Pengunjung perlu menghormati aturan adat dan meminta izin sebelum mendokumentasikan kegiatan atau kawasan tertentu."
            "souvenir" -> "Produk kerajinan dan oleh-oleh memperlihatkan keterampilan, kreativitas, serta pengetahuan lokal yang diwariskan antargenerasi. Membeli produk dari perajin setempat dapat ikut mendukung keberlanjutan ekonomi kreatif daerah."
            else -> "Tempat ini memperlihatkan kekayaan bentang alam dan potensi wisata NTT. Pengunjung dapat mempelajari karakter lingkungan, keunikan wilayah, serta hubungan destinasi dengan kehidupan masyarakat di sekitarnya."
        }
        val intro = if (base.isNotBlank()) base else
            "${place.nama} merupakan salah satu ${category} yang menjadi bagian dari kekayaan sumber daya pariwisata Nusa Tenggara Timur."
        return "$intro\n\n${context}\n\nLokasi pada katalog dapat digunakan sebagai acuan awal untuk mengenali wilayah tujuan. Sebelum berkunjung, pastikan kembali akses, kondisi operasional, aturan kunjungan, dan informasi terbaru melalui pengelola atau sumber resmi setempat."
    }

    private fun openCurrentLocationInMaps() {
        val place = currentPlace
        val query = listOf(
            place?.nama ?: currentName,
            place?.alamat?.takeIf { it.isNotBlank() } ?: currentLocation,
            "Nusa Tenggara Timur"
        ).filter { it.isNotBlank() }.joinToString(", ")
        val uri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
        startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
            .takeIf { intent -> intent.resolveActivity(packageManager) != null }
            ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")))
    }

    private fun openHotelBooking() {
        val place = currentPlace ?: return
        startActivity(Intent(this, BookingFormActivity::class.java).apply {
            putExtra(BookingFormActivity.EXTRA_HOTEL_ID, place.id)
            putExtra(BookingFormActivity.EXTRA_HOTEL_NAME, place.nama)
            putExtra(
                BookingFormActivity.EXTRA_HOTEL_ADDRESS,
                place.alamat?.takeIf { it.isNotBlank() } ?: place.lokasiLabel.orEmpty()
            )
        })
    }

    private fun showFallbackDetail(item: KategoriItemModel) {
        binding.tvDestinationName.text = item.name
        binding.tvLocation.text = item.description
        binding.tvDescription.text =
            "Informasi lengkap destinasi ini belum tersedia secara online."
        binding.tvPrice.text = "Belum tersedia"
        binding.tvRating.text = "—"
        binding.imgDetailBackground.setImageResource(item.imageResId)
        binding.imgDetailBackground.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
    }

    private fun showDetailUnavailable() {
        binding.tvDestinationName.text = "Detail destinasi belum tersedia"
        binding.tvLocation.text = "Informasi lokasi belum tersedia."
        binding.tvDescription.text =
            "Data detail destinasi belum dapat dimuat. Periksa koneksi internet Anda."
        binding.tvPrice.text = "Belum tersedia"
        binding.tvRating.text = "—"
        binding.imgDetailBackground.setImageResource(R.drawable.ic_nature)
    }

    /**
     * Rekomendasi diambil dari katalog mobile.places, bukan tabel lama
     * tempat_terdekat yang saat ini hanya berisi relasi untuk Labuan Bajo.
     * Tempat dikelompokkan berdasarkan wilayah administratif yang sama.
     */
    private fun loadNearby(
        destinationName: String,
        destinationLocation: String,
        currentSlug: String? = null
    ) {
        binding.progressNearby.visibility = View.VISIBLE
        binding.tvNearbyEmpty.visibility = View.GONE
        binding.rvNearby.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val repository = PlaceRepository()
                val allPlaces = repository.getPlaces()
                val destinationRegions = regionTokens(destinationLocation)

                val nearbyPlaces = allPlaces
                    .filter { it.slug != currentSlug }
                    .map { place ->
                        val location = place.lokasiLabel
                            ?: place.alamat
                            ?: ""
                        val sharedRegions = regionTokens(location)
                            .intersect(destinationRegions)
                        place to sharedRegions.size
                    }
                    .filter { (_, score) -> score > 0 }
                    .sortedWith(
                        compareByDescending<Pair<PlaceApiModel, Int>> { it.second }
                            .thenBy {
                                when (it.first.kind.lowercase(Locale.ROOT)) {
                                    "hotel" -> 0
                                    "culinary" -> 1
                                    else -> 2
                                }
                            }
                            .thenBy { it.first.nama.lowercase(Locale.ROOT) }
                    )
                    .take(8)
                    .map { (place, _) ->
                        TempatTerdekatModel(
                            id = place.id,
                            wisataId = 0L,
                            nama = place.nama,
                            tipe = when (place.kind.lowercase(Locale.ROOT)) {
                                "hotel" -> "Penginapan"
                                "culinary" -> "Kuliner"
                                "culture" -> "Budaya"
                                "souvenir" -> "Oleh-oleh"
                                else -> "Wisata"
                            },
                            alamat = place.lokasiLabel
                                ?: place.alamat
                                ?: "Lokasi belum tersedia",
                            jarakKm = null,
                            imageName = place.imageName,
                            slug = place.slug
                        )
                    }

                nearbyAdapter.submitItems(nearbyPlaces)
                binding.rvNearby.visibility =
                    if (nearbyPlaces.isEmpty()) View.GONE else View.VISIBLE
                binding.tvNearbyEmpty.text = if (nearbyPlaces.isEmpty()) {
                    "Belum ada rekomendasi lain yang tercatat di wilayah ${destinationLocation.ifBlank { destinationName }}."
                } else {
                    "Rekomendasi tempat lain di wilayah sekitar ${destinationName}."
                }
                binding.tvNearbyEmpty.visibility =
                    if (nearbyPlaces.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                binding.tvNearbyEmpty.text =
                    "Rekomendasi belum dapat dimuat. Periksa koneksi internet."
                binding.tvNearbyEmpty.visibility = View.VISIBLE
            } finally {
                binding.progressNearby.visibility = View.GONE
            }
        }
    }

    private fun regionTokens(location: String): Set<String> {
        val ignored = setOf(
            "desa", "kelurahan", "kecamatan", "kabupaten", "kota",
            "provinsi", "nusa", "tenggara", "timur", "indonesia",
            "ntt", "ntb", "barat", "utara", "selatan", "tengah"
        )
        return location.lowercase(Locale.ROOT)
            .split(Regex("[^a-z0-9]+"))
            .map { it.trim() }
            .filter { it.length >= 4 && it !in ignored }
            .toSet()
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
