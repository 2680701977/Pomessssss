package com.example.helloworld_kotlin

import android.content.Intent//跳转界面用
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.Button
import android.widget.Toast

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_home)//加载刚刚写的有“相框”和导航栏的布局
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //按id寻找XML里写的底部导航栏控件并赋给只读变量
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment?=null
            when(item.itemId){
                R.id.nav_discover -> selectedFragment = DiscoverFragment()//创建发现页对象
                R.id.nav_category -> selectedFragment = CategoryFragment()
                R.id.nav_favorite -> selectedFragment = FavoriteFragment()
                R.id.nav_profile -> selectedFragment = ProfileFragment()
            }
            if (selectedFragment!=null){
                supportFragmentManager.beginTransaction().replace(R.id.fragment_container,selectedFragment).commit()
            }
            true
        }
        if(savedInstanceState==null){
            supportFragmentManager.beginTransaction().replace(R.id.fragment_container,
                DiscoverFragment()).commit()
                //手动点亮导航栏第一个按钮
        }
        }
    }
