package com.example.poem

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.EditText
import android.widget.Button
import android.widget.Toast
import android.widget.CheckBox

class MainActivity: AppCompatActivity(){

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userManager = UserManager(this)
        //登陆过直接进入主页
        if(userManager.getCurrentUser()!=""){
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
            return
        }
        //加载登陆界面
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        //找控件
        val usernameInput = findViewById<EditText>(R.id.Edit_username)
        val passwordInput = findViewById<EditText>(R.id.Edit_password)
        val rememberCheckBox = findViewById<CheckBox>(R.id.checkboxRememberPassword)
        val loginButton = findViewById<Button>(R.id.Button_login)
        val registerButton = findViewById<Button>(R.id.Button_enroll)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        //勾选"记住密码"
        if(userManager.isRemember()){
            usernameInput.setText(userManager.getRememberName())
            passwordInput.setText(userManager.getRememberPassword())
            rememberCheckBox.isChecked = true
        }
        //点击登录
        loginButton.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if(username == ""||password == ""){
                Toast.makeText(this,"请输入账户和密码", Toast.LENGTH_SHORT).show()
            }else {
                if (userManager.checkPassword(username, password)) {
                    userManager.saveCurrentUser(username)
                    if (rememberCheckBox.isChecked) {
                        userManager.saveRemember(username, password)
                    } else {
                        userManager.clearRemember()
                    }
                    Toast.makeText(this,"登陆成功", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }else{
                    Toast.makeText(this,"账户或密码错误，请重试", Toast.LENGTH_SHORT).show()
                }
            }
        }
        //注册
        registerButton.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}

