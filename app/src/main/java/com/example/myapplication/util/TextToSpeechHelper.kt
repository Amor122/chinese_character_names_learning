package com.example.myapplication.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.Engine
import android.util.Log
import android.widget.Toast
import java.util.Locale
import java.util.UUID

class TextToSpeechHelper(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    companion object {
        private const val TAG = "TTS"
        private val FALLBACK_ENGINES = listOf(
            "com.google.android.tts",
            "com.svox.pico"
        )
    }

    init {
        initTts()
    }

    private fun initTts() {
        try {
            val engines = getTtsEngines()
            Log.d(TAG, "Found ${engines.size} TTS engines")
            for ((cn, pkg) in engines) {
                Log.d(TAG, "  Engine: ${cn.packageName}")
            }

            if (engines.isNotEmpty()) {
                val firstEngine = engines.first()
                Log.d(TAG, "Using first engine: ${firstEngine.first.packageName}")
                initWithEngine(firstEngine.first)
            } else {
                initWithDefault()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting engines: ${e.message}")
            initWithDefault()
        }
    }

    private fun getTtsEngines(): List<Pair<ComponentName, String>> {
        val intent = Intent(Engine.INTENT_ACTION_TTS_SERVICE)
        val resolveInfos: List<ResolveInfo> = context.packageManager.queryIntentServices(intent, 0)
        return resolveInfos.mapNotNull { info ->
            info.serviceInfo?.let {
                ComponentName(it.packageName, it.name) to it.packageName
            }
        }
    }

    private fun initWithEngine(engine: ComponentName) {
        try {
            val listener = TextToSpeech.OnInitListener { status ->
                if (status == TextToSpeech.SUCCESS) {
                    Log.d(TAG, "Engine initialized: ${engine.packageName}, checking language...")
                    trySetLanguage()
                } else {
                    Log.w(TAG, "Engine init failed ($status): ${engine.packageName}")
                    showToast("语音初始化失败，请检查系统设置")
                }
            }
            tts = TextToSpeech(context, listener, engine.packageName)
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.message}")
            initWithDefault()
        }
    }

    private fun initWithDefault() {
        try {
            val listener = TextToSpeech.OnInitListener { status ->
                if (status == TextToSpeech.SUCCESS) {
                    Log.d(TAG, "Default engine initialized")
                    trySetLanguage()
                } else {
                    Log.w(TAG, "Default init failed")
                    showToast("语音初始化失败")
                }
            }
            tts = TextToSpeech(context, listener)
        } catch (e: Exception) {
            Log.e(TAG, "Default exception: ${e.message}")
            showToast("语音初始化异常")
        }
    }

    private fun trySetLanguage() {
        val result = tts?.setLanguage(Locale.CHINESE)
        Log.d(TAG, "setLanguage result: $result")

        when (result) {
            TextToSpeech.SUCCESS -> {
                isTtsReady = true
                tts?.setSpeechRate(0.5f)
                tts?.setPitch(1.1f)
                Log.d(TAG, "TTS ready!")
                showToast("语音已就绪")
            }
            TextToSpeech.LANG_MISSING_DATA -> {
                Log.w(TAG, "Language data missing")
                showToast("请在系统设置中下载语音数据")
                try {
                    val installIntent = Intent(Engine.ACTION_INSTALL_TTS_DATA)
                    installIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(installIntent)
                } catch (e: Exception) {
                    Log.e(TAG, "Cannot open install screen: ${e.message}")
                }
            }
            TextToSpeech.LANG_NOT_SUPPORTED -> {
                Log.w(TAG, "Language not supported")
                val zhTW = Locale("zh", "TW")
                val twResult = tts?.setLanguage(zhTW)
                if (twResult == TextToSpeech.SUCCESS) {
                    isTtsReady = true
                    tts?.setSpeechRate(0.5f)
                    tts?.setPitch(1.1f)
                    Log.d(TAG, "TTS ready with zh_TW fallback")
                    showToast("语音已就绪")
                } else {
                    showToast("系统不支持中文语音")
                }
            }
            else -> {
                Log.w(TAG, "Unknown result: $result")
                showToast("语音初始化失败")
            }
        }
    }

    private fun showToast(message: String) {
        try {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Toast error", e)
        }
    }

    private fun speakTts(text: String) {
        if (isTtsReady && tts != null) {
            try {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
                Log.d(TAG, "Speaking: $text")
            } catch (e: Exception) {
                Log.e(TAG, "speak error: ${e.message}")
            }
        } else {
            Log.w(TAG, "TTS not ready")
        }
    }

    fun speak(text: String) {
        speakTts(text)
    }

    fun speakPinyin(pinyin: String) {
        speakTts("拼音是$pinyin")
    }

    fun speakFindCharacter(char: String) {
        speakTts("请找出${char}字")
    }

    fun speakCharacterWithPinyin(character: String, pinyin: String, meaning: String) {
        speakTts("${character}字，拼音是$pinyin，意思是$meaning")
    }

    fun speakMeaning(meaning: String) {
        speakTts(meaning)
    }

    fun speakWithHappyTone(text: String) {
        if (isTtsReady) {
            tts?.setPitch(1.2f)
            tts?.setSpeechRate(0.6f)
            speakTts(text)
            tts?.setPitch(1.1f)
            tts?.setSpeechRate(0.5f)
        } else {
            speakTts(text)
        }
    }

    fun isReady(): Boolean = isTtsReady

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}