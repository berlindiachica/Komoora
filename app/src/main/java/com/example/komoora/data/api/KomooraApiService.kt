package com.example.komoora.data.api

import com.example.komoora.data.model.PlaceApiModel
import com.example.komoora.data.model.TempatTerdekatModel
import com.example.komoora.data.model.WisataApiModel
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

    /**
     * Ambil katalog aktif mobile.places dalam satu request.
     * Batas 1000 cukup untuk katalog Komoora saat ini (42 data) dan
     * menghindari masalah Range/offset yang sebelumnya membuat daftar terpotong.
     */
    @Headers("Accept-Profile: mobile")
    @GET("places")
    suspend fun getPlaces(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String =
            "id,slug,kind,subtype,nama,deskripsi,alamat,lokasi_label,image_name,status_verifikasi",
        @Query("is_active") activeFilter: String = "eq.true",
        @Query("order") order: String = "nama.asc,slug.asc",
        @Query("limit") limit: Int = 1000
    ): List<PlaceApiModel>

    @Headers("Accept-Profile: mobile")
    @GET("places")
    suspend fun getPlaceBySlug(
        @Header("apikey") apiKey: String,
        @Query("slug") slugFilter: String,
        @Query("select") columns: String =
            "id,slug,kind,subtype,nama,deskripsi,alamat,lokasi_label,image_name,status_verifikasi",
        @Query("is_active") activeFilter: String = "eq.true"
    ): List<PlaceApiModel>
}
