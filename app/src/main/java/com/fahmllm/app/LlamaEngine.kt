package com.fahmllm.app

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

/**
 * Thin JNI wrapper around llama.cpp.
 * All text payloads cross JNI as raw UTF-8 byte arrays to avoid Android Modified-UTF-8
 * issues with multi-byte Bengali characters and 4-byte emojis.
 */
object LlamaEngine {
    init {
        System.loadLibrary("fahmllm_jni")
    }

    fun interface TokenCallback {
        fun onToken(utf8Bytes: ByteArray): Boolean
    }

    private external fun nativeInit()
    private external fun nativeLoadModel(modelPath: ByteArray, nCtx: Int, nThreads: Int): Boolean
    private external fun nativeUnload()
    private external fun nativeStop()
    private external fun nativeIsLoaded(): Boolean
    private external fun nativeGetModelInfo(): String
    private external fun nativeFormatChat(
        roles: Array<ByteArray>,
        contents: Array<ByteArray>,
        addAssistant: Boolean
    ): ByteArray
    private external fun nativeGenerate(
        promptBytes: ByteArray,
        maxTokens: Int,
        temperature: Float,
        topP: Float,
        topK: Int,
        callback: TokenCallback
    ): Int

    fun init() = nativeInit()

    fun loadModel(path: String, contextSize: Int, threads: Int): Boolean =
        nativeLoadModel(path.toByteArray(Charsets.UTF_8), contextSize, threads)

    fun unload() = nativeUnload()

    fun stop() = nativeStop()

    fun isLoaded(): Boolean = nativeIsLoaded()

    fun getModelInfo(): String = nativeGetModelInfo()

    fun formatChat(messages: List<Pair<String, String>>, addAssistant: Boolean = true): String {
        val roles = Array(messages.size) { i -> messages[i].first.toByteArray(Charsets.UTF_8) }
        val contents = Array(messages.size) { i -> messages[i].second.toByteArray(Charsets.UTF_8) }
        val formatted = nativeFormatChat(roles, contents, addAssistant)
        return String(formatted, Charsets.UTF_8)
    }

    /**
     * Generates tokens synchronously on the caller's background thread.
     * Buffers incomplete trailing UTF-8 bytes so split Bengali characters never corrupt.
     * Returns total generated token count (negative on error).
     */
    fun generate(
        prompt: String,
        settings: AppSettings,
        onTextChunk: (String) -> Boolean
    ): Int {
        val pending = ArrayList<Byte>(16)
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)

        fun drainCompleteUtf8(): String {
            if (pending.isEmpty()) return ""
            val bytes = ByteArray(pending.size) { i -> pending[i] }
            // Keep trying from longest valid UTF-8 prefix so split multibyte chars stay buffered.
            for (end in bytes.size downTo 1) {
                try {
                    val decoded = decoder.decode(ByteBuffer.wrap(bytes, 0, end)).toString()
                    pending.subList(0, end).clear()
                    return decoded
                } catch (_: CharacterCodingException) {
                    // Only wait for up to 3 trailing bytes; beyond that emit replacement to avoid stalling.
                    if (bytes.size - end >= 3) {
                        val safe = String(bytes, Charsets.UTF_8)
                        pending.clear()
                        return safe
                    }
                }
            }
            return ""
        }

        val count = nativeGenerate(
            promptBytes = prompt.toByteArray(Charsets.UTF_8),
            maxTokens = settings.maxTokens,
            temperature = settings.temperature,
            topP = settings.topP,
            topK = settings.topK,
            callback = TokenCallback { chunk ->
                for (b in chunk) pending.add(b)
                val text = drainCompleteUtf8()
                if (text.isNotEmpty()) onTextChunk(text) else true
            }
        )

        if (pending.isNotEmpty()) {
            val tail = String(ByteArray(pending.size) { i -> pending[i] }, Charsets.UTF_8)
            pending.clear()
            if (tail.isNotEmpty()) onTextChunk(tail)
        }
        return count
    }
}
