package com.example.helloworld_kotlin

import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
            val mEditRegUsername=findViewById<EditText>(R.id.Edit_res_username)
            val mEditPassword=findViewById<EditText>(R.id.Edit_res_password)
            val mButton_yes=findViewById<Button>(R.id.Button_yes)

        mButton_yes.setOnClickListener {
            val username=mEditRegUsername.text.toString()
            val password=mEditPassword.text.toString()

            if(username.length<3){
                Toast.makeText(this,"账户不得少于三位", Toast.LENGTH_SHORT).show()
            }else if(password.length<3){
                Toast.makeText(this,"密码不能少于三位", Toast.LENGTH_SHORT).show()
            }else{
                val sp=getSharedPreferences("UserData",MODE_PRIVATE)
                val editor=sp.edit()
                editor.putString("saved_username",username)
                editor.putString("saved_password",password)
                editor.apply()

                Toast.makeText(this,"注册成功，请登录", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        }
}