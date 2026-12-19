<div align="center">
  <img src="docs/fahmllm_logo_universal.png" alt="FahmLLM" width="320" />
  <p><strong>Private, offline-first local LLM app for Android (<code>arm64-v8a</code>) powered by <code>llama.cpp</code>.</strong></p>
  <p>
    <a href="https://github.com/fahm-codes/fahm-llm/releases/latest">Download Latest APK</a> ·
    <a href="https://github.com/fahm-codes/fahm-llm/actions">Build Status</a> ·
    <a href="https://github.com/fahm-codes/fahm-llm/issues/new">Report Bug / Suggest Feature</a>
  </p>
</div>

---

## Features
- **100% Offline Local Inference** — Runs quantized `.gguf` models directly on device via `llama.cpp v1.0.0` JNI (`arm64-v8a`, 16 KB page-aligned for Android 15/16).
- **Minimal Matte UI (Dark / Light / System)** — Clean monochrome interface with custom `FahmLLM` branding, smooth opening animation, English-first + Bengali secondary typewriter welcome, and staggered suggestion chips.
- **Bengali & English Safe Streaming** — Raw UTF-8 `ByteArray` JNI bridge prevents Modified-UTF-8 crashes on Bengali script and emojis.
- **Rich Replies** — Collapsible `<think>...</think>` reasoning blocks (for DeepSeek-R1), Markdown formatting, and fenced code blocks with one-tap Copy.
- **Two-Row Composer**
  - **`+` Floating Menu:** Camera, Photos, Local File (`.txt`/code injected into prompt), and offline Notebook.
  - **App Logo (`F`) Connector Menu:** Quick toggles for online/offline plugins directly from chat.
  - **Voice:** Built-in Mic dictation and full-screen **Voice Call Chat** (`SpeechRecognizer` + `TextToSpeech`).
- **Slide-Over Menu Drawer (`≡`)**
  - **Plugins** — Offline (`Bengali Translator`, `Code Explainer`, `TL;DR Mode`, `Document Writer`, `Study Tutor`, `Smart Calculator`, `Date & Time`) + keyless Online with silent offline fallback (`Web Search`, `Wikipedia`, `Live Weather via wttr.in`, `GitHub Lookup`).
  - **Task Center** — Active downloads and reusable one-tap prompt tasks.
  - **Projects** — Dedicated workspaces with custom system instructions.
  - **Chat History** — Multiple offline saved conversations.
  - **Feedback / Report Bug** — Opens a pre-filled GitHub Issue or copies diagnostics offline.
- **Profile & Backup** — Local display name & profile photo, live device free RAM / storage readout, Markdown chat export, clear-all confirmation, and **in-app update banner** checking GitHub Releases.

## Device Requirements
- **Architecture:** `arm64-v8a` (64-bit ARM phones only; 32-bit `armeabi-v7a` is not supported)
- **Android Version:** Android 9.0 (`API 28`) or newer *(16 KB page-aligned for Android 15/16)*
- **Storage:** ~50 MB for the APK + **2–10 GB** free space for each downloaded `.gguf` model
- **Microphone (Optional):** Needed only for voice dictation and Voice Call Chat

| Tier | RAM & Chipset | Recommended Models (`Q4_K_M`) |
| --- | --- | --- |
| **Minimum** | 6 GB RAM (mid-range 64-bit CPU) | `1B–3B` (~1–2 GB) |
| **Good** | 8–12 GB RAM (older flagship / upper mid-range) | `3B–7B` (~2–4.5 GB) |
| **Recommended** | 16 GB+ RAM (e.g. Snapdragon 8 Gen 5 / 8 Elite) | `7B–14B` (~4.5–8.5 GB) |

## Download & Install
1. Download `FahmLLM-arm64.apk` from [**Releases**](https://github.com/fahm-codes/fahm-llm/releases/latest) (or from the latest green workflow in [**Actions**](https://github.com/fahm-codes/fahm-llm/actions)).
2. Install on your `arm64-v8a` Android device (allow installing from your browser/file manager).
3. Open **Models** → download a curated `.gguf` model (resumable HTTPS) or import one from phone storage → tap **Load** and chat offline.

## Supported Local Models (`Q4_K_M` GGUF)
All 15 built-in presets are free, non-gated, single-file `.gguf` downloads from Hugging Face (verified reachable). Any other single-file `.gguf` model can also be added via **Custom Hugging Face URL** or local import.

| Model | Size | RAM | Best For |
| --- | --- | --- | --- |
| `Llama 3.2 1B Instruct` | 0.75 GB | 6 GB | Ultra-fast English chat & low-RAM phones |
| `Qwen 2.5 1.5B Instruct` | 0.92 GB | 6 GB | Fast basic Bengali & English |
| `Qwen 2.5 3B Instruct` | 1.80 GB | 6–8 GB | Fast daily Bengali & English chat |
| `Llama 3.2 3B Instruct` | 1.88 GB | 6–8 GB | Light English chat & summaries |
| `Phi-4 Mini Instruct` | 2.32 GB | 8 GB+ | Strong math, logic & concise coding |
| `Gemma 3 4B Instruct` | 2.32 GB | 8 GB+ | Natural writing, Q&A & multilingual |
| `Qwen 3 4B` | 2.33 GB | 8 GB+ | Next-gen compact chat + `<think>` reasoning |
| `Qwen 2.5 7B Instruct` | 4.36 GB | 12–16 GB | Best balance for Bengali & daily chat |
| `Qwen 2.5 Coder 7B Instruct` | 4.36 GB | 12–16 GB | **Best offline coding & debugging** |
| `DeepSeek-R1 Qwen 7B` | 4.36 GB | 12–16 GB | Step-by-step math & reasoning (`<think>`) |
| `Llama 3.1 8B Instruct` | 4.58 GB | 12–16 GB | Strong English writing & instructions |
| `DeepSeek-R1 Llama 8B` | 4.58 GB | 12–16 GB | Strong English logic & problem solving |
| `Qwen 3 8B` | 4.68 GB | 12–16 GB | **Best all-rounder** (chat, Bengali & `<think>`) |
| `Gemma 3 12B Instruct` | 6.80 GB | 16 GB+ | High-quality writing & multilingual |
| `Qwen 2.5 14B Instruct` | 8.37 GB | 16 GB+ | Highest quality (close background apps first) |

## Note on Images
Camera and Photos attachments currently attach image filenames as placeholders because the bundled preset models are text-only GGUFs. Adding offline OCR (text extraction) or vision (`mmproj`) support is planned for a future update.

## Building & Publishing Releases (GitHub Actions)
- Pushing to `main` builds `FahmLLM-arm64.apk` and uploads it as a workflow artifact.
- Pushing a version tag (e.g. `git tag -a v2.5.0 -m "FahmLLM v2.5.0" && git push origin v2.5.0`) builds the APK and **automatically publishes a GitHub Release**, triggering the in-app update banner for existing users.

### Enabling In-Place App Updates (Optional One-Time Setup)
Without a persistent keystore, each GitHub Actions runner signs debug APKs with a fresh key, preventing Android from showing the **Update** button over an older install. To keep the same signature across updates (preserving all downloaded models and chats):

1. Generate a keystore (on Termux or any machine with JDK):
   ```bash
   keytool -genkey -v -keystore fahmllm.keystore -alias fahmllm -keyalg RSA -keysize 2048 -validity 10000
   base64 -w 0 fahmllm.keystore
   ```
2. Add these 4 secrets under **Settings → Secrets and variables → Actions**:
   - `ANDROID_KEYSTORE_BASE64`
   - `ANDROID_KEYSTORE_PASSWORD`
   - `ANDROID_KEY_ALIAS`
   - `ANDROID_KEY_PASSWORD`

## Project Structure
```text
app/src/main/
├── cpp/
│   ├── CMakeLists.txt        # Links llama.cpp v1.0.0 with 16 KB page alignment
│   └── fahmllm_jni.cpp       # UTF-8-safe JNI inference bridge
└── java/com/fahmllm/app/
    ├── MainActivity.kt       # Compose UI, drawer, composer, overlays, updater
    ├── LlamaEngine.kt        # Kotlin JNI wrapper & UTF-8 boundary decoder
    ├── ModelManager.kt       # Curated presets, resumable HTTPS downloader, SAF import
    ├── PluginsEngine.kt      # Offline calculator/time + keyless online plugins
    ├── VoiceManager.kt       # Android SpeechRecognizer & TextToSpeech wrapper
    ├── MessageRichText.kt    # <think> collapse & Markdown/code renderer
    └── ChatModels.kt         # Data models & SharedPreferences persistence
```

## Credits
Built by **fahm-codes** · Powered by [`llama.cpp`](https://github.com/ggml-org/llama.cpp) (MIT License).
