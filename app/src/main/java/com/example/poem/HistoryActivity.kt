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


    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {

        val userManager = UserManager(this)
        val username = userManager.getCurrentUser()
        val records = userManager.getHistory(username)

        val poemsById = PoemRepository.getPoems(this).associateBy { it.id }

        val items = records.mapNotNull { record ->
            val poem = poemsById[record.poemId] ?: return@mapNotNull null
            HistoryItem(poem, record.time)
        }

        list.adapter = HistoryAdapter(items) { poem ->
            val intent = Intent(this, PoemDetailActivity::class.java)
            intent.putExtra("poem_id", poem.id)
            startActivity(intent)
        }

        empty.visibility = if (items.isEmpty()) TextView.VISIBLE else TextView.GONE
    }
}