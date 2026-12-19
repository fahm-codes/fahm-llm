package com.fahmllm.app

import android.Manifest
import android.app.ActivityManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.StatFs
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt
import org.json.JSONObject

private const val APP_VERSION = "2.5.4.1"
private const val SUPPORT_NUMBER = "01896476174"
private const val GITHUB_REPO_URL = "https://github.com/fahm-codes/fahm-llm"

private val StatusGreenDark = Color(0xFF4ADE80)
private val StatusGreenLight = Color(0xFF16A34A)
private val MatteEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

// Matte neutral Kimi-inspired palette (no generic neon cyan glow).
private val FahmDarkColors = darkColorScheme(
    primary = Color(0xFFECECED),
    onPrimary = Color(0xFF121212),
    primaryContainer = Color(0xFF232325),
    onPrimaryContainer = Color(0xFFECECED),
    secondary = Color(0xFFD4D4D8),
    background = Color(0xFF121212),
    onBackground = Color(0xFFECECED),
    surface = Color(0xFF181819),
    onSurface = Color(0xFFECECED),
    surfaceVariant = Color(0xFF202022),
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFF2C2C2F),
    error = Color(0xFFE06C75)
)

private val FahmLightColors = lightColorScheme(
    primary = Color(0xFF18181B),
    onPrimary = Color(0xFFFAFAFA),
    primaryContainer = Color(0xFFEFEFF1),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF3F3F46),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF18181B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18181B),
    surfaceVariant = Color(0xFFF1F1F2),
    onSurfaceVariant = Color(0xFF71717A),
    outline = Color(0xFFE4E4E7),
    error = Color(0xFFDC2626)
)

private enum class AppPage {
    CHAT, MODELS, PLUGINS, TASKS, PROJECTS, HISTORY, SETTINGS, PROFILE, FEEDBACK
}

private data class QuickSuggestion(val label: String, val sub: String, val prompt: String)

private val defaultSuggestions = listOf(
    QuickSuggestion("Coding Help", "কোডিং সাহায্য", "Write a clean Python function to reverse a string and explain it."),
    QuickSuggestion("Write & Translate", "বাংলায় লেখা / অনুবাদ", "Draft a polite professional email and translate it into Bengali."),
    QuickSuggestion("Ask Anything", "যেকোনো প্রশ্ন", "What are the key advantages of Snapdragon 8 Gen 5?"),
    QuickSuggestion("Ideas & Summary", "আইডিয়া ও সামারি", "Give me 5 practical productivity tips for students.")
)

private fun shortModelName(pathOrName: String?): String {
    if (pathOrName.isNullOrBlank()) return "Select model"
    val file = if (pathOrName.contains('/')) File(pathOrName).name else pathOrName
    return file
        .replace(Regex("\\.gguf$", RegexOption.IGNORE_CASE), "")
        .replace("-Instruct", "", ignoreCase = true)
        .replace("-Q4_K_M", "", ignoreCase = true)
        .replace("-", " ")
}

private fun formatRelativeDate(ms: Long): String {
    val diff = System.currentTimeMillis() - ms
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        diff < 86_400_000L -> "Today"
        else -> SimpleDateFormat("dd MMM", Locale.US).format(Date(ms))
    }
}

private fun readDisplayName(context: Context, uri: Uri): String = runCatching {
    context.contentResolver.query(uri, null, null, null, null)?.use { c ->
        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (c.moveToFirst() && idx >= 0) {
            return@runCatching c.getString(idx) ?: "file"
        }
    }
    uri.lastPathSegment?.substringAfterLast('/') ?: "file"
}.getOrDefault("file")

private fun firstDisplayInitial(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return ""
    val cp = trimmed.codePointAt(0)
    return String(Character.toChars(cp)).uppercase(Locale.getDefault())
}

private fun avatarFile(context: Context): File = File(context.filesDir, "profile_avatar.jpg")

private fun loadAvatarBitmap(context: Context): Bitmap? = runCatching {
    val f = avatarFile(context)
    if (f.exists() && f.length() > 0) BitmapFactory.decodeFile(f.absolutePath) else null
}.getOrNull()

private fun saveAvatarFromUri(context: Context, uri: Uri): Bitmap? = runCatching {
    val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
    val maxSide = 384
    val scale = minOf(maxSide.toFloat() / raw.width, maxSide.toFloat() / raw.height, 1f)
    val resized = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            raw,
            (raw.width * scale).roundToInt().coerceAtLeast(1),
            (raw.height * scale).roundToInt().coerceAtLeast(1),
            true
        )
    } else raw
    FileOutputStream(avatarFile(context)).use { out ->
        resized.compress(Bitmap.CompressFormat.JPEG, 88, out)
    }
    resized
}.getOrNull()

private fun readDeviceMemoryAndStorage(context: Context): Pair<String, String> {
    val ramText = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val freeGb = info.availMem / (1024.0 * 1024.0 * 1024.0)
        val totalGb = info.totalMem / (1024.0 * 1024.0 * 1024.0)
        "%.1f / %.1f GB".format(Locale.US, freeGb, totalGb)
    }.getOrDefault("Unavailable")

    val storageText = runCatching {
        val stat = StatFs(context.filesDir.path)
        val freeGb = stat.availableBytes / (1024.0 * 1024.0 * 1024.0)
        val totalGb = stat.totalBytes / (1024.0 * 1024.0 * 1024.0)
        "%.1f / %.0f GB".format(Locale.US, freeGb, totalGb)
    }.getOrDefault("Unavailable")

    return ramText to storageText
}

private fun buildChatsExportMarkdown(threads: List<ChatThread>): String = buildString {
    appendLine("# FahmLLM Chat Backup")
    appendLine("Exported: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
    appendLine()
    for (t in threads) {
        appendLine("## ${t.title}")
        for (m in t.messages) {
            val who = if (m.role == "user") "You" else "FahmLLM"
            appendLine("**$who:**")
            appendLine(m.content)
            appendLine()
        }
        appendLine("---")
        appendLine()
    }
}

private data class UpdateInfo(
    val tag: String,
    val downloadUrl: String,
    val releaseUrl: String,
    val notes: String
)

private fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
    val rParts = remoteTag.trim().removePrefix("v").substringBefore('-').split('.').mapNotNull { it.toIntOrNull() }
    val cParts = currentVersion.trim().removePrefix("v").substringBefore('-').split('.').mapNotNull { it.toIntOrNull() }
    val maxLen = maxOf(rParts.size, cParts.size)
    for (i in 0 until maxLen) {
        val rv = rParts.getOrElse(i) { 0 }
        val cv = cParts.getOrElse(i) { 0 }
        if (rv != cv) return rv > cv
    }
    return false
}

private fun fetchLatestUpdateInfo(): Pair<UpdateInfo?, String> = runCatching {
    val conn = (URL("https://api.github.com/repos/fahm-codes/fahm-llm/releases/latest").openConnection() as HttpURLConnection).apply {
        connectTimeout = 5_000
        readTimeout = 6_000
        setRequestProperty("User-Agent", "FahmLLM-Android/$APP_VERSION")
        setRequestProperty("Accept", "application/json")
    }
    try {
        if (conn.responseCode == 404) return@runCatching null to "No release published yet"
        if (conn.responseCode !in 200..299) return@runCatching null to "Could not check (HTTP ${conn.responseCode})"
        val o = JSONObject(conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
        val tag = o.optString("tag_name", "")
        if (tag.isBlank()) return@runCatching null to "Check GitHub for latest build"
        val releaseUrl = o.optString("html_url", "$GITHUB_REPO_URL/releases/latest")
        val assets = o.optJSONArray("assets")
        var apkUrl = releaseUrl
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                val name = a.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = a.optString("browser_download_url", releaseUrl)
                    break
                }
            }
        }
        val notes = o.optString("body", "").lines().firstOrNull { it.isNotBlank() }?.take(120) ?: ""
        if (isNewerVersion(tag, APP_VERSION)) {
            UpdateInfo(tag, apkUrl, releaseUrl, notes) to "Update available: $tag"
        } else {
            null to "You are on the latest version (v$APP_VERSION)"
        }
    } finally {
        conn.disconnect()
    }
}.getOrDefault(null to "Offline — connect to internet to check updates")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var initialSettings by remember { mutableStateOf(AppPrefs.loadSettings(context)) }
            val isDark = when (initialSettings.themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val view = LocalView.current
            SideEffect {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
            MaterialTheme(colorScheme = if (isDark) FahmDarkColors else FahmLightColors) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    FahmLlmApp(
                        isDark = isDark,
                        settings = initialSettings,
                        onSettingsChanged = { updated ->
                            initialSettings = updated
                            AppPrefs.saveSettings(context, updated)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FahmLlmApp(
    isDark: Boolean,
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val voiceManager = remember { VoiceManager(context) }

    DisposableEffect(Unit) {
        onDispose { voiceManager.release() }
    }

    var currentPage by remember { mutableStateOf(AppPage.CHAT) }
    var showSplash by remember { mutableStateOf(true) }
    var welcomeAnimPlayed by remember { mutableStateOf(false) }
    var plugins by remember { mutableStateOf(AppPrefs.loadPlugins(context)) }
    var projects by remember { mutableStateOf(AppPrefs.loadProjects(context)) }
    var tasks by remember { mutableStateOf(AppPrefs.loadTasks(context)) }
    var notes by remember { mutableStateOf(AppPrefs.loadNotes(context)) }
    var threads by remember { mutableStateOf(AppPrefs.loadThreads(context)) }

    var activeThreadId by remember { mutableStateOf<String?>(null) }
    var activeProjectId by remember { mutableStateOf<String?>(null) }
    val messages = remember { mutableStateListOf<ChatMessage>() }

    var localModels by remember { mutableStateOf(ModelManager.listLocalModels(context)) }
    var loadedModelPath by remember { mutableStateOf<String?>(null) }
    var modelInfo by remember { mutableStateOf("") }
    var isLoadingModel by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Composer & overlays
    var composerText by remember { mutableStateOf("") }
    var attachMenuOpen by remember { mutableStateOf(false) }
    var connectorMenuOpen by remember { mutableStateOf(false) }
    val pendingAttachments = remember { mutableStateListOf<AttachmentItem>() }
    var showNotebookModal by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showVoiceCall by remember { mutableStateOf(false) }
    var voiceCallMuted by remember { mutableStateOf(false) }
    var voiceCallStatus by remember { mutableStateOf("Listening…") }
    var voiceCallCaption by remember { mutableStateOf("Speak in English or Bengali") }

    // Download / import state
    var activeDownloadId by remember { mutableStateOf<String?>(null) }
    var downloadLabel by remember { mutableStateOf("") }
    var downloadBytes by remember { mutableLongStateOf(0L) }
    var downloadTotal by remember { mutableLongStateOf(-1L) }
    val downloadCancelFlag = remember { AtomicBoolean(false) }

    var avatarBitmap by remember { mutableStateOf(loadAvatarBitmap(context)) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var updateBannerDismissed by remember { mutableStateOf(false) }

    fun toast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun copyText(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("FahmLLM", text))
        toast("Copied")
    }

    fun openExternalUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure { toast("No browser found") }
    }

    fun refreshModels() {
        localModels = ModelManager.listLocalModels(context)
    }

    fun persistCurrentThread() {
        if (messages.isEmpty()) return
        val firstUser = messages.firstOrNull { it.role == "user" }?.content ?: "New chat"
        val cleanTitle = firstUser.lines().lastOrNull { it.isNotBlank() }?.take(34) ?: "New chat"
        val title = if (firstUser.length > 34 && !cleanTitle.endsWith("…")) "$cleanTitle…" else cleanTitle
        val now = System.currentTimeMillis()
        val id = activeThreadId ?: ("c_$now").also { activeThreadId = it }
        val updated = ChatThread(id, title, activeProjectId, now, messages.toList())
        threads = listOf(updated) + threads.filterNot { it.id == id }
        AppPrefs.saveThreads(context, threads)
    }

    fun startNewChat() {
        if (isGenerating) LlamaEngine.stop()
        persistCurrentThread()
        activeThreadId = null
        messages.clear()
        pendingAttachments.clear()
        attachMenuOpen = false
        currentPage = AppPage.CHAT
        welcomeAnimPlayed = false
        scope.launch { drawerState.close() }
    }

    fun openThread(thread: ChatThread) {
        if (isGenerating) LlamaEngine.stop()
        persistCurrentThread()
        activeThreadId = thread.id
        activeProjectId = thread.projectId
        messages.clear()
        messages.addAll(thread.messages)
        currentPage = AppPage.CHAT
        scope.launch { drawerState.close() }
    }

    fun navigateTo(page: AppPage) {
        attachMenuOpen = false
        if (page == AppPage.MODELS) refreshModels()
        currentPage = page
        scope.launch { drawerState.close() }
    }

    fun loadModelFile(file: File, switchToChat: Boolean = false) {
        if (isLoadingModel || isGenerating) {
            toast("Wait for the current operation to finish")
            return
        }
        isLoadingModel = true
        statusMessage = null
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                LlamaEngine.init()
                LlamaEngine.loadModel(file.absolutePath, settings.contextSize, settings.threads)
            }
            isLoadingModel = false
            if (ok) {
                loadedModelPath = file.absolutePath
                modelInfo = withContext(Dispatchers.IO) { LlamaEngine.getModelInfo() }
                AppPrefs.saveLastModelPath(context, file.absolutePath)
                toast("Loaded ${shortModelName(file.name)}")
                if (switchToChat) currentPage = AppPage.CHAT
            } else {
                loadedModelPath = null
                modelInfo = ""
                statusMessage = "Failed to load model. Check free RAM or GGUF file."
                toast("Failed to load model")
            }
        }
    }

    fun unloadModel() {
        if (isGenerating) LlamaEngine.stop()
        scope.launch {
            withContext(Dispatchers.IO) { LlamaEngine.unload() }
            loadedModelPath = null
            modelInfo = ""
            AppPrefs.saveLastModelPath(context, null)
            toast("Model unloaded")
        }
    }

    fun sendPrompt(rawText: String, onFinished: ((String) -> Unit)? = null) {
        val text = rawText.trim()
        if (text.isEmpty() || isGenerating) return
        if (loadedModelPath == null) {
            toast("Load a model first")
            currentPage = AppPage.MODELS
            return
        }

        val attachedSnapshot = pendingAttachments.toList()
        pendingAttachments.clear()
        attachMenuOpen = false

        val displayMsg = buildString {
            if (attachedSnapshot.isNotEmpty()) {
                appendLine(attachedSnapshot.joinToString(" • ") { "[${it.type}: ${it.name}]" })
            }
            append(text)
        }.trim()

        val modelUserPrompt = buildString {
            for (att in attachedSnapshot) {
                if (!att.textContent.isNullOrBlank()) {
                    appendLine("--- Attached ${att.type}: ${att.name} ---")
                    appendLine(att.textContent.take(6000))
                    appendLine("--- End attachment ---")
                } else if (att.type == "Camera" || att.type == "Photo") {
                    appendLine("(Note: user attached image '${att.name}'. This text-only local model cannot inspect image pixels yet; politely note that if asked about image details.)")
                }
            }
            append(text)
        }

        messages.add(ChatMessage("user", displayMsg))
        messages.add(ChatMessage("assistant", ""))
        val assistantIdx = messages.lastIndex
        isGenerating = true

        val enabledPluginIds = plugins.filter { it.enabled }.map { it.id }.toSet()
        val projectPrompt = projects.firstOrNull { it.id == activeProjectId }?.systemPrompt?.takeIf { it.isNotBlank() }
        val baseSystemPrompt = projectPrompt ?: settings.systemPrompt
        val historySnapshot = messages.subList(0, assistantIdx).map { it.role to it.content }
        val currentSettings = settings

        scope.launch {
            val startNs = System.nanoTime()
            val accumulated = StringBuilder()
            var lastUiFlushMs = 0L

            val pluginCtx = withContext(Dispatchers.IO) {
                PluginsEngine.buildAugmentedContext(text, enabledPluginIds)
            }

            val fullSystem = buildString {
                if (baseSystemPrompt.isNotBlank()) appendLine(baseSystemPrompt.trim())
                if (pluginCtx.systemAppendix.isNotBlank()) {
                    appendLine()
                    appendLine(pluginCtx.systemAppendix)
                }
            }.trim()

            val conversationPairs = buildList {
                if (fullSystem.isNotBlank()) add("system" to fullSystem)
                for (i in historySnapshot.indices) {
                    if (i == historySnapshot.lastIndex) {
                        add("user" to modelUserPrompt)
                    } else {
                        add(historySnapshot[i])
                    }
                }
            }

            val generatedCount = withContext(Dispatchers.IO) {
                val prompt = LlamaEngine.formatChat(conversationPairs, addAssistant = true)
                LlamaEngine.generate(prompt, currentSettings) { chunk ->
                    accumulated.append(chunk)
                    val nowMs = System.currentTimeMillis()
                    if (nowMs - lastUiFlushMs >= 45L) {
                        lastUiFlushMs = nowMs
                        val snap = accumulated.toString()
                        scope.launch(Dispatchers.Main) {
                            if (isGenerating && assistantIdx < messages.size) {
                                messages[assistantIdx] = ChatMessage("assistant", snap, toolsUsed = pluginCtx.usedTools)
                            }
                        }
                    }
                    true
                }
            }

            isGenerating = false
            val elapsedSec = ((System.nanoTime() - startNs) / 1_000_000_000.0).coerceAtLeast(0.05)
            val tokPerSec = if (generatedCount > 0) generatedCount / elapsedSec else null
            val finalContent = when {
                accumulated.isNotEmpty() -> accumulated.toString().trim()
                generatedCount < 0 -> "Generation error (code $generatedCount). Try starting a new chat or lowering context size."
                else -> "(Stopped)"
            }
            if (assistantIdx < messages.size) {
                messages[assistantIdx] = ChatMessage("assistant", finalContent, tokPerSec, pluginCtx.usedTools)
            }
            persistCurrentThread()
            onFinished?.invoke(finalContent)
        }
    }

    fun startDownload(id: String, label: String, url: String, fileName: String) {
        if (activeDownloadId != null) {
            toast("Another download/import is running")
            return
        }
        activeDownloadId = id
        downloadLabel = label
        downloadBytes = 0L
        downloadTotal = -1L
        downloadCancelFlag.set(false)

        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    ModelManager.downloadModel(
                        context = context,
                        urlString = url,
                        fileName = fileName,
                        isCancelled = { downloadCancelFlag.get() },
                        onProgress = { dl, total ->
                            downloadBytes = dl
                            downloadTotal = total
                        }
                    )
                }
            }
            activeDownloadId = null
            refreshModels()
            result.onSuccess { toast("Downloaded ${it.name}") }
                .onFailure { toast(it.message ?: "Download failed") }
        }
    }

    fun startModelImport(uri: Uri) {
        if (activeDownloadId != null) {
            toast("Wait for current download/import")
            return
        }
        activeDownloadId = "import"
        downloadLabel = "Importing GGUF model…"
        downloadBytes = 0L
        downloadTotal = -1L
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    ModelManager.importFromUri(context, uri) { copied, total ->
                        downloadBytes = copied
                        downloadTotal = total
                    }
                }
            }
            activeDownloadId = null
            refreshModels()
            result.onSuccess { toast("Imported ${it.name}") }
                .onFailure { toast(it.message ?: "Import failed") }
        }
    }

    // Voice call hands-free loop helper
    fun runVoiceTurn() {
        if (!showVoiceCall || voiceCallMuted) return
        voiceCallStatus = "Listening…"
        voiceCallCaption = "Speak in English or Bengali"
        voiceManager.startListening(
            onPartial = { p -> voiceCallCaption = p },
            onResult = { spoken ->
                if (!showVoiceCall) return@startListening
                voiceCallStatus = "Thinking…"
                voiceCallCaption = "“$spoken”"
                sendPrompt(spoken) { reply ->
                    if (!showVoiceCall) return@sendPrompt
                    voiceCallStatus = "Speaking…"
                    voiceCallCaption = reply.replace(Regex("<think>[\\s\\S]*?</think>"), "").trim().take(180)
                    voiceManager.speak(reply) {
                        scope.launch(Dispatchers.Main) {
                            if (showVoiceCall && !voiceCallMuted) runVoiceTurn()
                        }
                    }
                }
            },
            onError = { err ->
                if (!showVoiceCall) return@startListening
                voiceCallStatus = err
                voiceCallCaption = "Tap Mute or speak again"
            }
        )
    }

    var pendingVoiceAction by remember { mutableStateOf<String?>(null) }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            toast("Microphone permission is required for voice")
            pendingVoiceAction = null
            return@rememberLauncherForActivityResult
        }
        when (pendingVoiceAction) {
            "dictate" -> {
                toast("Listening…")
                voiceManager.startListening(
                    onPartial = { composerText = it },
                    onResult = { composerText = it },
                    onError = { toast(it) }
                )
            }
            "call" -> {
                if (loadedModelPath == null) {
                    toast("Load a model first")
                    currentPage = AppPage.MODELS
                } else {
                    showVoiceCall = true
                    voiceCallMuted = false
                    runVoiceTurn()
                }
            }
        }
        pendingVoiceAction = null
    }

    fun triggerVoice(action: String) {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            pendingVoiceAction = action
            if (action == "dictate") {
                toast("Listening…")
                voiceManager.startListening(
                    onPartial = { composerText = it },
                    onResult = { composerText = it },
                    onError = { toast(it) }
                )
                pendingVoiceAction = null
            } else {
                if (loadedModelPath == null) {
                    toast("Load a model first")
                    currentPage = AppPage.MODELS
                } else {
                    showVoiceCall = true
                    voiceCallMuted = false
                    runVoiceTurn()
                }
                pendingVoiceAction = null
            }
        } else {
            pendingVoiceAction = action
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Attachments launchers
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            pendingAttachments.add(AttachmentItem("Camera", "photo_${System.currentTimeMillis() % 10000}.jpg"))
            toast("Photo attached")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingAttachments.add(AttachmentItem("Photo", readDisplayName(context, uri)))
        }
    }

    val localFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val name = readDisplayName(context, uri)
        if (name.endsWith(".gguf", ignoreCase = true)) {
            startModelImport(uri)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText().take(8000)
                    }
                }.getOrNull()
            }
            if (!content.isNullOrBlank()) {
                pendingAttachments.add(AttachmentItem("File", name, content))
                toast("Attached $name")
            } else {
                toast("Could not read text from $name")
            }
        }
    }

    val modelImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) startModelImport(uri)
    }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = withContext(Dispatchers.IO) { saveAvatarFromUri(context, uri) }
            if (saved != null) {
                avatarBitmap = saved
                toast("Profile photo updated")
            } else {
                toast("Could not load image")
            }
        }
    }

    val exportChatsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val md = buildChatsExportMarkdown(threads)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(md.toByteArray(Charsets.UTF_8)) } != null
                }.getOrDefault(false)
            }
            toast(if (ok) "Chats exported" else "Export failed")
        }
    }

    // Auto-load last used model and silently check GitHub Releases for updates on launch
    LaunchedEffect(Unit) {
        val last = AppPrefs.loadLastModelPath(context)
        if (last != null && File(last).exists()) {
            loadModelFile(File(last), switchToChat = false)
        }
        val (info, _) = withContext(Dispatchers.IO) { fetchLatestUpdateInfo() }
        if (info != null) {
            availableUpdate = info
        }
    }

    // Auto-dismiss splash after 2.3s
    LaunchedEffect(showSplash) {
        if (showSplash) {
            delay(2300)
            showSplash = false
        }
    }

    val statusDotColor = when {
        currentPage != AppPage.CHAT -> MaterialTheme.colorScheme.secondary
        loadedModelPath != null -> if (isDark) StatusGreenDark else StatusGreenLight
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val headerLabel = when (currentPage) {
        AppPage.MODELS -> "Models"
        AppPage.PLUGINS -> "Plugins"
        AppPage.TASKS -> "Task Center"
        AppPage.PROJECTS -> "Projects"
        AppPage.HISTORY -> "Chat History"
        AppPage.SETTINGS -> "Settings"
        AppPage.PROFILE -> "Profile"
        AppPage.FEEDBACK -> "Developer Request"
        AppPage.CHAT -> projects.firstOrNull { it.id == activeProjectId }?.name ?: shortModelName(loadedModelPath)
    }

    // Handle Android system Back button/gesture properly instead of exiting from sub-pages.
    BackHandler(
        enabled = showVoiceCall || showSupportDialog || showNotebookModal || attachMenuOpen || connectorMenuOpen ||
            drawerState.isOpen || currentPage != AppPage.CHAT
    ) {
        when {
            showVoiceCall -> {
                showVoiceCall = false
                voiceManager.stopListening()
                voiceManager.stopSpeaking()
            }
            showSupportDialog -> showSupportDialog = false
            showNotebookModal -> showNotebookModal = false
            attachMenuOpen -> attachMenuOpen = false
            connectorMenuOpen -> connectorMenuOpen = false
            drawerState.isOpen -> scope.launch { drawerState.close() }
            currentPage != AppPage.CHAT -> currentPage = AppPage.CHAT
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(282.dp),
                    drawerContainerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        // Brand header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Image(
                                    painter = painterResource(R.drawable.fahmllm_icon),
                                    contentDescription = "FahmLLM",
                                    modifier = Modifier.size(26.dp)
                                )
                                Text("FahmLLM", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            }
                            IconButton(onClick = { scope.launch { drawerState.close() } }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Scrollable menu
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { startNewChat() }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("New Chat", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Workspace",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )

                            DrawerNavRow("Plugins", "${plugins.count { it.enabled }} on") { navigateTo(AppPage.PLUGINS) }
                            DrawerNavRow("Task Center", "${tasks.size + if (activeDownloadId != null) 1 else 0}") { navigateTo(AppPage.TASKS) }
                            DrawerNavRow("Projects", "${projects.size}") { navigateTo(AppPage.PROJECTS) }
                            DrawerNavRow("Models", "${localModels.size}") { navigateTo(AppPage.MODELS) }
                            DrawerNavRow("Settings", null) { navigateTo(AppPage.SETTINGS) }
                            DrawerNavRow("Feedback / Report Bug", null) { navigateTo(AppPage.FEEDBACK) }
                            DrawerNavRow("Support fahm-codes", null) {
                                scope.launch { drawerState.close() }
                                showSupportDialog = true
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Chat History", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "All",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.clickable { navigateTo(AppPage.HISTORY) }
                                )
                            }

                            if (threads.isEmpty()) {
                                Text(
                                    "No saved chats",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            } else {
                                threads.take(4).forEach { t ->
                                    val selected = t.id == activeThreadId
                                    Text(
                                        text = t.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                            .clickable { openThread(t) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Active Model",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            Text(
                                text = shortModelName(loadedModelPath),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .clickable { navigateTo(AppPage.MODELS) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        // Clean credit footer
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Built by fahm-codes", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("v$APP_VERSION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FooterPill("GitHub", filled = true) { openExternalUrl(GITHUB_REPO_URL) }
                                FooterPill("Report Bug", filled = false) { navigateTo(AppPage.FEEDBACK) }
                                FooterPill(if (isDark) "Light" else "Dark", filled = false) {
                                    onSettingsChanged(settings.copy(themeMode = if (isDark) "light" else "dark"))
                                }
                            }
                        }
                    }
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Kimi-style minimal top header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .clickable {
                                navigateTo(if (currentPage == AppPage.CHAT) AppPage.MODELS else AppPage.CHAT)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .widthIn(max = 200.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = headerLabel,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            if (currentPage == AppPage.CHAT) startNewChat() else navigateTo(AppPage.CHAT)
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "New Chat", modifier = Modifier.size(20.dp))
                        }
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable { navigateTo(AppPage.PROFILE) },
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = avatarBitmap
                            val initial = firstDisplayInitial(settings.userName)
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Profile",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (initial.isNotEmpty()) {
                                Text(initial, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            } else {
                                Icon(Icons.Default.Person, contentDescription = "Profile", modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }

                if (isLoadingModel) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(2.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
                // Subtle in-app update banner when a newer GitHub Release exists
                val pendingUpdate = availableUpdate
                if (pendingUpdate != null && !updateBannerDismissed) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Update available: ${pendingUpdate.tag}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            if (pendingUpdate.notes.isNotBlank()) {
                                Text(pendingUpdate.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        FooterPill("Update", filled = true) { openExternalUrl(pendingUpdate.downloadUrl) }
                        Text(
                            "Later",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable { updateBannerDismissed = true }.padding(horizontal = 4.dp)
                        )
                    }
                }

                statusMessage?.let { msg ->
                    if (!isLoadingModel) {
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (currentPage) {
                        AppPage.CHAT -> ChatScreen(
                            userName = settings.userName,
                            messages = messages,
                            hasLoadedModel = loadedModelPath != null,
                            modelLabel = shortModelName(loadedModelPath),
                            localModels = localModels,
                            loadedModelPath = loadedModelPath,
                            plugins = plugins,
                            onTogglePlugin = { id ->
                                plugins = plugins.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
                                AppPrefs.savePlugins(context, plugins)
                            },
                            onOpenPlugins = { navigateTo(AppPage.PLUGINS) },
                            onSelectModel = { loadModelFile(it, switchToChat = false) },
                            isGenerating = isGenerating,
                            showSplash = showSplash,
                            welcomeAnimPlayed = welcomeAnimPlayed,
                            onMarkWelcomePlayed = { welcomeAnimPlayed = true },
                            composerText = composerText,
                            onComposerChange = { composerText = it },
                            attachMenuOpen = attachMenuOpen,
                            onToggleAttachMenu = { attachMenuOpen = it },
                            connectorMenuOpen = connectorMenuOpen,
                            onToggleConnectorMenu = { connectorMenuOpen = it },
                            pendingAttachments = pendingAttachments,
                            onRemoveAttachment = { idx ->
                                if (idx in pendingAttachments.indices) pendingAttachments.removeAt(idx)
                            },
                            onPickCamera = {
                                attachMenuOpen = false
                                cameraLauncher.launch(null)
                            },
                            onPickPhoto = {
                                attachMenuOpen = false
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onPickFile = {
                                attachMenuOpen = false
                                localFileLauncher.launch(arrayOf("*/*"))
                            },
                            onOpenNotebook = {
                                attachMenuOpen = false
                                showNotebookModal = true
                            },
                            onMicClick = { triggerVoice("dictate") },
                            onVoiceCallClick = { triggerVoice("call") },
                            onOpenModels = { navigateTo(AppPage.MODELS) },
                            onSend = { text ->
                                composerText = ""
                                sendPrompt(text)
                            },
                            onStop = { LlamaEngine.stop() },
                            onCopy = ::copyText
                        )

                        AppPage.MODELS -> ModelsScreen(
                            localModels = localModels,
                            loadedModelPath = loadedModelPath,
                            modelInfo = modelInfo,
                            isLoadingModel = isLoadingModel,
                            activeDownloadId = activeDownloadId,
                            downloadLabel = downloadLabel,
                            downloadBytes = downloadBytes,
                            downloadTotal = downloadTotal,
                            onCancelDownload = { downloadCancelFlag.set(true) },
                            onImportLocal = { modelImportLauncher.launch(arrayOf("*/*")) },
                            onLoadModel = { loadModelFile(it, switchToChat = true) },
                            onUnloadModel = ::unloadModel,
                            onDeleteModel = { model ->
                                if (loadedModelPath == model.file.absolutePath) unloadModel()
                                model.file.delete()
                                refreshModels()
                                toast("Deleted ${model.name}")
                            },
                            onDownloadPreset = { p -> startDownload(p.id, p.name, p.url, p.fileName) },
                            onDownloadCustom = { url ->
                                val clean = url.trim()
                                if (!clean.startsWith("https://")) {
                                    toast("Enter a valid HTTPS .gguf link")
                                } else {
                                    val name = clean.substringAfterLast('/').substringBefore('?').ifBlank { "custom_model.gguf" }
                                    startDownload("custom", name, clean, name)
                                }
                            }
                        )

                        AppPage.PLUGINS -> PluginsScreen(
                            plugins = plugins,
                            onToggle = { id ->
                                plugins = plugins.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
                                AppPrefs.savePlugins(context, plugins)
                            }
                        )

                        AppPage.TASKS -> TasksScreen(
                            tasks = tasks,
                            activeDownloadLabel = if (activeDownloadId != null) downloadLabel else null,
                            downloadBytes = downloadBytes,
                            downloadTotal = downloadTotal,
                            onRunTask = { prompt ->
                                currentPage = AppPage.CHAT
                                sendPrompt(prompt)
                            },
                            onAddTask = { title, prompt ->
                                tasks = listOf(TaskTemplate("t_${System.currentTimeMillis()}", title, prompt)) + tasks
                                AppPrefs.saveTasks(context, tasks)
                            },
                            onDeleteTask = { id ->
                                tasks = tasks.filterNot { it.id == id }
                                AppPrefs.saveTasks(context, tasks)
                            }
                        )

                        AppPage.PROJECTS -> ProjectsScreen(
                            projects = projects,
                            activeProjectId = activeProjectId,
                            onSelectProject = { id ->
                                activeProjectId = if (activeProjectId == id) null else id
                                currentPage = AppPage.CHAT
                            },
                            onAddProject = { name, prompt ->
                                val p = ProjectItem(
                                    "p_${System.currentTimeMillis()}",
                                    name,
                                    "Custom workspace",
                                    prompt.ifBlank { settings.systemPrompt }
                                )
                                projects = listOf(p) + projects
                                AppPrefs.saveProjects(context, projects)
                            },
                            onDeleteProject = { id ->
                                if (activeProjectId == id) activeProjectId = null
                                projects = projects.filterNot { it.id == id }
                                AppPrefs.saveProjects(context, projects)
                            }
                        )

                        AppPage.HISTORY -> HistoryScreen(
                            threads = threads,
                            onOpen = ::openThread,
                            onDelete = { id ->
                                threads = threads.filterNot { it.id == id }
                                if (activeThreadId == id) {
                                    activeThreadId = null
                                    messages.clear()
                                }
                                AppPrefs.saveThreads(context, threads)
                            },
                            onNewChat = ::startNewChat
                        )

                        AppPage.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onThemeModeChange = { mode ->
                                onSettingsChanged(settings.copy(themeMode = mode))
                            },
                            onSave = { updated ->
                                onSettingsChanged(updated)
                                toast("Settings saved")
                            }
                        )

                        AppPage.PROFILE -> ProfileScreen(
                            userName = settings.userName,
                            avatarBitmap = avatarBitmap,
                            modelCount = localModels.size,
                            savedChatCount = threads.size,
                            updateStatus = updateStatus,
                            isCheckingUpdate = isCheckingUpdate,
                            onPickAvatar = {
                                avatarPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onRemoveAvatar = {
                                runCatching { avatarFile(context).delete() }
                                avatarBitmap = null
                                toast("Photo removed")
                            },
                            onSaveName = { name ->
                                onSettingsChanged(settings.copy(userName = name))
                                toast("Saved")
                            },
                            onExportChats = {
                                if (threads.isEmpty()) toast("No saved chats to export")
                                else exportChatsLauncher.launch("fahmllm_chats.md")
                            },
                            onClearAllChats = {
                                threads = emptyList()
                                activeThreadId = null
                                messages.clear()
                                AppPrefs.saveThreads(context, emptyList())
                                toast("All chats cleared")
                            },
                            onCheckUpdates = {
                                if (!isCheckingUpdate) {
                                    isCheckingUpdate = true
                                    updateStatus = null
                                    scope.launch {
                                        val (info, label) = withContext(Dispatchers.IO) { fetchLatestUpdateInfo() }
                                        isCheckingUpdate = false
                                        updateStatus = label
                                        if (info != null) {
                                            availableUpdate = info
                                            updateBannerDismissed = false
                                        }
                                    }
                                }
                            },
                            onOpenModels = { navigateTo(AppPage.MODELS) },
                            onOpenSettings = { navigateTo(AppPage.SETTINGS) },
                            onOpenFeedback = { navigateTo(AppPage.FEEDBACK) },
                            onOpenSupport = { showSupportDialog = true },
                            onOpenGitHub = { openExternalUrl(GITHUB_REPO_URL) },
                            onOpenBuilds = { openExternalUrl("$GITHUB_REPO_URL/actions") }
                        )

                        AppPage.FEEDBACK -> FeedbackScreen(
                            activeModel = shortModelName(loadedModelPath),
                            settings = settings,
                            onOpenGitHubIssue = { title, body ->
                                val url = "$GITHUB_REPO_URL/issues/new?title=${Uri.encode(title)}&body=${Uri.encode(body)}"
                                openExternalUrl(url)
                            },
                            onCopy = ::copyText
                        )
                    }
                }
            }
        }

        // Redesigned Support fahm-codes / Creator Tip card
        if (showSupportDialog) {
            SupportDeveloperDialog(
                onDismiss = { showSupportDialog = false },
                onCopy = { text -> copyText(text) },
                onOpenGitHub = { openExternalUrl(GITHUB_REPO_URL) }
            )
        }

        // Notebook Picker Modal
        if (showNotebookModal) {
            NotebookDialog(
                notes = notes,
                onDismiss = { showNotebookModal = false },
                onSaveNote = { title, body ->
                    notes = listOf(NoteItem("n_${System.currentTimeMillis()}", title, body)) + notes
                    AppPrefs.saveNotes(context, notes)
                },
                onUseNote = { note ->
                    pendingAttachments.add(AttachmentItem("Note", note.title, "${note.title}\n${note.body}"))
                    showNotebookModal = false
                },
                onDeleteNote = { id ->
                    notes = notes.filterNot { it.id == id }
                    AppPrefs.saveNotes(context, notes)
                }
            )
        }

        // Voice Call Chat Overlay
        AnimatedVisibility(
            visible = showVoiceCall,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180))
        ) {
            VoiceCallOverlay(
                modelLabel = shortModelName(loadedModelPath),
                status = voiceCallStatus,
                caption = voiceCallCaption,
                muted = voiceCallMuted,
                onToggleMute = {
                    voiceCallMuted = !voiceCallMuted
                    if (voiceCallMuted) {
                        voiceManager.stopListening()
                        voiceManager.stopSpeaking()
                        voiceCallStatus = "Muted"
                    } else {
                        runVoiceTurn()
                    }
                },
                onEndCall = {
                    showVoiceCall = false
                    voiceManager.stopListening()
                    voiceManager.stopSpeaking()
                }
            )
        }

        // Seamless matte opening splash animation
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(360))
        ) {
            SplashOverlay(
                isDark = isDark,
                onSkip = { showSplash = false }
            )
        }
    }
}

@Composable
private fun DrawerNavRow(label: String, badge: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp)
        if (!badge.isNullOrBlank()) {
            Text(
                badge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun FooterPill(text: String, filled: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = if (filled) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (filled) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
private fun SplashOverlay(isDark: Boolean, onSkip: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val logoAlpha by animateFloatAsState(if (started) 1f else 0f, tween(650, easing = MatteEase), label = "logoA")
    val logoScale by animateFloatAsState(if (started) 1f else 0.96f, tween(650, easing = MatteEase), label = "logoS")
    val textAlpha by animateFloatAsState(if (started) 1f else 0f, tween(550, delayMillis = 280, easing = MatteEase), label = "textA")
    val footAlpha by animateFloatAsState(if (started) 1f else 0f, tween(500, delayMillis = 560, easing = MatteEase), label = "footA")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSkip() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 48.dp, horizontal = 24.dp)
    ) {
        Text(
            "Tap anywhere to skip",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(modifier = Modifier.alpha(logoAlpha).scale(logoScale)) {
                if (isDark) {
                    Image(
                        painter = painterResource(R.drawable.fahmllm_logo_full),
                        contentDescription = "FahmLLM",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.width(260.dp)
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(R.drawable.fahmllm_icon),
                            contentDescription = "FahmLLM",
                            modifier = Modifier.size(62.dp)
                        )
                        Column {
                            Text(
                                buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF18181B))) { append("Fahm") }
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF3F3F46))) { append("LLM") }
                                },
                                fontSize = 30.sp,
                                lineHeight = 32.sp
                            )
                            Text(
                                "PERSONAL AI ASSISTANT",
                                fontSize = 11.sp,
                                letterSpacing = 1.6.sp,
                                color = Color(0xFF71717A)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.alpha(textAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("Welcome! What would you like to do?", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("স্বাগতম! আজকে কী কাজ করতে চান?", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).alpha(footAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text("Built by fahm-codes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("100% Offline • Powered by llama.cpp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun ChatScreen(
    userName: String,
    messages: List<ChatMessage>,
    hasLoadedModel: Boolean,
    modelLabel: String,
    localModels: List<LocalModelFile>,
    loadedModelPath: String?,
    plugins: List<PluginItem>,
    onTogglePlugin: (String) -> Unit,
    onOpenPlugins: () -> Unit,
    onSelectModel: (File) -> Unit,
    isGenerating: Boolean,
    showSplash: Boolean,
    welcomeAnimPlayed: Boolean,
    onMarkWelcomePlayed: () -> Unit,
    composerText: String,
    onComposerChange: (String) -> Unit,
    attachMenuOpen: Boolean,
    onToggleAttachMenu: (Boolean) -> Unit,
    connectorMenuOpen: Boolean,
    onToggleConnectorMenu: (Boolean) -> Unit,
    pendingAttachments: List<AttachmentItem>,
    onRemoveAttachment: (Int) -> Unit,
    onPickCamera: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickFile: () -> Unit,
    onOpenNotebook: () -> Unit,
    onMicClick: () -> Unit,
    onVoiceCallClick: () -> Unit,
    onOpenModels: () -> Unit,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onCopy: (String) -> Unit
) {
    val anyOnlineConnectorOn = plugins.any { it.isOnline && it.enabled }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.content?.length) {
        if (messages.isNotEmpty()) listState.scrollToItem(messages.lastIndex)
    }

    // Typewriter welcome state (runs once right after splash closes)
    val line1Full = if (userName.isNotBlank()) "Welcome, ${userName.trim()}" else "Welcome to FahmLLM"
    val line2Full = if (hasLoadedModel) "What would you like to do today?" else "Load a model to get started"

    var typed1 by remember { mutableStateOf(if (welcomeAnimPlayed) line1Full else "") }
    var typed2 by remember { mutableStateOf(if (welcomeAnimPlayed) line2Full else "") }
    var showBn by remember { mutableStateOf(welcomeAnimPlayed) }
    var showChips by remember { mutableStateOf(welcomeAnimPlayed) }

    LaunchedEffect(showSplash, messages.isEmpty(), line1Full, line2Full) {
        if (showSplash || messages.isNotEmpty()) return@LaunchedEffect
        if (welcomeAnimPlayed) {
            typed1 = line1Full
            typed2 = line2Full
            showBn = true
            showChips = true
            return@LaunchedEffect
        }
        typed1 = ""; typed2 = ""; showBn = false; showChips = false
        for (i in 1..line1Full.length) {
            typed1 = line1Full.take(i)
            delay(32)
        }
        delay(90)
        for (i in 1..line2Full.length) {
            typed2 = line2Full.take(i)
            delay(24)
        }
        showBn = true
        delay(140)
        showChips = true
        onMarkWelcomePlayed()
    }

    Box(modifier = Modifier.fillMaxSize().imePadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.fahmllm_icon),
                        contentDescription = "FahmLLM",
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (typed1.length < line1Full.length && !showSplash) "$typed1|" else typed1,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (typed1.length == line1Full.length && typed2.length < line2Full.length && !showSplash) "$typed2|" else typed2,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    val bnAlpha by animateFloatAsState(if (showBn) 1f else 0f, tween(450, easing = MatteEase), label = "bn")
                    Text(
                        text = if (hasLoadedModel) "স্বাগতম! আজকে কী কাজ করতে চান?" else "শুরু করতে Models থেকে ফ্রি GGUF লোড করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.alpha(bnAlpha)
                    )

                    Spacer(Modifier.height(24.dp))
                    if (hasLoadedModel) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            for (row in defaultSuggestions.chunked(2)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    row.forEachIndexed { idx, chip ->
                                        val globalIdx = defaultSuggestions.indexOf(chip)
                                        val chipAlpha by animateFloatAsState(
                                            targetValue = if (showChips) 1f else 0f,
                                            animationSpec = tween(420, delayMillis = globalIdx * 90, easing = MatteEase),
                                            label = "ca$globalIdx"
                                        )
                                        val chipOffset by animateFloatAsState(
                                            targetValue = if (showChips) 0f else 14f,
                                            animationSpec = tween(420, delayMillis = globalIdx * 90, easing = MatteEase),
                                            label = "co$globalIdx"
                                        )
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .alpha(chipAlpha)
                                                .offset { IntOffset(0, chipOffset.roundToInt()) }
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                                .clickable(enabled = showChips) { onSend(chip.prompt) }
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                        ) {
                                            Text(chip.label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                            Spacer(Modifier.height(2.dp))
                                            Text(chip.sub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = onOpenModels,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Choose a Model")
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    itemsIndexed(messages) { idx, msg ->
                        if (msg.role == "user") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 300.dp)
                                        .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    SelectionContainer {
                                        Text(
                                            msg.content,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        } else {
                            val streaming = isGenerating && idx == messages.lastIndex
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary)
                                    )
                                    Text(modelLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (msg.toolsUsed.isNotEmpty()) {
                                        Text(
                                            "• Used ${msg.toolsUsed.joinToString(", ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                AssistantRichText(
                                    rawContent = msg.content,
                                    isStreaming = streaming,
                                    onCopyCode = onCopy
                                )
                                if (!streaming && msg.content.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        if (msg.speedTokPerSec != null) {
                                            Text(
                                                "%.1f tok/s".format(msg.speedTokPerSec),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            "Copy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.clickable { onCopy(msg.content) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Pending attachment pills
            if (pendingAttachments.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pendingAttachments.forEachIndexed { i, att ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("${att.type}: ${att.name}", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove",
                                modifier = Modifier.size(14.dp).clickable { onRemoveAttachment(i) },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Two-row minimalist mobile composer card
            val plusRotation by animateFloatAsState(
                targetValue = if (attachMenuOpen) 45f else 0f,
                animationSpec = tween(260, easing = MatteEase),
                label = "plusRot"
            )
            Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 2.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                        .padding(start = 14.dp, end = 8.dp, top = 11.dp, bottom = 7.dp)
                ) {
                    // Row 1: spacious text input
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp)) {
                        if (composerText.isEmpty()) {
                            Text(
                                "Ask anything offline…",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = composerText,
                            onValueChange = onComposerChange,
                            textStyle = TextStyle(color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Row 2: [+] [FahmLLM Logo -> Connectors]          [Mic] [Voice / ↑]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                onToggleConnectorMenu(false)
                                onToggleAttachMenu(!attachMenuOpen)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Attach",
                                modifier = Modifier.size(20.dp).rotate(plusRotation)
                            )
                        }

                        // User's own FahmLLM logo opens Connectors / Plugins popover
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onToggleAttachMenu(false)
                                    onToggleConnectorMenu(!connectorMenuOpen)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.fahmllm_icon),
                                contentDescription = "Connectors",
                                modifier = Modifier.size(21.dp)
                            )
                            if (anyOnlineConnectorOn) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 5.dp, end = 5.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(StatusGreenDark)
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        if (isGenerating) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .clickable { onStop() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(17.dp))
                            }
                        } else if (composerText.isNotBlank()) {
                            IconButton(onClick = onMicClick, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .clickable { onSend(composerText) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "Send", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(17.dp))
                            }
                        } else {
                            IconButton(onClick = onMicClick, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .clickable { onVoiceCallClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.GraphicEq, contentDescription = "Voice Call Chat", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
                Text(
                    "100% offline • Built by fahm-codes",
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp, bottom = 0.dp)
                )
            }
        }

        // Tap-outside backdrop for floating popovers (+, Connectors)
        if (attachMenuOpen || connectorMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        onToggleAttachMenu(false)
                        onToggleConnectorMenu(false)
                    }
            )
        }

        // Sleek floating anchored + popover
        AnimatedVisibility(
            visible = attachMenuOpen,
            enter = fadeIn(tween(180)) + scaleIn(tween(240, easing = MatteEase), initialScale = 0.9f, transformOrigin = TransformOrigin(0.08f, 1f)) + slideInVertically(tween(240, easing = MatteEase)) { 18 },
            exit = fadeOut(tween(140)) + scaleOut(tween(160), targetScale = 0.94f, transformOrigin = TransformOrigin(0.08f, 1f)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 104.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(232.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(6.dp)
            ) {
                AttachMenuRow(Icons.Default.PhotoCamera, "Camera", "Take a photo", onPickCamera)
                AttachMenuRow(Icons.Default.PhotoLibrary, "Photos", "Pick from gallery", onPickPhoto)
                AttachMenuRow(Icons.Default.Description, "Local File", "Docs, code or text", onPickFile)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                AttachMenuRow(Icons.Default.MenuBook, "Notebook", "Attach a saved note", onOpenNotebook)
            }
        }

        // Quick Connectors / Plugins popover anchored right above FahmLLM logo
        AnimatedVisibility(
            visible = connectorMenuOpen,
            enter = fadeIn(tween(180)) + scaleIn(tween(240, easing = MatteEase), initialScale = 0.9f, transformOrigin = TransformOrigin(0.22f, 1f)) + slideInVertically(tween(240, easing = MatteEase)) { 18 },
            exit = fadeOut(tween(140)) + scaleOut(tween(160), targetScale = 0.94f, transformOrigin = TransformOrigin(0.22f, 1f)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 104.dp)
        ) {
            val quickIds = setOf("github_lookup", "web_search", "wikipedia", "weather", "smart_calc", "bengali_translator")
            Column(
                modifier = Modifier
                    .width(256.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    "CONNECTORS & TOOLS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
                plugins.filter { it.id in quickIds }.forEach { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onTogglePlugin(pl.id) }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.name, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (pl.isOnline) "Online • auto-fallback" else "Offline", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            if (pl.enabled) "On" else "Off",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (pl.enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (pl.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "All plugins →",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            onToggleConnectorMenu(false)
                            onOpenPlugins()
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun AttachMenuRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun VoiceCallOverlay(
    modelLabel: String,
    status: String,
    caption: String,
    muted: Boolean,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "orb")
    val pulse by inf.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Voice Chat • Offline", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(modelLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(if (muted) 1f else pulse)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(40.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(status, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Text(
                    caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 280.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable { onToggleMute() },
                contentAlignment = Alignment.Center
            ) {
                Text(if (muted) "Unmute" else "Mute", style = MaterialTheme.typography.labelSmall)
            }
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
                    .clickable { onEndCall() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Close, contentDescription = "End Call", tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun NotebookDialog(
    notes: List<NoteItem>,
    onDismiss: () -> Unit,
    onSaveNote: (String, String) -> Unit,
    onUseNote: (NoteItem) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Notebook (Offline)", fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Note title…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    placeholder = { Text("Write note content…") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (title.isNotBlank() || body.isNotBlank()) {
                            onSaveNote(title.trim().ifBlank { "Quick Note" }, body.trim())
                            title = ""; body = ""
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Note") }

                Column(modifier = Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    notes.forEach { n ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, fontWeight = FontWeight.Medium, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (n.body.isNotBlank()) {
                                    Text(n.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            TextButton(onClick = { onUseNote(n) }) { Text("Use") }
                            IconButton(onClick = { onDeleteNote(n.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun ModelsScreen(
    localModels: List<LocalModelFile>,
    loadedModelPath: String?,
    modelInfo: String,
    isLoadingModel: Boolean,
    activeDownloadId: String?,
    downloadLabel: String,
    downloadBytes: Long,
    downloadTotal: Long,
    onCancelDownload: () -> Unit,
    onImportLocal: () -> Unit,
    onLoadModel: (File) -> Unit,
    onUnloadModel: () -> Unit,
    onDeleteModel: (LocalModelFile) -> Unit,
    onDownloadPreset: (ModelPreset) -> Unit,
    onDownloadCustom: (String) -> Unit
) {
    var customUrl by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<LocalModelFile?>(null) }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete Model?") },
            text = { Text("Remove ${target.name} (${ModelManager.formatSize(target.sizeBytes)})?") },
            confirmButton = {
                TextButton(onClick = { pendingDelete = null; onDeleteModel(target) }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (activeDownloadId != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(downloadLabel, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (activeDownloadId != "import") {
                        IconButton(onClick = onCancelDownload, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Close, contentDescription = "Cancel", modifier = Modifier.size(16.dp)) }
                    }
                }
                if (downloadTotal > 0) {
                    val frac = (downloadBytes.toFloat() / downloadTotal.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth())
                    Text("${ModelManager.formatSize(downloadBytes)} / ${ModelManager.formatSize(downloadTotal)} (${(frac * 100).roundToInt()}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(ModelManager.formatSize(downloadBytes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        OutlinedButton(onClick = onImportLocal, enabled = activeDownloadId == null, shape = CircleShape, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Import local .gguf file")
        }

        Text("INSTALLED (${localModels.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (localModels.isEmpty()) {
            Text("No models installed yet. Download one below or import a .gguf file.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            localModels.forEach { model ->
                val isActive = loadedModelPath == model.file.absolutePath
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(shortModelName(model.name), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                if (isActive && modelInfo.isNotBlank()) "${ModelManager.formatSize(model.sizeBytes)} • $modelInfo" else ModelManager.formatSize(model.sizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isActive) {
                            Text("Active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isActive) {
                            OutlinedButton(onClick = onUnloadModel, shape = CircleShape) { Text("Unload") }
                        } else {
                            Button(onClick = { onLoadModel(model.file) }, enabled = !isLoadingModel, shape = CircleShape) {
                                if (isLoadingModel) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp) else Text("Load")
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { pendingDelete = model }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("FREE MODELS (16 GB RAM)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ModelManager.presets.forEach { p ->
            val exists = localModels.any { it.name.equals(p.fileName, ignoreCase = true) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(p.name, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Text("${p.sizeLabel} • ${p.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                if (exists) {
                    Text("Saved", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Button(
                        onClick = { onDownloadPreset(p) },
                        enabled = activeDownloadId == null,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Get")
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("CUSTOM HUGGING FACE URL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = customUrl,
            onValueChange = { customUrl = it },
            placeholder = { Text("https://huggingface.co/.../model.gguf") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onDownloadCustom(customUrl) },
            enabled = activeDownloadId == null && customUrl.isNotBlank(),
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Download GGUF") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PluginsScreen(plugins: List<PluginItem>, onToggle: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Offline plugins always run locally. Online plugins use free keyless APIs and silently skip when offline.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text("OFFLINE PLUGINS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
        plugins.filter { !it.isOnline }.forEach { pl -> PluginRow(pl) { onToggle(pl.id) } }
        Text("ONLINE PLUGINS (AUTO-FALLBACK)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp))
        plugins.filter { it.isOnline }.forEach { pl -> PluginRow(pl) { onToggle(pl.id) } }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PluginRow(item: PluginItem, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(item.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = item.enabled, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun TasksScreen(
    tasks: List<TaskTemplate>,
    activeDownloadLabel: String?,
    downloadBytes: Long,
    downloadTotal: Long,
    onRunTask: (String) -> Unit,
    onAddTask: (String, String) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var newTitle by remember { mutableStateOf("") }
    var newPrompt by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Active downloads and reusable one-tap prompt tasks.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (activeDownloadLabel != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Downloading: $activeDownloadLabel", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                if (downloadTotal > 0) {
                    LinearProgressIndicator(progress = { (downloadBytes.toFloat() / downloadTotal.toFloat()).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("New Task Template", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, placeholder = { Text("Task title…") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newPrompt, onValueChange = { newPrompt = it }, placeholder = { Text("Prompt to run…") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (newTitle.isNotBlank() && newPrompt.isNotBlank()) {
                        onAddTask(newTitle.trim(), newPrompt.trim())
                        newTitle = ""; newPrompt = ""
                    }
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save Task") }
        }

        tasks.forEach { t ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(t.title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text(t.prompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onDeleteTask(t.id) }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                }
                Button(onClick = { onRunTask(t.prompt) }, shape = CircleShape, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                    Text("Run")
                }
            }
        }
    }
}

@Composable
private fun ProjectsScreen(
    projects: List<ProjectItem>,
    activeProjectId: String?,
    onSelectProject: (String) -> Unit,
    onAddProject: (String, String) -> Unit,
    onDeleteProject: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Organize chats with dedicated custom instructions per project.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Create Project", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Project name (e.g. App Ideas)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = prompt, onValueChange = { prompt = it }, placeholder = { Text("System instruction…") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAddProject(name.trim(), prompt.trim())
                        name = ""; prompt = ""
                    }
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create") }
        }

        projects.forEach { p ->
            val isActive = p.id == activeProjectId
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(p.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    if (isActive) Text("Active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Text(p.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (isActive) {
                        OutlinedButton(onClick = { onSelectProject(p.id) }, shape = CircleShape) { Text("Deactivate") }
                    } else {
                        Button(onClick = { onSelectProject(p.id) }, shape = CircleShape) { Text("Open Project") }
                    }
                    TextButton(onClick = { onDeleteProject(p.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    threads: List<ChatThread>,
    onOpen: (ChatThread) -> Unit,
    onDelete: (String) -> Unit,
    onNewChat: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${threads.size} saved conversations (offline)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onNewChat, shape = CircleShape, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) { Text("+ New") }
        }
        if (threads.isEmpty()) {
            Text("No conversations yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 24.dp))
        } else {
            threads.forEach { t ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .clickable { onOpen(t) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.title, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${formatRelativeDate(t.updatedMs)} • ${t.messages.size} messages", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { onDelete(t.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: AppSettings,
    onThemeModeChange: (String) -> Unit,
    onSave: (AppSettings) -> Unit
) {
    var systemPrompt by remember(settings) { mutableStateOf(settings.systemPrompt) }
    var temperature by remember(settings) { mutableFloatStateOf(settings.temperature) }
    var contextSize by remember(settings) { mutableIntStateOf(settings.contextSize) }
    var maxTokens by remember(settings) { mutableIntStateOf(settings.maxTokens) }
    var threads by remember(settings) { mutableIntStateOf(settings.threads) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("APPEARANCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("system" to "System", "dark" to "Dark", "light" to "Light").forEach { (mode, label) ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)
                    )
                }
            }
        }

        Text("SYSTEM PROMPT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(value = systemPrompt, onValueChange = { systemPrompt = it }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())

        Column {
            Text("Temperature: ${"%.2f".format(temperature)}", fontSize = 14.sp)
            Slider(value = temperature, onValueChange = { temperature = it }, valueRange = 0f..1.5f, colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary))
        }

        Column {
            Text("CPU Threads: $threads", fontSize = 14.sp)
            Text("Snapdragon 8 Gen 5 works best at 4–6 threads. Reload model after changing.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(value = threads.toFloat(), onValueChange = { threads = it.roundToInt() }, valueRange = 2f..8f, steps = 5)
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Context Size (reload model)", fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2048, 4096, 8192).forEach { sz ->
                    FilterChip(
                        selected = contextSize == sz,
                        onClick = { contextSize = sz },
                        label = { Text("$sz") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Max Reply Tokens", fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(512, 1024, 2048, 4096).forEach { lim ->
                    FilterChip(
                        selected = maxTokens == lim,
                        onClick = { maxTokens = lim },
                        label = { Text("$lim") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)
                    )
                }
            }
        }

        Button(
            onClick = { onSave(settings.copy(systemPrompt = systemPrompt, temperature = temperature, contextSize = contextSize, maxTokens = maxTokens, threads = threads)) },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save Settings") }
    }
}

@Composable
private fun ProfileScreen(
    userName: String,
    avatarBitmap: Bitmap?,
    modelCount: Int,
    savedChatCount: Int,
    updateStatus: String?,
    isCheckingUpdate: Boolean,
    onPickAvatar: () -> Unit,
    onRemoveAvatar: () -> Unit,
    onSaveName: (String) -> Unit,
    onExportChats: () -> Unit,
    onClearAllChats: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenGitHub: () -> Unit,
    onOpenBuilds: () -> Unit
) {
    val context = LocalContext.current
    var draftName by remember(userName) { mutableStateOf(userName) }
    var confirmClear by remember { mutableStateOf(false) }
    val (ramInfo, storageInfo) = remember { readDeviceMemoryAndStorage(context) }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Clear all chats?") },
            text = { Text("This deletes all $savedChatCount saved conversations from this phone. Your downloaded models will stay safe.") },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClearAllChats() }) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable { onPickAvatar() },
                contentAlignment = Alignment.Center
            ) {
                val initial = firstDisplayInitial(userName)
                when {
                    avatarBitmap != null -> Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    initial.isNotEmpty() -> Text(initial, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                    else -> Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(32.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (avatarBitmap != null) "Change photo" else "Add photo",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onPickAvatar() }
                )
                if (avatarBitmap != null) {
                    Text(
                        "Remove",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.clickable { onRemoveAvatar() }
                    )
                }
            }
            Text(userName.trim().ifBlank { "Local User" }, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("100% Private • No account needed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text("DISPLAY NAME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = draftName, onValueChange = { draftName = it }, placeholder = { Text("Enter your name…") }, singleLine = true, modifier = Modifier.weight(1f))
            Button(onClick = { onSaveName(draftName.trim()) }, shape = CircleShape) { Text("Save") }
        }

        Text("DEVICE & STATS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Free RAM", ramInfo, Modifier.weight(1f))
            StatCard("Free Storage", storageInfo, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Installed Models", "$modelCount", Modifier.weight(1f))
            StatCard("Saved Chats", "$savedChatCount", Modifier.weight(1f))
        }

        Text("DATA & BACKUP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
        ) {
            ActionRow("Export All Chats (.md)", onExportChats)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = savedChatCount > 0) { confirmClear = true }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Clear All Chats",
                    fontSize = 14.sp,
                    color = if (savedChatCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
        ) {
            ActionRow("Manage Models", onOpenModels)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            ActionRow("Inference Settings", onOpenSettings)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            ActionRow("Feedback / Report Bug", onOpenFeedback)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            ActionRow("Support fahm-codes", onOpenSupport)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("About FahmLLM", fontWeight = FontWeight.SemiBold)
            Text("Version $APP_VERSION • Offline arm64-v8a", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Built by fahm-codes", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("Powered by llama.cpp (MIT)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (isCheckingUpdate) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            }
            if (updateStatus != null) {
                Text(updateStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FooterPill("Check Updates", filled = true, onClick = onCheckUpdates)
                FooterPill("GitHub", filled = false, onClick = onOpenGitHub)
                FooterPill("Builds", filled = false, onClick = onOpenBuilds)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ActionRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp)
        Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FeedbackScreen(
    activeModel: String,
    settings: AppSettings,
    onOpenGitHubIssue: (title: String, body: String) -> Unit,
    onCopy: (String) -> Unit
) {
    var type by remember { mutableStateOf("bug") }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    fun buildBody(): String {
        val prefix = if (type == "bug") "[Bug]" else "[Feature]"
        return "$prefix ${title.ifBlank { "Untitled" }}\n\nDetails:\n${details.ifBlank { "(no details)" }}\n\n---\nApp: FahmLLM v$APP_VERSION (arm64-v8a)\nModel: $activeModel\nContext: ${settings.contextSize} | Threads: ${settings.threads}"
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Send a bug report or improvement idea directly to the developer (fahm-codes).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(
                selected = type == "bug",
                onClick = { type = "bug" },
                label = { Text("Bug Report") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)
            )
            FilterChip(
                selected = type == "feature",
                onClick = { type = "feature" },
                label = { Text("Improve / Idea") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)
            )
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text(if (type == "bug") "e.g. Crash when loading 14B model" else "e.g. Add PDF reader") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = details,
            onValueChange = { details = it },
            placeholder = { Text("Describe what happened or what to improve…") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text("Auto-attached diagnostics", style = MaterialTheme.typography.labelMedium)
            Text("FahmLLM v$APP_VERSION • arm64-v8a • Model: $activeModel • Ctx: ${settings.contextSize} • Threads: ${settings.threads}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Button(
            onClick = {
                val prefix = if (type == "bug") "[Bug] " else "[Feature] "
                onOpenGitHubIssue(prefix + title.ifBlank { "FahmLLM Request" }, buildBody())
            },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Send via GitHub Issue") }

        OutlinedButton(onClick = { onCopy(buildBody()) }, shape = CircleShape, modifier = Modifier.fillMaxWidth()) {
            Text("Copy Report (Offline)")
        }
    }
}

@Composable
private fun SupportDeveloperDialog(
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit,
    onOpenGitHub: () -> Unit
) {
    data class TipTier(val id: String, val icon: String, val label: String, val amount: String, val msg: String)

    val tiers = remember {
        listOf(
            TipTier("tea", "🍵", "Tea", "৳50", "A warm cup while fixing bugs"),
            TipTier("coffee", "☕", "Coffee", "৳100", "Keeps the late-night builds alive"),
            TipTier("fuel", "⚡", "Fuel", "৳250", "Boosts new PC & Android releases"),
            TipTier("custom", "✨", "Custom", "Any", "Any amount means a lot — thank you!")
        )
    }
    val methods = remember {
        listOf(
            "bKash" to Color(0xFFE2136E),
            "Nagad" to Color(0xFFF7941D),
            "Rocket" to Color(0xFF8C3494),
            "Upay" to Color(0xFF16A34A)
        )
    }
    var selectedTier by remember { mutableIntStateOf(1) }
    var selectedMethod by remember { mutableIntStateOf(0) }
    var customAmount by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2200)
            copied = false
        }
    }

    val tier = tiers[selectedTier]
    val (methodName, methodColor) = methods[selectedMethod]
    val displayAmount = if (tier.id == "custom") {
        val cleaned = customAmount.filter { it.isDigit() }.take(6)
        if (cleaned.isNotEmpty()) "৳$cleaned" else "Any amount"
    } else {
        tier.amount
    }
    val strongBorder = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
        ) {
            // Hero row matching FahmLLM Dark / Light palette
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tier.icon, fontSize = 20.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Support fahm-codes", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(
                                if (displayAmount == "Any amount") "Custom" else displayAmount,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            tier.msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tier selector: Tea / Coffee / Fuel / Custom
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tiers.forEachIndexed { idx, item ->
                        val active = idx == selectedTier
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (active) strongBorder else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedTier = idx }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(item.icon, fontSize = 16.sp)
                            Text(
                                item.label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                item.amount,
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Live custom BDT input
                if (tier.id == "custom") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, strongBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("৳", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        BasicTextField(
                            value = customAmount,
                            onValueChange = { next -> customAmount = next.filter { it.isDigit() }.take(6) },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                if (customAmount.isEmpty()) {
                                    Text(
                                        "Enter amount (e.g. 500)",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                inner()
                            }
                        )
                        Text("BDT", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Payment method pills with subtle brand dot
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    methods.forEachIndexed { idx, (name, dotColor) ->
                        val active = idx == selectedMethod
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (active) dotColor else MaterialTheme.colorScheme.outline,
                                    CircleShape
                                )
                                .clickable { selectedMethod = idx }
                                .padding(vertical = 7.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                name,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                // One-tap copy strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .clickable {
                            onCopy(SUPPORT_NUMBER)
                            copied = true
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "$methodName Personal · Send Money",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            SUPPORT_NUMBER,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(if (copied) "Copied" else "Copy", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Primary FahmLLM CTA
                Button(
                    onClick = {
                        onCopy(SUPPORT_NUMBER)
                        copied = true
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text(
                        when {
                            copied && displayAmount != "Any amount" -> "Copied $SUPPORT_NUMBER ✓ · Open $methodName ($displayAmount)"
                            copied -> "Copied $SUPPORT_NUMBER ✓ · Open $methodName"
                            displayAmount != "Any amount" -> "Copy Number · Send $displayAmount via $methodName"
                            else -> "Copy Number · via $methodName"
                        },
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Footer row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "100% optional · Zero ads",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Star on GitHub",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable(onClick = onOpenGitHub)
                    )
                }
            }
        }
    }
}
