package com.example.poem.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.R
import com.example.poem.model.Poem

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

        // 先收集标签
        val tags = ArrayList<String>()

        addTag(tags, poem.genre)
        addTag(tags, poem.format)

        for (theme in poem.themes) {
            addTag(tags, theme)
        }

        for (level in poem.levels) {
            addTag(tags, level)
        }

        for (collection in poem.collections) {
            addTag(tags, collection)
        }

        // 只取前 4 个
        val tagViews = arrayOf(
            holder.genreTag,
            holder.formatTag,
            holder.themeTag,
            holder.levelTag
        )

        for (i in 0..3) {
            if (i < tags.size) {
                tagViews[i].text = tags[i]
                tagViews[i].visibility = View.VISIBLE
            } else {
                tagViews[i].text = ""
                tagViews[i].visibility = View.GONE
            }
        }

        holder.itemView.setOnClickListener {
            onPoemClick(poem)
        }
    }

    override fun getItemCount(): Int {
        return poems.size
    }

    private fun addTag(list: ArrayList<String>, tag: String) {
        if (tag.isNotEmpty() && !list.contains(tag)) {
            list.add(tag)
        }
    }
}