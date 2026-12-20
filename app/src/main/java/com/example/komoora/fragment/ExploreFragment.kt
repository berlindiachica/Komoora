package com.example.komoora.fragment

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.komoora.R
import com.example.komoora.adapter.KategoriItemAdapter
import com.example.komoora.data.AppDatabase
import com.example.komoora.data.CatalogFallbackData
import com.example.komoora.data.DestinationNavigation
import com.example.komoora.data.FavoriteManager
import com.example.komoora.data.KategoriItemModel
import com.example.komoora.data.PlaceRepository
import com.example.komoora.data.entity.FavoriteEntity
import com.example.komoora.data.model.PlaceApiModel
import com.example.komoora.databinding.FragmentExplorationBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ExploreFragment : Fragment() {

    private var _binding: FragmentExplorationBinding? = null
    private val binding get() = _binding!!

    private var selectedCategory = "All"
    private var searchText = ""
    private var allExploreItems: List<KategoriItemModel> = emptyList()
    private var catalogSourceLabel: String = "Data lokal"

    private lateinit var categoryChips: List<Chip>
    private lateinit var favoriteManager: FavoriteManager
    private var exploreAdapter: KategoriItemAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExplorationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        favoriteManager = FavoriteManager(requireContext())

        categoryChips = listOf(
            binding.chipAll,
            binding.chipWisata,
            binding.chipHotel,
            binding.chipKuliner,
            binding.chipBudaya,
            binding.chipSouvenir
        )
        updateChipColors()

        exploreAdapter = KategoriItemAdapter(
            itemList = emptyList(),
            onItemClick = { selectedItem ->
                if (selectedItem.slug.isNotBlank()) {
                    DestinationNavigation.openDetail(
                        requireContext(),
                        selectedItem.slug
                    )
                }
            },
            onFavoriteClick = { selectedItem ->
                toggleFavorite(selectedItem)
            }
        )

        binding.rvExplorePlaces.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = exploreAdapter
            isNestedScrollingEnabled = true
        }

        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val selectedChip = group.findViewById<Chip>(selectedChipId)
            selectedCategory = selectedChip.text.toString()
            updateChipColors()
            filterDestinations()
        }

        binding.etSearchDestination.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    searchText = s?.toString()?.trim().orEmpty()
                    filterDestinations()
                }

                override fun afterTextChanged(s: Editable?) = Unit
            }
        )

        // Ambil kata kunci yang dikirim dari pencarian Home sebelum daftar difilter.
        val incomingQuery = arguments?.getString("initial_search_query").orEmpty()
        if (incomingQuery.isNotBlank()) {
            searchText = incomingQuery.trim()
            binding.etSearchDestination.setText(searchText)
            binding.etSearchDestination.setSelection(binding.etSearchDestination.text?.length ?: 0)
        }

        // Data lokal ditampilkan lebih dahulu; Supabase kemudian memperbarui katalog.
        allExploreItems = CatalogFallbackData.getExploreItems()
        catalogSourceLabel = "Data lokal"
        filterDestinations()
        loadExploreCatalog()
    }

    private fun loadExploreCatalog() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val places = PlaceRepository().getPlaces()
                // Explore All menampilkan seluruh jenis data aktif pada mobile.places.
                val catalogItems = places.map { place -> place.toExploreItem() }

                Log.i("KomooraExplore", "Supabase mengembalikan ${places.size} data aktif.")
                if (catalogItems.isNotEmpty()) {
                    allExploreItems = catalogItems
                    catalogSourceLabel = "Supabase"
                    filterDestinations()
                    refreshExploreHearts()
                } else {
                    Log.w("KomooraExplore", "Supabase mengembalikan katalog kosong; memakai data lokal.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Data lokal tetap tersedia apabila katalog Supabase tidak dapat diakses.
                Log.e("KomooraExplore", "Gagal memuat katalog Supabase.", e)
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

    private fun PlaceApiModel.toExploreItem(): KategoriItemModel {
        val imageId = resources.getIdentifier(
            imageName,
            "drawable",
            requireContext().packageName
        )
        val isImageAvailable = imageId != 0

        val fallbackIcon = when (kind.lowercase()) {
            "hotel" -> R.drawable.ic_hotel
            "culinary" -> R.drawable.ic_culinary
            "culture" -> R.drawable.ic_culture
            "souvenir" -> R.drawable.ic_souvenir
            else -> R.drawable.ic_nature
        }

        return KategoriItemModel(
            name = nama,
            description = lokasiLabel ?: alamat ?: "Lokasi belum tersedia",
            imageResId = if (isImageAvailable) imageId else fallbackIcon,
            isIcon = !isImageAvailable,
            slug = slug,
            kind = kind,
            imageName = imageName
        )
    }

    private fun getExploreCategory(item: KategoriItemModel): String {
        return when (item.kind.lowercase()) {
            "attraction" -> "Wisata"
            "hotel" -> "Hotel"
            "culinary" -> "Kuliner"
            "culture" -> "Budaya"
            "souvenir" -> "Oleh-oleh"
            else -> "Lainnya"
        }
    }

    private fun updateChipColors() {
        categoryChips.forEach { chip ->
            val isSelected = chip.text.toString() == selectedCategory
            chip.chipBackgroundColor = ColorStateList.valueOf(
                if (isSelected) Color.rgb(13, 58, 132) else Color.rgb(220, 220, 220)
            )
            chip.setTextColor(
                if (isSelected) Color.WHITE else Color.rgb(85, 120, 168)
            )
        }
    }

    private fun filterDestinations() {
        val visibleItems = allExploreItems.filter { item ->
            val categoryMatches = selectedCategory == "All" ||
                    getExploreCategory(item).equals(selectedCategory, ignoreCase = true)
            val searchMatches = searchText.isBlank() ||
                    item.name.contains(searchText, ignoreCase = true) ||
                    item.description.contains(searchText, ignoreCase = true) ||
                    item.kind.contains(searchText, ignoreCase = true) ||
                    getExploreCategory(item).contains(searchText, ignoreCase = true)
            categoryMatches && searchMatches
        }

        exploreAdapter?.submitItems(visibleItems)
        binding.tvExploreResultCount.text = when (visibleItems.size) {
            0 -> "Tidak ada tempat ditemukan"
            1 -> "1 tempat ditemukan"
            else -> "${visibleItems.size} tempat ditemukan"
        } + " • $catalogSourceLabel"
        binding.tvExploreEmpty.visibility =
            if (visibleItems.isEmpty()) View.VISIBLE else View.GONE
        binding.rvExplorePlaces.visibility =
            if (visibleItems.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun toggleFavorite(item: KategoriItemModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val category = when (item.kind) {
                    "hotel" -> "Hotel"
                    "culinary" -> "Culinary"
                    "culture" -> "Culture"
                    "souvenir" -> "Souvenir"
                    else -> "Nature"
                }

                val favorite = FavoriteEntity(
                    destinationKey = item.slug,
                    destinationName = item.name,
                    location = item.description,
                    category = category,
                    imageName = item.imageName
                )

                val saved = favoriteManager.toggleFavorite(favorite)
                Toast.makeText(
                    requireContext(),
                    if (saved) "${item.name} disimpan ke Favorites"
                    else "${item.name} dihapus dari Favorites",
                    Toast.LENGTH_SHORT
                ).show()
                refreshExploreHearts()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal memperbarui Favorites",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun refreshExploreHearts() {
        if (_binding == null || !::favoriteManager.isInitialized) return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val keys = AppDatabase.getInstance(requireContext())
                    .favoriteDao()
                    .getAll()
                    .map { it.destinationKey }
                    .toSet()
                exploreAdapter?.setFavoriteKeys(keys)
            } catch (e: Exception) {
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat status favorit",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null && ::favoriteManager.isInitialized) {
            refreshExploreHearts()
        }
    }

    override fun onDestroyView() {
        binding.rvExplorePlaces.adapter = null
        exploreAdapter = null
        allExploreItems = emptyList()
        _binding = null
        super.onDestroyView()
    }
}
