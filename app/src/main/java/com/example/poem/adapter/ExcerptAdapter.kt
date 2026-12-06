package com.example.poem.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.R
import com.example.poem.model.Poem

// 一条摘录：哪首诗 + 摘抄内容 + 日期
data class ExcerptItem(
    val poem: Poem,
    val content: String,
    val date: String
)

class ExcerptAdapter(
    private val items: List<ExcerptItem>,
    private val onClick: (Poem) -> Unit
) : RecyclerView.Adapter<ExcerptAdapter.Holder>() {

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val date: TextView = itemView.findViewById(R.id.textExcerptDate)
        val content: TextView = itemView.findViewById(R.id.textExcerptContent)
        val title: TextView = itemView.findViewById(R.id.textExcerptTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_excerpt, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]

        holder.date.text = if (item.date.isEmpty()) {
            "摘录于 未知日期"
        } else {
            "摘录于 ${item.date}"
        }

        holder.content.text = item.content

        holder.title.text = "《${item.poem.title}》/ ${item.poem.author}"

        holder.itemView.setOnClickListener {
            onClick(item.poem)
        }
    }

    override fun getItemCount(): Int = items.size
}