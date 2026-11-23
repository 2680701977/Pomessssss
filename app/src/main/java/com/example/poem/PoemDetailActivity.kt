package com.example.poem

import android.content.SharedPreferences
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.RelativeSizeSpan
import android.text.style.SuperscriptSpan
import android.view.View

class PoemDetailActivity : AppCompatActivity() {

    // 语音朗读对象。先声明成可空，等初始化成功再赋值
    private var tts: TextToSpeech? = null
    // 当前显示的这首诗：点击上标时要拿它的注释
    private lateinit var currentPoem: Poem

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 内容延伸到状态栏下面
        enableEdgeToEdge()
        setContentView(R.layout.activity_poem_detail)

        // 给根布局加内边距，避免标题被状态栏挡住
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        // 接收上一页传来的诗词标题
        val poemTitle = intent.getStringExtra("poem_title") ?: ""

        // 在数据里找到这首诗
        val poem = PoemData.poems.firstOrNull { it.title == poemTitle }

        // 找不到就提示并关闭页面
        if (poem == null) {
            Toast.makeText(this, "找不到这首诗", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentPoem = poem
        // 把内容显示到界面上
        showPoem(poem)

        // 设置 5 个按钮 + 作者点击
        setupButtons(poem)

        // 初始化语音朗读
        setupTts()
        // 返回按钮
        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }
   //把诗的数据填到界面上
    private fun showPoem(poem: Poem) {

        findViewById<TextView>(R.id.textTitle).text = poem.title
        findViewById<TextView>(R.id.textAuthor).text = "[${poem.dynasty}] ${poem.author}"

       // 找到正文控件
       val contentView = findViewById<TextView>(R.id.textContent)

       // 把正文变成"可以分段设置样式的字符串"
       contentView.text = buildContentWithNotes(poem)

       // 让 ClickableSpan 能响应点击
       contentView.movementMethod = LinkMovementMethod.getInstance()

       // 点链接时不出现绿色选中背景
       contentView.highlightColor = Color.TRANSPARENT

        findViewById<TextView>(R.id.tagDynasty).text = poem.dynasty
        findViewById<TextView>(R.id.tagStyle).text = poem.style
        findViewById<TextView>(R.id.tagTheme).text = poem.theme

        // 四个区块：有内容就显示，没内容显示"暂无…"
        findViewById<TextView>(R.id.textNotes).text =
            if (poem.notes == "") "暂无注释" else poem.notes

        findViewById<TextView>(R.id.textTranslation).text =
            if (poem.translation == "") "暂无译文" else poem.translation

        findViewById<TextView>(R.id.textAppreciation).text =
            if (poem.appreciation == "") "暂无赏析" else poem.appreciation

        findViewById<TextView>(R.id.textAuthorIntro).text =
            if (poem.authorIntro == "") "暂无作者简介" else poem.authorIntro
    }

    // 把正文里的 ①②③ 变成"小号、上标、可点击"的字符

    private fun buildContentWithNotes(poem: Poem): SpannableString {

        // 用正文创建一个可分段设置样式的字符串
        val spannable = SpannableString(poem.content)

        // 所有可能用到的注释标记
        val markers = "①②③④⑤⑥⑦⑧⑨⑩"

        // 一个字符一个字符地检查
        for (index in spannable.indices) {

            val ch = spannable[index]

            // 如果这个字符是注释标记
            if (markers.contains(ch)) {

                // 1. 缩小到 65%
                spannable.setSpan(
                    RelativeSizeSpan(0.65f),
                    index,
                    index + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                // 2. 往上抬，变成上标
                spannable.setSpan(
                    SuperscriptSpan(),
                    index,
                    index + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                // 3. 让它能点击，点击时把标记传给 NoteClickSpan
                spannable.setSpan(
                    NoteClickSpan(ch),
                    index,
                    index + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        return spannable
    }

    // 点击上标后：从注释里找到对应的那一条，弹窗显示

    private fun showNote(marker: Char) {

        // 在注释文本里找以这个标记开头的那一行
        val line = currentPoem.notes.lines()
            .firstOrNull { it.trimStart().startsWith(marker.toString()) }

        // 去掉开头的标记，只留解释文字
        val message = line?.removePrefix(marker.toString())?.trim() ?: "暂无注释"

        AlertDialog.Builder(this)
            .setTitle("注释")
            .setMessage(message)
            .setPositiveButton("知道了", null)
            .show()
    }

    // 自定义"可点击上标"的样式和行为
    private inner class NoteClickSpan(private val marker: Char) : ClickableSpan() {

        // 点击时执行
        override fun onClick(widget: View) {
            showNote(marker)
        }

        // 控制文字样式：蓝色、不要下划线
        override fun updateDrawState(ds: TextPaint) {
            ds.color = Color.parseColor("#1976D2")
            ds.isUnderlineText = false
        }
    }

   //设置底部按钮和作者点击
    private fun setupButtons(poem: Poem) {

        // 当前登录用户，用来区分"谁的收藏、谁的感想"
        val userManager = UserManager(this)
        val userName = userManager.getCurrentUser()
        // 还是用 UserData 这个存储文件
        val storage = getSharedPreferences("UserData", MODE_PRIVATE)
        //  收藏
        val favoriteButton = findViewById<TextView>(R.id.buttonFavorite)
        val favoriteKey = "favorite_${userName}_${poem.title}"

        // 先读一次：以前收藏过没有
        var isFavorite = storage.getBoolean(favoriteKey, false)
        favoriteButton.text = if (isFavorite) "已收藏" else "收藏"

        favoriteButton.setOnClickListener {
            // 取反：收藏 ↔ 取消收藏
            isFavorite = !isFavorite
            // 存起来
            storage.edit().putBoolean(favoriteKey, isFavorite).apply()
            // 改按钮文字
            favoriteButton.text = if (isFavorite) "已收藏" else "收藏"
            Toast.makeText(
                this,
                if (isFavorite) "已收藏" else "已取消收藏",
                Toast.LENGTH_SHORT
            ).show()
        }

        // 感想
        val noteButton = findViewById<TextView>(R.id.buttonNote)
        val noteKey = "note_${userName}_${poem.title}"

        noteButton.setOnClickListener {
            showNoteDialog(noteKey, storage)
        }

        // 朗读
        val speakButton = findViewById<TextView>(R.id.buttonSpeak)

        speakButton.setOnClickListener {
            // 语音还没准备好
            if (tts == null) {
                Toast.makeText(this, "语音未准备", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 正在读 → 停止
            if (tts?.isSpeaking == true) {
                tts?.stop()
                Toast.makeText(this, "已停止", Toast.LENGTH_SHORT).show()
            } else {
                // 把标题、朝代、作者、正文拼成一句话读出来
                val text = "${poem.title}，${poem.dynasty}代，${poem.author}。${poem.content}"
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "poem")
                Toast.makeText(this, "开始朗读", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<TextView>(R.id.buttonAppreciation).setOnClickListener {
            scrollToSection(R.id.textAppreciationTitle)
        }

        findViewById<TextView>(R.id.textAuthor).setOnClickListener {
            scrollToSection(R.id.textAuthorIntroTitle)
        }
    }
    // 滚动到页面上某个标题的位置
    private fun scrollToSection(viewId: Int) {

        val scrollView = findViewById<ScrollView>(R.id.scrollView)
        val target = findViewById<TextView>(viewId)

        // post：等界面布局完成后再滚动，否则位置算错
        scrollView.post {
            // smoothScrollTo：平滑滚动到 (x=0, y=目标控件的顶部)
            scrollView.smoothScrollTo(0, target.top)
        }
    }

    // 弹出"添加感想"对话框
    private fun showNoteDialog(noteKey: String, storage: SharedPreferences) {

        // 动态创建一个输入框
        val input = EditText(this)

        // 把以前写过的感想读出来，方便修改
        input.setText(storage.getString(noteKey, ""))

        // 给输入框内边距
        input.setPadding(48, 24, 48, 24)

        // 提示文字
        input.hint = "写下你的感想…"

        AlertDialog.Builder(this)
            .setTitle("添加感想")
            .setView(input)
            .setPositiveButton("保存") { _, _ ->
                // 保存到 SharedPreferences
                storage.edit().putString(noteKey, input.text.toString()).apply()
                Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    // 初始化语音朗读
    private fun setupTts() {
        tts = TextToSpeech(this) { status ->
            // status = SUCCESS 表示初始化成功
            if (status == TextToSpeech.SUCCESS) {
                // 设置成中文
                tts?.language = Locale.CHINA
            }
        }
    }

    // 页面关闭时释放语音对象，避免占用资源

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}