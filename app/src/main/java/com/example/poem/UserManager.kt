package com.example.poem

import android.content.Context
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

}