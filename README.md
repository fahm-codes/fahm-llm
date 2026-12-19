# FahmLLM

Offline local LLM chat app for Android (`arm64-v8a`), powered by `llama.cpp` — built for phones like **Snapdragon 8 Gen 5 + 16 GB RAM**.

## Features
- 100% offline inference using GGUF models via native `llama.cpp` JNI (CPU `arm64-v8a`, 16 KB page-aligned for Android 15/16)
- Safe UTF-8 streaming for **Bengali & English** + emojis (no JNI Modified-UTF-8 crashes)
- Live `tok/s` speed indicator, Stop button, Copy message, persistent chat history
- Import any local `.gguf` file from phone storage
- One-tap download of curated free non-gated Hugging Face models (resume supported) or custom HTTPS `.gguf` URL
- Configurable system prompt, temperature, context size (`2048`/`4096`/`8192`), max reply tokens, and CPU threads

## Build APK with GitHub Actions (No Local SDK Needed)
1. Create a new repository on GitHub (e.g. `fahmllm`).
2. Push this project to the `main` branch:
   ```powershell
   git init
   git branch -M main
   git add .
   git commit -m "Initial FahmLLM Android app"
   git remote add origin https://github.com/<YOUR_USERNAME>/fahmllm.git
   git push -u origin main
   ```
3. Open your GitHub repository → **Actions** tab → click **Build FahmLLM APK**.
4. Once the build turns green, download **`FahmLLM-arm64-apk`** from **Artifacts**, unzip it, and install `FahmLLM-arm64.apk` on your phone.

## Recommended Models for 16 GB RAM
- **Fast daily chat (Bengali + English):** `Qwen 2.5 3B Instruct (Q4_K_M)` (~2.1 GB)
- **Best overall balance:** `Qwen 2.5 7B Instruct (Q4_K_M)` (~4.7 GB)
- **Reasoning / Math:** `DeepSeek-R1 Distill Qwen 7B (Q4_K_M)` (~4.7 GB)
- **Max quality:** `Qwen 2.5 14B Instruct (Q4_K_M)` (~9.0 GB)
