package com.cyrillrx.rpg.core.presentation.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.MarkdownTypography

// Top-level val is safe: markdownComponents() returns a stateless object.
private val markdownComponents = markdownComponents(
    table = { model ->
        MarkdownTableCompact(
            content = model.content,
            node = model.node,
            style = model.typography.table,
        )
    },
)

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Markdown(
        content = text,
        modifier = modifier,
        components = markdownComponents,
        typography = sectionHeadingTypography(),
    )
}

@Composable
private fun sectionHeadingTypography(): MarkdownTypography {
    val typography = MaterialTheme.typography
    return markdownTypography(
        h1 = typography.titleLarge,
        h2 = typography.titleMedium,
        h3 = typography.titleSmall,
        h4 = typography.titleSmall,
        h5 = typography.titleSmall,
        h6 = typography.titleSmall,
    )
}
