package com.example.poem

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.poem.data.PoemRepository
import com.example.poem.ui.CategoryFragment
import com.example.poem.ui.DiscoverFragment
import com.example.poem.ui.FavoriteFragment
import com.example.poem.ui.ProfileFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // 同步加载诗词（第一次会停顿 1~3 秒）
        PoemRepository.getPoems(applicationContext)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        bottomNav.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment? = null

            when (item.itemId) {
                R.id.nav_discover -> selectedFragment = DiscoverFragment()
                R.id.nav_category -> selectedFragment = CategoryFragment()
                R.id.nav_favorite -> selectedFragment = FavoriteFragment()
                R.id.nav_profile -> selectedFragment = ProfileFragment()
            }

            if (selectedFragment != null) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .commit()
            }
            true
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DiscoverFragment())
                .commit()
        }
    }
}