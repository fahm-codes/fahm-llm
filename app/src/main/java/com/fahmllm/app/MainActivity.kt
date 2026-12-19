package com.fahmllm.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

private val TealPrimary = Color(0xFF0F766E)
private val TealAccent = Color(0xFF2DD4BF)

private val FahmDarkColors = darkColorScheme(
    primary = TealAccent,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF99F6E4)
)

private val FahmLightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF134E4A),
    secondary = Color(0xFF0D9488)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colors = if (isSystemInDarkTheme()) FahmDarkColors else FahmLightColors
            MaterialTheme(colorScheme = colors) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FahmLlmApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FahmLlmApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var settings by remember { mutableStateOf(AppPrefs.loadSettings(context)) }
    val messages = remember {
        mutableStateListOf<ChatMessage>().apply { addAll(AppPrefs.loadMessages(context)) }
    }
    var localModels by remember { mutableStateOf(ModelManager.listLocalModels(context)) }
    var loadedModelPath by remember { mutableStateOf<String?>(null) }
    var modelInfo by remember { mutableStateOf("") }
    var isLoadingModel by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Download / import state
    var activeDownloadId by remember { mutableStateOf<String?>(null) }
    var downloadLabel by remember { mutableStateOf("") }
    var downloadBytes by remember { mutableLongStateOf(0L) }
    var downloadTotal by remember { mutableLongStateOf(-1L) }
    val downloadCancelFlag = remember { AtomicBoolean(false) }

    fun refreshModels() {
        localModels = ModelManager.listLocalModels(context)
    }

    fun toast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun loadModelFile(file: File, switchToChat: Boolean = false) {
        if (isLoadingModel || isGenerating) {
            toast("Please wait for current operation to finish")
            return
        }
        isLoadingModel = true
        statusMessage = "Loading ${file.name}..."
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
                statusMessage = null
                toast("Loaded ${file.name}")
                if (switchToChat) selectedTab = 0
            } else {
                loadedModelPath = null
                modelInfo = ""
                statusMessage = "Failed to load model. Check RAM or GGUF file."
                toast("Failed to load ${file.name}")
            }
        }
    }

    fun unloadModel() {
        if (isGenerating) {
            LlamaEngine.stop()
        }
        scope.launch {
            withContext(Dispatchers.IO) { LlamaEngine.unload() }
            loadedModelPath = null
            modelInfo = ""
            AppPrefs.saveLastModelPath(context, null)
            toast("Model unloaded")
        }
    }

    fun sendPrompt(userText: String) {
        val text = userText.trim()
        if (text.isEmpty() || isGenerating) return
        if (loadedModelPath == null) {
            toast("Load a model first from Models tab")
            selectedTab = 1
            return
        }

        messages.add(ChatMessage("user", text))
        messages.add(ChatMessage("assistant", ""))
        val assistantIdx = messages.lastIndex
        isGenerating = true

        // Snapshot conversation before launching background inference
        val conversationPairs = buildList {
            if (settings.systemPrompt.isNotBlank()) {
                add("system" to settings.systemPrompt.trim())
            }
            for (i in 0 until assistantIdx) {
                add(messages[i].role to messages[i].content)
            }
        }
        val currentSettings = settings

        scope.launch {
            val startNs = System.nanoTime()
            val accumulated = StringBuilder()
            var lastUiFlushMs = 0L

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
                                messages[assistantIdx] = ChatMessage("assistant", snap)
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
                generatedCount < 0 -> "⚠️ Generation error (code $generatedCount). Try clearing chat or lowering context size."
                else -> "(Stopped)"
            }
            if (assistantIdx < messages.size) {
                messages[assistantIdx] = ChatMessage("assistant", finalContent, tokPerSec)
            }
            AppPrefs.saveMessages(context, messages.toList())
        }
    }

    fun startDownload(id: String, label: String, url: String, fileName: String) {
        if (activeDownloadId != null) {
            toast("Another download/import is already running")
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
            result.onSuccess {
                toast("Downloaded ${it.name}")
            }.onFailure { err ->
                toast(err.message ?: "Download failed")
            }
        }
    }

    fun startImport(uri: Uri) {
        if (activeDownloadId != null) {
            toast("Wait for current download/import to finish")
            return
        }
        activeDownloadId = "import"
        downloadLabel = "Importing local GGUF..."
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
            result.onSuccess {
                toast("Imported ${it.name}")
            }.onFailure { err ->
                toast(err.message ?: "Import failed")
            }
        }
    }

    // Auto-load last used model on launch if file exists
    LaunchedEffect(Unit) {
        val last = AppPrefs.loadLastModelPath(context)
        if (last != null) {
            val f = File(last)
            if (f.exists() && f.isFile) {
                loadModelFile(f, switchToChat = false)
            }
        }
    }

    val loadedName = loadedModelPath?.let { File(it).nameWithoutExtension }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                title = {
                    Column {
                        Text("FahmLLM", fontWeight = FontWeight.Bold)
                        Text(
                            text = when {
                                isLoadingModel -> "Loading model..."
                                loadedName != null -> "● $loadedName"
                                else -> "No model loaded (offline)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (loadedName != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    if (selectedTab == 0 && messages.isNotEmpty() && !isGenerating) {
                        IconButton(onClick = {
                            messages.clear()
                            AppPrefs.saveMessages(context, emptyList())
                        }) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear chat")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Chat") },
                    label = { Text("Chat") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = {
                        refreshModels()
                        selectedTab = 1
                    },
                    icon = { Icon(Icons.Default.Storage, contentDescription = "Models") },
                    label = { Text("Models") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isLoadingModel) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (statusMessage != null && !isLoadingModel) {
                Text(
                    text = statusMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            when (selectedTab) {
                0 -> ChatTab(
                    messages = messages,
                    hasLoadedModel = loadedModelPath != null,
                    isGenerating = isGenerating,
                    onOpenModels = { selectedTab = 1 },
                    onSend = ::sendPrompt,
                    onStop = {
                        LlamaEngine.stop()
                    },
                    onCopy = { text ->
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("FahmLLM", text))
                        toast("Copied")
                    }
                )
                1 -> ModelsTab(
                    localModels = localModels,
                    loadedModelPath = loadedModelPath,
                    modelInfo = modelInfo,
                    isLoadingModel = isLoadingModel,
                    activeDownloadId = activeDownloadId,
                    downloadLabel = downloadLabel,
                    downloadBytes = downloadBytes,
                    downloadTotal = downloadTotal,
                    onCancelDownload = { downloadCancelFlag.set(true) },
                    onImportLocal = ::startImport,
                    onLoadModel = { loadModelFile(it, switchToChat = true) },
                    onUnloadModel = ::unloadModel,
                    onDeleteModel = { model ->
                        if (loadedModelPath == model.file.absolutePath) {
                            unloadModel()
                        }
                        model.file.delete()
                        refreshModels()
                        toast("Deleted ${model.name}")
                    },
                    onDownloadPreset = { p ->
                        startDownload(p.id, p.name, p.url, p.fileName)
                    },
                    onDownloadCustom = { url ->
                        val cleanUrl = url.trim()
                        if (!cleanUrl.startsWith("https://")) {
                            toast("Enter a valid HTTPS .gguf link")
                        } else {
                            val name = cleanUrl.substringAfterLast('/').substringBefore('?')
                                .ifBlank { "custom_model.gguf" }
                            startDownload("custom", name, cleanUrl, name)
                        }
                    }
                )
                2 -> SettingsTab(
                    settings = settings,
                    onSave = { updated ->
                        settings = updated
                        AppPrefs.saveSettings(context, updated)
                        toast("Settings saved")
                    }
                )
            }
        }
    }
}

@Composable
private fun ChatTab(
    messages: List<ChatMessage>,
    hasLoadedModel: Boolean,
    isGenerating: Boolean,
    onOpenModels: () -> Unit,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onCopy: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.content?.length) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (hasLoadedModel) "Offline LLM Ready" else "No Local Model Loaded",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (hasLoadedModel)
                            "Ask anything in Bengali or English — 100% offline on your phone."
                        else
                            "Download a free GGUF model or pick one from phone storage to start chatting offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!hasLoadedModel) {
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onOpenModels) {
                            Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Go to Models")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(messages) { idx, msg ->
                    val isUser = msg.role == "user"
                    val isActiveStream = isGenerating && idx == messages.lastIndex && !isUser
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isUser) 16.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 16.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                SelectionContainer {
                                    Text(
                                        text = when {
                                            msg.content.isEmpty() && isActiveStream -> "Thinking..."
                                            isActiveStream -> msg.content + " ▍"
                                            else -> msg.content
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!isUser && !isActiveStream && msg.content.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (msg.speedTokPerSec != null) {
                                            Text(
                                                text = "%.1f tok/s".format(msg.speedTokPerSec),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(
                                            onClick = { onCopy(msg.content) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.ContentCopy,
                                                contentDescription = "Copy",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Message FahmLLM...") },
                modifier = Modifier.weight(1f),
                maxLines = 4,
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            if (isGenerating) {
                FilledIconButton(
                    onClick = onStop,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop")
                }
            } else {
                FilledIconButton(
                    onClick = {
                        val toSend = input
                        input = ""
                        onSend(toSend)
                    },
                    enabled = input.isNotBlank(),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
private fun ModelsTab(
    localModels: List<LocalModelFile>,
    loadedModelPath: String?,
    modelInfo: String,
    isLoadingModel: Boolean,
    activeDownloadId: String?,
    downloadLabel: String,
    downloadBytes: Long,
    downloadTotal: Long,
    onCancelDownload: () -> Unit,
    onImportLocal: (Uri) -> Unit,
    onLoadModel: (File) -> Unit,
    onUnloadModel: () -> Unit,
    onDeleteModel: (LocalModelFile) -> Unit,
    onDownloadPreset: (ModelPreset) -> Unit,
    onDownloadCustom: (String) -> Unit
) {
    var customUrl by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<LocalModelFile?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportLocal(uri)
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Model?") },
            text = { Text("Remove ${target.name} (${ModelManager.formatSize(target.sizeBytes)}) from app storage?") },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    onDeleteModel(target)
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active progress card (download or import)
        if (activeDownloadId != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = downloadLabel,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (activeDownloadId != "import") {
                            IconButton(onClick = onCancelDownload, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel")
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (downloadTotal > 0) {
                        val frac = (downloadBytes.toFloat() / downloadTotal.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${ModelManager.formatSize(downloadBytes)} / ${ModelManager.formatSize(downloadTotal)} (${(frac * 100).roundToInt()}%)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = ModelManager.formatSize(downloadBytes),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Local GGUF Picker button
        OutlinedButton(
            onClick = { filePicker.launch(arrayOf("*/*")) },
            enabled = activeDownloadId == null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Import .gguf file from phone storage")
        }

        // Local models section
        Text("Installed Models (${localModels.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (localModels.isEmpty()) {
            Text(
                "No models installed yet. Download one below or import a .gguf file.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            localModels.forEach { model ->
                val isActive = loadedModelPath == model.file.absolutePath
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isActive) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Loaded",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                model.name,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isActive && modelInfo.isNotBlank())
                                "${ModelManager.formatSize(model.sizeBytes)} • $modelInfo"
                            else
                                ModelManager.formatSize(model.sizeBytes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isActive) {
                                OutlinedButton(onClick = onUnloadModel) {
                                    Text("Unload")
                                }
                            } else {
                                Button(
                                    onClick = { onLoadModel(model.file) },
                                    enabled = !isLoadingModel
                                ) {
                                    if (isLoadingModel) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Text("Load")
                                    }
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { pendingDelete = model }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // Curated free models
        Text("Free Models (16 GB RAM Ready)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        ModelManager.presets.forEach { preset ->
            val alreadyExists = localModels.any { it.name.equals(preset.fileName, ignoreCase = true) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.name, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${preset.sizeLabel} • ${preset.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (alreadyExists) {
                        Text(
                            "Saved",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Button(
                            onClick = { onDownloadPreset(preset) },
                            enabled = activeDownloadId == null,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Get")
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // Custom HTTPS GGUF URL
        Text("Custom Hugging Face GGUF URL", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = customUrl,
            onValueChange = { customUrl = it },
            placeholder = { Text("https://huggingface.co/.../resolve/main/model.gguf") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onDownloadCustom(customUrl) },
            enabled = activeDownloadId == null && customUrl.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Download Custom GGUF")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsTab(
    settings: AppSettings,
    onSave: (AppSettings) -> Unit
) {
    var systemPrompt by remember(settings) { mutableStateOf(settings.systemPrompt) }
    var temperature by remember(settings) { mutableFloatStateOf(settings.temperature) }
    var contextSize by remember(settings) { mutableIntStateOf(settings.contextSize) }
    var maxTokens by remember(settings) { mutableIntStateOf(settings.maxTokens) }
    var threads by remember(settings) { mutableIntStateOf(settings.threads) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Inference Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        OutlinedTextField(
            value = systemPrompt,
            onValueChange = { systemPrompt = it },
            label = { Text("System Prompt") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Column {
            Text("Temperature: ${"%.2f".format(temperature)}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "0.0 = precise/deterministic, 0.7 = balanced, 1.0+ = creative",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = temperature,
                onValueChange = { temperature = it },
                valueRange = 0f..1.5f
            )
        }

        Column {
            Text("CPU Threads: $threads", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Snapdragon 8 Gen 5 works best at 4–6 threads. Applies when reloading a model.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = threads.toFloat(),
                onValueChange = { threads = it.roundToInt() },
                valueRange = 2f..8f,
                steps = 5
            )
        }

        Column {
            Text("Context Size (requires model reload)", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2048, 4096, 8192).forEach { size ->
                    FilterChip(
                        selected = contextSize == size,
                        onClick = { contextSize = size },
                        label = { Text("$size") }
                    )
                }
            }
        }

        Column {
            Text("Max Reply Tokens", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(512, 1024, 2048, 4096).forEach { limit ->
                    FilterChip(
                        selected = maxTokens == limit,
                        onClick = { maxTokens = limit },
                        label = { Text("$limit") }
                    )
                }
            }
        }

        Button(
            onClick = {
                onSave(
                    settings.copy(
                        systemPrompt = systemPrompt,
                        temperature = temperature,
                        contextSize = contextSize,
                        maxTokens = maxTokens,
                        threads = threads
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Settings")
        }
    }
}
