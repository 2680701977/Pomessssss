package com.example.poem.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.R
import com.example.poem.model.Achievement


class AchievementAdapter(
    private val achievements: List<Achievement>
) : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {


    class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val icon: ImageView = itemView.findViewById(R.id.iconAchievement)
        val title: TextView = itemView.findViewById(R.id.titleAchievement)
        val desc: TextView = itemView.findViewById(R.id.descAchievement)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false)

        return AchievementViewHolder(view)
    }


    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {

        val achievement = achievements[position]


        holder.title.text = achievement.title

        if (achievement.isUnlocked) {


            holder.icon.setImageResource(android.R.drawable.btn_star_big_on)
            holder.icon.alpha = 1.0f

            holder.desc.text =
                achievement.unlockCondition + "\n" + achievement.unlockedText

        } else {


            holder.icon.setImageResource(android.R.drawable.btn_star_big_off)
            holder.icon.alpha = 0.35f

            holder.desc.text =
                "???（" + achievement.unlockCondition + "）\n" + achievement.lockedHint
        }
    }


    override fun getItemCount(): Int {
        return achievements.size
    }
}