package com.simats.medpredict

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class GuidanceViewPagerAdapter(
    fragmentActivity: FragmentActivity,
    private val recommendations: DoshaRecommendation?
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> FoodPlanFragment.newInstance(recommendations?.food ?: emptyList())
            1 -> HerbalFragment.newInstance(recommendations?.herbs ?: emptyList())
            2 -> LifestyleFragment.newInstance(recommendations?.lifestyle ?: emptyList())
            3 -> YogaFragment.newInstance(recommendations?.yoga ?: emptyList())
            else -> throw IllegalStateException("Invalid position: $position")
        }
    }
}
