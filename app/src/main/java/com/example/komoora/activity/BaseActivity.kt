package com.example.komoora.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.komoora.R
import com.example.komoora.databinding.ActivityBaseBinding
import com.example.komoora.fragment.BookingFragment
import com.example.komoora.fragment.ExploreFragment
import com.example.komoora.fragment.FavoritesFragment
import com.example.komoora.fragment.HomeFragment
import com.example.komoora.fragment.ProfileFragment

class BaseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBaseBinding
    private var initialSearchQuery: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initialSearchQuery = intent.getStringExtra("home_search_query")

        binding.bottomNavView.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_explore -> ExploreFragment().apply {
                    initialSearchQuery?.let { query ->
                        arguments = Bundle().apply { putString("initial_search_query", query) }
                    }
                }
                R.id.nav_booking -> BookingFragment()
                R.id.nav_favorites -> FavoritesFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> null
            }
            if (fragment != null) {
                replaceFragment(fragment)
                true
            } else false
        }

        if (savedInstanceState == null) {
            if (initialSearchQuery.isNullOrBlank()) {
                binding.bottomNavView.selectedItemId = R.id.nav_home
            } else {
                binding.bottomNavView.selectedItemId = R.id.nav_explore
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val query = intent.getStringExtra("home_search_query")
        if (!query.isNullOrBlank()) {
            initialSearchQuery = query
            binding.bottomNavView.selectedItemId = R.id.nav_explore
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
