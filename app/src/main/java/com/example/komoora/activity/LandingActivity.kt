package com.example.komoora.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.komoora.R
import com.example.komoora.adapter.LandingGalleryAdapter
import com.example.komoora.databinding.ActivityLandingPageBinding

class LandingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLandingPageBinding
    private val images = listOf(
        R.drawable.komoora_landing,
        R.drawable.splash_labuan_bajo,
        R.drawable.wisata_pulau_padar,
        R.drawable.wisata_bukit_wairinding,
        R.drawable.wisata_danau_kelimutu
    )
    private val handler = Handler(Looper.getMainLooper())
    private val autoSlide = object : Runnable {
        override fun run() {
            if (!isFinishing && ::binding.isInitialized) {
                val next = (binding.landingGallery.currentItem + 1) % images.size
                binding.landingGallery.setCurrentItem(next, true)
                handler.postDelayed(this, 7500L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLandingPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.landingGallery.adapter = LandingGalleryAdapter(images)
        binding.landingGallery.offscreenPageLimit = 1
        // Fade lembut antar foto; swipe manual tetap didukung ViewPager2.
        binding.landingGallery.setPageTransformer { page, position ->
            page.translationX = -position * page.width
            page.alpha = (1f - kotlin.math.abs(position)).coerceIn(0f, 1f)
            page.scaleX = 1f - (0.035f * kotlin.math.abs(position))
            page.scaleY = 1f - (0.035f * kotlin.math.abs(position))
        }
        updateIndicator(0)
        binding.landingGallery.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    updateIndicator(position)
                }
            }
        )

        binding.btnGetStarted.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun updateIndicator(selected: Int) {
        binding.tvPageIndicator.text = buildString {
            repeat(images.size) { index ->
                append(if (index == selected) "●" else "○")
                if (index != images.lastIndex) append("  ")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(autoSlide)
        handler.postDelayed(autoSlide, 7500L)
    }

    override fun onPause() {
        handler.removeCallbacks(autoSlide)
        super.onPause()
    }
}
