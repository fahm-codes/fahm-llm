<div align="center">
  <img src="docs/fahmllm_logo_universal.png" alt="FahmLLM" width="340" />
  <br />
  <p><strong>Private, offline-first local LLM app for Android &amp; Windows — powered by <code>llama.cpp</code>.</strong></p>

  <p>
    <a href="https://github.com/fahm-codes/fahm-llm/releases/latest"><img src="https://img.shields.io/github/v/release/fahm-codes/fahm-llm?style=flat-square&color=0891b2&label=release" alt="Latest Release" /></a>
    <a href="https://github.com/fahm-codes/fahm-llm/actions/workflows/build-apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/fahm-codes/fahm-llm/build-apk.yml?style=flat-square&label=android" alt="Android Build Status" /></a>
    <a href="https://github.com/fahm-codes/fahm-llm/actions/workflows/build-windows.yml"><img src="https://img.shields.io/github/actions/workflow/status/fahm-codes/fahm-llm/build-windows.yml?style=flat-square&label=windows" alt="Windows Build Status" /></a>
    <img src="https://img.shields.io/badge/platform-Android%209%2B%20%7C%20Windows%2010%2F11-18181b?style=flat-square" alt="Platform" />
    <img src="https://img.shields.io/badge/engine-llama.cpp-18181b?style=flat-square" alt="Engine" />
    <img src="https://img.shields.io/badge/server-%240%20%2F%20on--device-16a34a?style=flat-square" alt="Zero Server" />
  </p>

  <p>
    <a href="https://github.com/fahm-codes/fahm-llm/releases/latest/download/FahmLLM-arm64.apk"><strong>Download APK (Android)</strong></a>
    &nbsp;·&nbsp;
    <a href="https://github.com/fahm-codes/fahm-llm/releases/latest/download/FahmLLM-Windows-x64.exe"><strong>Download EXE (Windows)</strong></a>
    &nbsp;·&nbsp;
    <a href="#features">Features</a>
    &nbsp;·&nbsp;
    <a href="#supported-local-models">Models</a>
    &nbsp;·&nbsp;
    <a href="#plugins">Plugins</a>
    &nbsp;·&nbsp;
    <a href="https://github.com/fahm-codes/fahm-llm/issues/new">Report Bug</a>
  </p>
</div>

---

## Features

| | Capability | Details |
| :-: | --- | --- |
| **01** | **On-Device Inference** | Runs quantized `.gguf` models directly on phone CPU & RAM via `llama.cpp v1.0.0` JNI (`arm64-v8a`, 16 KB page-aligned for Android 15/16). |
| **02** | **Minimal Matte UI** | Clean monochrome `Dark / Light / System` theme, smooth intro animation, English-first + Bengali secondary typewriter welcome, and staggered chips. |
| **03** | **Bengali & Emoji Safe** | Raw UTF-8 `ByteArray` JNI bridge prevents Android Modified-UTF-8 crashes on Bengali conjuncts and emojis during streaming. |
| **04** | **Rich Output & Reasoning** | Collapsible `<think>...</think>` blocks (Qwen 3 / DeepSeek-R1), Markdown rendering, and fenced code blocks with one-tap Copy. |
| **05** | **Voice & Attachments** | Two-row composer with `+` floating menu (`Camera`, `Photos`, `Local File`, `Notebook`), **app logo connector menu**, Mic dictation, and **Voice Call Chat** (`SpeechRecognizer` + `TextToSpeech`). |
| **06** | **Workspace & Auto-Update** | Slide-over drawer (`≡`) with **Plugins**, **Task Center**, **Projects**, multi-chat **History**, **Profile** (photo, live RAM/storage, `.md` export), **Bug Report**, and **in-app update banner**. |

---

## How It Works

```mermaid
flowchart LR
    U["User (Chat / Voice / Files)"] --> A["FahmLLM (Android / Windows PC)"]
    A --> L["On-Device llama.cpp (GGUF)"]
    A --> T["Offline Tools (Calculator, Time, Notes)"]
    A -. "Optional & keyless" .-> O["Web Search · Wikipedia · Weather · GitHub"]
    A -. "Optional BYOK (PC)" .-> C["Cloud / Ollama API (OpenRouter · Groq · Gemini)"]
    A -. "Silent launch check" .-> R["GitHub Releases (APK / EXE Updates)"]
    L --> U
    T --> U
    O -.-> L
    C -.-> U
```

> **No private server required.** Your chats, notes, projects, API keys, and profile photo stay strictly on your device.

---

## Device Requirements

- **Architecture:** `arm64-v8a` (64-bit ARM only; 32-bit `armeabi-v7a` is not supported)
- **Android Version:** Android 9.0 (`API 28`) or newer *(16 KB page-aligned for Android 15/16)*
- **Storage:** ~50 MB for the APK + **0.8–8.5 GB** free space per `.gguf` model
- **Microphone (Optional):** Required only for Mic dictation and Voice Call Chat

| Tier | RAM & Chipset | Recommended Model Range (`Q4_K_M`) |
| --- | --- | --- |
| **Minimum** | `6 GB RAM` (mid-range 64-bit CPU) | `1B – 3B` (`0.75 – 1.9 GB`) |
| **Balanced** | `8 – 12 GB RAM` (upper mid-range / flagship) | `3B – 8B` (`1.8 – 4.7 GB`) |
| **Flagship** | `16 GB+ RAM` (e.g. Snapdragon 8 Gen 5 / 8 Elite) | `7B – 14B` (`4.3 – 8.4 GB`) |

---

## Quick Start (Android)

1. Download **`FahmLLM-arm64.apk`** from [**GitHub Releases**](https://github.com/fahm-codes/fahm-llm/releases/latest) *(no GitHub account needed)*.
2. Install the APK on your Android phone (allow **Install from this source** if prompted).
3. Open **Models** → tap **Get** on any preset below (resumable HTTPS) or import a local `.gguf` file.
4. Tap **Load** and chat **100% offline**.

---

## Windows Desktop

Same minimal Kimi-style matte UI (`Dark / Light`), custom logo, **21 PC-tiered `.gguf` presets** (`Laptop 8 GB` → `Desktop 16 GB` → `Workstation 24–32 GB+`, up to **32B**), dedicated **API Key (Cloud)** tab, offline + online plugins, Projects, Task Center, Notebook, and `.md` export — packaged as a portable single-file **`.exe`**.

- **Download:** [**`FahmLLM-Windows-x64.exe`**](https://github.com/fahm-codes/fahm-llm/releases/latest/download/FahmLLM-Windows-x64.exe) *(or browse all files on [GitHub Releases](https://github.com/fahm-codes/fahm-llm/releases/latest))*
- **Requires:** Windows 10/11 (64-bit) with Edge WebView2 *(preinstalled on Windows 11 and modern Windows 10)*
- **Local Engine:** Open **Models** → click **Install Engine** once to download official prebuilt `llama-server.exe` (**Vulkan GPU** or CPU fallback) from `ggml-org/llama.cpp`
- **GPU Acceleration:** Adjust **GPU Layers (`-ngl`)** in **Settings** (`0` = CPU only, `20–60` = Vulkan GPU)
- **Cloud / API Key Tab (Optional):** Open **API Key (Cloud)** in the sidebar (or **Models → Cloud API**) to connect `OpenRouter (Free)`, `Groq (Free)`, `Gemini (Free)`, `OpenAI`, `DeepSeek`, local `Ollama`, or `LM Studio` — with **Show/Hide key** and one-click **Test Key & Fetch Models**
- **Data Storage:** Chats, settings & API keys stay in `%APPDATA%\FahmLLM\`; models & engine live in `%LOCALAPPDATA%\FahmLLM\`

> **Windows SmartScreen note:** Because the `.exe` is free and unsigned, Windows may show *"Windows protected your PC"* on first launch — click **More info → Run anyway** (or build from `desktop/` yourself).

---

## Supported Local Models

All built-in presets are free, non-gated, single-file `Q4_K_M` `.gguf` downloads from Hugging Face. Any other single-file `.gguf` can be added via **Custom Hugging Face URL** or local file import.

### Android (15 Presets)

| Model | Size | RAM | Best For |
| --- | ---: | :---: | --- |
| `Llama 3.2 1B Instruct` | `0.75 GB` | `6 GB` | Ultra-fast English chat & low-RAM phones |
| `Qwen 2.5 1.5B Instruct` | `0.92 GB` | `6 GB` | Fast lightweight Bengali & English |
| `Qwen 2.5 3B Instruct` | `1.80 GB` | `6–8 GB` | Fast daily Bengali & English chat |
| `Llama 3.2 3B Instruct` | `1.88 GB` | `6–8 GB` | Light English chat & summaries |
| `Phi-4 Mini Instruct` | `2.32 GB` | `8 GB+` | Strong math, logic & concise coding |
| `Gemma 3 4B Instruct` | `2.32 GB` | `8 GB+` | Natural writing, Q&A & multilingual |
| `Qwen 3 4B` | `2.33 GB` | `8 GB+` | Next-gen compact chat + `<think>` reasoning |
| `Qwen 2.5 7B Instruct` | `4.36 GB` | `12–16 GB` | Best balance for Bengali & daily chat |
| `Qwen 2.5 Coder 7B Instruct` | `4.36 GB` | `12–16 GB` | **Best offline coding & debugging** |
| `DeepSeek-R1 Qwen 7B` | `4.36 GB` | `12–16 GB` | Step-by-step math & reasoning (`<think>`) |
| `Llama 3.1 8B Instruct` | `4.58 GB` | `12–16 GB` | Strong English writing & instructions |
| `DeepSeek-R1 Llama 8B` | `4.58 GB` | `12–16 GB` | Strong English logic & problem solving |
| `Qwen 3 8B` | `4.68 GB` | `12–16 GB` | **Best all-rounder** (chat, Bengali & `<think>`) |
| `Gemma 3 12B Instruct` | `6.80 GB` | `16 GB+` | High-quality writing & multilingual |
| `Qwen 2.5 14B Instruct` | `8.37 GB` | `16 GB+` | Max quality *(close background apps first)* |

### Windows PC (21 Tiered Presets — up to 32B)

<details>
<summary><strong>Expand Windows PC model table (Laptop · Desktop · Workstation)</strong></summary>

| Tier | Model | Size | RAM | Best For |
| --- | --- | ---: | :---: | --- |
| `Laptop` | `Qwen 2.5 3B Instruct` | `1.80 GB` | `8 GB` | Ultra-fast laptop Bengali & English |
| `Laptop` | `Phi-4 Mini Instruct` | `2.32 GB` | `8 GB` | Compact math, logic & coding |
| `Laptop` | `Gemma 3 4B Instruct` | `2.32 GB` | `8 GB` | Natural writing & multilingual |
| `Laptop` | `Qwen 3 4B` | `2.33 GB` | `8 GB` | Next-gen compact + `<think>` |
| `Laptop` | `Qwen 2.5 Coder 7B Instruct` | `4.36 GB` | `8–12 GB` | Laptop coding specialist |
| `Desktop` | `Qwen 2.5 7B Instruct` | `4.36 GB` | `16 GB` | Fast daily Bengali & English |
| `Desktop` | `DeepSeek-R1 Qwen 7B` | `4.36 GB` | `16 GB` | Fast reasoning (`<think>`) |
| `Desktop` | `Llama 3.1 8B Instruct` | `4.58 GB` | `16 GB` | English flagship writing |
| `Desktop` | `Qwen 3 8B` | `4.68 GB` | `16 GB` | Balanced all-rounder + `<think>` |
| `Desktop` | `Gemma 3 12B Instruct` | `6.80 GB` | `16 GB` | Rich writing & multilingual |
| `Desktop` | `Qwen 2.5 14B Instruct` | `8.37 GB` | `16 GB+` | Desktop daily Bengali & chat |
| `Desktop` | `Qwen 2.5 Coder 14B Instruct` | `8.37 GB` | `16 GB+` | **Best 16 GB PC coding** |
| `Desktop` | `DeepSeek-R1 Qwen 14B` | `8.37 GB` | `16 GB+` | Deep math & reasoning (`<think>`) |
| `Desktop` | `Qwen 3 14B` | `8.38 GB` | `16 GB+` | **Best 16 GB all-rounder** + `<think>` |
| `Desktop` | `Phi-4 14B` | `8.43 GB` | `16 GB+` | Microsoft logic, math & code |
| `Workstation` | `Mistral Small 24B Instruct` | `13.35 GB` | `24 GB+` | Flagship writing & instructions |
| `Workstation` | `Gemma 3 27B Instruct` | `15.41 GB` | `24–32 GB` | Strongest multilingual & creative |
| `Workstation` | `Qwen 3 32B` | `18.40 GB` | `32 GB+` | **Pro PC all-rounder** + `<think>` |
| `Workstation` | `Qwen 2.5 32B Instruct` | `18.49 GB` | `32 GB+` | Heavyweight Bengali & chat |
| `Workstation` | `Qwen 2.5 Coder 32B Instruct` | `18.49 GB` | `32 GB+` | **Pro coding workstation** |
| `Workstation` | `DeepSeek-R1 Qwen 32B` | `18.49 GB` | `32 GB+` | **Pro reasoning workstation** (`<think>`) |

</details>

---

## Plugins

| Mode | Plugin | What It Does |
| --- | --- | --- |
| `Offline` | **Bengali Translator** | Adds natural Bengali translation with replies |
| `Offline` | **Code Explainer** | Clean fenced code blocks + step-by-step breakdown |
| `Offline` | **TL;DR Mode** | Concise bullet-point summary first |
| `Offline` | **Document Writer** | Structured Markdown reports & emails |
| `Offline` | **Study Tutor** | Simple examples & revision takeaways |
| `Offline` | **Smart Calculator** | Exact local math evaluation (`+ - * / ^ % sqrt`) |
| `Offline` | **Date & Time** | Shares current device date/time with the model |
| `Online` | **Web Search** | DuckDuckGo Instant Answer *(auto-skips offline)* |
| `Online` | **Wikipedia Lookup** | Concise factual summaries *(auto-skips offline)* |
| `Online` | **Live Weather** | Current city weather via `wttr.in` *(keyless)* |
| `Online` | **GitHub Lookup** | Public repo stats & latest release (`owner/repo`) |

> **Image note:** Camera and Photos currently attach image filenames as placeholders because the preset models are text-only GGUFs. Offline OCR / vision (`mmproj`) support is planned for a future release.

---

<details>
<summary><strong>Developer Guide — Build, Releases & In-Place Updates</strong></summary>

### Automated Builds & Releases
- Pushing Android changes to `main` builds `FahmLLM-arm64.apk` via [build-apk.yml](.github/workflows/build-apk.yml); pushing `desktop/` changes builds `FahmLLM-Windows-x64.exe` via [build-windows.yml](.github/workflows/build-windows.yml).
- Every version tag (`v2.5.4`, `v2.5.5`, … `v2.5.9`, `v2.6.0`) builds **both** `.apk` and `.exe` and attaches them to the same GitHub Release, triggering the in-app update banner:
  ```bash
  git tag -a v2.5.4 -m "FahmLLM v2.5.4"
  git push origin v2.5.4
  ```

### Enabling In-Place App Updates (One-Time Setup)
To ensure Android always offers **Update** (instead of conflicting signatures) and preserves all downloaded models, chats, and settings across releases:

1. Generate a persistent keystore (on Termux or any machine with JDK):
   ```bash
   keytool -genkey -v -keystore fahmllm.keystore -alias fahmllm -keyalg RSA -keysize 2048 -validity 10000
   base64 -w 0 fahmllm.keystore
   ```
2. Add these 4 repository secrets under **Settings → Secrets and variables → Actions**:
   - `ANDROID_KEYSTORE_BASE64`
   - `ANDROID_KEYSTORE_PASSWORD`
   - `ANDROID_KEY_ALIAS`
   - `ANDROID_KEY_PASSWORD`

### Project Structure
```text
app/src/main/
├── cpp/
│   ├── CMakeLists.txt        # Links llama.cpp v1.0.0 with 16 KB page alignment
│   └── fahmllm_jni.cpp       # UTF-8-safe JNI inference bridge
└── java/com/fahmllm/app/
    ├── MainActivity.kt       # Compose UI, drawer, composer, overlays, updater
    ├── LlamaEngine.kt        # Kotlin JNI wrapper & UTF-8 boundary decoder
    ├── ModelManager.kt       # 15 Android presets, resumable downloader, SAF import
    ├── PluginsEngine.kt      # Offline calculator/time + keyless online plugins
    ├── VoiceManager.kt       # Android SpeechRecognizer & TextToSpeech wrapper
    ├── MessageRichText.kt    # <think> collapse & Markdown/code renderer
    └── ChatModels.kt         # Data models & SharedPreferences persistence

desktop/
├── fahmllm_desktop.py        # pywebview backend, 21 PC presets, llama-server & BYOK API
├── requirements.txt          # pywebview>=5.4
├── assets/                   # Icons & brand logos (.ico / .png)
└── ui/index.html             # Matte Dark/Light UI, API Key tab, streaming chat
```

</details>

---

<div align="center">
  <p><strong>Support Developer (Optional)</strong></p>
  <p>FahmLLM is free and ad-free. Buy <strong>fahm-codes</strong> a coffee:</p>
  <p><code>01896476174</code> &nbsp;·&nbsp; bKash · Nagad · Rocket · Upay</p>
</div>

---

<div align="center">
  <sub>Built by <strong>fahm-codes</strong> &nbsp;·&nbsp; Powered by <a href="https://github.com/ggml-org/llama.cpp"><code>llama.cpp</code></a> (MIT License)</sub>
</div>
