package com.example.poem.data

import android.content.Context
import com.example.poem.model.Achievement
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader


object AchievementRepository {


    fun getAchievements(context: Context, username: String): List<Achievement> {

        val list = ArrayList<Achievement>()


        val prefs = context.getSharedPreferences("UserData", Context.MODE_PRIVATE)

        var reader: BufferedReader? = null

        try {

            val stream = context.assets.open("achievements.json")


            reader = BufferedReader(InputStreamReader(stream, "UTF-8"))


            val text = reader.readText()


            val array = JSONArray(text)


            for (i in 0 until array.length()) {

                val o = array.getJSONObject(i)

                val id = o.optString("id")


                val unlocked = prefs.getBoolean(
                    "achievement_${username}_$id",
                    false
                )


                val achievement = Achievement(
                    id = id,
                    title = o.optString("title"),
                    category = o.optString("category"),
                    unlockCondition = o.optString("unlockCondition"),
                    lockedHint = o.optString("lockedHint"),
                    unlockedText = o.optString("unlockedText"),
                    isUnlocked = unlocked
                )


                list.add(achievement)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {

            if (reader != null) {
                try {
                    reader.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        return list
    }
}