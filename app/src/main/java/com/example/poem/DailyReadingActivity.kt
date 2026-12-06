package com.example.poem

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.poem.data.UserManager
import com.example.poem.ui.BarChartView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DailyReadingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_daily_reading)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val userManager = UserManager(this)
        val username = userManager.getCurrentUser()

        // 7 天的标题
        val labels = arrayOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

        // 7 天的数据
        val durations = FloatArray(7)
        val counts = FloatArray(7)

        // 找到本周一
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        var offset = dayOfWeek - Calendar.MONDAY
        if (dayOfWeek == Calendar.SUNDAY) {
            offset = 6
        }

        calendar.add(Calendar.DAY_OF_MONTH, -offset)

        val format = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

        var totalSeconds = 0L
        var totalCount = 0

        // 一天一天读
        for (i in 0..6) {
            val date = format.format(calendar.time)

            val seconds = userManager.getReadSeconds(username, date)
            val count = userManager.getReadCount(username, date)

            totalSeconds = totalSeconds + seconds
            totalCount = totalCount + count

            // 秒换成小时
            durations[i] = seconds / 3600f
            counts[i] = count.toFloat()

            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        findViewById<TextView>(R.id.textTotalMinutes).text =
            "本周阅读时长：${totalSeconds / 60} 分钟"

        findViewById<TextView>(R.id.textTotalCount).text =
            "本周阅读篇数：$totalCount 首"

        findViewById<BarChartView>(R.id.chartDuration)
            .setData(durations, labels, "小时")

        findViewById<BarChartView>(R.id.chartCount)
            .setData(counts, labels, "首")

        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }
}