package com.example.poem.model

data class Poem(
    val id: String,              // ID：收藏、感想、以后的历史要用
    val title: String,           // 标题
    val author: String,          // 作者
    val dynasty: String,         // 朝代
    val content: String,         // 正文
    val genre: String,           // 文体
    val format: String,          // 体裁
    val themes: List<String>,    // 题材
    val levels: List<String>,    // 学段
    val collections: List<String>, // 选集

    val notes: String = "",          // 注释
    val translation: String = "",    // 译文
    val appreciation: String = "",   // 赏析
    val authorIntro: String = ""     // 作者简介
)