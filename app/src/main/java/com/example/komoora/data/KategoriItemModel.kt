package com.example.komoora.data

data class KategoriItemModel(
    val name: String,
    val description: String,
    val imageResId: Int,
    val isIcon: Boolean = false,
    val slug: String = "",
    val kind: String = "",
    val imageName: String = ""
)
