package com.example.poem.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.PoemDetailActivity
import com.example.poem.R
import com.example.poem.adapter.PoemAdapter
import com.example.poem.data.PoemRepository
import com.example.poem.model.Poem
import java.util.Calendar
import kotlin.collections.iterator
import kotlin.random.Random
import kotlin.text.iterator

class DiscoverFragment : Fragment() {

    // 每个文体当前显示多少条，例如 ["诗" -> 50]
    private val visibleCounts = mutableMapOf<String, Int>()

    private val initialSize = 5

    // 每次点击"展开更多"增加多少条
    private val stepSize = 10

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

        showDailyCards(view)   // 每日精选卡片
        showPoemList(view)     // 分组诗词列表
    }

    // 第 1 块：每日精选卡片（横向 5 张）

    private fun showDailyCards(view: View) {

        val container = view.findViewById<LinearLayout>(R.id.dailyContainer)
        val inflater = LayoutInflater.from(requireContext())

        // 屏幕宽度
        val screenWidth = resources.displayMetrics.widthPixels

        // 去掉左右各 6dp 的 padding
        val contentWidth = screenWidth - dp(12)

        // 一张卡片占一半，再减去左右各 2dp 的间距
        val cardWidth = contentWidth / 2 - dp(4)

        for (poem in getDailyPoems()) {

            val card = inflater.inflate(R.layout.item_daily_card, container, false)

            // 关键：宽度 = 半屏，左右各留 10dp 空隙
            val params = LinearLayout.LayoutParams(cardWidth, dp(170))
            params.setMargins(dp(2), dp(8), dp(2), dp(8))
            card.layoutParams = params

            // 把诗句按标点拆开，一句一行
            val quote = makeQuote(poem.content)
            card.findViewById<TextView>(R.id.textQuote).text = quote

            // 作者
            card.findViewById<TextView>(R.id.textAuthor).text =
                "——[${poem.dynasty}] ${poem.author}"

            // 标题
            card.findViewById<TextView>(R.id.textTitle).text = "《${poem.title}》"

            card.setOnClickListener {
                openDetail(poem)
            }

            container.addView(card)
        }
    }

    // 把 "九州生气恃风雷，万马齐喑究可哀。" 拆成两行
    private fun makeQuote(content: String): String {

        val sentences = ArrayList<String>()
        var current = ""

        for (ch in content) {

            // 换行不要
            if (ch == '\n') {
                continue
            }

            current = current + ch

            // 遇到标点，一句结束
            if (ch == '，' || ch == '。' || ch == '！' || ch == '？' || ch == '；') {
                if (current.isNotBlank()) {
                    sentences.add(current.trim())
                }
                current = ""
            }
        }

        // 最后没有标点的部分
        if (current.isNotBlank()) {
            sentences.add(current.trim())
        }

        // 只取前两句
        val result = ArrayList<String>()
        var i = 0
        while (i < sentences.size && i < 2) {
            result.add(sentences[i])
            i = i + 1
        }

        return result.joinToString("\n")
    }


    // 第 2 块：按文体分组的诗词列表

    private fun showPoemList(view: View) {

        // 找到容器，每次重绘前先清空
        val container = view.findViewById<LinearLayout>(R.id.classicContainer)
        container.removeAllViews()

        // 按文体分组（保持 诗 → 词 → 曲 的顺序）
        val groupedPoems = getSortedPoems().groupBy { it.genre }

        for ((genre, poems) in groupedPoems) {

            // ---------- 1. 小标题 ----------
            val titleView = layoutInflater.inflate(R.layout.item_section_title, container, false)
            titleView.findViewById<TextView>(R.id.textSectionTitle).text = genre
            container.addView(titleView)

            // ---------- 2. 这一组当前显示多少条 ----------
            // 没点过就用初始值，点过就用记录的值
            val limit = visibleCounts[genre] ?: initialSize
            val showList = poems.take(limit)

            // 动态创建一个 RecyclerView 放这一组的卡片
            val recycler = RecyclerView(requireContext())
            recycler.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            recycler.layoutManager = LinearLayoutManager(requireContext())

            // 外层已经有 NestedScrollView 在滚动，这里关掉自己的滚动
            recycler.isNestedScrollingEnabled = false

            recycler.adapter = PoemAdapter(showList) { poem ->
                openDetail(poem)
            }
            container.addView(recycler)

            // ---------- 3. 还没显示完：显示"点击展开更多" ----------
            if (limit < poems.size) {

                // item_expand_more 的根布局就是 TextView，直接转成 TextView
                val moreView = layoutInflater
                    .inflate(R.layout.item_expand_more, container, false) as TextView

                // 顺便告诉用户还剩多少首
                moreView.text = "点击展开更多（还有 ${poems.size - limit} 首）"

                moreView.setOnClickListener {
                    // 当前显示条数
                    val current = visibleCounts[genre] ?: initialSize

                    // 每次加 10，但不能超过这一组的总数
                    visibleCounts[genre] = minOf(current + stepSize, poems.size)

                    // 重新画列表
                    showPoemList(view)
                }

                container.addView(moreView)
            }

            // ---------- 4. 虚线分隔 ----------
            val divider = View(requireContext())

            // 虚线在硬件加速下可能画不出来，强制用软件渲染
            divider.setLayerType(View.LAYER_TYPE_SOFTWARE, null)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(2)          // 高度改成 2dp，给线留出空间
            )
            params.setMargins(dp(20), dp(8), dp(20), dp(8))
            divider.layoutParams = params
            divider.setBackgroundResource(R.drawable.divider_dashed)
            container.addView(divider)
        }
    }

    // dp 转像素
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    // 按 诗 → 词 → 曲 → 文 → 赋 排序
    private fun getSortedPoems(): List<Poem> {

        val genreOrder = mapOf(
            "诗" to 0,
            "词" to 1,
            "曲" to 2,
            "文" to 3,
            "赋" to 4
        )

        return PoemRepository.getPoems(requireContext()).sortedBy { poem ->
            genreOrder[poem.genre] ?: 99
        }
    }

    // 今日精选：每天固定 5 首
    private fun getDailyPoems(): List<Poem> {

        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val random = Random(dayOfYear)

        return PoemRepository.getPoems(requireContext()).shuffled(random).take(5)
    }

    // 打开详情页
    private fun openDetail(poem: Poem) {
        val intent = Intent(requireContext(), PoemDetailActivity::class.java)
        intent.putExtra("poem_id", poem.id)
        startActivity(intent)
    }
}