package com.example.myapplication.util

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

class UserPreferences(val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_data", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString("user_name", "") ?: ""
        set(value) = prefs.edit().putString("user_name", value).apply()

    var selectedCharacters: String
        get() = prefs.getString("selected_characters", "") ?: ""
        set(value) = prefs.edit().putString("selected_characters", value).apply()

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean("is_first_launch", true)
        set(value) = prefs.edit().putBoolean("is_first_launch", value).apply()

    var customPinyin: String
        get() = prefs.getString("custom_pinyin", "{}") ?: "{}"
        set(value) = prefs.edit().putString("custom_pinyin", value).apply()

    fun getCharacterList(): List<String> {
        return if (selectedCharacters.isNotEmpty()) {
            selectedCharacters.split(",").filter { it.isNotEmpty() }
        } else {
            emptyList()
        }
    }

    fun setCharacterList(characters: List<String>) {
        selectedCharacters = characters.joinToString(",")
    }

    fun getCustomPinyin(char: String): String? {
        return try {
            val json = JSONObject(customPinyin)
            if (json.has(char)) json.getString(char) else null
        } catch (e: Exception) {
            null
        }
    }

    fun setCustomPinyin(char: String, pinyin: String) {
        val json = try {
            JSONObject(customPinyin)
        } catch (e: Exception) {
            JSONObject()
        }
        json.put(char, pinyin)
        customPinyin = json.toString()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}