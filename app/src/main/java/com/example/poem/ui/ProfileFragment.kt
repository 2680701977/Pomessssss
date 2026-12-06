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
import com.example.poem.DailyReadingActivity
import com.example.poem.EditProfileActivity
import com.example.poem.ExcerptActivity
import com.example.poem.HistoryActivity
import com.example.poem.MainActivity
import com.example.poem.R
import com.example.poem.data.PoemRepository
import com.example.poem.data.UserManager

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

        // 资料卡片 → 编辑页
        view.findViewById<View>(R.id.cardProfile).setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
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

        // 退出登录
        view.findViewById<Button>(R.id.buttonLogout).setOnClickListener {
            userManager.logout()
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }

        // 浅色/深色模式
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

    // 从编辑页回来后刷新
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

        val nickname = userManager.getNickname(username).ifEmpty { "保密" }
        val gender = userManager.getGender(username).ifEmpty { "保密" }
        val birthday = userManager.getBirthday(username).ifEmpty { "保密" }
        val school = userManager.getSchool(username).ifEmpty { "保密" }
        val grade = userManager.getGrade(username).ifEmpty { "保密" }
        val signature = userManager.getSignature(username).ifEmpty { "保密" }

        root.findViewById<TextView>(R.id.textNickname).text = "昵称：$nickname"
        root.findViewById<TextView>(R.id.textGender).text = "性别：$gender"
        root.findViewById<TextView>(R.id.textBirthday).text = "生日：$birthday"
        root.findViewById<TextView>(R.id.textSchool).text = "学校：$school"
        root.findViewById<TextView>(R.id.textGrade).text = "年级：$grade"
        root.findViewById<TextView>(R.id.textSignature).text = "签名：$signature"

        root.findViewById<TextView>(R.id.textReadCount).text = "已读诗句：${countRead()} 首"
        root.findViewById<TextView>(R.id.textFavoriteCount).text = "收藏诗句：${countFavorite()} 首"
    }

    // 收藏数量
    private fun countFavorite(): Int {
        val storage = requireContext()
            .getSharedPreferences("UserData", Context.MODE_PRIVATE)

        return PoemRepository.getPoems(requireContext()).count { poem ->
            storage.getBoolean("favorite_${username}_${poem.id}", false)
        }
    }

    // 已读数量：按 history_用户名 里去重后的 id 数
    // 第 2 轮做浏览历史时会写入这个键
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