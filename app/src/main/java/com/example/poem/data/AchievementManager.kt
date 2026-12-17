package com.example.poem.data

import android.app.Activity
import android.content.Context
import com.example.poem.AchievementCard
import com.example.poem.model.Achievement
import com.example.poem.model.Poem
import java.util.Calendar


object AchievementManager {


    fun unlock(activity: Activity, username: String, achievementId: String) {


        if (username.isEmpty()) {
            return
        }

        val prefs = activity.getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val key = "achievement_${username}_$achievementId"


        if (prefs.getBoolean(key, false)) {
            return
        }


        prefs.edit().putBoolean(key, true).apply()


        val all = AchievementRepository.getAchievements(activity, username)
        for (achievement in all) {
            if (achievement.id == achievementId) {
                AchievementCard.show(activity, achievement)
                break
            }
        }

        checkAllAchievements(activity, username)
    }


    fun checkFavoriteAchievements(activity: Activity, username: String) {

        if (username.isEmpty()) {
            return
        }

        val prefs = activity.getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val prefix = "favorite_${username}_"

        // 用户收藏数量
        var count = 0
        for (key in prefs.all.keys) {
            if (key.startsWith(prefix)) {
                val value = prefs.getBoolean(key, false)
                if (value) {
                    count = count + 1
                }
            }
        }

        // 首次收藏
        if (count >= 1) {
            unlock(activity, username, "ach_21")
        }
        // 收藏 50 首
        if (count >= 50) {
            unlock(activity, username, "ach_22")
        }
    }


    fun checkNoteAchievements(activity: Activity, username: String) {

        if (username.isEmpty()) {
            return
        }

        val prefs = activity.getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val prefix = "note_${username}_"

        // 用户感想数量
        var count = 0
        for (key in prefs.all.keys) {
            if (key.startsWith(prefix)) {
                val value = prefs.getString(key, "") ?: ""
                if (value.isNotBlank()) {
                    count = count + 1
                }
            }
        }

        // 首次添加
        if (count >= 1) {
            unlock(activity, username, "ach_23")
        }

        // 累计 20 条
        if (count >= 20) {
            unlock(activity, username, "ach_24")
        }
    }

    // 首次使用朗读
    fun checkTtsAchievement(activity: Activity, username: String) {
        unlock(activity, username, "ach_25")
    }


    fun checkPoemAchievements(
        activity: Activity,
        username: String,
        poem: Poem
    ) {

        if (username.isEmpty()) {
            return
        }

        // 当前小时：0-23
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        // 朝闻道：5:00 - 7:59
        if (hour >= 5 && hour < 8) {
            unlock(activity, username, "ach_26")
        }

        // 悬梁刺股：0:00 - 3:59
        if (hour >= 0 && hour < 4) {
            unlock(activity, username, "ach_27")
        }


        if (poem.genre == "文" || poem.genre == "赋") {
            unlock(activity, username, "ach_31")
        }


        if (poem.genre == "曲") {
            unlock(activity, username, "ach_32")
        }
    }


    fun checkAllAchievements(activity: Activity, username: String) {

        if (username.isEmpty()) {
            return
        }

        val all = AchievementRepository.getAchievements(activity, username)

        var count = 0
        for (achievement in all) {
            if (achievement.isUnlocked) {
                count = count + 1
            }
        }


        if (count >= 16) {
            unlock(activity, username, "ach_36")
        }
    }


    fun checkOtherCollectionAchievement(activity: Activity, username: String) {
        unlock(activity, username, "ach_35")
    }


    fun checkReadAchievements(activity: Activity, username: String) {

        if (username.isEmpty()) {
            return
        }

        val ids = UserManager(activity).getHistory(username)
            .map { it.poemId }
            .filter { it.isNotEmpty() }
            .toSet()
        val count = ids.size

        // 阅读数量成就
        if (count >= 1) {
            unlock(activity, username, "ach_01")
        }
        if (count >= 50) {
            unlock(activity, username, "ach_02")
        }
        if (count >= 200) {
            unlock(activity, username, "ach_03")
        }
        if (count >= 500) {
            unlock(activity, username, "ach_04")
        }
        if (count >= 1000) {
            unlock(activity, username, "ach_05")
        }
    }
}
