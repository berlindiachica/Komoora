package com.example.komoora.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.komoora.R
import com.example.komoora.databinding.FragmentTutorialPageBinding

class Tutorial2Fragment : Fragment() {

    private var _binding: FragmentTutorialPageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTutorialPageBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imgTutorial.setImageResource(R.drawable.recommend_komodo)
        binding.tvTutorialTitle.text = "Temukan Informasi Destinasi"
        binding.tvTutorialDescription.text =
            "Gunakan kategori atau kolom pencarian di Home untuk menemukan tempat yang ingin kamu kenali. Buka kartu destinasi untuk membaca deskripsi, melihat lokasi, menemukan rekomendasi Nearby, dan membuka petunjuk lokasi melalui Maps."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}