package com.example.komoora.data.model

import com.google.gson.annotations.SerializedName

data class WisataApiModel(
    val id: Long,
    val nama: String,
    val lokasi: String,
    val kategori: String,
    val deskripsi: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,

    @SerializedName("image_name")
    val imageName: String? = null
)
