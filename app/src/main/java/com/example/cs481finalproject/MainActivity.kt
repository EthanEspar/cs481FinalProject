package com.example.cs481finalproject

import android.content.res.Resources
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.cs481finalproject.controller.CurrencyController
import com.example.cs481finalproject.databinding.ActivityMainBinding
import com.example.cs481finalproject.model.ConversionResult
import com.example.cs481finalproject.view.CurrencyView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.example.cs481finalproject.repository.AccountRepository

class MainActivity : AppCompatActivity() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private val accountRepository = AccountRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Only logged-in users may see the converter
        if (!accountRepository.isLoggedIn(this)) {
            goToLogin()
            return
        }

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        tvWelcome.text = getString(R.string.welcome_user, accountRepository.getLoggedInUser(this))
        btnLogout.setOnClickListener {
            accountRepository.logout(this)
            goToLogin()
        }

        // based on https://www.geeksforgeeks.org/android/how-to-implement-tablayout-with-icon-in-android/
        // Initialize views
        tabLayout = findViewById(R.id.tab_layout) // shows the tabs/titles
        viewPager = findViewById(R.id.view_pager) // shows the fragments for each tab

        // get tabs and tab titles
        val res: Resources = resources
        val tabTitles = res.getStringArray(R.array.tab_titles)
        val tabFrags = listOf(CurrencyTab(), WeatherTab(), NewsTab())

        // Set up ViewPager2 with the adapter
        viewPager.adapter = ViewPagerAdapter(this, tabFrags)

        // Connect the TabLayout with the ViewPager2 using a TabLayoutMediator
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabTitles[position]
//            tab.icon = ContextCompat.getDrawable(this, tabIcons[position])
        }.attach()
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
