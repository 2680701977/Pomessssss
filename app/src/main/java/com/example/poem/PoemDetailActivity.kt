package com.example.poem

import android.content.SharedPreferences
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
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
import android.text.Editable
import android.text.TextWatcher
import java.util.Locale
import android.content.Intent
import android.widget.Button
import com.example.poem.data.AchievementManager
import com.example.poem.data.PoemRepository
import com.example.poem.data.UserManager
import com.example.poem.model.Poem
import java.text.SimpleDateFormat
import java.util.Date

class PoemDetailActivity : AppCompatActivity() {


    private var tts: TextToSpeech? = null

    private var readStartTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_poem_detail)



        val poemId = intent.getStringExtra("poem_id") ?: ""
        val poem = PoemRepository.getPoems(this).firstOrNull { it.id == poemId }


        if (poem == null) {
            Toast.makeText(this, "找不到这首诗", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val userManager = UserManager(this)
        val userName = userManager.getCurrentUser()
        if (userName.isNotEmpty()) {
            userManager.markRareRead(userName, poem.id)
            userManager.addPoemReadCount(poem.id)


            userManager.addHistory(userName, poem.id)

            if (savedInstanceState == null) {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date())
                userManager.addReadCount(userName, today)
                userManager.addTagViews(userName, collectPreferenceTags(poem))
            }
        }


        AchievementManager.checkPoemAchievements(this, userName, poem)


        showPoem(poem)


        setupButtons(poem)


        setupTts()


        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }

    private fun showPoem(poem: Poem) {

        findViewById<TextView>(R.id.textTitle).text = poem.title
        findViewById<TextView>(R.id.textAuthor).text = "[${poem.dynasty}] ${poem.author}"
        findViewById<TextView>(R.id.textContent).text = poem.content


       showTags(poem)

       findViewById<TextView>(R.id.textNotes).text =
           poem.notes.lines().joinToString("\n") { line -> "· $line" }


       findViewById<TextView>(R.id.textTranslation).text = poem.translation


       findViewById<TextView>(R.id.textAppreciation).text = poem.appreciation


       findViewById<TextView>(R.id.textAuthorIntro).text = poem.authorIntro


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

    // 偏好只统计朝代和题材
    private fun collectPreferenceTags(poem: Poem): ArrayList<String> {
        val tags = ArrayList<String>()

        addTag(tags, poem.dynasty)

        for (theme in poem.themes) {
            addTag(tags, theme)
        }

        return tags
    }

    // 所有标签加到容器
    private fun showTags(poem: Poem) {

        val container = findViewById<LinearLayout>(R.id.tagContainer)
        container.removeAllViews()


        val tags = collectTags(poem)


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

        val userManager = UserManager(this)
        val userName = userManager.getCurrentUser()

        val storage = getSharedPreferences("UserData", MODE_PRIVATE)

       val favoriteButton = findViewById<TextView>(R.id.buttonFavorite)


       val favoriteKey = "favorite_${userName}_${poem.id}"


       var isFavorite = storage.getBoolean(favoriteKey, false)
       favoriteButton.text = if (isFavorite) "已收藏" else "收藏"

       favoriteButton.setOnClickListener {

           isFavorite = !isFavorite

           storage.edit().putBoolean(favoriteKey, isFavorite).apply()

           favoriteButton.text = if (isFavorite) "已收藏" else "收藏"


           AchievementManager.checkFavoriteAchievements(this, userName)
           Toast.makeText(
               this,
               if (isFavorite) "已收藏" else "已取消收藏",
               Toast.LENGTH_SHORT
           ).show()
       }


       val noteButton = findViewById<TextView>(R.id.buttonNote)


       val noteKey = "note_${userName}_${poem.id}"

        noteButton.setOnClickListener {
            showNoteDialog(poem,noteKey, storage,)
        }


        val speakButton = findViewById<TextView>(R.id.buttonSpeak)

        speakButton.setOnClickListener {

            if (tts == null) {
                Toast.makeText(this, "语音未准备", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            if (tts?.isSpeaking == true) {
                tts?.stop()
                Toast.makeText(this, "已停止", Toast.LENGTH_SHORT).show()
            } else {

                val text = "${poem.title}，${poem.dynasty}，${poem.author}。${poem.content}"
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "poem")


                AchievementManager.checkTtsAchievement(this, userName)

                Toast.makeText(this, "开始朗读", Toast.LENGTH_SHORT).show()
            }
        }

       findViewById<TextView>(R.id.buttonAppreciation).setOnClickListener {


           AchievementManager.unlock(this, userName, "ach_34")


           scrollToSection(R.id.textAppreciationTitle)
       }


       findViewById<TextView>(R.id.textAuthor).setOnClickListener {
           openAuthor(poem.author)
       }


       findViewById<TextView>(R.id.textAuthorIntroTitle).setOnClickListener {
           openAuthor(poem.author)
       }
    }

    private fun scrollToSection(viewId: Int) {

        val scrollView = findViewById<ScrollView>(R.id.scrollView)
        val target = findViewById<TextView>(viewId)


        scrollView.post {

            scrollView.smoothScrollTo(0, target.top)
        }
    }


    private fun showNoteDialog(poem: Poem, noteKey: String, storage: SharedPreferences) {

        val dateKey = "note_date_" + noteKey.removePrefix("note_")

        val oldNote = storage.getString(noteKey, "") ?: ""
        val oldDate = storage.getString(dateKey, "") ?: ""
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date())


        val dialogView = layoutInflater.inflate(R.layout.dialog_note, null)


        dialogView.findViewById<TextView>(R.id.textDialogNoteTitle).text =
            "《${poem.title}》/ ${poem.author}"


        val input = dialogView.findViewById<EditText>(R.id.inputNote)
        val hint = dialogView.findViewById<TextView>(R.id.hintNote)

        input.setText(oldNote)
        input.hint = ""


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


        dialogView.findViewById<TextView>(R.id.textDialogNoteDate).text =
            oldDate.ifEmpty { today }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()


        dialogView.findViewById<Button>(R.id.buttonCancel).setOnClickListener {
            dialog.dismiss()
        }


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


            AchievementManager.checkNoteAchievements(
                this,
                UserManager(this).getCurrentUser()
            )

            loadMyNote(poem)
            dialog.dismiss()
        }

        dialog.show()


        dialog.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE or
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        input.requestFocus()
        input.post {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
        }
    }


    private fun setupTts() {
        tts = TextToSpeech(this) { status ->

            if (status == TextToSpeech.SUCCESS) {

                tts?.language = Locale.CHINA
            }
        }
    }



    override fun onResume() {
        super.onResume()


        readStartTime = System.currentTimeMillis()


        val username = UserManager(this).getCurrentUser()
        AchievementManager.checkReadAchievements(this, username)
        AchievementManager.checkAllAchievements(this, username)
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