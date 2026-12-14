package com.cyrillrx.rpg.magicalitem.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.cyrillrx.rpg.app.currentLocale
import com.cyrillrx.rpg.core.presentation.component.CompendiumDetailHeader
import com.cyrillrx.rpg.core.presentation.component.MarkdownText
import com.cyrillrx.rpg.core.presentation.component.dnd.getSubtitle
import com.cyrillrx.rpg.core.presentation.format.getColor
import com.cyrillrx.rpg.core.presentation.theme.AppThemePreview
import com.cyrillrx.rpg.core.presentation.theme.spacingCommon
import com.cyrillrx.rpg.magicalitem.data.SampleMagicalItemRepository
import com.cyrillrx.rpg.magicalitem.domain.MagicalItem
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rpg_companion.app.shared.ui.generated.resources.Res
import rpg_companion.app.shared.ui.generated.resources.item_requires_attunement

@Composable
fun MagicalItemDetail(
    magicalItem: MagicalItem,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
) {
    val translation = magicalItem.resolveTranslation(currentLocale())
    val accent = magicalItem.getColor()

    Column(
        modifier = modifier.padding(spacingCommon),
        verticalArrangement = Arrangement.spacedBy(spacingCommon),
    ) {
        CompendiumDetailHeader(
            title = translation.name,
            subtitle = magicalItem.getSubtitle(translation.subtype),
            accent = accent,
            titleModifier = titleModifier,
            tags = magicalItemTags(magicalItem),
        )
        MarkdownText(text = translation.description, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun magicalItemTags(magicalItem: MagicalItem): List<String> =
    if (magicalItem.attunement) listOf(stringResource(Res.string.item_requires_attunement)) else emptyList()

@Preview
@Composable
private fun PreviewMagicalItemDetailLight() {
    AppThemePreview(darkTheme = false) {
        MagicalItemDetail(SampleMagicalItemRepository.getFirst())
    }
}

@Preview
@Composable
private fun PreviewMagicalItemDetailDark() {
    AppThemePreview(darkTheme = true) {
        MagicalItemDetail(SampleMagicalItemRepository.getFirst())
    }
}
