package com.example.poem.model

data class Achievement(
    val id: String,                 // 成就编号
    val title: String,              // 成就名称
    val category: String,           // 分类
    val unlockCondition: String,    // 解锁条件
    val lockedHint: String,         // 未解锁时的提示
    val unlockedText: String,       // 解锁后的评语
    var isUnlocked: Boolean = false // 是否已解锁
)