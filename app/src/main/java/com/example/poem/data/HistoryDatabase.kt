package com.example.poem.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.poem.model.HistoryRecord

class HistoryDatabase(context: Context) :
    SQLiteOpenHelper(context, "poem.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL, " +
                "poem_id TEXT NOT NULL, " +
                "read_time TEXT NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    }

    fun addHistory(username: String, poemId: String, time: String) {
        val db = writableDatabase

        db.delete("history", "username = ? AND poem_id = ?", arrayOf(username, poemId))

        val values = ContentValues()
        values.put("username", username)
        values.put("poem_id", poemId)
        values.put("read_time", time)
        db.insert("history", null, values)

        db.execSQL(
            "DELETE FROM history WHERE username = ? AND id NOT IN " +
                "(SELECT id FROM history WHERE username = ? ORDER BY id DESC LIMIT 200)",
            arrayOf(username, username)
        )
    }

    fun getHistory(username: String): List<HistoryRecord> {
        val list = ArrayList<HistoryRecord>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT poem_id, read_time FROM history WHERE username = ? ORDER BY id DESC",
            arrayOf(username)
        )

        while (cursor.moveToNext()) {
            list.add(HistoryRecord(cursor.getString(0), cursor.getString(1)))
        }
        cursor.close()

        return list
    }
}
