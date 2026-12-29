package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AegisTheme

@Composable
fun FirebaseNoticeBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 10.dp else 14.dp),
        color = AegisTheme.colors.noticeContainer,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 7.dp else 10.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = AegisTheme.colors.onNoticeContainer,
                modifier = Modifier.size(if (compact) 16.dp else 18.dp),
            )
            Text(
                text = stringResource(
                    if (compact) R.string.firebase_notice_short else R.string.firebase_notice_banner
                ),
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
                color = AegisTheme.colors.onNoticeContainer,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Bullet(val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MdBlock
}

private fun parseMarkdownBlocks(markdown: String): List<MdBlock> {
    val lines = markdown.replace("\r\n", "\n").lines()
    val blocks = mutableListOf<MdBlock>()
    var i = 0
    while (i < lines.size) {
        val raw = lines[i].trim()
        when {
            raw.isEmpty() -> i++
            raw.startsWith("|") && raw.endsWith("|") -> {
                val tableLines = mutableListOf<String>()
                while (i < lines.size && lines[i].trim().startsWith("|") && lines[i].trim().endsWith("|")) {
                    tableLines.add(lines[i].trim())
                    i++
                }
                val parsed = tableLines.map { row ->
                    row.trim('|').split("|").map { it.trim() }
                }
                val nonSep = parsed.filter { cells -> cells.any { !it.matches(Regex("^:?-{2,}:?$")) } }
                if (nonSep.isNotEmpty()) {
                    blocks.add(MdBlock.Table(nonSep.first(), nonSep.drop(1)))
                }
            }
            raw.startsWith("#### ") -> {
                blocks.add(MdBlock.Heading(4, raw.removePrefix("#### ").trim()))
                i++
            }
            raw.startsWith("### ") -> {
                blocks.add(MdBlock.Heading(3, raw.removePrefix("### ").trim()))
                i++
            }
            raw.startsWith("## ") -> {
                blocks.add(MdBlock.Heading(2, raw.removePrefix("## ").trim()))
                i++
            }
            raw.startsWith("# ") -> {
                blocks.add(MdBlock.Heading(1, raw.removePrefix("# ").trim()))
                i++
            }
            raw.startsWith("* ") || raw.startsWith("- ") -> {
                blocks.add(MdBlock.Bullet(raw.drop(2).trim()))
                i++
            }
            else -> {
                blocks.add(MdBlock.Paragraph(raw))
                i++
            }
        }
    }
    return blocks
}

private fun buildInlineStyledText(text: String): AnnotatedString = buildAnnotatedString {
    var idx = 0
    while (idx < text.length) {
        when {
            text.startsWith("**", idx) -> {
                val end = text.indexOf("**", idx + 2)
                if (end != -1) {
                    val inner = text.substring(idx + 2, end)
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(inner)
                    pop()
                    idx = end + 2
                } else {
                    append(text[idx])
                    idx++
                }
            }
            text[idx] == '*' -> {
                val end = text.indexOf('*', idx + 1)
                if (end != -1 && end > idx + 1) {
                    val inner = text.substring(idx + 1, end)
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(inner)
                    pop()
                    idx = end + 1
                } else {
                    append(text[idx])
                    idx++
                }
            }
            else -> {
                append(text[idx])
                idx++
            }
        }
    }
}

@Composable
fun StudyMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> {
                    Text(
                        text = buildInlineStyledText(block.text),
                        style = when (block.level) {
                            1, 2 -> MaterialTheme.typography.titleLarge
                            3 -> MaterialTheme.typography.titleMedium
                            else -> MaterialTheme.typography.titleSmall
                        },
                        color = if (block.level <= 3) MaterialTheme.colorScheme.primary else textColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                is MdBlock.Bullet -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = buildInlineStyledText(block.text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                is MdBlock.Paragraph -> {
                    Text(
                        text = buildInlineStyledText(block.text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                    )
                }
                is MdBlock.Table -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(14.dp),
                            ),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                block.headers.forEachIndexed { idx, header ->
                                    Text(
                                        text = header,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(if (idx == 1 || idx == 3) 1.3f else 0.9f),
                                    )
                                }
                            }
                            block.rows.forEachIndexed { rIdx, row ->
                                if (rIdx > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    row.forEachIndexed { idx, cell ->
                                        Text(
                                            text = buildInlineStyledText(cell),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = textColor,
                                            modifier = Modifier.weight(if (idx == 1 || idx == 3) 1.3f else 0.9f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
