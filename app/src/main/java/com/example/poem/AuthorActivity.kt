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

        val authorName = intent.getStringExtra("author_name") ?: ""

        val allPoems = PoemRepository.getPoems(this)
        val works = allPoems.filter { it.author == authorName }
        val bio = works.firstOrNull()?.authorIntro ?: ""


        findViewById<TextView>(R.id.textAuthorName).text = authorName
        findViewById<TextView>(R.id.textAuthorDynasty).text =
            works.firstOrNull()?.dynasty ?: ""

        findViewById<TextView>(R.id.textAuthorBio).text =
            if (bio.isEmpty()) "暂无作者简介" else bio

        findViewById<TextView>(R.id.textWorksTitle).text =
            "作品（${works.size}）"


        val list = findViewById<RecyclerView>(R.id.authorPoemList)
        list.layoutManager = LinearLayoutManager(this)
        list.isNestedScrollingEnabled = false
        list.adapter = PoemAdapter(works) { poem ->
            val intent = Intent(this, PoemDetailActivity::class.java)
            intent.putExtra("poem_id", poem.id)
            startActivity(intent)
        }


        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }
}