package com.example.poem.ui

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.poem.AchievementActivity
import com.example.poem.DailyReadingActivity
import com.example.poem.EditProfileActivity
import com.example.poem.ExcerptActivity
import com.example.poem.HistoryActivity
import com.example.poem.MainActivity
import com.example.poem.R
import com.example.poem.data.PoemRepository
import com.example.poem.data.UserManager
import android.text.TextUtils
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Space

class ProfileFragment : Fragment() {

    private lateinit var userManager: UserManager
    private lateinit var username: String

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userManager = UserManager(requireContext())
        username = userManager.getCurrentUser()


        view.findViewById<View>(R.id.cardProfile).setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        view.findViewById<View>(R.id.rowAchievement).setOnClickListener {
            startActivity(Intent(requireContext(), AchievementActivity::class.java))
        }

        view.findViewById<View>(R.id.rowHistory).setOnClickListener {
            startActivity(Intent(requireContext(), HistoryActivity::class.java))
        }

        view.findViewById<View>(R.id.rowDaily).setOnClickListener {
            startActivity(Intent(requireContext(), DailyReadingActivity::class.java))
        }

        view.findViewById<View>(R.id.rowExcerpt).setOnClickListener {
            startActivity(Intent(requireContext(), ExcerptActivity::class.java))
        }


        view.findViewById<Button>(R.id.buttonLogout).setOnClickListener {
            userManager.logout()
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }


        val modeSwitch = view.findViewById<Switch>(R.id.switchDarkMode)
        val isNight = (resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        modeSwitch.isChecked = isNight
        updateModeText(view, isNight)

        modeSwitch.setOnCheckedChangeListener { _, checked ->
            if (checked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }

    private fun updateModeText(root: View, isNight: Boolean) {
        root.findViewById<TextView>(R.id.textMode).text =
            if (isNight) "当前模式：深色模式" else "当前模式：浅色模式"
    }


    override fun onResume() {
        super.onResume()
        if (::userManager.isInitialized) {
            refresh()
        }
    }

    private fun refresh() {
        if (!isAdded) return
        val root = view ?: return

        root.findViewById<TextView>(R.id.textAccount).text = "当前账户：$username"

        val nickname = userManager.getNickname(username)
            .ifEmpty { username }
            .take(10)
        val gender = userManager.getGender(username).ifEmpty { "保密" }
        val hometown = userManager.getHometown(username).ifEmpty { "保密" }
        val birthday = userManager.getBirthday(username).ifEmpty { "保密" }
        val school = userManager.getSchool(username).ifEmpty { "保密" }
        val grade = userManager.getGrade(username).ifEmpty { "保密" }
        val signature = userManager.getSignature(username).ifEmpty { "保密" }

        root.findViewById<TextView>(R.id.textCardNickname).text = nickname

        root.findViewById<TextView>(R.id.textNickname).text = nickname
        root.findViewById<TextView>(R.id.textGender).text = gender
        root.findViewById<TextView>(R.id.textHometown).text = hometown
        root.findViewById<TextView>(R.id.textBirthday).text = birthday
        root.findViewById<TextView>(R.id.textSchool).text = school
        root.findViewById<TextView>(R.id.textGrade).text = grade
        root.findViewById<TextView>(R.id.textSignature).text = signature
        showPreference(root, username)

        root.findViewById<TextView>(R.id.textReadCount).text = "已读诗句：${countRead()} 首"
        root.findViewById<TextView>(R.id.textFavoriteCount).text = "收藏诗句：${countFavorite()} 首"
    }

    //标签展示
    private fun showPreference(root: View, username: String) {

        val message = root.findViewById<TextView>(R.id.textPreference)
        val container = root.findViewById<LinearLayout>(R.id.preferenceContainer)


        container.removeAllViews()


        if (!userManager.isPreferenceVisible(username)) {
            message.text = "这个人很神秘"
            message.visibility = View.VISIBLE
            container.visibility = View.GONE
            return
        }

        val tags = userManager.getTopTags(username, 8)


        if (tags.isEmpty()) {
            message.text = "暂无偏好"
            message.visibility = View.VISIBLE
            container.visibility = View.GONE
            return
        }


        message.visibility = View.GONE
        container.visibility = View.VISIBLE


        for (rowTags in tags.chunked(4)) {

            val row = LinearLayout(requireContext())
            row.orientation = LinearLayout.HORIZONTAL
            row.weightSum = 4f

            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )


            if (container.childCount > 0) {
                rowParams.topMargin = dp(6)
            }
            row.layoutParams = rowParams

            for (tag in rowTags) {

                val tagView = TextView(requireContext(), null, 0, R.style.TagText)
                tagView.text = tag
                tagView.gravity = Gravity.CENTER
                tagView.maxLines = 1
                tagView.ellipsize = TextUtils.TruncateAt.END

                val params = LinearLayout.LayoutParams(
                    0,
        LinearLayout.LayoutParams.WRAP_CONTENT,
        1f
        )
        params.marginEnd = dp(4)
        tagView.layoutParams = params

        row.addView(tagView)
    }

    // 不够 4 个时补空位
    repeat(4 - rowTags.size) {
        val space = Space(requireContext())
        space.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        row.addView(space)
    }

    container.addView(row)
}
    }


    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }


    private fun countFavorite(): Int {
        val storage = requireContext()
            .getSharedPreferences("UserData", Context.MODE_PRIVATE)

        return PoemRepository.getPoems(requireContext()).count { poem ->
            storage.getBoolean("favorite_${username}_${poem.id}", false)
        }
    }


    private fun countRead(): Int {
        val raw = requireContext()
            .getSharedPreferences("UserData", Context.MODE_PRIVATE)
            .getString("history_$username", "") ?: ""

        if (raw.isEmpty()) return 0

        return raw.lines()
            .map { it.substringBefore("|") }
            .filter { it.isNotEmpty() }
            .toSet()
            .size
    }
}