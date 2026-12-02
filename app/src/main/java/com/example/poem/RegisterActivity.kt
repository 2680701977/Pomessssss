package com.example.poem

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity(){

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        //创建用户管理器
        val userManager = UserManager(this)
        //找控件
        val usernameInput = findViewById<EditText>(R.id.Edit_res_username)
        val passwordInput = findViewById<EditText>(R.id.Edit_res_password)
        val confirmButton = findViewById<Button>(R.id.Button_yes)
        //点击确定
        confirmButton.setOnClickListener {
            //读取输入的用户名和密码
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()
            if (username.length < 3) {
                Toast.makeText(this, "新账户不得少于三位", Toast.LENGTH_SHORT).show()
            } else if (password.length < 3) {
                Toast.makeText(this, "新密码不得少于三位", Toast.LENGTH_SHORT).show()
            } else if (userManager.addUser(username, password) == false) {
                Toast.makeText(this, "该账户已存在", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        // 返回登录界面
        val backButton = findViewById<Button>(R.id.Button_back)
        backButton.setOnClickListener {
            finish()
        }
    }
}