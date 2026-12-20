package com.example.komoora.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.komoora.R
import com.example.komoora.activity.LoginActivity
import com.example.komoora.activity.MyBookingsActivity
import com.example.komoora.databinding.FragmentProfileBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val preferences = requireContext().getSharedPreferences(
            "user_pref",
            android.content.Context.MODE_PRIVATE
        )
        val username = preferences.getString("username", "").orEmpty().trim()
        val displayName = username.substringBefore("@").ifBlank { "Pengguna Komoora" }
            .replace(".", " ")
            .replace("_", " ")
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar { character -> character.uppercase() }
            }

        binding.tvProfileName.text = displayName
        binding.tvProfileEmail.text = username.ifBlank { "Akun lokal Komoora" }
        binding.tvProfileInitial.text = displayName.firstOrNull()?.uppercase() ?: "K"
        binding.tvProfileMemberStatus.text = "Akun aktif"

        binding.cardMyBookings.setOnClickListener {
            startActivity(Intent(requireContext(), MyBookingsActivity::class.java))
        }

        binding.cardFavorites.setOnClickListener {
            requireActivity()
                .findViewById<BottomNavigationView>(R.id.bottom_nav_view)
                ?.selectedItemId = R.id.nav_favorites
        }

        binding.btnProfileLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Keluar dari Komoora?")
            .setMessage("Kamu perlu login kembali untuk mengakses akun ini.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Logout") { _, _ ->
                requireContext().getSharedPreferences(
                    "user_pref",
                    android.content.Context.MODE_PRIVATE
                ).edit()
                    .putBoolean("isLogin", false)
                    .apply()

                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
