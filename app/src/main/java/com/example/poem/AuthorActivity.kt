package com.example.poem

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.adapter.PoemAdapter
import com.example.poem.data.PoemRepository

class AuthorActivity : AppCompatActivity(){
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_author)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        // 接收作者名
        val authorName = intent.getStringExtra("author_name") ?: ""
        // 从全部诗词里筛出同作者的作品
        val allPoems = PoemRepository.getPoems(this)
        val works = allPoems.filter { it.author == authorName }
        // 作者简介：取该作者任意一首诗的 authorIntro
        val bio = works.firstOrNull()?.authorIntro ?: ""

        // 填界面
        findViewById<TextView>(R.id.textAuthorName).text = authorName
        findViewById<TextView>(R.id.textAuthorDynasty).text =
            works.firstOrNull()?.dynasty ?: ""

        findViewById<TextView>(R.id.textAuthorBio).text =
            if (bio.isEmpty()) "暂无作者简介" else bio

        findViewById<TextView>(R.id.textWorksTitle).text =
            "作品（${works.size}）"

        // 作品列表
        val list = findViewById<RecyclerView>(R.id.authorPoemList)
        list.layoutManager = LinearLayoutManager(this)
        list.isNestedScrollingEnabled = false
        list.adapter = PoemAdapter(works) { poem ->
            val intent = Intent(this, PoemDetailActivity::class.java)
            intent.putExtra("poem_id", poem.id)
            startActivity(intent)
        }

        // 返回
        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }
}