package com.example.komoora.data

import com.example.komoora.R

/**
 * Data lokal untuk menjaga daftar tetap dapat ditampilkan saat katalog Supabase
 * tidak dapat diakses. Slug tetap mengikuti mobile.places agar setiap kartu
 * dapat membuka DetailActivity dengan ID yang sama.
 */
object CatalogFallbackData {

    private fun item(
        slug: String,
        name: String,
        location: String,
        imageResId: Int,
        kind: String,
        imageName: String,
        isIcon: Boolean = false
    ) = KategoriItemModel(
        name = name,
        description = location,
        imageResId = imageResId,
        isIcon = isIcon,
        slug = slug,
        kind = kind,
        imageName = imageName
    )

    fun getCategoryItems(tabIndex: Int): List<KategoriItemModel> {
        return when (tabIndex) {
            // NATURE / attraction — samakan dengan seluruh data Nature di Explore.
            0 -> listOf(
                item("labuan_bajo", "Labuan Bajo", "Manggarai Barat, Flores",
                    R.drawable.recommend_labuan_bajo, "attraction", "recommend_labuan_bajo"),
                item("pulau_komodo", "Pulau Komodo", "Taman Nasional Komodo",
                    R.drawable.recommend_komodo, "attraction", "recommend_komodo"),
                item("pulau_padar", "Pulau Padar", "Manggarai Barat, Flores",
                    R.drawable.ic_nature, "attraction", "wisata_pulau_padar", true),
                item("pink_beach", "Pink Beach", "Manggarai Barat, Flores",
                    R.drawable.pink_beach, "attraction", "pink_beach"),
                item("oenesu_waterfall", "Oenesu Waterfall", "Kupang, NTT",
                    R.drawable.recommend_waterfall, "attraction", "recommend_waterfall"),
                item("bolok_crystal_cave", "Bolok Crystal Cave", "Kupang Barat, NTT",
                    R.drawable.recommend_cave, "attraction", "recommend_cave"),
                item("danau_kelimutu", "Danau Kelimutu", "Ende, Flores",
                    R.drawable.ic_nature, "attraction", "wisata_danau_kelimutu", true),
                item("danau_weekuri", "Danau Weekuri", "Sumba Barat Daya, Sumba",
                    R.drawable.ic_nature, "attraction", "wisata_danau_weekuri", true),
                item("pantai_mandorak", "Pantai Mandorak", "Sumba Barat Daya, Sumba",
                    R.drawable.ic_nature, "attraction", "wisata_pantai_mandorak", true),
                item("pantai_nemberala", "Pantai Nemberala", "Rote Ndao, NTT",
                    R.drawable.ic_nature, "attraction", "wisata_pantai_nemberala", true),
                item("bukit_wairinding", "Bukit Wairinding", "Sumba Timur, Sumba",
                    R.drawable.ic_nature, "attraction", "wisata_bukit_wairinding", true)
            )

            // HOTEL
            1 -> listOf(
                item("lucia_cottages", "Lucia Cottages", "Akomodasi kawasan Labuan Bajo",
                    R.drawable.hotellucia, "hotel", "hotellucia"),
                item("bintang_flores_hotel", "Bintang Flores Hotel", "Pilihan penginapan di Flores",
                    R.drawable.hotelbintang, "hotel", "hotelbintang"),
                item("sylvia_hotel_premier_kupang", "Sylvia Hotel Premier Kupang", "Akomodasi Kota Kupang",
                    R.drawable.hotelsylvia, "hotel", "hotelsylvia"),
                item("casa_kandara", "Casa Kandara", "Penginapan kawasan Sumba",
                    R.drawable.hotelcasa, "hotel", "hotelcasa")
            )

            // CULINARY
            2 -> listOf(
                item("sei_sapi", "Se'i Sapi", "Kuliner daging asap khas NTT",
                    R.drawable.culinersei, "culinary", "culinersei"),
                item("jagung_bose", "Jagung Bose", "Olahan jagung khas NTT",
                    R.drawable.culinerbose, "culinary", "culinerbose"),
                item("catemak_jagung", "Catemak Jagung", "Hidangan jagung dan kacang",
                    R.drawable.culinercatemak, "culinary", "culinercatemak"),
                item("kolo", "Kolo", "Olahan nasi dalam bambu",
                    R.drawable.culinerkolo, "culinary", "culinerkolo")
            )

            // CULTURE
            3 -> listOf(
                item("desa_adat_wae_rebo", "Desa Adat Wae Rebo", "Manggarai, Flores",
                    R.drawable.recommend_waerebo, "culture", "recommend_waerebo"),
                item("tari_caci", "Tari Caci", "Tradisi budaya Manggarai",
                    R.drawable.budayataricaci, "culture", "budayataricaci"),
                item("tenun_ikat_flores", "Tenun Ikat Flores", "Kerajinan tradisional Flores",
                    R.drawable.budayatenunikat, "culture", "budayatenunikat"),
                item("rumah_adat_sumba", "Rumah Adat Sumba", "Arsitektur tradisional Sumba",
                    R.drawable.budayarumahadatsumba, "culture", "budayarumahadatsumba"),
                item("desa_adat_takpala", "Desa Adat Takpala", "Kabupaten Alor, Pulau Alor",
                    R.drawable.ic_culture, "culture", "budaya_desa_adat_takpala", true),
                item("pasola_gaura", "Pasola Gaura", "Sumba Barat, Sumba",
                    R.drawable.ic_culture, "culture", "budaya_pasola_gaura", true)
            )

            // SOUVENIR
            4 -> listOf(
                item("kain_tenun_ikat", "Kain Tenun Ikat", "Oleh-oleh khas NTT",
                    R.drawable.budayatenunikat, "souvenir", "budayatenunikat"),
                item("kopi_flores", "Kopi Flores", "Produk kopi dari Flores",
                    R.drawable.kopiflores, "souvenir", "kopiflores"),
                item("miniatur_sasando", "Miniatur Sasando", "Kerajinan khas NTT",
                    R.drawable.miniatursasando, "souvenir", "miniatursasando"),
                item("kerajinan_anyaman", "Kerajinan Anyaman", "Produk kerajinan tradisional",
                    R.drawable.anyaman, "souvenir", "anyaman")
            )

            else -> emptyList()
        }
    }

    /**
     * Explore memuat semua item Nature (attraction), ditambah desa adat
     * yang menjadi filter Village pada halaman Explore.
     */
    fun findBySlug(slug: String?): KategoriItemModel? {
        if (slug.isNullOrBlank()) return null

        return getExploreItems().firstOrNull { it.slug == slug }
    }

    /**
     * Explore menampilkan semua jenis katalog, bukan hanya attraction.
     * Daftar ini juga menjadi fallback saat Supabase tidak dapat diakses.
     */
    fun getExploreItems(): List<KategoriItemModel> {
        return (0..4)
            .flatMap { getCategoryItems(it) }
            .distinctBy { it.slug }
    }
}
