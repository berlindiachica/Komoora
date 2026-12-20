package com.example.komoora.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.komoora.data.model.TempatTerdekatModel
import com.example.komoora.databinding.ItemNearbyBinding
import java.util.Locale

class NearbyAdapter(
    private val onItemClick: (TempatTerdekatModel) -> Unit
) : RecyclerView.Adapter<NearbyAdapter.NearbyViewHolder>() {

    private val items = mutableListOf<TempatTerdekatModel>()

    class NearbyViewHolder(val binding: ItemNearbyBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NearbyViewHolder {
        val binding = ItemNearbyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NearbyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NearbyViewHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding

        binding.tvNearbyType.text = item.tipe
        binding.tvNearbyName.text = item.nama
        binding.tvNearbyAddress.text = item.alamat
        binding.root.setOnClickListener { onItemClick(item) }
        binding.root.isClickable = true

        if (item.jarakKm != null) {
            binding.tvNearbyDistance.text =
                String.format(Locale.forLanguageTag("id-ID"), "%.1f km", item.jarakKm)
            binding.tvNearbyDistance.visibility = View.VISIBLE
        } else {
            binding.tvNearbyDistance.visibility = View.GONE
        }

        val context = binding.root.context
        val imageId = item.imageName?.takeIf { it.isNotBlank() }?.let { name ->
            context.resources.getIdentifier(name, "drawable", context.packageName)
        } ?: 0

        if (imageId != 0) {
            binding.imgNearby.setImageResource(imageId)
            binding.imgNearby.visibility = View.VISIBLE
        } else {
            binding.imgNearby.setImageDrawable(null)
            binding.imgNearby.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = items.size

    fun submitItems(newItems: List<TempatTerdekatModel>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}