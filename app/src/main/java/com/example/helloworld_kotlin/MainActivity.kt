package com.example.helloworld_kotlin

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.EditText
import android.widget.Button
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val mEditText_username = findViewById<EditText>(R.id.Edit_username)
        val mEditText_password = findViewById<EditText>(R.id.Edit_password)
        val mButton_login = findViewById<Button>(R.id.Button_login)
        val mButton_enroll = findViewById<Button>(R.id.Button_enroll)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        mButton_login.setOnClickListener {
            val str_username=mEditText_username.text.toString()
            val str_password=mEditText_password.text.toString()

            if(str_username.isEmpty()||str_password.isEmpty()){
                Toast.makeText(this,"请输入账户和密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val sp=getSharedPreferences("UserData",MODE_PRIVATE)
            val savedUsername=sp.getString("saved_username","")
            val savedPassword=sp.getString("saved_password","")

            if(str_username==savedUsername&&str_password==savedPassword){
                Toast.makeText(this,"登陆成功", Toast.LENGTH_SHORT).show()

                val intent= Intent(this, HomeActivity::class.java)
                startActivity(intent)
            }else{
                Toast.makeText(this,"账号或密码错误，请重试", Toast.LENGTH_SHORT).show()
            }

        }

        mButton_enroll.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}