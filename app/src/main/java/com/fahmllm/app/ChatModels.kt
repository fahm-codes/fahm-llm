package com.fahmllm.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ChatMessage(
    val role: String, // "user" or "assistant"
    val content: String,
    val speedTokPerSec: Double? = null
)

data class AppSettings(
    val systemPrompt: String = "You are FahmLLM, a helpful offline AI assistant. Reply clearly in the same language the user writes (Bengali or English).",
    val temperature: Float = 0.7f,
    val topP: Float = 0.9f,
    val topK: Int = 40,
    val maxTokens: Int = 1024,
    val contextSize: Int = 4096,
    val threads: Int = defaultThreadCount()
)

fun defaultThreadCount(): Int {
    val cores = Runtime.getRuntime().availableProcessors()
    return (cores - 2).coerceIn(2, 6)
}

object AppPrefs {
    private const val PREFS_NAME = "fahmllm_prefs"
    private const val KEY_SETTINGS = "settings_json"
    private const val KEY_LAST_MODEL = "last_model_path"
    private const val KEY_MESSAGES = "chat_messages_json"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(context: Context): AppSettings {
        val raw = prefs(context).getString(KEY_SETTINGS, null) ?: return AppSettings()
        return runCatching {
            val o = JSONObject(raw)
            AppSettings(
                systemPrompt = o.optString("systemPrompt", AppSettings().systemPrompt),
                temperature = o.optDouble("temperature", 0.7).toFloat(),
                topP = o.optDouble("topP", 0.9).toFloat(),
                topK = o.optInt("topK", 40),
                maxTokens = o.optInt("maxTokens", 1024),
                contextSize = o.optInt("contextSize", 4096),
                threads = o.optInt("threads", defaultThreadCount())
            )
        }.getOrDefault(AppSettings())
    }

    fun saveSettings(context: Context, settings: AppSettings) {
        val o = JSONObject().apply {
            put("systemPrompt", settings.systemPrompt)
            put("temperature", settings.temperature.toDouble())
            put("topP", settings.topP.toDouble())
            put("topK", settings.topK)
            put("maxTokens", settings.maxTokens)
            put("contextSize", settings.contextSize)
            put("threads", settings.threads)
        }
        prefs(context).edit().putString(KEY_SETTINGS, o.toString()).apply()
    }

    fun loadLastModelPath(context: Context): String? =
        prefs(context).getString(KEY_LAST_MODEL, null)

    fun saveLastModelPath(context: Context, path: String?) {
        prefs(context).edit().putString(KEY_LAST_MODEL, path).apply()
    }

    fun loadMessages(context: Context): List<ChatMessage> {
        val raw = prefs(context).getString(KEY_MESSAGES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val speed = if (o.has("speed") && !o.isNull("speed")) o.getDouble("speed") else null
                    add(ChatMessage(o.getString("role"), o.getString("content"), speed))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveMessages(context: Context, messages: List<ChatMessage>) {
        val arr = JSONArray()
        for (m in messages) {
            val o = JSONObject().apply {
                put("role", m.role)
                put("content", m.content)
                if (m.speedTokPerSec != null) put("speed", m.speedTokPerSec)
            }
            arr.put(o)
        }
        prefs(context).edit().putString(KEY_MESSAGES, arr.toString()).apply()
    }
}
