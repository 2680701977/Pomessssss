package com.example.poem

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoriteFragment : Fragment() {
    //加载布局
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_favorite, container, false)
    }
    //每次回到收藏界面都重新读一遍收藏
    override fun onResume() {
        super.onResume()
        showFavorites()
    }
    //读取收藏并显示
    private fun showFavorites() {

        // 拿到当前页面的根布局；没创建好就直接返回
        val root = view ?: return

        // 当前登录用户
        val userName = UserManager(requireContext()).getCurrentUser()

        // 和详情页用同一个存储文件
        val storage = requireContext()
            .getSharedPreferences("UserData", Context.MODE_PRIVATE)

        // 从全部诗里筛选：收藏键为 true 的那些
        val favorites = PoemData.poems.filter { poem ->
            // 键名必须和详情页里写的一模一样
            storage.getBoolean("favorite_${userName}_${poem.title}", false)
        }

        // 找到列表和空状态文字
        val list = root.findViewById<RecyclerView>(R.id.favoriteList)
        val emptyText = root.findViewById<TextView>(R.id.textEmpty)

        // 没有收藏：隐藏列表，显示提示
        if (favorites.isEmpty()) {
            list.visibility = View.GONE
            emptyText.visibility = View.VISIBLE
        } else {
            // 有收藏：显示列表，隐藏提示
            list.visibility = View.VISIBLE
            emptyText.visibility = View.GONE
        }

        // 设置列表的排列方式和适配器
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = PoemAdapter(favorites) { poem ->
            // 点击卡片 → 打开详情页
            val intent = Intent(requireContext(), PoemDetailActivity::class.java)
            intent.putExtra("poem_title", poem.title)
            startActivity(intent)
        }
    }
}