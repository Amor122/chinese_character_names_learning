package com.example.myapplication.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.FileOutputStream

private const val DATABASE_NAME = "chinese_characters.db"
private const val TABLE_NAME = "characters"
private const val COL_CHAR = "character"
private const val COL_PINYIN = "pinyin"
private const val COL_MEANING = "meaning"
private const val CUSTOM_TABLE = "custom_chars"

private var dbHelperInstance: SQLiteOpenHelper? = null

private fun getHelper(context: Context): SQLiteOpenHelper {
    if (dbHelperInstance == null) {
        dbHelperInstance = object : SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, 2) {
            override fun onCreate(db: SQLiteDatabase) {}
            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
                if (oldVersion < 2) {
                    db.execSQL("""
                        CREATE TABLE IF NOT EXISTS $CUSTOM_TABLE (
                            $COL_CHAR TEXT PRIMARY KEY,
                            $COL_PINYIN TEXT NOT NULL,
                            $COL_MEANING TEXT DEFAULT '',
                            user_note TEXT DEFAULT ''
                        )
                    """.trimIndent())
                }
            }
        }
        val dbPath = context.applicationContext.getDatabasePath(DATABASE_NAME)
        if (!dbPath.exists()) {
            try {
                context.assets.open("characters.db").use { input ->
                    FileOutputStream(dbPath).use { output ->
                        input.copyTo(output)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            val db = getWritableDatabase(context)
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS $CUSTOM_TABLE (
                        $COL_CHAR TEXT PRIMARY KEY,
                        $COL_PINYIN TEXT NOT NULL,
                        $COL_MEANING TEXT DEFAULT '',
                        user_note TEXT DEFAULT ''
                    )
                """.trimIndent())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    return dbHelperInstance!!
}

private fun getWritableDatabase(context: Context): SQLiteDatabase {
    return getHelper(context).writableDatabase
}

private fun getReadableDatabase(context: Context): SQLiteDatabase {
    return getHelper(context).readableDatabase
}

data class CharacterData(
    val character: String,
    val pinyin: String,
    val meaning: String
)

fun searchByCharacter(context: Context, char: String): CharacterData? {
    val db = getReadableDatabase(context)
    // 优先查自定义字表
    val customCursor = db.query(CUSTOM_TABLE, null, "$COL_CHAR = ?", arrayOf(char), null, null, null)
    customCursor.use {
        if (it.moveToFirst()) {
            return CharacterData(
                character = it.getString(it.getColumnIndexOrThrow(COL_CHAR)),
                pinyin = it.getString(it.getColumnIndexOrThrow(COL_PINYIN)),
                meaning = it.getString(it.getColumnIndexOrThrow(COL_MEANING)) ?: ""
            )
        }
    }
    // 查主数据库
    val mainCursor = db.query(TABLE_NAME, null, "$COL_CHAR = ?", arrayOf(char), null, null, null)
    return mainCursor.use {
        if (it.moveToFirst()) {
            CharacterData(
                character = it.getString(it.getColumnIndexOrThrow(COL_CHAR)),
                pinyin = it.getString(it.getColumnIndexOrThrow(COL_PINYIN)),
                meaning = it.getString(it.getColumnIndexOrThrow(COL_MEANING)) ?: ""
            )
        } else null
    }
}

fun getAllCustomChars(context: Context): List<CharacterData> {
    val db = getReadableDatabase(context)
    val result = mutableListOf<CharacterData>()
    val cursor = db.query(CUSTOM_TABLE, null, null, null, null, null, "$COL_CHAR ASC")
    cursor.use {
        while (it.moveToNext()) {
            result.add(CharacterData(
                character = it.getString(it.getColumnIndexOrThrow(COL_CHAR)),
                pinyin = it.getString(it.getColumnIndexOrThrow(COL_PINYIN)),
                meaning = it.getString(it.getColumnIndexOrThrow(COL_MEANING)) ?: ""
            ))
        }
    }
    return result
}

fun addCustomChar(context: Context, char: String, pinyin: String, meaning: String): Boolean {
    return try {
        val db = getWritableDatabase(context)
        db.execSQL(
            "INSERT OR REPLACE INTO $CUSTOM_TABLE ($COL_CHAR, $COL_PINYIN, $COL_MEANING) VALUES (?, ?, ?)",
            arrayOf(char, pinyin, meaning)
        )
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

fun deleteCustomChar(context: Context, char: String): Boolean {
    return try {
        val db = getWritableDatabase(context)
        db.delete(CUSTOM_TABLE, "$COL_CHAR = ?", arrayOf(char))
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

fun getDistractors(context: Context, excludeChars: Set<String>, count: Int = 6): List<String> {
    val db = getReadableDatabase(context)
    val result = mutableListOf<String>()

    val cursor = db.rawQuery(
        "SELECT $COL_CHAR FROM $TABLE_NAME WHERE $COL_MEANING != '' ORDER BY RANDOM() LIMIT ${count * 3}",
        null
    )
    cursor.use {
        while (it.moveToNext() && result.size < count) {
            val ch = it.getString(0)
            if (ch.length == 1 && ch !in excludeChars && ch !in result) {
                result.add(ch)
            }
        }
    }

    if (result.size < count) {
        val defaults = listOf(
            "大","小","中","日","月","水","火","土","木","山",
            "石","天","地","人","口","手","目","耳","头","女",
            "男","子","力","心","足","田","米","白","百","千",
            "万","王","上","下","一","二","三","四","五","六",
            "七","八","九","十","开","关","多","少"
        )
        for (ch in defaults) {
            if (result.size >= count) break
            if (ch !in excludeChars && ch !in result) {
                result.add(ch)
            }
        }
    }

    return result.take(count)
}
