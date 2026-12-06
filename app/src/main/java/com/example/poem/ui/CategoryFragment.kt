package com.example.poem.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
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
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class CategoryFragment : Fragment() {

    // 全部诗词
    private lateinit var allPoems: List<Poem>

    // 界面控件
    private lateinit var searchInput: EditText
    private lateinit var resultList: RecyclerView
    private lateinit var resultCountText: TextView
    private lateinit var emptyText: TextView
    private lateinit var filterContainer: LinearLayout

    // 4 组已选中的标签
    private val selectedGenres = mutableSetOf<String>()
    private val selectedDynasties = mutableSetOf<String>()
    private val selectedThemes = mutableSetOf<String>()
    private val selectedCollections = mutableSetOf<String>()

    // 每一组的 Chip，用于刷新勾选状态
    private class SectionState(
        val selected: MutableSet<String>,
        val allChip: Chip,
        val chips: MutableList<Pair<String, Chip>>
    )

    private val sections = mutableListOf<SectionState>()

    // ===== 数据规则 =====

    private val genreOrder = listOf("诗", "词", "曲", "文", "赋")

    private val dynastyOrder = listOf(
        "唐代", "宋代", "先秦", "两汉", "魏晋",
        "清代", "明代", "南北朝", "五代", "元代"
    )

    private val otherDynasties = setOf("未知", "隋代", "金朝", "近代", "现代")

    private val top20Themes = listOf(
        "写景", "抒情", "婉约", "思念", "写人",
        "生活", "女子", "爱情", "咏物", "抒怀",
        "思乡", "春天", "爱国", "战争", "豪放",
        "送别", "赞美", "哲理", "怀人", "离别"
    )

    private val mainCollections = listOf(
        "唐诗三百首", "诗经", "宋词三百首", "古诗三百首", "乐府",
        "最美", "宋词精选", "早教古诗100首",
        "小学生必背古诗80首", "小学生必背古诗70首"
    )

    // ============================================================
    // 创建界面
    // ============================================================
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        allPoems = PoemRepository.getPoems(requireContext())

        searchInput = view.findViewById(R.id.searchInput)
        resultList = view.findViewById(R.id.resultList)
        resultCountText = view.findViewById(R.id.textResultCount)
        emptyText = view.findViewById(R.id.textEmpty)
        filterContainer = view.findViewById(R.id.filterContainer)

        resultList.layoutManager = LinearLayoutManager(requireContext())

        buildFilters()
        setupSearch()
        applyFilters()
    }

    // ============================================================
    // 生成 4 组筛选 Chip
    // ============================================================
    private fun buildFilters() {

        val genreCounts = allPoems.groupingBy { it.genre }.eachCount()
        val dynastyCounts = allPoems.groupingBy { it.dynasty }.eachCount()

        val themeCounts = HashMap<String, Int>()
        val collectionCounts = HashMap<String, Int>()

        for (poem in allPoems) {
            for (theme in poem.themes) {
                themeCounts[theme] = (themeCounts[theme] ?: 0) + 1
            }
            for (collection in poem.collections) {
                collectionCounts[collection] = (collectionCounts[collection] ?: 0) + 1
            }
        }

        // "其他"的数量
        val otherDynastyCount = allPoems.count { it.dynasty in otherDynasties }

        val otherThemeCount = allPoems.count { poem ->
            poem.themes.none { it in top20Themes }
        }

        val otherCollectionCount = allPoems.count { poem ->
            poem.collections.isEmpty() ||
                    poem.collections.any { it !in mainCollections }
        }

        // 1. 文体
        val genreEntries = genreOrder.map { it to (genreCounts[it] ?: 0) }
        addSection("文体", "#1976D2", genreEntries, selectedGenres)

        // 2. 朝代
        val dynastyEntries = dynastyOrder.map { it to (dynastyCounts[it] ?: 0) } +
                ("其他" to otherDynastyCount)
        addSection("朝代", "#2E7D32", dynastyEntries, selectedDynasties)

        // 3. 题材
        val themeEntries = top20Themes.map { it to (themeCounts[it] ?: 0) } +
                ("其他" to otherThemeCount)
        addSection("题材", "#EF6C00", themeEntries, selectedThemes)

        // 4. 选集
        val collectionEntries = mainCollections.map { it to (collectionCounts[it] ?: 0) } +
                ("其他" to otherCollectionCount)
        addSection("选集", "#7B1FA2", collectionEntries, selectedCollections)
    }

    private fun addSection(
        title: String,
        color: String,
        entries: List<Pair<String, Int>>,
        selected: MutableSet<String>
    ) {
        val section = layoutInflater.inflate(R.layout.item_filter_section, filterContainer, false)

        section.findViewById<TextView>(R.id.textSectionTitle).text = title
        section.findViewById<View>(R.id.viewSectionBar)
            .setBackgroundColor(Color.parseColor(color))

        val chipGroup = section.findViewById<ChipGroup>(R.id.chipGroup)

        // "全部" Chip
        val allChip = createChip(chipGroup, "全部 (${allPoems.size})")
        allChip.isChecked = selected.isEmpty()

        val chipPairs = mutableListOf<Pair<String, Chip>>()
        val state = SectionState(selected, allChip, chipPairs)

        allChip.setOnClickListener {
            selected.clear()
            refreshSection(state)
            applyFilters()
        }
        chipGroup.addView(allChip)

        // 每个标签一个 Chip
        for ((name, count) in entries) {
            val chip = createChip(chipGroup, "$name ($count)")
            chip.isChecked = selected.contains(name)

            chip.setOnClickListener {
                if (selected.contains(name)) {
                    selected.remove(name)
                } else {
                    selected.add(name)
                }
                refreshSection(state)
                applyFilters()
            }

            chipPairs.add(name to chip)
            chipGroup.addView(chip)
        }

        sections.add(state)
        filterContainer.addView(section)
    }

    private fun createChip(group: ChipGroup, text: String): Chip {
        val chip = layoutInflater.inflate(R.layout.item_filter_chip, group, false) as Chip
        chip.text = text
        chip.isCheckable = true
        return chip
    }

    private fun refreshSection(state: SectionState) {
        state.allChip.isChecked = state.selected.isEmpty()
        for ((name, chip) in state.chips) {
            chip.isChecked = state.selected.contains(name)
        }
    }

    // ============================================================
    // 搜索框
    // ============================================================
    private fun setupSearch() {
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // ============================================================
    // 过滤 + 刷新列表
    // ============================================================
    private fun applyFilters() {

        val keyword = searchInput.text.toString().trim()

        val results = allPoems.filter { poem ->

            matchesKeyword(poem, keyword) &&
                    matchesGenre(poem) &&
                    matchesDynasty(poem) &&
                    matchesTheme(poem) &&
                    matchesCollection(poem)
        }

        resultList.adapter = PoemAdapter(results) { poem ->
            openDetail(poem)
        }

        resultCountText.text = "共 ${results.size} 首"
        emptyText.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun matchesKeyword(poem: Poem, keyword: String): Boolean {
        if (keyword.isEmpty()) return true

        return poem.title.contains(keyword) ||
                poem.author.contains(keyword) ||
                poem.content.contains(keyword)
    }

    private fun matchesGenre(poem: Poem): Boolean {
        if (selectedGenres.isEmpty()) return true
        return selectedGenres.contains(poem.genre)
    }

    private fun matchesDynasty(poem: Poem): Boolean {
        if (selectedDynasties.isEmpty()) return true

        if (selectedDynasties.contains(poem.dynasty)) return true

        return selectedDynasties.contains("其他") && poem.dynasty in otherDynasties
    }

    private fun matchesTheme(poem: Poem): Boolean {
        if (selectedThemes.isEmpty()) return true

        for (theme in poem.themes) {
            if (selectedThemes.contains(theme)) return true
        }

        return selectedThemes.contains("其他") &&
                poem.themes.none { it in top20Themes }
    }

    private fun matchesCollection(poem: Poem): Boolean {
        if (selectedCollections.isEmpty()) return true

        for (collection in poem.collections) {
            if (selectedCollections.contains(collection)) return true
        }

        if (selectedCollections.contains("其他")) {
            return poem.collections.isEmpty() ||
                    poem.collections.any { it !in mainCollections }
        }

        return false
    }

    private fun openDetail(poem: Poem) {
        val intent = Intent(requireContext(), PoemDetailActivity::class.java)
        intent.putExtra("poem_id", poem.id)
        startActivity(intent)
    }
}