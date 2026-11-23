package com.example.poem

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar
import kotlin.random.Random
import android.content.Intent

class DiscoverFragment : Fragment() {

    // 创建界面：把 fragment_discover.xml 加载成 View
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_discover, container, false)
    }

    // 界面创建好之后：填数据、设点击
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showDailyCards(view)   // 显示上面的横向卡片
        showPoemList(view)     // 显示下面的纵向列表
    }

    // 第 1 块：每日精选卡片（横向 5 张）

    private fun showDailyCards(view: View) {
        // 找到横向卡片要放进去的容器
        val container = view.findViewById<LinearLayout>(R.id.dailyContainer)

        // 布局加载器：用来把 item_daily_card.xml 变成 View
        val inflater = LayoutInflater.from(requireContext())

        // 取出今天要展示的 5 首诗
        for (poem in getDailyPoems()) {
            // 加载一张卡片（false = 先不自动加到容器）
            val card = inflater.inflate(R.layout.item_daily_card, container, false)
            // 代表诗句：取正文的前两行
            val quote = poem.content.lines().take(2).joinToString("\n")
            card.findViewById<TextView>(R.id.textQuote).text = quote
            // 作者：拼成 "——[唐] 李白"
            card.findViewById<TextView>(R.id.textAuthor).text =
                "——[${poem.dynasty}] ${poem.author}"
            // 作品名：加书名号
            card.findViewById<TextView>(R.id.textTitle).text = "《${poem.title}》"
            // 点击卡片 → 打开详情
            card.setOnClickListener {
                openDetail(poem)
            }
            // 把这张卡片加到横向容器里
            container.addView(card)
        }
    }


    // 第 2 块：诗词列表（纵向）

    private fun showPoemList(view: View) {
        // 找到 RecyclerView
        val list = view.findViewById<RecyclerView>(R.id.poemList)
        // 设置"怎么排列"：LinearLayoutManager = 一条一条竖着排
        list.layoutManager = LinearLayoutManager(requireContext())
        // 设置适配器：把全部诗交给 PoemAdapter，并告诉它点击后做什么
        list.adapter = PoemAdapter(PoemData.poems) { poem ->
            openDetail(poem)
        }
    }


    // 取"今日精选"：每天固定 5 首，第二天自动换一批

    private fun getDailyPoems(): List<Poem> {

        // 取今天的"一年中的第几天"
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        // 用这一天当随机种子：同一天打开多次，结果都一样
        val random = Random(dayOfYear)
        // 打乱顺序，取前 5 首
        return PoemData.poems.shuffled(random).take(5)
    }

    // 打开详情页，把诗词标题传过去
    private fun openDetail(poem: Poem) {
        // 去详情页
        val intent = Intent(requireContext(), PoemDetailActivity::class.java)
        // 把标题放进 Intent，键名 "poem_title"
        intent.putExtra("poem_title", poem.title)
        // 启动详情页
        startActivity(intent)
    }
}