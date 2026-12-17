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
import kotlin.random.Random

class DiscoverFragment : Fragment() {


    private val visibleCounts = mutableMapOf<String, Int>()

    private val initialSize = 5


    private val stepSize = 10


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_discover, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showDailyCards(view)
        showPoemList(view)
    }

    // 每日精选卡片

    private fun showDailyCards(view: View) {

        val container = view.findViewById<LinearLayout>(R.id.dailyContainer)
        val inflater = LayoutInflater.from(requireContext())


        val screenWidth = resources.displayMetrics.widthPixels


        val contentWidth = screenWidth - dp(12)


        val cardWidth = contentWidth / 2 - dp(4)

        for (poem in getDailyPoems()) {

            val card = inflater.inflate(R.layout.item_daily_card, container, false)


            val params = LinearLayout.LayoutParams(cardWidth, dp(170))
            params.setMargins(dp(2), dp(8), dp(2), dp(8))
            card.layoutParams = params


            val quote = makeQuote(poem.content)
            card.findViewById<TextView>(R.id.textQuote).text = quote


            card.findViewById<TextView>(R.id.textAuthor).text =
                "——[${poem.dynasty}] ${poem.author}"


            card.findViewById<TextView>(R.id.textTitle).text = "《${poem.title}》"

            card.setOnClickListener {
                openDetail(poem)
            }

            container.addView(card)
        }
    }


    private fun makeQuote(content: String): String {

        val sentences = ArrayList<String>()
        var current = ""

        for (ch in content) {


            if (ch == '\n') {
                continue
            }

            current = current + ch


            if (ch == '，' || ch == '。' || ch == '！' || ch == '？' || ch == '；') {
                if (current.isNotBlank()) {
                    sentences.add(current.trim())
                }
                current = ""
            }
        }


        if (current.isNotBlank()) {
            sentences.add(current.trim())
        }


        val result = ArrayList<String>()
        var i = 0
        while (i < sentences.size && i < 2) {
            result.add(sentences[i])
            i = i + 1
        }

        return result.joinToString("\n")
    }




    private fun showPoemList(view: View) {


        val container = view.findViewById<LinearLayout>(R.id.classicContainer)
        container.removeAllViews()


        val groupedPoems = getSortedPoems().groupBy { it.genre }

        for ((genre, poems) in groupedPoems) {


            val titleView = layoutInflater.inflate(R.layout.item_section_title, container, false)
            titleView.findViewById<TextView>(R.id.textSectionTitle).text = genre
            container.addView(titleView)


            val limit = visibleCounts[genre] ?: initialSize
            val showList = poems.take(limit)


            val recycler = RecyclerView(requireContext())
            recycler.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            recycler.layoutManager = LinearLayoutManager(requireContext())

            recycler.isNestedScrollingEnabled = false

            recycler.adapter = PoemAdapter(showList) { poem ->
                openDetail(poem)
            }
            container.addView(recycler)


            if (limit < poems.size) {

                val moreView = layoutInflater
                    .inflate(R.layout.item_expand_more, container, false) as TextView


                moreView.text = "点击展开更多（还有 ${poems.size - limit} 首）"

                moreView.setOnClickListener {

                    val current = visibleCounts[genre] ?: initialSize

                    visibleCounts[genre] = minOf(current + stepSize, poems.size)


                    showPoemList(view)
                }

                container.addView(moreView)
            }


            val divider = View(requireContext())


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


    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }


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

    // 今日精选
    private fun getDailyPoems(): List<Poem> {

        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val random = Random(dayOfYear)

        return PoemRepository.getPoems(requireContext()).shuffled(random).take(5)
    }


    private fun openDetail(poem: Poem) {
        val intent = Intent(requireContext(), PoemDetailActivity::class.java)
        intent.putExtra("poem_id", poem.id)
        startActivity(intent)
    }
}