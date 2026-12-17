package com.example.poem

import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.adapter.AchievementAdapter
import com.example.poem.data.AchievementRepository
import com.example.poem.data.UserManager
import com.example.poem.model.Achievement
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat

class AchievementActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_achievement)


        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }


        val username = UserManager(this).getCurrentUser()


        val achievements = AchievementRepository.getAchievements(this, username)


        showAchievementGroups(achievements)


        val unlockedCount = countUnlocked(achievements)
        showRank(unlockedCount)
    }

    // 按分类显示成就
    private fun showAchievementGroups(achievements: List<Achievement>) {

        val container = findViewById<LinearLayout>(R.id.achievementContainer)
        container.removeAllViews()


        val grouped = LinkedHashMap<String, ArrayList<Achievement>>()

        for (achievement in achievements) {

            var list = grouped[achievement.category]

            if (list == null) {
                list = ArrayList<Achievement>()
                grouped[achievement.category] = list
            }

            list.add(achievement)
        }

        var index = 0

        for ((category, list) in grouped) {

            index = index + 1


            val header = TextView(this)
            header.text = chineseNumber(index) + "、" + category
            header.textSize = 20f
            header.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            header.setTypeface(null, Typeface.BOLD)
            header.setPadding(dp(16), dp(16), dp(16), dp(8))
            container.addView(header)


            val recycler = RecyclerView(this)
            recycler.layoutManager = LinearLayoutManager(this)
            recycler.isNestedScrollingEnabled = false
            recycler.adapter = AchievementAdapter(list)
            recycler.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            container.addView(recycler)
        }
    }


    private fun chineseNumber(number: Int): String {
        val names = arrayOf("零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十")

        if (number >= 0 && number <= 10) {
            return names[number]
        }

        return number.toString()
    }


    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }


    private fun countUnlocked(achievements: List<Achievement>): Int {
        var count = 0
        for (achievement in achievements) {
            if (achievement.isUnlocked) {
                count = count + 1
            }
        }
        return count
    }

    // 根据解锁数量，显示段位、进度、评语
    private fun showRank(count: Int) {

        val level: String
        val rankName: String
        val comment: String

        if (count >= 15) {
            level = "Lv.7"
            rankName = "诗仙/诗圣"
            comment = "登峰造极，天下无双。剑气纵横三万里，诗词盖压古与今！诗友已达羽化登仙之境，快哉快哉，这天下已是你的了！在此，小生封你为新一代诗词之王！前面的世界，以后再来探索吧！"
        } else if (count >= 13) {
            level = "Lv.6"
            rankName = "大文豪"
            comment = "才高八斗，学富五车。诗友如今乃是诗词界的泰山北斗，噫吁嚱！竟有如此神通，小生只能五体投地！"
        } else if (count >= 11) {
            level = "Lv.5"
            rankName = "进士"
            comment = "才华横溢，出口成章。诗友已登大雅之堂，连那翰林院的学士见了你，都得道一句：妙哉，此乃天意！"
        } else if (count >= 8) {
            level = "Lv.4"
            rankName = "举人"
            comment = "腹有诗书气自华。诗友如今这气质，早已脱胎换骨。阁下所为，甚合我意，当浮一大白！"
        } else if (count >= 5) {
            level = "Lv.3"
            rankName = "秀才"
            comment = "小试牛刀，初露锋芒。如今走在街上，也能摇头晃脑作诗几首。诗友读几卷诗书！"
        } else if (count >= 2) {
            level = "Lv.2"
            rankName = "蒙童"
            comment = "略识之无，尚需精进。与诗友共同品诗的日子，小生已略懂诗词皮毛。若遇佳作，定要拉着诗友共赴红尘，论道逍遥！"
        } else {
            level = "Lv.1"
            rankName = "白丁"
            comment = "江湖小白，初入诗门。诗友莫慌，长安城的繁华与诗词的浩瀚，就让小生来与你共赏。"
        }

        findViewById<TextView>(R.id.textRankName).text = "$level $rankName"
        findViewById<TextView>(R.id.textRankProgress).text = "$count / 17"
        findViewById<TextView>(R.id.textRankComment).text = comment

        val progressBar = findViewById<ProgressBar>(R.id.progressAchievement)
        progressBar.max = 17
        progressBar.progress = count
    }
}