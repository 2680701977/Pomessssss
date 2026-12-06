package com.example.poem.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.R
import com.example.poem.model.Poem

// 一条历史记录：哪首诗 + 什么时候读的
data class HistoryItem(val poem: Poem, val time: String)

class HistoryAdapter(
    private val items: List<HistoryItem>,
    private val onClick: (Poem) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.Holder>() {

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.textHistoryTitle)
        val author: TextView = itemView.findViewById(R.id.textHistoryAuthor)
        val line: TextView = itemView.findViewById(R.id.textHistoryLine)
        val date: TextView = itemView.findViewById(R.id.textHistoryDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val poem = item.poem

        holder.title.text = poem.title
        holder.author.text = "${poem.dynasty} · ${poem.author}"

        // 正文第一行，放不下自动省略
        holder.line.text = poem.content
            .lines()
            .firstOrNull { it.isNotBlank() } ?: ""

        holder.date.text = item.time

        holder.itemView.setOnClickListener {
            onClick(poem)
        }
    }

    override fun getItemCount(): Int = items.size
}