package com.example.komoora.adapter

import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class LandingGalleryAdapter(
    private val images: List<Int>
) : RecyclerView.Adapter<LandingGalleryAdapter.ImageHolder>() {

    class ImageHolder(val image: ImageView) : RecyclerView.ViewHolder(image)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageHolder {
        val image = ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Foto destinasi Nusa Tenggara Timur"
        }
        return ImageHolder(image)
    }

    override fun onBindViewHolder(holder: ImageHolder, position: Int) {
        holder.image.setImageResource(images[position])
    }

    override fun getItemCount(): Int = images.size
}
