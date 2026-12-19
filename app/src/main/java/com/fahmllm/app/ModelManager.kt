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
     * Free, non-gated single-file GGUF models curated for Snapdragon 8 Gen 5 + 16 GB RAM.
     */
    val presets = listOf(
        ModelPreset(
            id = "llama32-3b",
            name = "Llama 3.2 3B Instruct (Q4_K_M)",
            sizeLabel = "~2.0 GB",
            note = "Fast & light — great for quick offline testing",
            fileName = "Llama-3.2-3B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Llama-3.2-3B-Instruct-GGUF/resolve/main/Llama-3.2-3B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-3b",
            name = "Qwen 2.5 3B Instruct (Q4_K_M)",
            sizeLabel = "~2.1 GB",
            note = "Fast multilingual (good Bengali & English)",
            fileName = "Qwen2.5-3B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen2.5-3B-Instruct-GGUF/resolve/main/Qwen2.5-3B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-7b",
            name = "Qwen 2.5 7B Instruct (Q4_K_M)",
            sizeLabel = "~4.7 GB",
            note = "Sweet spot for 16 GB RAM — strong Bengali & coding",
            fileName = "Qwen2.5-7B-Instruct-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/Qwen2.5-7B-Instruct-GGUF/resolve/main/Qwen2.5-7B-Instruct-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "deepseek-r1-7b",
            name = "DeepSeek-R1 Distill Qwen 7B (Q4_K_M)",
            sizeLabel = "~4.7 GB",
            note = "Strong reasoning & math thinking model",
            fileName = "DeepSeek-R1-Distill-Qwen-7B-Q4_K_M.gguf",
            url = "https://huggingface.co/bartowski/DeepSeek-R1-Distill-Qwen-7B-GGUF/resolve/main/DeepSeek-R1-Distill-Qwen-7B-Q4_K_M.gguf"
        ),
        ModelPreset(
            id = "qwen25-14b",
            name = "Qwen 2.5 14B Instruct (Q4_K_M)",
            sizeLabel = "~9.0 GB",
            note = "Maximum quality for 16 GB RAM (slower, high RAM usage)",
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
                    setRequestProperty("User-Agent", "FahmLLM-Android/1.0")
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
