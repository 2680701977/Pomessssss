package com.example.poem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PoemAdapter(
    private val poems: List<Poem>,              // 要显示的所有诗
    private val onPoemClick: (Poem) -> Unit     // 点击事件：接收一首诗，没有返回值
) : RecyclerView.Adapter<PoemAdapter.PoemViewHolder>() {

    // 把一条卡片里的控件先找好，存起来重复使用
    class PoemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.textTitle)
        val authorText: TextView = itemView.findViewById(R.id.textAuthor)
        val contentText: TextView = itemView.findViewById(R.id.textContent)
        val dynastyTag: TextView = itemView.findViewById(R.id.tagDynasty)
        val styleTag: TextView = itemView.findViewById(R.id.tagStyle)
        val themeTag: TextView = itemView.findViewById(R.id.tagTheme)
    }

    // 创建一条空卡片
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PoemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_poem, parent, false)
        return PoemViewHolder(view)
    }

    // 把第 position 首诗填到卡片上
    override fun onBindViewHolder(holder: PoemViewHolder, position: Int) {
        val poem = poems[position]

        holder.titleText.text = poem.title
        holder.authorText.text = "[${poem.dynasty}] ${poem.author}"
        holder.contentText.text = poem.content
        holder.dynastyTag.text = poem.dynasty
        holder.styleTag.text = poem.style
        holder.themeTag.text = poem.theme

        holder.itemView.setOnClickListener {
            onPoemClick(poem)
        }
    }

    // 一共多少条
    override fun getItemCount(): Int {
        return poems.size
    }
}