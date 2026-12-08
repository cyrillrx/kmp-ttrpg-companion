package com.cyrillrx.rpg.core.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.cyrillrx.rpg.core.presentation.theme.AppThemePreview
import com.cyrillrx.rpg.core.presentation.theme.spacingCommon
import com.cyrillrx.rpg.core.presentation.theme.spacingSmall
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun CompendiumDetailHeader(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    tags: List<String> = emptyList(),
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacingSmall),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = titleModifier,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            color = accent,
        )
        HorizontalDivider(
            color = accent,
            modifier = Modifier.padding(horizontal = spacingCommon, vertical = spacingSmall),
        )
        if (tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacingSmall, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(spacingSmall),
            ) {
                tags.forEach { TintedTag(it, accent) }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewCompendiumDetailHeaderLight() {
    AppThemePreview(darkTheme = false) {
        CompendiumDetailHeader(
            title = "Mithral Armor",
            subtitle = "Armor (medium or heavy, but not hide) · Uncommon",
            accent = MaterialTheme.colorScheme.primary,
            tags = listOf("Requires attunement"),
        )
    }
}

@Preview
@Composable
private fun PreviewCompendiumDetailHeaderDark() {
    AppThemePreview(darkTheme = true) {
        CompendiumDetailHeader(
            title = "Mithral Armor",
            subtitle = "Armor (medium or heavy, but not hide) · Uncommon",
            accent = MaterialTheme.colorScheme.primary,
            tags = listOf("Requires attunement"),
        )
    }
}
