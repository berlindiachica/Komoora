package com.example.komoora.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.komoora.adapter.TutorialFragmentAdapter
import com.example.komoora.databinding.ActivityTutorialBinding
import com.example.komoora.fragment.Tutorial1Fragment
import com.example.komoora.fragment.Tutorial2Fragment
import com.example.komoora.fragment.Tutorial3Fragment

class TutorialActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragmentsList = listOf(
            Tutorial1Fragment(),
            Tutorial2Fragment(),
            Tutorial3Fragment()
        )

        val adapter = TutorialFragmentAdapter(this, fragmentsList)

        binding.tutorialViewPager.adapter = adapter

        binding.dotIndicator.attachTo(binding.tutorialViewPager)

        binding.btnTutorialSkip.setOnClickListener { finish() }
        binding.btnTutorialNext.setOnClickListener {
            val next = binding.tutorialViewPager.currentItem + 1
            if (next < fragmentsList.size) {
                binding.tutorialViewPager.currentItem = next
            } else {
                finish()
            }
        }
        binding.tutorialViewPager.registerOnPageChangeCallback(
            object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    binding.btnTutorialNext.text =
                        if (position == fragmentsList.lastIndex) "Mulai Jelajah" else "Lanjutkan"
                    binding.btnTutorialSkip.visibility =
                        if (position == fragmentsList.lastIndex) android.view.View.INVISIBLE
                        else android.view.View.VISIBLE
                }
            }
        )
    }
}