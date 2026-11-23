package com.example.poem

data class Poem(
    val title: String,
    val author: String,
    val dynasty: String,
    val content: String,
    val style: String,
    val theme: String,

    val notes: String = "",
    val translation: String = "",
    val appreciation: String = "",
    val authorIntro: String = ""
)