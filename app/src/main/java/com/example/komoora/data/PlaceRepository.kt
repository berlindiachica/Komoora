package com.example.komoora.data

import com.example.komoora.data.api.RetrofitClient
import com.example.komoora.data.model.PlaceApiModel

class PlaceRepository {

    /**
     * Katalog Komoora saat ini berisi 42 data aktif.
     * PostgREST menerima parameter limit sehingga seluruh katalog dapat
     * diambil dalam satu request tanpa pagination Range yang bermasalah.
     */
    suspend fun getPlaces(): List<PlaceApiModel> {
        return RetrofitClient.service.getPlaces(
            apiKey = RetrofitClient.API_KEY,
            limit = 1000
        ).distinctBy { it.slug }
    }

    suspend fun getHotels(): List<PlaceApiModel> =
        getPlaces().filter { it.kind.equals("hotel", ignoreCase = true) }

    suspend fun getPlaceBySlug(slug: String): PlaceApiModel? {
        return RetrofitClient.service.getPlaceBySlug(
            apiKey = RetrofitClient.API_KEY,
            slugFilter = "eq.$slug"
        ).firstOrNull()
    }
}
