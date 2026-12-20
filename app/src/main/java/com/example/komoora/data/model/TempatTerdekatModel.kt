package com.example.komoora.data.model

import com.google.gson.annotations.SerializedName

data class TempatTerdekatModel(
    val id: Long,

    @SerializedName("wisata_id")
    val wisataId: Long,

    val nama: String,
    val tipe: String,
    val alamat: String,

    @SerializedName("jarak_km")
    val jarakKm: Double? = null,

    @SerializedName("image_name")
    val imageName: String? = null,
    val slug: String? = null
)
