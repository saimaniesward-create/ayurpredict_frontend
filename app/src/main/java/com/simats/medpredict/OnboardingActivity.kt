package com.simats.medpredict

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val dotsIndicator = findViewById<TabLayout>(R.id.dotsIndicator)
        val btnNext = findViewById<Button>(R.id.btnNext)

        val layouts = listOf(
            R.layout.onboarding_screen_1,
            R.layout.onboarding_screen_2,
            R.layout.onboarding_screen_3
        )

        val adapter = OnboardingViewPagerAdapter(layouts)
        viewPager.adapter = adapter

        TabLayoutMediator(dotsIndicator, viewPager) { _, _ -> }.attach()

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == layouts.size - 1) {
                    btnNext.text = "Get Started"
                } else {
                    btnNext.text = "Next"
                }
            }
        })

        btnNext.setOnClickListener {
            if (viewPager.currentItem == layouts.size - 1) {
                startActivity(Intent(this, SubscriptionActivity::class.java))
                finish()
            } else {
                viewPager.currentItem++
            }
        }
    }
}
