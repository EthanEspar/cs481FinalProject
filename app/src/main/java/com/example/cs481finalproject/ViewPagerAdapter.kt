package com.example.cs481finalproject

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(activity: FragmentActivity, private val tabFrags: List<Fragment>) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = tabFrags.size

    override fun createFragment(position: Int): Fragment {
        return tabFrags[position]
    }
}