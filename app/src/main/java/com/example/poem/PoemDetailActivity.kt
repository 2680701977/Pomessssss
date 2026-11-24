package com.example.poem

import android.content.SharedPreferences
import android.view.View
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
import android.content.Intent

class PoemDetailActivity : AppCompatActivity() {

    // 语音朗读对象。先声明成可空，等初始化成功再赋值
    private var tts: TextToSpeech? = null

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

       //接收id，按照id找诗
        val poemId = intent.getStringExtra("poem_id") ?: ""
        val poem = PoemRepository.getPoems(this).firstOrNull { it.id == poemId }

        // 找不到就提示并关闭页面
        if (poem == null) {
            Toast.makeText(this, "找不到这首诗", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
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

       //正文直接显示
       findViewById<TextView>(R.id.textContent).text = poem.content

       findViewById<TextView>(R.id.tagDynasty).text = poem.genre
       findViewById<TextView>(R.id.tagStyle).text = poem.format
       findViewById<TextView>(R.id.tagTheme).text = poem.themes.firstOrNull() ?: ""
       findViewById<TextView>(R.id.tagLevel).text = poem.levels.firstOrNull() ?: ""

       findViewById<TextView>(R.id.tagDynasty).visibility = if (poem.genre.isEmpty()) View.GONE else View.VISIBLE
       findViewById<TextView>(R.id.tagStyle).visibility = if (poem.format.isEmpty()) View.GONE else View.VISIBLE
       findViewById<TextView>(R.id.tagTheme).visibility = if (poem.themes.isEmpty()) View.GONE else View.VISIBLE
       findViewById<TextView>(R.id.tagLevel).visibility = if (poem.levels.isEmpty()) View.GONE else View.VISIBLE

        // 四个区块：有内容就显示，没内容显示"暂无…"
       val notesText = if (poem.notes == "") {
           "暂无注释"
       } else {
           // lines() 按 \n 切成多行；joinToString 再拼回去，每行前面加 "· "
           poem.notes.lines().joinToString("\n") { line -> "· $line" }
       }
       findViewById<TextView>(R.id.textNotes).text = notesText

        findViewById<TextView>(R.id.textTranslation).text =
            if (poem.translation == "") "暂无译文" else poem.translation

        findViewById<TextView>(R.id.textAppreciation).text =
            if (poem.appreciation == "") "暂无赏析" else poem.appreciation

        findViewById<TextView>(R.id.textAuthorIntro).text =
            if (poem.authorIntro == "") "暂无作者简介" else poem.authorIntro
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

       // 收藏的键：用 poem.id，不用标题
       val favoriteKey = "favorite_${userName}_${poem.id}"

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

       // 感想的键：也用 poem.id
       val noteKey = "note_${userName}_${poem.id}"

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
                val text = "${poem.title}，${poem.dynasty}，${poem.author}。${poem.content}"
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "poem")
                Toast.makeText(this, "开始朗读", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<TextView>(R.id.buttonAppreciation).setOnClickListener {
            scrollToSection(R.id.textAppreciationTitle)
        }

       // 点击作者名 → 作者页
       findViewById<TextView>(R.id.textAuthor).setOnClickListener {
           openAuthor(poem.author)
       }

       // 点击"作者简介"标题 → 也进作者页
       findViewById<TextView>(R.id.textAuthorIntroTitle).setOnClickListener {
           openAuthor(poem.author)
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

    private fun openAuthor(authorName: String) {
        val intent = Intent(this, AuthorActivity::class.java)
        intent.putExtra("author_name", authorName)
        startActivity(intent)
    }
}