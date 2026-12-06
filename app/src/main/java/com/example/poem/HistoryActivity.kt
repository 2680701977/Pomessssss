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
import com.example.poem.adapter.HistoryAdapter
import com.example.poem.adapter.HistoryItem
import com.example.poem.data.PoemRepository
import com.example.poem.data.UserManager

class HistoryActivity : AppCompatActivity() {

    private lateinit var list: RecyclerView
    private lateinit var empty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_history)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        list = findViewById(R.id.historyList)
        empty = findViewById(R.id.textEmpty)

        list.layoutManager = LinearLayoutManager(this)

        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }

    // 每次回到这个页面都会执行
    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {

        val username = UserManager(this).getCurrentUser()

        val raw = getSharedPreferences("UserData", MODE_PRIVATE)
            .getString("history_$username", "") ?: ""

        val poemsById = PoemRepository.getPoems(this).associateBy { it.id }

        val items = raw.lines().mapNotNull { line ->
            if (line.isBlank()) return@mapNotNull null

            val parts = line.split("|", limit = 2)
            if (parts.size < 2) return@mapNotNull null

            val poem = poemsById[parts[0]] ?: return@mapNotNull null
            HistoryItem(poem, parts[1])
        }

        list.adapter = HistoryAdapter(items) { poem ->
            val intent = Intent(this, PoemDetailActivity::class.java)
            intent.putExtra("poem_id", poem.id)
            startActivity(intent)
        }

        empty.visibility = if (items.isEmpty()) TextView.VISIBLE else TextView.GONE
    }
}