package com.fahmllm.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class PluginContextResult(
    val systemAppendix: String,
    val usedTools: List<String>
)

/**
 * Lightweight hybrid plugin engine: offline tools always run locally,
 * online tools use free keyless HTTPS APIs and fail silently when offline.
 */
object PluginsEngine {

    private val repoUrlRegex = Regex("""github\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)""")
    private val repoShortRegex = Regex("""(?<![A-Za-z0-9_./:-])([A-Za-z0-9_.-]{2,39})/([A-Za-z0-9_.-]{2,100})(?![A-Za-z0-9_./-])""")
    private val mathExprRegex = Regex("""[0-9πpi().+\-*/%^×÷\s]|sqrt|abs|sin|cos|tan|log""", RegexOption.IGNORE_CASE)
    private val weatherTriggerRegex = Regex("""\b(weather|temperature|forecast|rain|climate)\b|আবহাওয়া|আবহাওয়া|বৃষ্টি|তাপমাত্রা""", RegexOption.IGNORE_CASE)
    private val searchTriggerRegex = Regex("""\b(latest|today|news|current|price|score|who is|what is|search|release|2025|2026|2027)\b|আজকের|খবর|দাম|সর্বশেষ""", RegexOption.IGNORE_CASE)

    fun buildAugmentedContext(userText: String, enabledIds: Set<String>): PluginContextResult {
        val parts = mutableListOf<String>()
        val used = mutableListOf<String>()

        // Offline instruction plugins
        if ("bengali_translator" in enabledIds) {
            parts.add("Include a clear, natural Bengali translation after your response.")
        }
        if ("code_explainer" in enabledIds) {
            parts.add("When providing code, include clean fenced code blocks and brief step-by-step explanations.")
        }
        if ("tldr_mode" in enabledIds) {
            parts.add("Start with a concise TL;DR in 2-4 bullet points before any detail.")
        }
        if ("doc_writer" in enabledIds) {
            parts.add("Format longer answers cleanly with Markdown headings, lists, and clear structure.")
        }
        if ("study_tutor" in enabledIds) {
            parts.add("Teach concepts simply with real-world examples and one quick revision takeaway.")
        }

        // Offline Date & Time awareness
        if ("datetime_aware" in enabledIds) {
            val now = SimpleDateFormat("EEEE, dd MMMM yyyy, hh:mm a", Locale.US).format(Date())
            parts.add("Current device date and time: $now.")
        }

        // Offline Smart Calculator
        if ("smart_calc" in enabledIds) {
            val calc = tryEvaluateMath(userText)
            if (calc != null) {
                parts.add("Exact calculator result for `${calc.first}` is **${calc.second}**. Use this exact number in your reply.")
                used.add("Calculator")
            }
        }

        // Online: GitHub Lookup (keyless public GitHub REST API)
        if ("github_lookup" in enabledIds) {
            val gh = fetchGitHubInfo(userText)
            if (gh != null) {
                parts.add("Live GitHub repository data:\n$gh")
                used.add("GitHub")
            }
        }

        // Online: Live Weather (keyless Open-Meteo API)
        if ("weather" in enabledIds && weatherTriggerRegex.containsMatchIn(userText)) {
            val w = fetchWeatherInfo(userText)
            if (w != null) {
                parts.add("Live weather data:\n$w")
                used.add("Weather")
            }
        }

        // Online: Wikipedia summary
        if ("wikipedia" in enabledIds) {
            val wiki = fetchWikipediaSummary(userText)
            if (wiki != null) {
                parts.add("Wikipedia reference summary:\n$wiki")
                used.add("Wikipedia")
            }
        }

        // Online: DuckDuckGo Instant Answer
        if ("web_search" in enabledIds && searchTriggerRegex.containsMatchIn(userText)) {
            val web = fetchDuckDuckGo(userText)
            if (web != null) {
                parts.add("Web lookup snippet:\n$web")
                used.add("Web")
            }
        }

        return PluginContextResult(parts.joinToString("\n\n"), used)
    }

    private fun httpGet(urlString: String): String? = runCatching {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5_000
            readTimeout = 6_000
            setRequestProperty("User-Agent", "FahmLLM-Android/2.0")
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (conn.responseCode !in 200..299) return@runCatching null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText().take(24_000) }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun fetchGitHubInfo(text: String): String? {
        val match = repoUrlRegex.find(text) ?: repoShortRegex.find(text) ?: return null
        val owner = match.groupValues[1]
        val repo = match.groupValues[2].removeSuffix(".git")
        // Avoid false positives like "km/hr", "and/or", "1/2"
        if (owner.lowercase() in setOf("and", "or", "http", "https", "km", "m", "cm", "file", "app", "src", "main")) return null
        if (owner.all { it.isDigit() } && repo.all { it.isDigit() }) return null

        val raw = httpGet("https://api.github.com/repos/$owner/$repo") ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val fullName = o.optString("full_name", "$owner/$repo")
            val desc = o.optString("description", "No description")
            val stars = o.optInt("stargazers_count", 0)
            val forks = o.optInt("forks_count", 0)
            val issues = o.optInt("open_issues_count", 0)
            val lang = o.optString("language", "Unknown")
            val license = o.optJSONObject("license")?.optString("spdx_id") ?: "N/A"
            val updated = o.optString("pushed_at", "").take(10)
            val latestRel = httpGet("https://api.github.com/repos/$owner/$repo/releases/latest")
                ?.let { runCatching { JSONObject(it).optString("tag_name") }.getOrNull() }
                ?.takeIf { it.isNotBlank() }

            buildString {
                appendLine("Repo: $fullName")
                appendLine("Description: $desc")
                appendLine("Stars: $stars | Forks: $forks | Open issues: $issues")
                appendLine("Language: $lang | License: $license | Last push: $updated")
                if (latestRel != null) appendLine("Latest release: $latestRel")
            }.trim()
        }.getOrNull()
    }

    private fun fetchWeatherInfo(text: String): String? {
        val cityMatch = Regex("""(?:in|at|for|of)\s+([A-Za-z][A-Za-z\s]{1,28})""", RegexOption.IGNORE_CASE).find(text)
        val city = cityMatch?.groupValues?.get(1)?.trim()?.trimEnd('?', '.', ',') ?: "Dhaka"
        val enc = URLEncoder.encode(city, "UTF-8")
        val geoRaw = httpGet("https://geocoding-api.open-meteo.com/v1/search?name=$enc&count=1&format=json") ?: return null
        return runCatching {
            val results = JSONObject(geoRaw).optJSONArray("results") ?: return@runCatching null
            if (results.length() == 0) return@runCatching null
            val first = results.getJSONObject(0)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val place = first.optString("name", city)
            val country = first.optString("country", "")

            val wRaw = httpGet("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code") ?: return@runCatching null
            val cur = JSONObject(wRaw).getJSONObject("current")
            val temp = cur.optDouble("temperature_2m")
            val hum = cur.optInt("relative_humidity_2m")
            val wind = cur.optDouble("wind_speed_10m")
            "Location: $place, $country | Temp: $temp°C | Humidity: $hum% | Wind: $wind km/h"
        }.getOrNull()
    }

    private fun fetchWikipediaSummary(text: String): String? {
        val cleaned = text
            .replace(Regex("""^(who is|what is|tell me about|explain|define)\s+""", RegexOption.IGNORE_CASE), "")
            .trim('?', '.', ' ', '!')
        if (cleaned.length < 3 || cleaned.length > 60) return null
        val slug = URLEncoder.encode(cleaned.replace(' ', '_'), "UTF-8")
        val raw = httpGet("https://en.wikipedia.org/api/rest_v1/page/summary/$slug") ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val extract = o.optString("extract", "")
            if (extract.isBlank()) null else "${o.optString("title", cleaned)}: ${extract.take(650)}"
        }.getOrNull()
    }

    private fun fetchDuckDuckGo(query: String): String? {
        val enc = URLEncoder.encode(query.take(160), "UTF-8")
        val raw = httpGet("https://api.duckduckgo.com/?q=$enc&format=json&no_html=1&skip_disambig=1") ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val abstract = o.optString("AbstractText", "")
            if (abstract.isNotBlank()) return@runCatching abstract.take(700)
            val answer = o.optString("Answer", "")
            if (answer.isNotBlank()) return@runCatching answer.take(400)
            val related = o.optJSONArray("RelatedTopics") ?: JSONArray()
            val snippets = buildList {
                for (i in 0 until minOf(3, related.length())) {
                    val t = related.optJSONObject(i)?.optString("Text", "").orEmpty()
                    if (t.isNotBlank()) add("- ${t.take(220)}")
                }
            }
            snippets.takeIf { it.isNotEmpty() }?.joinToString("\n")
        }.getOrNull()
    }

    /**
     * Safe recursive-descent math evaluator for common expressions (no ScriptEngine).
     */
    fun tryEvaluateMath(input: String): Pair<String, String>? {
        val candidate = input
            .replace("=", " ")
            .replace("×", "*")
            .replace("÷", "/")
            .replace(Regex("""^(what is|calculate|calc|solve|eval)\s+""", RegexOption.IGNORE_CASE), "")
            .trim()
            .trimEnd('?')
            .trim()

        if (candidate.isEmpty() || candidate.length > 80) return null
        if (!candidate.any { it.isDigit() }) return null
        if (!candidate.any { it in "+-*/%^" } && !Regex("""sqrt|sin|cos|tan|abs|log""", RegexOption.IGNORE_CASE).containsMatchIn(candidate)) {
            return null
        }
        val stripped = mathExprRegex.replace(candidate, "")
        if (stripped.isNotEmpty()) return null

        val expr = candidate.replace("π", Math.PI.toString()).replace("pi", Math.PI.toString(), ignoreCase = true)
        val result = runCatching { MathParser(expr).parse() }.getOrNull() ?: return null
        if (result.isNaN() || result.isInfinite()) return null

        val formatted = if (abs(result - result.toLong()) < 1e-9 && abs(result) < 1e15) {
            result.toLong().toString()
        } else {
            "%.6f".format(Locale.US, result).trimEnd('0').trimEnd('.')
        }
        return candidate to formatted
    }

    private class MathParser(private val str: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < str.length) str[pos].code else -1
        }

        private fun eat(target: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == target) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < str.length) error("Unexpected char")
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+'.code) -> x + parseTerm()
                    eat('-'.code) -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                x = when {
                    eat('*'.code) -> x * parseFactor()
                    eat('/'.code) -> x / parseFactor()
                    eat('%'.code) -> x % parseFactor()
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()
            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) error("Missing )")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = str.substring(startPos, pos).toDouble()
            } else if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
                while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) nextChar()
                val fn = str.substring(startPos, pos).lowercase(Locale.US)
                x = parseFactor()
                x = when (fn) {
                    "sqrt" -> sqrt(x)
                    "sin" -> sin(Math.toRadians(x))
                    "cos" -> cos(Math.toRadians(x))
                    "tan" -> tan(Math.toRadians(x))
                    "abs" -> abs(x)
                    "log" -> ln(x)
                    else -> error("Unknown function")
                }
            } else {
                error("Unexpected token")
            }
            if (eat('^'.code)) x = x.pow(parseFactor())
            return x
        }
    }
}
