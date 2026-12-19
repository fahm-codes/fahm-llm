package com.fahmllm.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ChatMessage(
    val role: String, // "user" or "assistant"
    val content: String,
    val speedTokPerSec: Double? = null,
    val toolsUsed: List<String> = emptyList()
)

data class ChatThread(
    val id: String,
    val title: String,
    val projectId: String? = null,
    val updatedMs: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = emptyList()
)

data class ProjectItem(
    val id: String,
    val name: String,
    val desc: String,
    val systemPrompt: String
)

data class TaskTemplate(
    val id: String,
    val title: String,
    val prompt: String
)

data class NoteItem(
    val id: String,
    val title: String,
    val body: String
)

data class PluginItem(
    val id: String,
    val name: String,
    val desc: String,
    val isOnline: Boolean,
    val enabled: Boolean
)

data class AttachmentItem(
    val type: String, // "Camera", "Photo", "File", "Note"
    val name: String,
    val textContent: String? = null
)

data class AppSettings(
    val userName: String = "",
    val themeMode: String = "system", // "system", "dark", "light"
    val systemPrompt: String = "You are FahmLLM, a helpful on-device AI assistant. Reply clearly in the same language the user writes (English or Bengali).",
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

fun defaultPlugins(): List<PluginItem> = listOf(
    PluginItem("bengali_translator", "Bengali Translator", "Include clear Bengali translation with replies", false, false),
    PluginItem("code_explainer", "Code Explainer", "Add concise step-by-step explanations with code", false, true),
    PluginItem("tldr_mode", "TL;DR Mode", "Give brief bullet-point answers first", false, false),
    PluginItem("doc_writer", "Document Writer", "Format longer answers as structured Markdown", false, false),
    PluginItem("study_tutor", "Study Tutor", "Explain simply with examples and quick tips", false, false),
    PluginItem("smart_calc", "Smart Calculator", "Exact offline math evaluator for calculations", false, true),
    PluginItem("datetime_aware", "Date & Time", "Share current device date and time with the model", false, true),
    PluginItem("web_search", "Web Search (DuckDuckGo)", "Fetch quick web answers when online", true, true),
    PluginItem("wikipedia", "Wikipedia Lookup", "Pull concise summaries for factual topics online", true, false),
    PluginItem("weather", "Live Weather (wttr.in)", "Get live weather for any city when online", true, false),
    PluginItem("github_lookup", "GitHub Lookup", "Fetch public repo stats for owner/repo links", true, true)
)

fun defaultProjects(): List<ProjectItem> = listOf(
    ProjectItem("p_coding", "Coding Lab", "Kotlin, Python & debugging", "You are a senior software engineer. Write clean, minimal, working code with short explanations."),
    ProjectItem("p_bangla", "Bangla Writing", "Emails, essays & translation", "You write natural, polite Bengali and crisp English. Keep tone clear and human."),
    ProjectItem("p_study", "Study Notes", "Summaries & exam revision", "Explain topics simply with structured bullets and practical examples.")
)

fun defaultTasks(): List<TaskTemplate> = listOf(
    TaskTemplate("t_summary", "Daily Bengali Summary", "Summarize the key points in 5 clear Bengali bullet points."),
    TaskTemplate("t_review", "Code Review Checklist", "Review my code for bugs, edge cases, and clean simplification."),
    TaskTemplate("t_flash", "Study Flashcards", "Create 5 Q&A flashcards for quick exam revision.")
)

fun defaultNotes(): List<NoteItem> = listOf(
    NoteItem("n_welcome", "Quick Note", "Save offline ideas or prompts here and attach them from the + menu.")
)

object AppPrefs {
    private const val PREFS_NAME = "fahmllm_prefs"
    private const val KEY_SETTINGS = "settings_json"
    private const val KEY_LAST_MODEL = "last_model_path"
    private const val KEY_LEGACY_MESSAGES = "chat_messages_json"
    private const val KEY_THREADS = "chat_threads_json"
    private const val KEY_PLUGINS = "plugins_enabled_json"
    private const val KEY_PROJECTS = "projects_json"
    private const val KEY_TASKS = "tasks_json"
    private const val KEY_NOTES = "notes_json"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(context: Context): AppSettings {
        val raw = prefs(context).getString(KEY_SETTINGS, null) ?: return AppSettings()
        return runCatching {
            val o = JSONObject(raw)
            val d = AppSettings()
            AppSettings(
                userName = o.optString("userName", ""),
                themeMode = o.optString("themeMode", "system"),
                systemPrompt = o.optString("systemPrompt", d.systemPrompt),
                temperature = o.optDouble("temperature", d.temperature.toDouble()).toFloat(),
                topP = o.optDouble("topP", d.topP.toDouble()).toFloat(),
                topK = o.optInt("topK", d.topK),
                maxTokens = o.optInt("maxTokens", d.maxTokens),
                contextSize = o.optInt("contextSize", d.contextSize),
                threads = o.optInt("threads", d.threads)
            )
        }.getOrDefault(AppSettings())
    }

    fun saveSettings(context: Context, settings: AppSettings) {
        val o = JSONObject().apply {
            put("userName", settings.userName)
            put("themeMode", settings.themeMode)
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

    fun loadThreads(context: Context): List<ChatThread> {
        val p = prefs(context)
        val raw = p.getString(KEY_THREADS, null)
        if (raw != null) {
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val msgArr = o.optJSONArray("messages") ?: JSONArray()
                        val msgs = buildList {
                            for (j in 0 until msgArr.length()) {
                                val m = msgArr.getJSONObject(j)
                                val speed = if (m.has("speed") && !m.isNull("speed")) m.getDouble("speed") else null
                                val toolsArr = m.optJSONArray("tools") ?: JSONArray()
                                val tools = buildList {
                                    for (k in 0 until toolsArr.length()) add(toolsArr.getString(k))
                                }
                                add(ChatMessage(m.getString("role"), m.getString("content"), speed, tools))
                            }
                        }
                        val projId = if (o.has("projectId") && !o.isNull("projectId")) o.getString("projectId") else null
                        add(
                            ChatThread(
                                id = o.getString("id"),
                                title = o.getString("title"),
                                projectId = projId,
                                updatedMs = o.optLong("updatedMs", System.currentTimeMillis()),
                                messages = msgs
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        // Migrate single v1 chat history seamlessly if present.
        val legacy = p.getString(KEY_LEGACY_MESSAGES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(legacy)
            if (arr.length() == 0) return emptyList()
            val msgs = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val speed = if (o.has("speed") && !o.isNull("speed")) o.getDouble("speed") else null
                    add(ChatMessage(o.getString("role"), o.getString("content"), speed))
                }
            }
            val first = msgs.firstOrNull()?.content ?: "Previous chat"
            val title = if (first.length > 32) first.take(32) + "…" else first
            listOf(ChatThread("c_legacy", title, null, System.currentTimeMillis(), msgs))
        }.getOrDefault(emptyList())
    }

    fun saveThreads(context: Context, threads: List<ChatThread>) {
        // Keep latest 50 threads to keep SharedPreferences lightweight.
        val arr = JSONArray()
        for (t in threads.take(50)) {
            val msgArr = JSONArray()
            for (m in t.messages) {
                val mo = JSONObject().apply {
                    put("role", m.role)
                    put("content", m.content)
                    if (m.speedTokPerSec != null) put("speed", m.speedTokPerSec)
                    if (m.toolsUsed.isNotEmpty()) put("tools", JSONArray(m.toolsUsed))
                }
                msgArr.put(mo)
            }
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                if (t.projectId != null) put("projectId", t.projectId)
                put("updatedMs", t.updatedMs)
                put("messages", msgArr)
            })
        }
        prefs(context).edit().putString(KEY_THREADS, arr.toString()).apply()
    }

    fun loadPlugins(context: Context): List<PluginItem> {
        val defaults = defaultPlugins()
        val raw = prefs(context).getString(KEY_PLUGINS, null) ?: return defaults
        return runCatching {
            val o = JSONObject(raw)
            defaults.map { item ->
                if (o.has(item.id)) item.copy(enabled = o.getBoolean(item.id)) else item
            }
        }.getOrDefault(defaults)
    }

    fun savePlugins(context: Context, plugins: List<PluginItem>) {
        val o = JSONObject()
        for (p in plugins) o.put(p.id, p.enabled)
        prefs(context).edit().putString(KEY_PLUGINS, o.toString()).apply()
    }

    fun loadProjects(context: Context): List<ProjectItem> {
        val raw = prefs(context).getString(KEY_PROJECTS, null) ?: return defaultProjects()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(ProjectItem(o.getString("id"), o.getString("name"), o.optString("desc", ""), o.optString("prompt", "")))
                }
            }
        }.getOrDefault(defaultProjects())
    }

    fun saveProjects(context: Context, projects: List<ProjectItem>) {
        val arr = JSONArray()
        for (p in projects) {
            arr.put(JSONObject().apply {
                put("id", p.id); put("name", p.name); put("desc", p.desc); put("prompt", p.systemPrompt)
            })
        }
        prefs(context).edit().putString(KEY_PROJECTS, arr.toString()).apply()
    }

    fun loadTasks(context: Context): List<TaskTemplate> {
        val raw = prefs(context).getString(KEY_TASKS, null) ?: return defaultTasks()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(TaskTemplate(o.getString("id"), o.getString("title"), o.getString("prompt")))
                }
            }
        }.getOrDefault(defaultTasks())
    }

    fun saveTasks(context: Context, tasks: List<TaskTemplate>) {
        val arr = JSONArray()
        for (t in tasks) {
            arr.put(JSONObject().apply {
                put("id", t.id); put("title", t.title); put("prompt", t.prompt)
            })
        }
        prefs(context).edit().putString(KEY_TASKS, arr.toString()).apply()
    }

    fun loadNotes(context: Context): List<NoteItem> {
        val raw = prefs(context).getString(KEY_NOTES, null) ?: return defaultNotes()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(NoteItem(o.getString("id"), o.getString("title"), o.optString("body", "")))
                }
            }
        }.getOrDefault(defaultNotes())
    }

    fun saveNotes(context: Context, notes: List<NoteItem>) {
        val arr = JSONArray()
        for (n in notes) {
            arr.put(JSONObject().apply {
                put("id", n.id); put("title", n.title); put("body", n.body)
            })
        }
        prefs(context).edit().putString(KEY_NOTES, arr.toString()).apply()
    }
}
