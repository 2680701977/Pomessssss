package com.example.poem

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.adapter.ExcerptAdapter
import com.example.poem.adapter.ExcerptItem
import com.example.poem.data.PoemRepository
import com.example.poem.data.UserManager

class ExcerptActivity : AppCompatActivity() {

    private lateinit var allItems: List<ExcerptItem>
    private lateinit var list: RecyclerView
    private lateinit var empty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_excerpt)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val username = UserManager(this).getCurrentUser()
        val storage = getSharedPreferences("UserData", MODE_PRIVATE)
        val poems = PoemRepository.getPoems(this)

        // 找出所有写过摘录的诗
        allItems = poems.mapNotNull { poem ->

            val note = storage.getString("note_${username}_${poem.id}", "") ?: ""
            if (note.isBlank()) {
                null
            } else {
                val date = storage.getString("note_date_${username}_${poem.id}", "") ?: ""
                ExcerptItem(poem, note, date)
            }
        }.sortedWith(
            // 有日期的排前面，日期新的在上面；没有日期的排最后
            compareByDescending<ExcerptItem> { it.date.isNotEmpty() }
                .thenByDescending { it.date }
        )

        list = findViewById(R.id.excerptList)
        empty = findViewById(R.id.textEmpty)

        list.layoutManager = LinearLayoutManager(this)

        show(allItems)

        // 搜索
        findViewById<EditText>(R.id.searchInput).addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun afterTextChanged(s: Editable?) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val keyword = s.toString().trim()

                    if (keyword.isEmpty()) {
                        show(allItems)
                    } else {
                        show(allItems.filter { item ->
                            item.content.contains(keyword) ||
                                    item.poem.title.contains(keyword) ||
                                    item.poem.author.contains(keyword)
                        })
                    }
                }
            }
        )

        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }

    private fun show(items: List<ExcerptItem>) {
        list.adapter = ExcerptAdapter(items) { poem ->
            val intent = Intent(this, PoemDetailActivity::class.java)
            intent.putExtra("poem_id", poem.id)
            startActivity(intent)
        }

        empty.visibility = if (items.isEmpty()) TextView.VISIBLE else TextView.GONE
    }
}