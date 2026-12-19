"""FahmLLM Desktop — offline-first local LLM desktop app for Windows.

Reuses prebuilt llama-server.exe (Vulkan GPU or CPU) from ggml-org/llama.cpp,
or connects to any OpenAI-compatible endpoint (Ollama, LM Studio, OpenRouter, Groq, Gemini).
Zero private server, pure Python stdlib + pywebview (Windows Edge WebView2).
"""

from __future__ import annotations

import ast
import datetime
import json
import math
import operator
import os
import pathlib
import re
import shutil
import socket
import subprocess
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
import webbrowser
import zipfile

APP_VERSION = "2.5.4.1"
GITHUB_REPO = "fahm-codes/fahm-llm"
GITHUB_REPO_URL = f"https://github.com/{GITHUB_REPO}"
SUPPORT_NUMBER = "01896476174"


def resource_path(rel: str) -> pathlib.Path:
    base = pathlib.Path(getattr(sys, "_MEIPASS", pathlib.Path(__file__).resolve().parent))
    return base / rel


APPDATA_DIR = pathlib.Path(os.environ.get("APPDATA", pathlib.Path.home())) / "FahmLLM"
LOCALDATA_DIR = pathlib.Path(os.environ.get("LOCALAPPDATA", pathlib.Path.home())) / "FahmLLM"
MODELS_DIR = LOCALDATA_DIR / "models"
ENGINE_DIR = LOCALDATA_DIR / "engine"
STATE_FILE = APPDATA_DIR / "state.json"

for _d in (APPDATA_DIR, MODELS_DIR, ENGINE_DIR):
    _d.mkdir(parents=True, exist_ok=True)


MODEL_PRESETS = [
    # Laptop (8 GB RAM)
    {"id": "qwen25-3b", "tier": "Laptop", "ram": "8 GB RAM", "name": "Qwen 2.5 3B Instruct", "sizeLabel": "1.80 GB", "note": "Ultra-fast laptop • Good Bengali & English", "fileName": "Qwen2.5-3B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen2.5-3B-Instruct-GGUF/resolve/main/Qwen2.5-3B-Instruct-Q4_K_M.gguf"},
    {"id": "phi4-mini", "tier": "Laptop", "ram": "8 GB RAM", "name": "Phi-4 Mini Instruct", "sizeLabel": "2.32 GB", "note": "Compact • Strong math, logic & coding", "fileName": "microsoft_Phi-4-mini-instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/microsoft_Phi-4-mini-instruct-GGUF/resolve/main/microsoft_Phi-4-mini-instruct-Q4_K_M.gguf"},
    {"id": "gemma3-4b", "tier": "Laptop", "ram": "8 GB RAM", "name": "Gemma 3 4B Instruct", "sizeLabel": "2.32 GB", "note": "Compact • Natural writing & multilingual", "fileName": "google_gemma-3-4b-it-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/google_gemma-3-4b-it-GGUF/resolve/main/google_gemma-3-4b-it-Q4_K_M.gguf"},
    {"id": "qwen3-4b", "tier": "Laptop", "ram": "8 GB RAM", "name": "Qwen 3 4B", "sizeLabel": "2.33 GB", "note": "Next-gen compact • Chat + <think> reasoning", "fileName": "Qwen_Qwen3-4B-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen_Qwen3-4B-GGUF/resolve/main/Qwen_Qwen3-4B-Q4_K_M.gguf"},
    {"id": "qwen25-coder-7b", "tier": "Laptop", "ram": "8–12 GB RAM", "name": "Qwen 2.5 Coder 7B Instruct", "sizeLabel": "4.36 GB", "note": "Laptop coding specialist • Offline code", "fileName": "Qwen2.5-Coder-7B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen2.5-Coder-7B-Instruct-GGUF/resolve/main/Qwen2.5-Coder-7B-Instruct-Q4_K_M.gguf"},
    # Desktop (16 GB RAM)
    {"id": "qwen25-7b", "tier": "Desktop", "ram": "16 GB RAM", "name": "Qwen 2.5 7B Instruct", "sizeLabel": "4.36 GB", "note": "Fast daily • Bengali & English chat", "fileName": "Qwen2.5-7B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen2.5-7B-Instruct-GGUF/resolve/main/Qwen2.5-7B-Instruct-Q4_K_M.gguf"},
    {"id": "deepseek-r1-7b", "tier": "Desktop", "ram": "16 GB RAM", "name": "DeepSeek-R1 Qwen 7B", "sizeLabel": "4.36 GB", "note": "Fast reasoning • Step-by-step math (<think>)", "fileName": "DeepSeek-R1-Distill-Qwen-7B-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/DeepSeek-R1-Distill-Qwen-7B-GGUF/resolve/main/DeepSeek-R1-Distill-Qwen-7B-Q4_K_M.gguf"},
    {"id": "llama31-8b", "tier": "Desktop", "ram": "16 GB RAM", "name": "Llama 3.1 8B Instruct", "sizeLabel": "4.58 GB", "note": "English flagship • Strong writing", "fileName": "Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Meta-Llama-3.1-8B-Instruct-GGUF/resolve/main/Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf"},
    {"id": "qwen3-8b", "tier": "Desktop", "ram": "16 GB RAM", "name": "Qwen 3 8B", "sizeLabel": "4.68 GB", "note": "Balanced all-rounder • Bengali & <think>", "fileName": "Qwen_Qwen3-8B-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen_Qwen3-8B-GGUF/resolve/main/Qwen_Qwen3-8B-Q4_K_M.gguf"},
    {"id": "gemma3-12b", "tier": "Desktop", "ram": "16 GB RAM", "name": "Gemma 3 12B Instruct", "sizeLabel": "6.80 GB", "note": "High quality • Rich writing & multilingual", "fileName": "google_gemma-3-12b-it-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/google_gemma-3-12b-it-GGUF/resolve/main/google_gemma-3-12b-it-Q4_K_M.gguf"},
    {"id": "qwen25-14b", "tier": "Desktop", "ram": "16 GB+ RAM", "name": "Qwen 2.5 14B Instruct", "sizeLabel": "8.37 GB", "note": "Desktop daily • Strong Bengali & chat", "fileName": "Qwen2.5-14B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen2.5-14B-Instruct-GGUF/resolve/main/Qwen2.5-14B-Instruct-Q4_K_M.gguf"},
    {"id": "qwen25-coder-14b", "tier": "Desktop", "ram": "16 GB+ RAM", "name": "Qwen 2.5 Coder 14B Instruct", "sizeLabel": "8.37 GB", "note": "Best 16 GB PC coding & debugging", "fileName": "Qwen2.5-Coder-14B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen2.5-Coder-14B-Instruct-GGUF/resolve/main/Qwen2.5-Coder-14B-Instruct-Q4_K_M.gguf"},
    {"id": "deepseek-r1-14b", "tier": "Desktop", "ram": "16 GB+ RAM", "name": "DeepSeek-R1 Qwen 14B", "sizeLabel": "8.37 GB", "note": "Deep PC math & reasoning (<think>)", "fileName": "DeepSeek-R1-Distill-Qwen-14B-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/DeepSeek-R1-Distill-Qwen-14B-GGUF/resolve/main/DeepSeek-R1-Distill-Qwen-14B-Q4_K_M.gguf"},
    {"id": "qwen3-14b", "tier": "Desktop", "ram": "16 GB+ RAM", "name": "Qwen 3 14B", "sizeLabel": "8.38 GB", "note": "Best 16 GB all-rounder • Bengali & <think>", "fileName": "Qwen_Qwen3-14B-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen_Qwen3-14B-GGUF/resolve/main/Qwen_Qwen3-14B-Q4_K_M.gguf"},
    {"id": "phi4-14b", "tier": "Desktop", "ram": "16 GB+ RAM", "name": "Phi-4 14B", "sizeLabel": "8.43 GB", "note": "Microsoft flagship • Logic, math & code", "fileName": "phi-4-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/phi-4-GGUF/resolve/main/phi-4-Q4_K_M.gguf"},
    # Workstation (24–32 GB+ RAM / GPU)
    {"id": "mistral-small-24b", "tier": "Workstation", "ram": "24 GB+ RAM", "name": "Mistral Small 24B Instruct", "sizeLabel": "13.35 GB", "note": "Flagship writing & complex instructions", "fileName": "Mistral-Small-24B-Instruct-2501-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Mistral-Small-24B-Instruct-2501-GGUF/resolve/main/Mistral-Small-24B-Instruct-2501-Q4_K_M.gguf"},
    {"id": "gemma3-27b", "tier": "Workstation", "ram": "24–32 GB RAM", "name": "Gemma 3 27B Instruct", "sizeLabel": "15.41 GB", "note": "Strongest multilingual & creative writing", "fileName": "google_gemma-3-27b-it-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/google_gemma-3-27b-it-GGUF/resolve/main/google_gemma-3-27b-it-Q4_K_M.gguf"},
    {"id": "qwen3-32b", "tier": "Workstation", "ram": "32 GB+ RAM", "name": "Qwen 3 32B", "sizeLabel": "18.40 GB", "note": "Pro PC all-rounder • Bengali & <think>", "fileName": "Qwen_Qwen3-32B-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen_Qwen3-32B-GGUF/resolve/main/Qwen_Qwen3-32B-Q4_K_M.gguf"},
    {"id": "qwen25-32b", "tier": "Workstation", "ram": "32 GB+ RAM", "name": "Qwen 2.5 32B Instruct", "sizeLabel": "18.49 GB", "note": "Heavyweight Bengali & general chat", "fileName": "Qwen2.5-32B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen2.5-32B-Instruct-GGUF/resolve/main/Qwen2.5-32B-Instruct-Q4_K_M.gguf"},
    {"id": "qwen25-coder-32b", "tier": "Workstation", "ram": "32 GB+ RAM", "name": "Qwen 2.5 Coder 32B Instruct", "sizeLabel": "18.49 GB", "note": "Pro coding workstation • Near-cloud code", "fileName": "Qwen2.5-Coder-32B-Instruct-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/Qwen2.5-Coder-32B-Instruct-GGUF/resolve/main/Qwen2.5-Coder-32B-Instruct-Q4_K_M.gguf"},
    {"id": "deepseek-r1-32b", "tier": "Workstation", "ram": "32 GB+ RAM", "name": "DeepSeek-R1 Qwen 32B", "sizeLabel": "18.49 GB", "note": "Pro reasoning workstation (<think>)", "fileName": "DeepSeek-R1-Distill-Qwen-32B-Q4_K_M.gguf", "url": "https://huggingface.co/bartowski/DeepSeek-R1-Distill-Qwen-32B-GGUF/resolve/main/DeepSeek-R1-Distill-Qwen-32B-Q4_K_M.gguf"},
]

DEFAULT_PLUGINS = [
    {"id": "bengali_translator", "name": "Bengali Translator", "desc": "Include natural Bengali translation with replies", "isOnline": False, "enabled": False},
    {"id": "code_explainer", "name": "Code Explainer", "desc": "Clean fenced code blocks with short explanations", "isOnline": False, "enabled": True},
    {"id": "tldr_mode", "name": "TL;DR Mode", "desc": "Start answers with short bullet points", "isOnline": False, "enabled": False},
    {"id": "doc_writer", "name": "Document Writer", "desc": "Structured Markdown reports & emails", "isOnline": False, "enabled": False},
    {"id": "study_tutor", "name": "Study Tutor", "desc": "Simple examples and quick revision takeaways", "isOnline": False, "enabled": False},
    {"id": "smart_calc", "name": "Smart Calculator", "desc": "Exact offline math evaluator", "isOnline": False, "enabled": True},
    {"id": "datetime_aware", "name": "Date & Time", "desc": "Share current PC date and time with the model", "isOnline": False, "enabled": True},
    {"id": "web_search", "name": "Web Search (DuckDuckGo)", "desc": "Fetch quick web answers when online", "isOnline": True, "enabled": True},
    {"id": "wikipedia", "name": "Wikipedia Lookup", "desc": "Pull concise factual summaries online", "isOnline": True, "enabled": False},
    {"id": "weather", "name": "Live Weather (wttr.in)", "desc": "Current city weather when online", "isOnline": True, "enabled": False},
    {"id": "github_lookup", "name": "GitHub Lookup", "desc": "Fetch public repo stats for owner/repo links", "isOnline": True, "enabled": True},
]

DEFAULT_STATE = {
    "settings": {
        "userName": "",
        "themeMode": "dark",
        "systemPrompt": "You are FahmLLM, a helpful on-device AI assistant. Reply clearly in the same language the user writes (English or Bengali).",
        "temperature": 0.7,
        "maxTokens": 1024,
        "contextSize": 4096,
        "threads": max(2, (os.cpu_count() or 4) - 2),
        "gpuLayers": 0,
        "mode": "local",  # "local" or "api"
        "apiBaseUrl": "https://openrouter.ai/api/v1",
        "apiKey": "",
        "apiModel": "deepseek/deepseek-r1:free",
    },
    "lastModel": "",
    "plugins": DEFAULT_PLUGINS,
    "projects": [
        {"id": "p_coding", "name": "Coding Lab", "desc": "Python, Kotlin & debugging", "prompt": "You are a senior software engineer. Write clean, minimal, working code."},
        {"id": "p_bangla", "name": "Bangla Writing", "desc": "Emails, essays & translations", "prompt": "You write natural, polite Bengali and crisp English."},
        {"id": "p_study", "name": "Study Notes", "desc": "Summaries & exam revision", "prompt": "Explain topics simply with structured bullets and practical examples."},
    ],
    "tasks": [
        {"id": "t_summary", "title": "Daily Bengali Summary", "prompt": "Summarize the key points in 5 clear Bengali bullet points."},
        {"id": "t_review", "title": "Code Review Checklist", "prompt": "Review my code for bugs, edge cases, and simplification."},
        {"id": "t_flash", "title": "Study Flashcards", "prompt": "Create 5 Q&A flashcards for quick exam revision."},
    ],
    "notes": [
        {"id": "n_welcome", "title": "Quick Note", "body": "Save offline notes here and attach them to any chat from the + menu."},
    ],
    "threads": [],
}


# ---- Safe AST Math Evaluator (no eval() security risk) ----
_SAFE_OPS = {
    ast.Add: operator.add,
    ast.Sub: operator.sub,
    ast.Mult: operator.mul,
    ast.Div: operator.truediv,
    ast.Mod: operator.mod,
    ast.Pow: operator.pow,
    ast.USub: operator.neg,
    ast.UAdd: operator.pos,
}
_SAFE_FUNCS = {
    "sqrt": math.sqrt,
    "abs": abs,
    "sin": lambda x: math.sin(math.radians(x)),
    "cos": lambda x: math.cos(math.radians(x)),
    "tan": lambda x: math.tan(math.radians(x)),
    "log": math.log,
}


def try_evaluate_math(text: str) -> tuple[str, str] | None:
    cand = re.sub(r"^(what is|calculate|calc|solve|eval)\s+", "", text.replace("=", " ").replace("×", "*").replace("÷", "/").replace("^", "**"), flags=re.I).strip().rstrip("?").strip()
    if not cand or len(cand) > 80 or not any(c.isdigit() for c in cand):
        return None
    if not re.search(r"[+\-*/%]|sqrt|sin|cos|tan|abs|log", cand, re.I):
        return None
    try:
        expr = cand.replace("π", str(math.pi))
        tree = ast.parse(expr, mode="eval")

        def _eval(node):
            if isinstance(node, ast.Expression):
                return _eval(node.body)
            if isinstance(node, ast.Constant) and isinstance(node.value, (int, float)):
                return float(node.value)
            if isinstance(node, ast.Name) and node.id.lower() == "pi":
                return math.pi
            if isinstance(node, ast.BinOp) and type(node.op) in _SAFE_OPS:
                if isinstance(node.op, ast.Pow):
                    exp = _eval(node.right)
                    if abs(exp) > 1000:
                        raise ValueError("exponent too large")
                    return _SAFE_OPS[ast.Pow](_eval(node.left), exp)
                return _SAFE_OPS[type(node.op)](_eval(node.left), _eval(node.right))
            if isinstance(node, ast.UnaryOp) and type(node.op) in _SAFE_OPS:
                return _SAFE_OPS[type(node.op)](_eval(node.operand))
            if isinstance(node, ast.Call) and isinstance(node.func, ast.Name) and node.func.id.lower() in _SAFE_FUNCS and len(node.args) == 1:
                return _SAFE_FUNCS[node.func.id.lower()](_eval(node.args[0]))
            raise ValueError("unsupported syntax")

        res = _eval(tree)
        if not math.isfinite(res):
            return None
        formatted = str(int(round(res))) if abs(res - round(res)) < 1e-9 and abs(res) < 1e15 else f"{res:.6f}".rstrip("0").rstrip(".")
        return cand.replace("**", "^"), formatted
    except Exception:
        return None


def _http_get_json(url: str, timeout: int = 6):
    req = urllib.request.Request(url, headers={"User-Agent": f"FahmLLM-Desktop/{APP_VERSION}", "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8"))


def build_plugin_context(user_text: str, enabled_ids: set[str]) -> tuple[str, list[str]]:
    parts: list[str] = []
    used: list[str] = []

    if "bengali_translator" in enabled_ids:
        parts.append("Include a clear, natural Bengali translation after your response.")
    if "code_explainer" in enabled_ids:
        parts.append("When providing code, include clean fenced code blocks and brief step-by-step explanations.")
    if "tldr_mode" in enabled_ids:
        parts.append("Start with a concise TL;DR in 2-4 bullet points before any detail.")
    if "doc_writer" in enabled_ids:
        parts.append("Format longer answers cleanly with Markdown headings, lists, and clear structure.")
    if "study_tutor" in enabled_ids:
        parts.append("Teach concepts simply with real-world examples and one quick revision takeaway.")
    if "datetime_aware" in enabled_ids:
        parts.append(f"Current date and time: {datetime.datetime.now().strftime('%A, %d %B %Y, %I:%M %p')}.")

    if "smart_calc" in enabled_ids:
        calc = try_evaluate_math(user_text)
        if calc:
            parts.append(f"Exact calculator result for `{calc[0]}` is **{calc[1]}**. Use this exact number.")
            used.append("Calculator")

    if "github_lookup" in enabled_ids:
        m = re.search(r"github\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)", user_text) or re.search(r"(?<![A-Za-z0-9_./:-])([A-Za-z0-9_.-]{2,39})/([A-Za-z0-9_.-]{2,100})(?![A-Za-z0-9_./-])", user_text)
        if m:
            owner, repo = m.group(1), m.group(2).removesuffix(".git")
            if owner.lower() not in {"and", "or", "http", "https", "km", "m", "cm", "file", "app", "src", "main"} and not (owner.isdigit() and repo.isdigit()):
                try:
                    data = _http_get_json(f"https://api.github.com/repos/{owner}/{repo}")
                    parts.append(f"Live GitHub repo:\nRepo: {data.get('full_name')}\nDescription: {data.get('description')}\nStars: {data.get('stargazers_count')} | Forks: {data.get('forks_count')} | Issues: {data.get('open_issues_count')} | Language: {data.get('language')}")
                    used.append("GitHub")
                except Exception:
                    pass

    if "weather" in enabled_ids and re.search(r"\b(weather|temperature|forecast|rain)\b|আবহাওয়া|আবহাওয়া|বৃষ্টি", user_text, re.I):
        cm = re.search(r"(?:in|at|for|of)\s+([A-Za-z][A-Za-z\s]{1,28})", user_text, re.I)
        city = cm.group(1).strip().rstrip("?.,") if cm else "Dhaka"
        try:
            data = _http_get_json(f"https://wttr.in/{urllib.parse.quote(city)}?format=j1", timeout=8)
            cur = data["current_condition"][0]
            desc = cur["weatherDesc"][0]["value"]
            parts.append(f"Live weather in {city}: {cur['temp_C']}°C, {desc}, Humidity {cur['humidity']}%, Wind {cur['windspeedKmph']} km/h")
            used.append("Weather")
        except Exception:
            pass

    if "wikipedia" in enabled_ids:
        cleaned = re.sub(r"^(who is|what is|tell me about|explain|define)\s+", "", user_text, flags=re.I).strip("?. !")
        if 3 <= len(cleaned) <= 60:
            try:
                data = _http_get_json(f"https://en.wikipedia.org/api/rest_v1/page/summary/{urllib.parse.quote(cleaned.replace(' ', '_'))}")
                ext = data.get("extract", "")
                if ext:
                    parts.append(f"Wikipedia ({data.get('title', cleaned)}): {ext[:650]}")
                    used.append("Wikipedia")
            except Exception:
                pass

    if "web_search" in enabled_ids and re.search(r"\b(latest|today|news|current|price|score|who is|what is|search|release|2025|2026|2027)\b|আজকের|খবর|দাম", user_text, re.I):
        try:
            data = _http_get_json(f"https://api.duckduckgo.com/?q={urllib.parse.quote(user_text[:160])}&format=json&no_html=1&skip_disambig=1")
            txt = data.get("AbstractText") or data.get("Answer") or ""
            if not txt:
                topics = [t.get("Text", "")[:220] for t in data.get("RelatedTopics", [])[:3] if isinstance(t, dict) and t.get("Text")]
                txt = "\n".join(f"- {x}" for x in topics)
            if txt:
                parts.append(f"Web snippet:\n{txt[:700]}")
                used.append("Web")
        except Exception:
            pass

    return "\n\n".join(parts), used


def find_free_port() -> int:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


def find_llama_server() -> pathlib.Path | None:
    hits = list(ENGINE_DIR.rglob("llama-server.exe"))
    return hits[0] if hits else None


class DesktopAPI:
    def __init__(self) -> None:
        self._window = None
        self._proc: subprocess.Popen | None = None
        self._port: int | None = None
        self._loaded_model: str = ""
        self._stop_gen = threading.Event()
        self._dl_cancel = threading.Event()
        self._dl_status = {"active": False, "label": "", "bytes": 0, "total": -1, "error": ""}
        self._state = self._load_state()
        self._lock = threading.Lock()

    def set_window(self, win) -> None:
        self._window = win

    def _load_state(self) -> dict:
        if STATE_FILE.exists():
            try:
                loaded = json.loads(STATE_FILE.read_text(encoding="utf-8"))
                merged = json.loads(json.dumps(DEFAULT_STATE))
                merged["settings"].update(loaded.get("settings", {}))
                for k in ("lastModel", "projects", "tasks", "notes", "threads"):
                    if k in loaded:
                        merged[k] = loaded[k]
                if "plugins" in loaded:
                    enabled_map = {p["id"]: p.get("enabled", False) for p in loaded["plugins"] if isinstance(p, dict) and "id" in p}
                    for p in merged["plugins"]:
                        if p["id"] in enabled_map:
                            p["enabled"] = bool(enabled_map[p["id"]])
                return merged
            except Exception:
                pass
        return json.loads(json.dumps(DEFAULT_STATE))

    def _save_state(self) -> None:
        tmp = STATE_FILE.with_suffix(".tmp")
        tmp.write_text(json.dumps(self._state, indent=2, ensure_ascii=False), encoding="utf-8")
        tmp.replace(STATE_FILE)

    def _emit(self, js_code: str) -> None:
        if self._window is not None:
            try:
                self._window.evaluate_js(js_code)
            except Exception:
                pass

    def get_bootstrap(self) -> dict:
        disk = shutil.disk_usage(MODELS_DIR)
        free_gb = round(disk.free / (1024**3), 1)
        total_gb = round(disk.total / (1024**3), 0)
        return {
            "version": APP_VERSION,
            "state": self._state,
            "presets": MODEL_PRESETS,
            "models": self.list_models(),
            "loadedModel": self._loaded_model,
            "engineReady": find_llama_server() is not None,
            "freeStorage": f"{free_gb} / {int(total_gb)} GB",
            "modelsDir": str(MODELS_DIR),
            "githubUrl": GITHUB_REPO_URL,
            "supportNumber": SUPPORT_NUMBER,
            "download": self._dl_status,
        }

    def save_state(self, state: dict) -> bool:
        with self._lock:
            self._state = state
            self._save_state()
        return True

    def list_models(self) -> list[dict]:
        out = []
        for f in sorted(MODELS_DIR.glob("*.gguf"), key=lambda x: x.stat().st_mtime, reverse=True):
            gb = f.stat().st_size / (1024**3)
            out.append({"name": f.name, "path": str(f), "sizeLabel": f"{gb:.2f} GB" if gb >= 1 else f"{f.stat().st_size // (1024**2)} MB"})
        return out

    def open_url(self, url: str) -> bool:
        if url.startswith(("https://", "http://")):
            webbrowser.open(url)
            return True
        return False

    def open_models_folder(self) -> bool:
        os.startfile(str(MODELS_DIR)) if os.name == "nt" else webbrowser.open(MODELS_DIR.as_uri())
        return True

    def pick_local_gguf(self) -> dict:
        if not self._window:
            return {"ok": False}
        import webview
        res = self._window.create_file_dialog(webview.OPEN_DIALOG, file_types=("GGUF Models (*.gguf)", "All files (*.*)"))
        if not res:
            return {"ok": False}
        src = pathlib.Path(res[0])
        if not src.name.lower().endswith(".gguf"):
            return {"ok": False, "error": "Select a .gguf model file"}
        dst = MODELS_DIR / re.sub(r"[^a-zA-Z0-9._-]", "_", src.name)
        shutil.copy2(src, dst)
        return {"ok": True, "models": self.list_models(), "name": dst.name}

    def pick_text_file(self) -> dict:
        if not self._window:
            return {"ok": False}
        import webview
        res = self._window.create_file_dialog(webview.OPEN_DIALOG, file_types=("Text & Code (*.txt;*.md;*.py;*.kt;*.js;*.json;*.csv)", "All files (*.*)"))
        if not res:
            return {"ok": False}
        p = pathlib.Path(res[0])
        try:
            content = p.read_text(encoding="utf-8", errors="replace")[:12000]
            return {"ok": True, "name": p.name, "content": content}
        except Exception as e:
            return {"ok": False, "error": str(e)}

    def export_chats_md(self) -> dict:
        if not self._window:
            return {"ok": False}
        import webview
        res = self._window.create_file_dialog(webview.SAVE_DIALOG, save_filename="fahmllm_chats.md", file_types=("Markdown (*.md)",))
        if not res:
            return {"ok": False}
        path = res if isinstance(res, str) else res[0]
        lines = ["# FahmLLM Desktop Chat Backup", f"Exported: {datetime.datetime.now().strftime('%Y-%m-%d %H:%M')}", ""]
        for t in self._state.get("threads", []):
            lines.append(f"## {t.get('title', 'Chat')}")
            for m in t.get("messages", []):
                who = "You" if m.get("role") == "user" else "FahmLLM"
                lines.extend([f"**{who}:**", m.get("content", ""), ""])
            lines.extend(["---", ""])
        pathlib.Path(path).write_text("\n".join(lines), encoding="utf-8")
        return {"ok": True, "path": path}

    def delete_model(self, name: str) -> list[dict]:
        p = MODELS_DIR / pathlib.Path(name).name
        if self._loaded_model == str(p):
            self.unload_model()
        if p.exists():
            p.unlink()
        return self.list_models()

    def download_engine(self) -> dict:
        if self._dl_status["active"]:
            return {"ok": False, "error": "Another download is running"}
        self._dl_cancel.clear()
        self._dl_status = {"active": True, "label": "Fetching llama-server.exe…", "bytes": 0, "total": -1, "error": ""}

        def _work():
            try:
                rels = _http_get_json("https://api.github.com/repos/ggml-org/llama.cpp/releases?per_page=15", timeout=15)
                if not isinstance(rels, list):
                    rels = [rels]
                chosen = None
                for pat in ("bin-win-vulkan-x64.zip", "bin-win-avx2-x64.zip", "bin-win-cpu-x64.zip"):
                    for rel in rels:
                        for a in rel.get("assets", []):
                            if pat in a.get("name", ""):
                                chosen = a
                                break
                        if chosen:
                            break
                    if chosen:
                        break
                if not chosen:
                    raise RuntimeError("No compatible Windows llama.cpp zip found in recent releases")
                zip_path = ENGINE_DIR / "llama_win.zip"
                self._dl_status["label"] = f"Downloading {chosen['name']}"
                self._stream_download(chosen["browser_download_url"], zip_path, resume=False)
                self._dl_status["label"] = "Extracting engine…"
                with zipfile.ZipFile(zip_path, "r") as zf:
                    zf.extractall(ENGINE_DIR)
                zip_path.unlink(missing_ok=True)
                self._dl_status = {"active": False, "label": "", "bytes": 0, "total": -1, "error": ""}
                self._emit("window.onEngineReady && window.onEngineReady(true);")
            except Exception as e:
                self._dl_status = {"active": False, "label": "", "bytes": 0, "total": -1, "error": str(e)}
                self._emit(f"window.onDownloadError && window.onDownloadError({json.dumps(str(e))});")

        threading.Thread(target=_work, daemon=True).start()
        return {"ok": True}

    def download_model(self, url: str, file_name: str, label: str) -> dict:
        if self._dl_status["active"]:
            return {"ok": False, "error": "Another download is running"}
        if not url.startswith("https://"):
            return {"ok": False, "error": "Only HTTPS URLs are allowed"}
        safe = re.sub(r"[^a-zA-Z0-9._-]", "_", file_name)
        if not safe.lower().endswith(".gguf"):
            safe += ".gguf"
        target = MODELS_DIR / safe
        self._dl_cancel.clear()
        self._dl_status = {"active": True, "label": label, "bytes": 0, "total": -1, "error": ""}

        def _work():
            try:
                self._stream_download(url, target, resume=True)
                self._dl_status = {"active": False, "label": "", "bytes": 0, "total": -1, "error": ""}
                self._emit("window.onModelsUpdated && window.onModelsUpdated();")
            except Exception as e:
                self._dl_status = {"active": False, "label": "", "bytes": 0, "total": -1, "error": str(e)}
                self._emit(f"window.onDownloadError && window.onDownloadError({json.dumps(str(e))});")

        threading.Thread(target=_work, daemon=True).start()
        return {"ok": True}

    def cancel_download(self) -> None:
        self._dl_cancel.set()

    def get_download_status(self) -> dict:
        return dict(self._dl_status)

    def _stream_download(self, url: str, target: pathlib.Path, resume: bool) -> None:
        part = target.with_suffix(target.suffix + ".part")
        existing = part.stat().st_size if (resume and part.exists()) else 0
        headers = {"User-Agent": f"FahmLLM-Desktop/{APP_VERSION}"}
        if existing > 0:
            headers["Range"] = f"bytes={existing}-"
        req = urllib.request.Request(url, headers=headers)
        with urllib.request.urlopen(req, timeout=30) as resp:
            is_partial = resp.status == 206
            if not is_partial:
                existing = 0
            total_hdr = int(resp.headers.get("Content-Length", "0") or 0)
            total = existing + total_hdr if total_hdr > 0 else -1
            self._dl_status["total"] = total
            downloaded = existing
            mode = "ab" if is_partial else "wb"
            with open(part, mode) as out:
                while True:
                    if self._dl_cancel.is_set():
                        raise RuntimeError("Download cancelled")
                    chunk = resp.read(256 * 1024)
                    if not chunk:
                        break
                    out.write(chunk)
                    downloaded += len(chunk)
                    self._dl_status["bytes"] = downloaded
        if target.exists():
            target.unlink()
        part.replace(target)

    def load_model(self, name: str) -> dict:
        srv = find_llama_server()
        if not srv:
            return {"ok": False, "error": "Engine not installed yet — click 'Install Engine' first."}
        model_path = MODELS_DIR / pathlib.Path(name).name
        if not model_path.exists():
            return {"ok": False, "error": "Model file not found."}
        self.unload_model()
        s = self._state["settings"]
        port = find_free_port()
        cmd = [
            str(srv),
            "-m", str(model_path),
            "--host", "127.0.0.1",
            "--port", str(port),
            "-c", str(max(512, int(s.get("contextSize", 4096)))),
            "-t", str(max(1, int(s.get("threads", 4)))),
            "-ngl", str(max(0, int(s.get("gpuLayers", 0)))),
        ]
        creationflags = getattr(subprocess, "CREATE_NO_WINDOW", 0)
        self._proc = subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, creationflags=creationflags)
        self._port = port
        # Wait up to 60s for /health
        deadline = time.time() + 60
        while time.time() < deadline:
            if self._proc.poll() is not None:
                self._proc = None
                return {"ok": False, "error": "llama-server exited early. Check RAM or GPU layers."}
            try:
                with urllib.request.urlopen(f"http://127.0.0.1:{port}/health", timeout=2) as r:
                    if r.status == 200:
                        self._loaded_model = str(model_path)
                        self._state["lastModel"] = model_path.name
                        self._save_state()
                        return {"ok": True, "loadedModel": model_path.name}
            except Exception:
                time.sleep(0.4)
        self.unload_model()
        return {"ok": False, "error": "Timed out loading model."}

    def unload_model(self) -> bool:
        if self._proc is not None:
            try:
                self._proc.terminate()
                self._proc.wait(timeout=3)
            except Exception:
                try:
                    self._proc.kill()
                except Exception:
                    pass
            self._proc = None
        self._port = None
        self._loaded_model = ""
        return True

    def stop_generation(self) -> None:
        self._stop_gen.set()

    def generate(self, user_text: str, history: list[dict], project_prompt: str = "", attachments_text: str = "") -> dict:
        s = self._state["settings"]
        mode = s.get("mode", "local")
        if mode == "local" and not (self._proc and self._port):
            return {"ok": False, "error": "Load a local model first (or switch to Cloud API in Settings)."}

        self._stop_gen.clear()

        def _work():
            enabled = {p["id"] for p in self._state.get("plugins", []) if p.get("enabled")}
            appendix, used_tools = build_plugin_context(user_text, enabled)
            base_sys = (project_prompt or s.get("systemPrompt", "")).strip()
            full_sys = "\n\n".join(x for x in (base_sys, appendix) if x)

            api_msgs = []
            if full_sys:
                api_msgs.append({"role": "system", "content": full_sys})
            for m in history[-24:]:
                if m.get("role") in ("user", "assistant") and m.get("content"):
                    api_msgs.append({"role": m["role"], "content": m["content"]})
            prompt_content = f"{attachments_text}\n\n{user_text}".strip() if attachments_text else user_text
            api_msgs.append({"role": "user", "content": prompt_content})

            if mode == "api":
                endpoint = s.get("apiBaseUrl", "").rstrip("/") + "/chat/completions"
                model_name = s.get("apiModel", "")
                headers = {"Content-Type": "application/json", "User-Agent": f"FahmLLM-Desktop/{APP_VERSION}"}
                if s.get("apiKey"):
                    headers["Authorization"] = f"Bearer {s['apiKey']}"
            else:
                endpoint = f"http://127.0.0.1:{self._port}/v1/chat/completions"
                model_name = "local"
                headers = {"Content-Type": "application/json"}

            payload = json.dumps({
                "model": model_name,
                "messages": api_msgs,
                "temperature": float(s.get("temperature", 0.7)),
                "max_tokens": int(s.get("maxTokens", 1024)),
                "stream": True,
            }).encode("utf-8")

            start = time.time()
            tokens = 0
            try:
                req = urllib.request.Request(endpoint, data=payload, headers=headers, method="POST")
                with urllib.request.urlopen(req, timeout=120) as resp:
                    for raw_line in resp:
                        if self._stop_gen.is_set():
                            break
                        line = raw_line.decode("utf-8", errors="ignore").strip()
                        if not line.startswith("data:"):
                            continue
                        data_str = line[5:].strip()
                        if data_str == "[DONE]":
                            break
                        try:
                            chunk = json.loads(data_str)
                            delta = chunk["choices"][0].get("delta", {})
                            piece = delta.get("content") or ""
                            if piece:
                                tokens += 1
                                self._emit(f"window.onToken && window.onToken({json.dumps(piece)}, {json.dumps(used_tools)});")
                        except Exception:
                            continue
                elapsed = max(0.05, time.time() - start)
                tps = round(tokens / elapsed, 1) if tokens > 0 else 0
                self._emit(f"window.onStreamDone && window.onStreamDone({tps}, {json.dumps(used_tools)}, '');")
            except Exception as e:
                self._emit(f"window.onStreamDone && window.onStreamDone(0, {json.dumps(used_tools)}, {json.dumps(str(e))});")

        threading.Thread(target=_work, daemon=True).start()
        return {"ok": True}

    def test_api_connection(self, base_url: str, api_key: str) -> dict:
        url = (base_url or "").strip().rstrip("/")
        if not url.startswith(("https://", "http://")):
            return {"ok": False, "error": "Base URL must start with https:// or http://", "models": []}
        headers = {"User-Agent": f"FahmLLM-Desktop/{APP_VERSION}", "Accept": "application/json"}
        if (api_key or "").strip():
            headers["Authorization"] = f"Bearer {api_key.strip()}"
        try:
            req = urllib.request.Request(f"{url}/models", headers=headers, method="GET")
            with urllib.request.urlopen(req, timeout=10) as resp:
                data = json.loads(resp.read().decode("utf-8"))
                raw_list = data.get("data", []) if isinstance(data, dict) else []
                ids = [str(m["id"]) for m in raw_list if isinstance(m, dict) and m.get("id")]
                return {"ok": True, "models": ids[:30], "count": len(ids), "message": f"Connected ({len(ids)} models available)"}
        except urllib.error.HTTPError as e:
            return {"ok": False, "error": f"HTTP {e.code}: {e.reason}", "models": []}
        except Exception as e:
            return {"ok": False, "error": str(e), "models": []}

    def check_updates(self) -> dict:
        try:
            rel = _http_get_json(f"https://api.github.com/repos/{GITHUB_REPO}/releases/latest", timeout=6)
            tag = rel.get("tag_name", "")
            vm = re.search(r"(\d+(?:\.\d+)+)", tag)
            r_parts = [int(x) for x in vm.group(1).split(".")] if vm else []
            c_parts = [int(x) for x in APP_VERSION.split(".") if x.isdigit()]
            max_len = max(len(r_parts), len(c_parts))
            newer = bool(r_parts) and tuple(r_parts + [0] * (max_len - len(r_parts))) > tuple(c_parts + [0] * (max_len - len(c_parts)))
            exe_url = rel.get("html_url", f"{GITHUB_REPO_URL}/releases/latest")
            for a in rel.get("assets", []):
                if a.get("name", "").lower().endswith(".exe"):
                    exe_url = a.get("browser_download_url", exe_url)
                    break
            return {"ok": True, "newer": newer, "tag": tag, "url": exe_url, "current": APP_VERSION}
        except Exception:
            return {"ok": False, "newer": False, "current": APP_VERSION, "error": "Offline"}

    def shutdown(self) -> None:
        self.unload_model()


def main() -> None:
    import webview

    api = DesktopAPI()
    html_file = resource_path("ui/index.html")
    win = webview.create_window(
        title="FahmLLM",
        url=html_file.as_uri(),
        js_api=api,
        width=1120,
        height=740,
        min_size=(460, 620),
        background_color="#121212",
    )
    api.set_window(win)
    win.events.closed += api.shutdown
    webview.start()


if __name__ == "__main__":
    main()
