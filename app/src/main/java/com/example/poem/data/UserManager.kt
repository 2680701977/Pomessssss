package com.example.poem.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserManager(context: Context) {
    private val storage = context.getSharedPreferences("UserData", Context.MODE_PRIVATE)
    //注册用户
    fun addUser(username: String,password: String): Boolean{
        val passwordKey = "user_$username"
        if (storage.contains(passwordKey)){
            return false
        }
        storage.edit().putString(passwordKey,password).apply()
        return true
    }
    //检查账号密码是否匹配
    fun checkPassword(username: String,password: String): Boolean{
        val passwordKey = "user_$username"
        val savedPassword = storage.getString(passwordKey,"")?: ""
        return password == savedPassword
    }
    //记录当前登陆人
    fun saveCurrentUser(username: String){
        storage.edit().putString("current_user",username).apply()
    }
    //读取当前登陆人
    fun getCurrentUser(): String{
        val username = storage.getString("current_user","")?:""
        return username
    }
    //退出登录
    fun logout(){
        storage.edit().remove("current_user").apply()
    }
    //记住密码
    fun saveRemember(username: String,password: String){
        storage.edit()
            .putBoolean("remember",true)
            .putString("remember_name",username)
            .putString("remember_password",password)
            .apply()
    }
    //取消记住密码
    fun clearRemember(){
        storage.edit()
            .putBoolean("remember",false)
            .remove("remember_name")
            .remove("remember_password")
            .apply()
    }
    //是否勾选“记住密码”
    fun isRemember(): Boolean{
        return storage.getBoolean("remember",false)
    }
    //读取记住的账户
    fun getRememberName(): String{
        return storage.getString("remember_name","")?:""
    }
    //读取记住的密码
    fun getRememberPassword(): String{
        return storage.getString("remember_password","")?:""
    }
    //个人资料
    fun getNickname(username: String): String =
        storage.getString("nickname_$username","")?:""

    fun saveNickname(username: String, value: String) {
        storage.edit().putString("nickname_$username", value).apply()
    }

    fun getGender(username: String): String =
        storage.getString("gender_$username", "保密") ?: "保密"

    fun saveGender(username: String, value: String) {
        storage.edit().putString("gender_$username", value).apply()
    }

    fun getBirthday(username: String): String =
        storage.getString("birthday_$username", "保密") ?: "保密"

    fun saveBirthday(username: String, value: String) {
        storage.edit().putString("birthday_$username", value).apply()
    }

    // 故乡
    fun getHometown(username: String): String =
        storage.getString("hometown_$username", "保密") ?: "保密"

    fun saveHometown(username: String, value: String) {
        storage.edit().putString("hometown_$username", value).apply()
    }

    // 偏好标签是否展示
    fun isPreferenceVisible(username: String): Boolean =
        storage.getBoolean("show_preference_$username", true)

    fun savePreferenceVisible(username: String, visible: Boolean) {
        storage.edit().putBoolean("show_preference_$username", visible).apply()
    }

    // 给这首诗的每个标签加一次浏览
    fun addTagViews(username: String, tags: List<String>) {
        for (tag in tags.distinct()) {
            if (tag.isBlank()) continue
            val key = "pref_tag_count_${username}_$tag"
            val old = storage.getInt(key, 0)
            storage.edit().putInt(key, old + 1).apply()
        }
    }

    // 取浏览次数最多的标签
    fun getTopTags(username: String, limit: Int): List<String> {
        val prefix = "pref_tag_count_${username}_"
        return storage.all
            .filterKeys { it.startsWith(prefix) }
            .map { (key, value) -> key.removePrefix(prefix) to (value as? Int ?: 0) }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    fun getSchool(username: String): String =
        storage.getString("school_$username", "保密") ?: "保密"

    fun saveSchool(username: String, value: String) {
        storage.edit().putString("school_$username", value).apply()
    }

    fun getGrade(username: String): String =
        storage.getString("grade_$username", "保密") ?: "保密"

    fun saveGrade(username: String, value: String) {
        storage.edit().putString("grade_$username", value).apply()
    }

    fun getSignature(username: String): String =
        storage.getString("signature_$username", "") ?: ""

    fun saveSignature(username: String, value: String) {
        storage.edit().putString("signature_$username", value).apply()
    }

    //浏览历史
    fun addHistory(username: String,poemId: String){
        val key = "history_$username"
        val old = storage.getString(key,"")?:""

        //删掉旧纪录
        val lines = old.lines()
            .filter { it.isNotEmpty() && !it.startsWith("$poemId|") }
            .toMutableList()
        //新的放前面
        val time = SimpleDateFormat("yyyy-mm-dd hh:mm", Locale.CHINA).format(Date())
        lines.add(0,"$poemId|$time")
        //保留100条
        storage.edit()
            .putString(key,lines.take(200).joinToString("\n"))
            .apply()
    }

    //每日阅读
    //当天篇数+1
    fun addReadCount(username: String,date: String){
        val key = "read_count_${username}_$date"
        val old = storage.getInt(key,0)
        storage.edit().putInt(key,old+1).apply()
    }
    //当天阅读时长
    fun addReadSeconds(username: String, date: String, seconds: Long) {
        if (seconds <= 0) return

        val key = "read_seconds_${username}_$date"
        val old = storage.getLong(key, 0)
        storage.edit().putLong(key, old + seconds).apply()
    }

    fun getReadCount(username: String, date: String): Int {
        return storage.getInt("read_count_${username}_$date", 0)
    }

    fun getReadSeconds(username: String, date: String): Long {
        return storage.getLong("read_seconds_${username}_$date", 0)
    }
}