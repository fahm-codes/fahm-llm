package com.fahmllm.app

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ModelPreset(
    val id: String,
    val name: String,
    val sizeLabel: String,
    val note: String,
    val fileName: String,
    val url: String
)

data class LocalModelFile(
    val file: File,
    val name: String,
    val sizeBytes: Long
)

object ModelManager {
    /**
     * Free, non-gated single-file GGUF models verified live on Hugging Face (Q4_K_M).
     * Ordered from ultra-light (6 GB RAM) to maximum quality (16 GB+ RAM).
     */
    val presets = listOf(
        ModelPreset(
            id = "llama32-1b",
            name = "Llama 3.2 1B Instruct",
            sizeLabel = "0.75 GB",
            note = "Ultra-light • Fastest English chat & low-RAM phones",
            fileName = "Llama-3.2-1B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Llama-3.2-1B-Instruct-GGUF/resolve/main/Llama-3.2-1B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-15b",
            name = "Qwen 2.5 1.5B Instruct",
            sizeLabel = "0.92 GB",
            note = "Ultra-light • Fast basic Bengali & English",
            fileName = "Qwen2.5-1.5B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen2.5-1.5B-Instruct-GGUF/resolve/main/Qwen2.5-1.5B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-3b",
            name = "Qwen 2.5 3B Instruct",
            sizeLabel = "1.80 GB",
            note = "Daily fast • Good Bengali & English (6–8 GB RAM)",
            fileName = "Qwen2.5-3B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen2.5-3B-Instruct-GGUF/resolve/main/Qwen2.5-3B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "llama32-3b",
            name = "Llama 3.2 3B Instruct",
            sizeLabel = "1.88 GB",
            note = "Daily fast • Light English chat & summaries",
            fileName = "Llama-3.2-3B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Llama-3.2-3B-Instruct-GGUF/resolve/main/Llama-3.2-3B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "phi4-mini",
            name = "Phi-4 Mini Instruct",
            sizeLabel = "2.32 GB",
            note = "Compact • Strong math, logic & concise coding",
            fileName = "microsoft_Phi-4-mini-instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/microsoft_Phi-4-mini-instruct-GGUF/resolve/main/microsoft_Phi-4-mini-instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "gemma3-4b",
            name = "Gemma 3 4B Instruct",
            sizeLabel = "2.32 GB",
            note = "Compact • Natural writing, Q&A & multilingual",
            fileName = "google_gemma-3-4b-it-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/google_gemma-3-4b-it-GGUF/resolve/main/google_gemma-3-4b-it-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen3-4b",
            name = "Qwen 3 4B",
            sizeLabel = "2.33 GB",
            note = "Compact next-gen • Chat + <think> reasoning",
            fileName = "Qwen_Qwen3-4B-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen_Qwen3-4B-GGUF/resolve/main/Qwen_Qwen3-4B-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-7b",
            name = "Qwen 2.5 7B Instruct",
            sizeLabel = "4.36 GB",
            note = "Best balance • Strong Bengali & daily chat (12–16 GB RAM)",
            fileName = "Qwen2.5-7B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen2.5-7B-Instruct-GGUF/resolve/main/Qwen2.5-7B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-coder-7b",
            name = "Qwen 2.5 Coder 7B Instruct",
            sizeLabel = "4.36 GB",
            note = "Coding specialist • Best offline code & debugging",
            fileName = "Qwen2.5-Coder-7B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen2.5-Coder-7B-Instruct-GGUF/resolve/main/Qwen2.5-Coder-7B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "deepseek-r1-7b",
            name = "DeepSeek-R1 Qwen 7B",
            sizeLabel = "4.36 GB",
            note = "Reasoning • Step-by-step math & logic (<think>)",
            fileName = "DeepSeek-R1-Distill-Qwen-7B-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/DeepSeek-R1-Distill-Qwen-7B-GGUF/resolve/main/DeepSeek-R1-Distill-Qwen-7B-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "llama31-8b",
            name = "Llama 3.1 8B Instruct",
            sizeLabel = "4.58 GB",
            note = "English flagship • Strong writing & instructions",
            fileName = "Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Meta-Llama-3.1-8B-Instruct-GGUF/resolve/main/Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "deepseek-r1-8b",
            name = "DeepSeek-R1 Llama 8B",
            sizeLabel = "4.58 GB",
            note = "Reasoning • Strong English logic & problem solving",
            fileName = "DeepSeek-R1-Distill-Llama-8B-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/DeepSeek-R1-Distill-Llama-8B-GGUF/resolve/main/DeepSeek-R1-Distill-Llama-8B-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen3-8b",
            name = "Qwen 3 8B",
            sizeLabel = "4.68 GB",
            note = "Best all-rounder • Next-gen chat, Bengali & <think>",
            fileName = "Qwen_Qwen3-8B-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen_Qwen3-8B-GGUF/resolve/main/Qwen_Qwen3-8B-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "gemma3-12b",
            name = "Gemma 3 12B Instruct",
            sizeLabel = "6.80 GB",
            note = "High quality • Rich writing & multilingual (16 GB RAM)",
            fileName = "google_gemma-3-12b-it-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/google_gemma-3-12b-it-GGUF/resolve/main/google_gemma-3-12b-it-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-14b",
            name = "Qwen 2.5 14B Instruct",
            sizeLabel = "8.37 GB",
            note = "Max quality • Slower, close background apps (16 GB+ RAM)",
            fileName = "Qwen2.5-14B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen2.5-14B-Instruct-GGUF/resolve/main/Qwen2.5-14B-Instruct-Q4_K_M.gguf"
        )
    )

    fun modelsDir(context: Context): File =
        File(context.filesDir, "models").apply { if (!exists()) mkdirs() }

    fun listLocalModels(context: Context): List<LocalModelFile> =
        modelsDir(context)
            .listFiles { f -> f.isFile && f.name.endsWith(".gguf", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { LocalModelFile(it, it.name, it.length()) }
            ?: emptyList()

    fun formatSize(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) "%.2f GB".format(gb) else "%.0f MB".format(bytes / (1024.0 * 1024.0))
    }

    /**
     * Imports a local .gguf file selected via Android SAF picker into app-private storage
     * so llama.cpp can mmap it reliably across app restarts.
     */
    fun importFromUri(
        context: Context,
        uri: Uri,
        onProgress: (copiedBytes: Long, totalBytes: Long) -> Unit
    ): File {
        var displayName = "imported_model.gguf"
        var totalSize = -1L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) totalSize = cursor.getLong(sizeIdx)
            }
        }
        val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val finalName = if (safeName.endsWith(".gguf", ignoreCase = true)) safeName else "$safeName.gguf"
        val target = File(modelsDir(context), finalName)
        val tmp = File(modelsDir(context), "$finalName.part")

        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tmp).use { output ->
                val buf = ByteArray(1024 * 1024)
                var copied = 0L
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    output.write(buf, 0, read)
                    copied += read
                    onProgress(copied, totalSize)
                }
            }
        } ?: error("Cannot open selected file")

        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) error("Failed to finalize imported model")
        return target
    }

    /**
     * Downloads a GGUF file over HTTPS with redirect handling and HTTP Range resume support.
     */
    fun downloadModel(
        context: Context,
        urlString: String,
        fileName: String,
        isCancelled: () -> Boolean,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): File {
        require(urlString.startsWith("https://")) { "Only HTTPS URLs are allowed" }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val finalName = if (safeName.endsWith(".gguf", ignoreCase = true)) safeName else "$safeName.gguf"
        val target = File(modelsDir(context), finalName)
        val part = File(modelsDir(context), "$finalName.part")
        var existingBytes = if (part.exists()) part.length() else 0L

        var currentUrl = urlString
        var conn: HttpURLConnection? = null
        try {
            // Follow up to 8 HTTPS redirects (Hugging Face redirects to CDN signed URLs).
            var redirects = 0
            while (true) {
                val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 20_000
                    readTimeout = 60_000
                    setRequestProperty("User-Agent", "FahmLLM-Android/2.5")
                    if (existingBytes > 0) {
                        setRequestProperty("Range", "bytes=$existingBytes-")
                    }
                }
                val code = c.responseCode
                if (code in 301..308) {
                    val location = c.getHeaderField("Location") ?: error("Redirect missing Location header")
                    c.disconnect()
                    if (++redirects > 8) error("Too many redirects")
                    currentUrl = if (location.startsWith("http")) location else URL(URL(currentUrl), location).toString()
                    require(currentUrl.startsWith("https://")) { "Blocked non-HTTPS redirect" }
                    continue
                }
                conn = c
                break
            }

            val code = conn!!.responseCode
            val resumeAccepted = code == HttpURLConnection.HTTP_PARTIAL
            if (!resumeAccepted && code != HttpURLConnection.HTTP_OK) {
                if (code == 416 && part.exists()) {
                    part.delete()
                }
                error("HTTP $code downloading model")
            }

            if (!resumeAccepted) existingBytes = 0L
            val contentLen = conn.contentLengthLong
            val totalBytes = if (contentLen > 0) existingBytes + contentLen else -1L

            conn.inputStream.use { input ->
                FileOutputStream(part, resumeAccepted).use { output ->
                    val buf = ByteArray(256 * 1024)
                    var downloaded = existingBytes
                    while (true) {
                        if (isCancelled()) error("Download cancelled")
                        val read = input.read(buf)
                        if (read <= 0) break
                        output.write(buf, 0, read)
                        downloaded += read
                        onProgress(downloaded, totalBytes)
                    }
                }
            }

            if (target.exists()) target.delete()
            if (!part.renameTo(target)) error("Failed to save downloaded model")
            return target
        } finally {
            conn?.disconnect()
        }
    }
}
