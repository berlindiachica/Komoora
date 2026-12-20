package com.example.komoora.data.model

import com.google.gson.annotations.SerializedName

data class PlaceApiModel(
    val id: Long,
    val slug: String,
    val kind: String,
    val subtype: String? = null,
    val nama: String,
    val deskripsi: String? = null,
    val alamat: String? = null,
    @SerializedName("lokasi_label")
    val lokasiLabel: String? = null,
    @SerializedName("image_name")
    val imageName: String,
    @SerializedName("status_verifikasi")
    val statusVerifikasi: String? = null
)
