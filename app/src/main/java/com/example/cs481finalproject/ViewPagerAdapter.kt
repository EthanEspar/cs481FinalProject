package com.example.cs481finalproject

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * Adapter managing the tab fragments (CurrencyTab, HistoryTab, ReceiptsTab) for ViewPager2 in MVC architecture.
 */
class ViewPagerAdapter(
    activity: FragmentActivity,
    private val tabFrags: List<Fragment>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = tabFrags.size

    override fun createFragment(position: Int): Fragment = tabFrags[position]
}
