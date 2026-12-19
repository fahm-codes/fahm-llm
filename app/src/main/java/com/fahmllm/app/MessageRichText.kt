package com.fahmllm.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private sealed class MdBlock {
    data class TextBlock(val text: String) : MdBlock()
    data class CodeBlock(val lang: String, val code: String) : MdBlock()
}

private fun splitThinkBlock(raw: String): Pair<String?, String> {
    val start = raw.indexOf("<think>")
    if (start < 0) return null to raw
    val end = raw.indexOf("</think>", start + 7)
    return if (end >= 0) {
        val thought = raw.substring(start + 7, end).trim()
        val after = (raw.substring(0, start) + raw.substring(end + 8)).trim()
        thought to after
    } else {
        // Still streaming inside <think>
        val thought = raw.substring(start + 7).trim()
        val before = raw.substring(0, start).trim()
        thought to before
    }
}

private fun parseMarkdownBlocks(text: String): List<MdBlock> {
    val out = mutableListOf<MdBlock>()
    val regex = Regex("```([a-zA-Z0-9_+-]*)\\n?([\\s\\S]*?)```")
    var cursor = 0
    for (m in regex.findAll(text)) {
        if (m.range.first > cursor) {
            val chunk = text.substring(cursor, m.range.first).trim('\n')
            if (chunk.isNotBlank()) out.add(MdBlock.TextBlock(chunk))
        }
        out.add(MdBlock.CodeBlock(m.groupValues[1].ifBlank { "code" }, m.groupValues[2].trimEnd()))
        cursor = m.range.last + 1
    }
    if (cursor < text.length) {
        val tail = text.substring(cursor).trim('\n')
        if (tail.isNotBlank()) out.add(MdBlock.TextBlock(tail))
    }
    return if (out.isEmpty() && text.isNotBlank()) listOf(MdBlock.TextBlock(text)) else out
}

private fun formatInlineMarkdown(text: String, codeBgHex: androidx.compose.ui.graphics.Color): AnnotatedString {
    val normalized = text
        .replace(Regex("(?m)^#{1,3}\\s+(.+)$")) { it.groupValues[1] }
        .replace(Regex("(?m)^[-*]\\s+"), "• ")

    return buildAnnotatedString {
        var i = 0
        while (i < normalized.length) {
            if (i + 1 < normalized.length && normalized[i] == '*' && normalized[i + 1] == '*') {
                val close = normalized.indexOf("**", i + 2)
                if (close > i + 2) {
                    val start = length
                    append(normalized.substring(i + 2, close))
                    addStyle(SpanStyle(fontWeight = FontWeight.SemiBold), start, length)
                    i = close + 2
                    continue
                }
            }
            if (normalized[i] == '`') {
                val close = normalized.indexOf('`', i + 1)
                if (close > i + 1) {
                    val start = length
                    append(normalized.substring(i + 1, close))
                    addStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = codeBgHex,
                            fontSize = 13.sp
                        ),
                        start,
                        length
                    )
                    i = close + 1
                    continue
                }
            }
            append(normalized[i])
            i++
        }
    }
}

@Composable
fun AssistantRichText(
    rawContent: String,
    isStreaming: Boolean,
    onCopyCode: (String) -> Unit
) {
    val (thought, answer) = remember(rawContent) { splitThinkBlock(rawContent) }
    var thoughtExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!thought.isNullOrBlank()) {
            val isThinkingNow = isStreaming && !rawContent.contains("</think>")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { thoughtExpanded = !thoughtExpanded }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (thoughtExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = if (isThinkingNow) "Thinking…" else "Thought process",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AnimatedVisibility(visible = thoughtExpanded || isThinkingNow) {
                    Text(
                        text = thought,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                    )
                }
            }
        }

        val display = when {
            answer.isEmpty() && isStreaming && thought.isNullOrBlank() -> "Thinking…"
            isStreaming && answer.isNotEmpty() -> "$answer ▍"
            else -> answer
        }

        if (display.isNotEmpty()) {
            val blocks = remember(display) { parseMarkdownBlocks(display) }
            val inlineCodeBg = MaterialTheme.colorScheme.surfaceVariant
            blocks.forEach { block ->
                when (block) {
                    is MdBlock.TextBlock -> {
                        SelectionContainer {
                            Text(
                                text = formatInlineMarkdown(block.text, inlineCodeBg),
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    is MdBlock.CodeBlock -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = block.lang,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                IconButton(onClick = { onCopyCode(block.code) }, modifier = Modifier.size(28.dp)) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Copy code",
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            SelectionContainer {
                                Text(
                                    text = block.code,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
