package com.example.poem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PoemAdapter(
    private val poems: List<Poem>,
    private val onPoemClick: (Poem) -> Unit
) : RecyclerView.Adapter<PoemAdapter.PoemViewHolder>() {

    class PoemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.textTitle)
        val authorText: TextView = itemView.findViewById(R.id.textAuthor)
        val contentText: TextView = itemView.findViewById(R.id.textContent)

        // 4 个标签
        val genreTag: TextView = itemView.findViewById(R.id.tagDynasty)   // 文体
        val formatTag: TextView = itemView.findViewById(R.id.tagStyle)   // 体裁
        val themeTag: TextView = itemView.findViewById(R.id.tagTheme)    // 题材
        val levelTag: TextView = itemView.findViewById(R.id.tagLevel)    // 学段
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PoemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_poem, parent, false)
        return PoemViewHolder(view)
    }

    override fun onBindViewHolder(holder: PoemViewHolder, position: Int) {
        val poem = poems[position]

        holder.titleText.text = poem.title
        holder.authorText.text = "[${poem.dynasty}] ${poem.author}"
        holder.contentText.text = poem.content

        // 文体、体裁、第一个题材、第一个学段
        holder.genreTag.text = poem.genre
        holder.formatTag.text = poem.format
        holder.themeTag.text = poem.themes.firstOrNull() ?: ""
        holder.levelTag.text = poem.levels.firstOrNull() ?: ""

        holder.genreTag.visibility = if (poem.genre.isEmpty()) View.GONE else View.VISIBLE
        holder.formatTag.visibility = if (poem.format.isEmpty()) View.GONE else View.VISIBLE
        holder.themeTag.visibility = if (poem.themes.isEmpty()) View.GONE else View.VISIBLE
        holder.levelTag.visibility = if (poem.levels.isEmpty()) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener {
            onPoemClick(poem)
        }
    }

    override fun getItemCount(): Int {
        return poems.size
    }
}