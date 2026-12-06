package com.example.poem.data

import android.content.Context
import com.example.poem.model.Poem
import org.json.JSONArray

object PoemRepository {

    // 第一次读完就缓存在这里
    private var poems: List<Poem>? = null

    fun getPoems(context: Context): List<Poem> {

        // 读过了就直接返回
        poems?.let { return it }

        val list = ArrayList<Poem>()

        try {
            // 1. 作者简介：id -> lifetime
            val authorIntroMap = HashMap<String, String>()
            val authorText = context.assets
                .open("authors_compact.json")
                .bufferedReader()
                .use { it.readText() }

            val authorArray = JSONArray(authorText)
            for (i in 0 until authorArray.length()) {
                val a = authorArray.getJSONObject(i)
                authorIntroMap[a.optString("id")] = a.optString("lifetime")
            }

            // 2. 诗词
            val poemText = context.assets
                .open("poems_compact.json")
                .bufferedReader()
                .use { it.readText() }

            val poemArray = JSONArray(poemText)

            for (i in 0 until poemArray.length()) {
                val o = poemArray.getJSONObject(i)

                list.add(
                    Poem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        author = o.optString("author"),
                        dynasty = o.optString("dynasty"),
                        content = joinLines(o.optJSONArray("content")),
                        genre = o.optString("genre"),
                        format = o.optString("format"),
                        themes = toStringList(o.optJSONArray("themes")),
                        levels = toStringList(o.optJSONArray("levels")),
                        collections = toStringList(o.optJSONArray("collections")),
                        notes = joinLines(o.optJSONArray("notes")),
                        translation = joinLines(o.optJSONArray("translate")),
                        appreciation = joinLines(o.optJSONArray("appreciation")),
                        authorIntro = authorIntroMap[o.optString("authorId")] ?: ""
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        poems = list
        return list
    }

    // 把 JSON 数组拼成多行字符串
    private fun joinLines(array: JSONArray?): String {
        if (array == null) return ""

        val builder = StringBuilder()
        for (i in 0 until array.length()) {
            if (i > 0) builder.append("\n")
            builder.append(array.optString(i))
        }
        return builder.toString()
    }

    // 把 JSON 数组转成字符串列表
    private fun toStringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()

        val list = ArrayList<String>()
        for (i in 0 until array.length()) {
            val value = array.optString(i)
            if (value.isNotEmpty()) list.add(value)
        }
        return list
    }
}



