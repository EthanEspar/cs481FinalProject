package com.example.cs481finalproject

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * ViewPager2 adapter managing the application's top navigation tabs.
 */
class ViewPagerAdapter(
    activity: FragmentActivity,
    private val tabFrags: List<Fragment>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = tabFrags.size

    override fun createFragment(position: Int): Fragment = tabFrags[position]
}
