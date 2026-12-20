package com.example.komoora.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.komoora.R
import com.example.komoora.adapter.KategoriItemAdapter
import com.example.komoora.data.AppDatabase
import com.example.komoora.data.FavoriteManager
import com.example.komoora.data.KategoriItemModel
import com.example.komoora.data.PlaceRepository
import com.example.komoora.data.DestinationNavigation
import com.example.komoora.data.entity.FavoriteEntity
import com.example.komoora.databinding.FragmentKategoriListBinding
import kotlinx.coroutines.launch
import java.util.Locale

class KategoriListFragment : Fragment() {

    private var _binding: FragmentKategoriListBinding? = null
    private val binding get() = _binding!!

    private lateinit var favoriteManager: FavoriteManager
    private var kategoriAdapter: KategoriItemAdapter? = null

    companion object {
        private const val ARG_TAB_INDEX = "tab_index"

        fun newInstance(position: Int): KategoriListFragment {
            return KategoriListFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_TAB_INDEX, position)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKategoriListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tabIndex = arguments?.getInt(ARG_TAB_INDEX) ?: 0
        val itemList = getCategoryItems(tabIndex)
        favoriteManager = FavoriteManager(requireContext())

        // Data lokal tetap menjadi fallback ketika koneksi Supabase tidak tersedia.
        val adapter = KategoriItemAdapter(
            itemList = itemList,
            onItemClick = { selectedItem ->
                if (selectedItem.slug.isNotBlank()) {
                    DestinationNavigation.openDetail(requireContext(), selectedItem.slug)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Detail data ini belum tersedia di katalog Supabase.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onFavoriteClick = { selectedItem ->
                toggleFavorite(selectedItem, tabIndex)
            }
        )
        kategoriAdapter = adapter

        binding.rvCategoryItems.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            this.adapter = adapter
        }

        loadPlacesFromSupabase(tabIndex)
    }

    private fun loadPlacesFromSupabase(tabIndex: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val places = PlaceRepository().getPlaces()
                val kind = when (tabIndex) {
                    0 -> "attraction"
                    1 -> "hotel"
                    2 -> "culinary"
                    3 -> "culture"
                    4 -> "souvenir"
                    else -> "attraction"
                }

                val categoryItems = places
                    .filter { it.kind.equals(kind, ignoreCase = true) }
                    .map { place ->
                        val foundImageId = resources.getIdentifier(
                            place.imageName,
                            "drawable",
                            requireContext().packageName
                        )
                        val hasImage = foundImageId != 0
                        val imageId = if (hasImage) {
                            foundImageId
                        } else {
                            when (place.kind) {
                                "hotel" -> R.drawable.ic_hotel
                                "culinary" -> R.drawable.ic_culinary
                                "culture" -> R.drawable.ic_culture
                                "souvenir" -> R.drawable.ic_souvenir
                                else -> R.drawable.ic_nature
                            }
                        }

                        KategoriItemModel(
                            name = place.nama,
                            description = place.lokasiLabel
                                ?: place.alamat
                                ?: place.deskripsi
                                ?: "Informasi lokasi belum tersedia",
                            imageResId = imageId,
                            isIcon = !hasImage,
                            slug = place.slug,
                            kind = place.kind,
                            imageName = place.imageName
                        )
                    }

                if (categoryItems.isNotEmpty()) {
                    kategoriAdapter?.submitItems(categoryItems)
                    refreshFavoriteCategory()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Belum ada data untuk kategori ini di Supabase.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        "Katalog online gagal dimuat. Menampilkan data lokal.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // Dipanggil lagi ketika pengguna kembali dari halaman Favorites.
    override fun onResume() {
        super.onResume()
        if (_binding != null && ::favoriteManager.isInitialized) {
            refreshFavoriteCategory()
        }
    }

    private fun toggleFavorite(item: KategoriItemModel, tabIndex: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val category = when (item.kind) {
                    "attraction" -> "Nature"
                    "hotel" -> "Hotel"
                    "culinary" -> "Culinary"
                    "culture" -> "Culture"
                    "souvenir" -> "Souvenir"
                    else -> when (tabIndex) {
                        1 -> "Hotel"
                        2 -> "Culinary"
                        3 -> "Culture"
                        4 -> "Souvenir"
                        else -> "Nature"
                    }
                }

                // Gunakan slug Supabase sebagai kunci favorit yang stabil.
                val key = item.slug.ifBlank {
                    item.name.trim()
                        .lowercase(Locale.ROOT)
                        .replace(Regex("[^a-z0-9]+"), "_")
                        .trim('_')
                }

                val imageName = item.imageName.ifBlank { resources.getResourceEntryName(item.imageResId) }
                val favorite = FavoriteEntity(
                    destinationKey = key,
                    destinationName = item.name,
                    location = item.description,
                    category = category,
                    imageName = imageName
                )

                val isSaved = favoriteManager.toggleFavorite(favorite)
                Toast.makeText(
                    requireContext(),
                    if (isSaved) "${item.name} disimpan ke Favorites"
                    else "${item.name} dihapus dari Favorites",
                    Toast.LENGTH_SHORT
                ).show()
                refreshFavoriteCategory()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal memperbarui Favorites",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun refreshFavoriteCategory() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val favoriteKeys = AppDatabase.getInstance(requireContext())
                    .favoriteDao()
                    .getAll()
                    .map { it.destinationKey }
                    .toSet()

                kategoriAdapter?.setFavoriteKeys(favoriteKeys)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat status favorit",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Data lokal hanya digunakan sebagai fallback ketika Supabase gagal dimuat.
    private fun getCategoryItems(tabIndex: Int): List<KategoriItemModel> {
        return com.example.komoora.data.CatalogFallbackData.getCategoryItems(tabIndex)
    }

    override fun onDestroyView() {
        binding.rvCategoryItems.adapter = null
        kategoriAdapter = null
        _binding = null
        super.onDestroyView()
    }
}