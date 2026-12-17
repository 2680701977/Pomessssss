package com.example.poem

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.poem.data.UserManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditProfileActivity : AppCompatActivity() {

    private lateinit var userManager: UserManager
    private lateinit var username: String
    private lateinit var inputBirthday: TextView

    private var birthday = "保密"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        userManager = UserManager(this)
        username = userManager.getCurrentUser()

        inputBirthday = findViewById(R.id.inputBirthday)

        loadProfile()

        inputBirthday.setOnClickListener {
            showDatePicker()
        }

        findViewById<Button>(R.id.buttonSave).setOnClickListener {
            saveProfile()
        }

        findViewById<TextView>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }

    private fun loadProfile() {
        findViewById<EditText>(R.id.inputNickname)
            .setText(userManager.getNickname(username))

        val gender = userManager.getGender(username)
        when (gender) {
            "男" -> findViewById<RadioButton>(R.id.radioMale).isChecked = true
            "女" -> findViewById<RadioButton>(R.id.radioFemale).isChecked = true
            else -> findViewById<RadioButton>(R.id.radioSecret).isChecked = true
        }

        val hometown = userManager.getHometown(username)
        findViewById<EditText>(R.id.inputHometown)
            .setText(if (hometown == "保密") "" else hometown)

        birthday = userManager.getBirthday(username).ifEmpty { "保密" }
        inputBirthday.text = birthday

        val school = userManager.getSchool(username)
        findViewById<EditText>(R.id.inputSchool)
            .setText(if (school == "保密") "" else school)

        val grade = userManager.getGrade(username)
        findViewById<EditText>(R.id.inputGrade)
            .setText(if (grade == "保密") "" else grade)

        findViewById<Switch>(R.id.switchShowPreference).isChecked =
            userManager.isPreferenceVisible(username)

        findViewById<EditText>(R.id.inputSignature)
            .setText(userManager.getSignature(username))
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).parse(birthday)
            if (date != null) calendar.time = date
        } catch (e: Exception) {
        }

        DatePickerDialog(
            this,
            { _, year, month, day ->
                birthday = String.format(
                    Locale.CHINA,
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    day
                )
                inputBirthday.text = birthday
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveProfile() {
        val nickname = findViewById<EditText>(R.id.inputNickname)
            .text.toString().trim().ifEmpty { username }

        val gender = when {
            findViewById<RadioButton>(R.id.radioMale).isChecked -> "男"
            findViewById<RadioButton>(R.id.radioFemale).isChecked -> "女"
            else -> "保密"
        }

        val hometown = findViewById<EditText>(R.id.inputHometown)
            .text.toString().trim().ifEmpty { "保密" }

        val school = findViewById<EditText>(R.id.inputSchool)
            .text.toString().trim().ifEmpty { "保密" }

        val grade = findViewById<EditText>(R.id.inputGrade)
            .text.toString().trim().ifEmpty { "保密" }

        val signature = findViewById<EditText>(R.id.inputSignature)
            .text.toString().trim()

        userManager.saveNickname(username, nickname)
        userManager.saveGender(username, gender)
        userManager.saveHometown(username, hometown)
        userManager.saveBirthday(username, birthday.ifEmpty { "保密" })
        userManager.saveSchool(username, school)
        userManager.saveGrade(username, grade)
        userManager.saveSignature(username, signature)
        val showPreferenceSwitch = findViewById<Switch>(R.id.switchShowPreference)
        val showPreference = showPreferenceSwitch.isChecked
        userManager.savePreferenceVisible(username, showPreference)

        Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show()
        finish()
    }
}