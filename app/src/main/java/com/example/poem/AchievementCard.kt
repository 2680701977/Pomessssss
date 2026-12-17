package com.example.poem

import android.app.Activity
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import com.example.poem.model.Achievement

object AchievementCard {

    fun show(activity: Activity, achievement: Achievement) {

        val content = activity.findViewById<ViewGroup>(android.R.id.content)


        val oldView = content.findViewById<View>(R.id.achievementCard)
        if (oldView != null) {
            content.removeView(oldView)
        }


        val view = LayoutInflater.from(activity)
            .inflate(R.layout.view_achievement_card, content, false)


        view.findViewById<TextView>(R.id.textCardAchievementTitle).text =
            activity.getString(R.string.achievement_completed, achievement.title)
        view.findViewById<TextView>(R.id.textCardAchievementCondition).text =
            achievement.unlockCondition
        view.findViewById<TextView>(R.id.textCardAchievementHint).text =
            achievement.lockedHint
        view.findViewById<TextView>(R.id.textCardAchievementUnlocked).text =
            achievement.unlockedText


        val width = (320 * activity.resources.displayMetrics.density).toInt()
        val params = FrameLayout.LayoutParams(
            width,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.gravity = Gravity.CENTER

        content.addView(view, params)


        view.findViewById<Button>(R.id.buttonAchievementKnow).setOnClickListener {
            content.removeView(view)
        }
    }
}
