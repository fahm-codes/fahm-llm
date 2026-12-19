#include <jni.h>
#include <android/log.h>
#include <llama.h>

#include <algorithm>
#include <atomic>
#include <cstdint>
#include <cstring>
#include <mutex>
#include <string>
#include <vector>

#define TAG "FahmLLM"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

namespace {

std::mutex g_mutex;
llama_model* g_model = nullptr;
llama_context* g_ctx = nullptr;
std::atomic<bool> g_stop{false};
bool g_backend_initialized = false;
int32_t g_n_ctx = 4096;
int32_t g_n_batch = 512;

void llama_log_callback(ggml_log_level level, const char* text, void*) {
    if (!text) return;
    if (level == GGML_LOG_LEVEL_ERROR) {
        LOGE("%s", text);
    } else if (level == GGML_LOG_LEVEL_WARN) {
        LOGW("%s", text);
    }
}

void unload_locked() {
    if (g_ctx) {
        llama_free(g_ctx);
        g_ctx = nullptr;
    }
    if (g_model) {
        llama_model_free(g_model);
        g_model = nullptr;
    }
}

std::string jbytes_to_std(JNIEnv* env, jbyteArray arr) {
    if (!arr) return "";
    const jsize len = env->GetArrayLength(arr);
    if (len <= 0) return "";
    std::string out(static_cast<size_t>(len), '\0');
    env->GetByteArrayRegion(arr, 0, len, reinterpret_cast<jbyte*>(out.data()));
    return out;
}

jbyteArray std_to_jbytes(JNIEnv* env, const std::string& s) {
    const jsize len = static_cast<jsize>(s.size());
    jbyteArray arr = env->NewByteArray(len);
    if (!arr) return nullptr;
    if (len > 0) {
        env->SetByteArrayRegion(arr, 0, len, reinterpret_cast<const jbyte*>(s.data()));
    }
    return arr;
}

std::string format_chatml_fallback(
    const std::vector<llama_chat_message>& msgs,
    bool add_assistant
) {
    std::string out;
    for (const auto& m : msgs) {
        out += "<|im_start|>";
        out += m.role;
        out += "\n";
        out += m.content;
        out += "<|im_end|>\n";
    }
    if (add_assistant) {
        out += "<|im_start|>assistant\n";
    }
    return out;
}

void batch_clear(llama_batch& batch) {
    batch.n_tokens = 0;
}

void batch_add(llama_batch& batch, llama_token id, llama_pos pos, bool logits) {
    const int32_t i = batch.n_tokens;
    batch.token[i] = id;
    batch.pos[i] = pos;
    batch.n_seq_id[i] = 1;
    batch.seq_id[i][0] = 0;
    batch.logits[i] = logits ? 1 : 0;
    batch.n_tokens += 1;
}

bool emit_bytes(JNIEnv* env, jobject callback, jmethodID on_token, const char* data, int32_t len) {
    if (len <= 0) return true;
    jbyteArray arr = env->NewByteArray(len);
    if (!arr) return false;
    env->SetByteArrayRegion(arr, 0, len, reinterpret_cast<const jbyte*>(data));
    const jboolean cont = env->CallBooleanMethod(callback, on_token, arr);
    env->DeleteLocalRef(arr);
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        return false;
    }
    return cont == JNI_TRUE;
}

} // namespace

extern "C" {

JNIEXPORT void JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeInit(JNIEnv*, jobject) {
    std::lock_guard<std::mutex> lock(g_mutex);
    if (!g_backend_initialized) {
        llama_log_set(llama_log_callback, nullptr);
        llama_backend_init();
        g_backend_initialized = true;
        LOGI("llama.cpp backend initialized");
    }
}

JNIEXPORT jboolean JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeLoadModel(
    JNIEnv* env,
    jobject,
    jbyteArray model_path,
    jint n_ctx,
    jint n_threads
) {
    const std::string path = jbytes_to_std(env, model_path);
    if (path.empty()) return JNI_FALSE;

    std::lock_guard<std::mutex> lock(g_mutex);
    unload_locked();

    if (!g_backend_initialized) {
        llama_log_set(llama_log_callback, nullptr);
        llama_backend_init();
        g_backend_initialized = true;
    }

    llama_model_params mparams = llama_model_default_params();
    mparams.n_gpu_layers = 0; // CPU backend; ponytail: add Vulkan/OpenCL later for GPU offload.
    mparams.load_mode = LLAMA_LOAD_MODE_MMAP;

    llama_model* model = llama_model_load_from_file(path.c_str(), mparams);
    if (!model) {
        LOGE("Failed to load model: %s", path.c_str());
        return JNI_FALSE;
    }

    const int32_t safe_ctx = std::clamp<int32_t>(n_ctx, 512, 16384);
    const int32_t safe_threads = std::clamp<int32_t>(n_threads, 1, 16);
    const int32_t safe_batch = std::min<int32_t>(512, safe_ctx);

    llama_context_params cparams = llama_context_default_params();
    cparams.n_ctx = static_cast<uint32_t>(safe_ctx);
    cparams.n_batch = static_cast<uint32_t>(safe_batch);
    cparams.n_ubatch = static_cast<uint32_t>(safe_batch);
    cparams.n_threads = safe_threads;
    cparams.n_threads_batch = safe_threads;

    llama_context* ctx = llama_init_from_model(model, cparams);
    if (!ctx) {
        LOGE("Failed to create llama_context for model: %s", path.c_str());
        llama_model_free(model);
        return JNI_FALSE;
    }

    g_model = model;
    g_ctx = ctx;
    g_n_ctx = safe_ctx;
    g_n_batch = safe_batch;

    LOGI("Loaded model %s (ctx=%d, threads=%d)", path.c_str(), safe_ctx, safe_threads);
    return JNI_TRUE;
}

JNIEXPORT void JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeUnload(JNIEnv*, jobject) {
    g_stop.store(true);
    std::lock_guard<std::mutex> lock(g_mutex);
    unload_locked();
}

JNIEXPORT void JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeStop(JNIEnv*, jobject) {
    g_stop.store(true);
}

JNIEXPORT jboolean JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeIsLoaded(JNIEnv*, jobject) {
    std::lock_guard<std::mutex> lock(g_mutex);
    return (g_model && g_ctx) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeGetModelInfo(JNIEnv* env, jobject) {
    std::lock_guard<std::mutex> lock(g_mutex);
    if (!g_model) return env->NewStringUTF("");
    char buf[256] = {0};
    llama_model_desc(g_model, buf, sizeof(buf));
    return env->NewStringUTF(buf);
}

JNIEXPORT jbyteArray JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeFormatChat(
    JNIEnv* env,
    jobject,
    jobjectArray roles,
    jobjectArray contents,
    jboolean add_assistant
) {
    std::lock_guard<std::mutex> lock(g_mutex);
    if (!g_model || !roles || !contents) {
        return std_to_jbytes(env, "");
    }

    const jsize count = env->GetArrayLength(roles);
    if (count != env->GetArrayLength(contents) || count == 0) {
        return std_to_jbytes(env, "");
    }

    std::vector<std::string> role_storage;
    std::vector<std::string> content_storage;
    role_storage.reserve(count);
    content_storage.reserve(count);

    for (jsize i = 0; i < count; ++i) {
        auto r = static_cast<jbyteArray>(env->GetObjectArrayElement(roles, i));
        auto c = static_cast<jbyteArray>(env->GetObjectArrayElement(contents, i));
        role_storage.push_back(jbytes_to_std(env, r));
        content_storage.push_back(jbytes_to_std(env, c));
        env->DeleteLocalRef(r);
        env->DeleteLocalRef(c);
    }

    std::vector<llama_chat_message> msgs;
    msgs.reserve(count);
    for (jsize i = 0; i < count; ++i) {
        msgs.push_back({role_storage[i].c_str(), content_storage[i].c_str()});
    }

    const char* tmpl = llama_model_chat_template(g_model, nullptr);
    const bool add_ass = (add_assistant == JNI_TRUE);

    std::vector<char> buf(4096);
    int32_t needed = llama_chat_apply_template(
        tmpl,
        msgs.data(),
        msgs.size(),
        add_ass,
        buf.data(),
        static_cast<int32_t>(buf.size())
    );

    if (needed > static_cast<int32_t>(buf.size())) {
        buf.resize(static_cast<size_t>(needed) + 1);
        needed = llama_chat_apply_template(
            tmpl,
            msgs.data(),
            msgs.size(),
            add_ass,
            buf.data(),
            static_cast<int32_t>(buf.size())
        );
    }

    std::string formatted;
    if (needed > 0) {
        formatted.assign(buf.data(), static_cast<size_t>(needed));
    } else {
        formatted = format_chatml_fallback(msgs, add_ass);
    }

    return std_to_jbytes(env, formatted);
}

JNIEXPORT jint JNICALL
Java_com_fahmllm_app_LlamaEngine_nativeGenerate(
    JNIEnv* env,
    jobject,
    jbyteArray prompt_bytes,
    jint max_tokens,
    jfloat temperature,
    jfloat top_p,
    jint top_k,
    jobject callback
) {
    if (!prompt_bytes || !callback) return -1;

    const std::string prompt = jbytes_to_std(env, prompt_bytes);
    jclass cb_class = env->GetObjectClass(callback);
    jmethodID on_token = env->GetMethodID(cb_class, "onToken", "([B)Z");
    env->DeleteLocalRef(cb_class);
    if (!on_token) {
        LOGE("TokenCallback.onToken([B)Z not found");
        return -1;
    }

    g_stop.store(false);
    std::lock_guard<std::mutex> lock(g_mutex);
    if (!g_model || !g_ctx) {
        return -1;
    }

    // ponytail: clears KV cache each turn for simplicity and edit/stop correctness.
    // Upgrade path: keep shared prompt prefix tokens in KV cache for faster long chats.
    if (llama_memory_t mem = llama_get_memory(g_ctx)) {
        llama_memory_clear(mem, true);
    }

    const llama_vocab* vocab = llama_model_get_vocab(g_model);
    const int32_t n_prompt_est = -llama_tokenize(
        vocab,
        prompt.c_str(),
        static_cast<int32_t>(prompt.size()),
        nullptr,
        0,
        true,
        true
    );
    if (n_prompt_est <= 0) {
        LOGE("Failed to tokenize prompt");
        return -2;
    }

    std::vector<llama_token> tokens(static_cast<size_t>(n_prompt_est));
    const int32_t n_tokenized = llama_tokenize(
        vocab,
        prompt.c_str(),
        static_cast<int32_t>(prompt.size()),
        tokens.data(),
        static_cast<int32_t>(tokens.size()),
        true,
        true
    );
    if (n_tokenized < 0) {
        LOGE("Tokenize buffer mismatch");
        return -2;
    }
    tokens.resize(static_cast<size_t>(n_tokenized));

    // Trim oldest middle tokens if prompt exceeds context window.
    const int32_t max_prompt = std::max<int32_t>(128, g_n_ctx - 128);
    if (static_cast<int32_t>(tokens.size()) > max_prompt) {
        const size_t keep_head = std::min<size_t>(64, max_prompt / 4);
        const size_t keep_tail = static_cast<size_t>(max_prompt) - keep_head;
        std::vector<llama_token> trimmed;
        trimmed.reserve(max_prompt);
        trimmed.insert(trimmed.end(), tokens.begin(), tokens.begin() + static_cast<ptrdiff_t>(keep_head));
        trimmed.insert(trimmed.end(), tokens.end() - static_cast<ptrdiff_t>(keep_tail), tokens.end());
        tokens.swap(trimmed);
    }

    llama_batch batch = llama_batch_init(g_n_batch, 0, 1);
    const int32_t total_prompt = static_cast<int32_t>(tokens.size());
    int32_t n_cur = 0;

    while (n_cur < total_prompt) {
        if (g_stop.load()) {
            llama_batch_free(batch);
            return 0;
        }
        batch_clear(batch);
        const int32_t chunk_end = std::min(total_prompt, n_cur + g_n_batch);
        for (int32_t i = n_cur; i < chunk_end; ++i) {
            const bool need_logits = (i == total_prompt - 1);
            batch_add(batch, tokens[static_cast<size_t>(i)], i, need_logits);
        }
        if (llama_decode(g_ctx, batch) != 0) {
            LOGE("llama_decode failed during prompt prefill");
            llama_batch_free(batch);
            return -3;
        }
        n_cur = chunk_end;
    }

    auto sparams = llama_sampler_chain_default_params();
    llama_sampler* smpl = llama_sampler_chain_init(sparams);
    if (temperature <= 0.0f) {
        llama_sampler_chain_add(smpl, llama_sampler_init_greedy());
    } else {
        if (top_k > 0) {
            llama_sampler_chain_add(smpl, llama_sampler_init_top_k(top_k));
        }
        if (top_p > 0.0f && top_p < 1.0f) {
            llama_sampler_chain_add(smpl, llama_sampler_init_top_p(top_p, 1));
        }
        llama_sampler_chain_add(smpl, llama_sampler_init_temp(temperature));
        llama_sampler_chain_add(smpl, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));
    }

    const int32_t gen_limit = std::min<int32_t>(
        std::max<int32_t>(1, max_tokens),
        std::max<int32_t>(1, g_n_ctx - n_cur - 1)
    );

    int32_t n_generated = 0;
    std::vector<char> piece_buf(256);

    for (int32_t i = 0; i < gen_limit; ++i) {
        if (g_stop.load()) break;

        const llama_token new_token = llama_sampler_sample(smpl, g_ctx, -1);
        llama_sampler_accept(smpl, new_token);

        if (llama_vocab_is_eog(vocab, new_token)) {
            break;
        }

        int32_t piece_len = llama_token_to_piece(
            vocab,
            new_token,
            piece_buf.data(),
            static_cast<int32_t>(piece_buf.size()),
            0,
            false
        );
        if (piece_len < 0) {
            piece_buf.resize(static_cast<size_t>(-piece_len) + 1);
            piece_len = llama_token_to_piece(
                vocab,
                new_token,
                piece_buf.data(),
                static_cast<int32_t>(piece_buf.size()),
                0,
                false
            );
        }

        if (piece_len > 0) {
            if (!emit_bytes(env, callback, on_token, piece_buf.data(), piece_len)) {
                break;
            }
        }

        n_generated += 1;

        batch_clear(batch);
        batch_add(batch, new_token, n_cur, true);
        n_cur += 1;

        if (llama_decode(g_ctx, batch) != 0) {
            LOGE("llama_decode failed during generation at pos %d", n_cur);
            break;
        }
    }

    llama_sampler_free(smpl);
    llama_batch_free(batch);
    return n_generated;
}

} // extern "C"
