package com.example.poem

import android.content.SharedPreferences
import android.view.View
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.text.Editable
import android.text.TextWatcher
import java.util.Locale
import android.content.Intent
import android.widget.Button
import com.example.poem.data.PoemRepository
import com.example.poem.data.UserManager
import com.example.poem.model.Poem
import java.text.SimpleDateFormat
import java.util.Date

class PoemDetailActivity : AppCompatActivity() {

    // 语音朗读对象。先声明成可空，等初始化成功再赋值
    private var tts: TextToSpeech? = null
    //阅读时长
    private var readStartTime = 0L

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
        // 记录浏览历史
        val userManager = UserManager(this)
        val userName = userManager.getCurrentUser()
        if (userName.isNotEmpty()) {
            // 浏览历史
            userManager.addHistory(userName, poem.id)
            // 当天阅读篇数 +1
            if (savedInstanceState == null) {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date())
                userManager.addReadCount(userName, today)
                //记录浏览偏好
                userManager.addTagViews(userName, collectPreferenceTags(poem))
            }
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
        findViewById<TextView>(R.id.textContent).text = poem.content

       // 显示这首诗的全部标签
       showTags(poem)
       // 注释：每行前面加 "· "
       findViewById<TextView>(R.id.textNotes).text =
           poem.notes.lines().joinToString("\n") { line -> "· $line" }

       // 译文
       findViewById<TextView>(R.id.textTranslation).text = poem.translation

       // 赏析
       findViewById<TextView>(R.id.textAppreciation).text = poem.appreciation

       // 作者简介
       findViewById<TextView>(R.id.textAuthorIntro).text = poem.authorIntro

       // 个人感想（有就显示，没有就隐藏）
       loadMyNote(poem)
    }

    // 收集一首诗的全部标签，去掉空和重复
    private fun collectTags(poem: Poem): ArrayList<String> {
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

        return tags
    }

    // 偏好只统计：朝代 + 题材
    private fun collectPreferenceTags(poem: Poem): ArrayList<String> {
        val tags = ArrayList<String>()

        addTag(tags, poem.dynasty)

        for (theme in poem.themes) {
            addTag(tags, theme)
        }

        return tags
    }

    // 把这首诗的所有标签都加到横向容器里
    private fun showTags(poem: Poem) {

        val container = findViewById<LinearLayout>(R.id.tagContainer)
        container.removeAllViews()

        // 先收集所有标签，去掉重复
        val tags = collectTags(poem)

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

        // 一个标签创建一个 TextView
        for (tag in tags) {
            val textView = TextView(this, null, 0, R.style.TagText)
            textView.text = tag

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = dp(8)
            textView.layoutParams = params

            container.addView(textView)
        }
    }

    // 空字符串不加，重复的不加
    private fun addTag(list: ArrayList<String>, tag: String) {
        if (tag.isNotEmpty() && !list.contains(tag)) {
            list.add(tag)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun loadMyNote(poem: Poem){

        val userName = UserManager(this).getCurrentUser()
        val storage = getSharedPreferences("UserData",MODE_PRIVATE)
        val noteKey = "note_${userName}_${poem.id}"
        val note = storage.getString(noteKey, "") ?: ""

        val titleView = findViewById<TextView>(R.id.textMyNoteTitle)
        val contentView = findViewById<TextView>(R.id.textMyNoteContent)

        if (note.isBlank()){
            titleView.visibility = View.GONE
            contentView.visibility = View.GONE
        }else{
            titleView.visibility = View.VISIBLE
            contentView.visibility = View.VISIBLE
            contentView.text = note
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
            showNoteDialog(poem,noteKey, storage,)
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

    // 个人感想"
    private fun showNoteDialog(poem: Poem, noteKey: String, storage: SharedPreferences) {

        val dateKey = "note_date_" + noteKey.removePrefix("note_")

        val oldNote = storage.getString(noteKey, "") ?: ""
        val oldDate = storage.getString(dateKey, "") ?: ""
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date())

        // 加载你设计好的布局
        val dialogView = layoutInflater.inflate(R.layout.dialog_note, null)

        // 标题/作者
        dialogView.findViewById<TextView>(R.id.textDialogNoteTitle).text =
            "《${poem.title}》/ ${poem.author}"

        // 输入框
        val input = dialogView.findViewById<EditText>(R.id.inputNote)
        val hint = dialogView.findViewById<TextView>(R.id.hintNote)

        input.setText(oldNote)
        input.hint = ""   // 不用系统 hint，用下面居中的 TextView

        // 有内容就隐藏居中提示，没内容就显示
        fun updateHint() {
            hint.visibility = if (input.text.isNullOrEmpty()) View.VISIBLE else View.GONE
        }

        updateHint()

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateHint()
            }
        })

        // 点"请写下您的感悟"也能聚焦输入框
        hint.setOnClickListener {
            input.requestFocus()
        }

        // 日期
        dialogView.findViewById<TextView>(R.id.textDialogNoteDate).text =
            oldDate.ifEmpty { today }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        // 取消
        dialogView.findViewById<Button>(R.id.buttonCancel).setOnClickListener {
            dialog.dismiss()
        }

        // 保存
        dialogView.findViewById<Button>(R.id.buttonSave).setOnClickListener {

            val content = input.text.toString().trim()

            if (content.isEmpty()) {
                storage.edit()
                    .remove(noteKey)
                    .remove(dateKey)
                    .apply()
            } else {
                storage.edit()
                    .putString(noteKey, content)
                    .putString(dateKey, oldDate.ifEmpty { today })
                    .apply()
            }

            loadMyNote(poem)
            dialog.dismiss()
        }

        dialog.show()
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


    override fun onResume() {
        super.onResume()
        // 开始计时
        readStartTime = System.currentTimeMillis()
    }

    override fun onPause() {
        super.onPause()

        if (readStartTime > 0) {
            val seconds = (System.currentTimeMillis() - readStartTime) / 1000

            if (seconds > 0) {
                val userName = UserManager(this).getCurrentUser()
                if (userName.isNotEmpty()) {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date())
                    UserManager(this).addReadSeconds(userName, today, seconds)
                }
            }

            readStartTime = 0
        }
    }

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