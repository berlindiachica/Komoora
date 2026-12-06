package com.example.komoora.data.api

import com.example.komoora.data.model.WisataApiModel
import com.example.komoora.data.model.TempatTerdekatModel
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Query

interface KomooraApiService {

    @Headers("Accept-Profile: mobile")
    @GET("wisata")
    suspend fun getWisata(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<WisataApiModel>

    @Headers("Accept-Profile: mobile")
    @GET("wisata")
    suspend fun getWisataById(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Query("select") columns: String = "*"
    ): List<WisataApiModel>

    @Headers("Accept-Profile: mobile")
    @GET("tempat_terdekat")
    suspend fun getTempatTerdekat(
        @Header("apikey") apiKey: String,
        @Query("wisata_id") wisataIdFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<TempatTerdekatModel>
}
