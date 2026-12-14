package com.cyrillrx.rpg.creature.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.cyrillrx.rpg.app.currentLocale
import com.cyrillrx.rpg.core.presentation.component.AppCard
import com.cyrillrx.rpg.core.presentation.component.IconLabel
import com.cyrillrx.rpg.core.presentation.component.TintedSubtitle
import com.cyrillrx.rpg.core.presentation.component.dnd.toFormattedString
import com.cyrillrx.rpg.core.presentation.format.SUBTITLE_SEPARATOR
import com.cyrillrx.rpg.core.presentation.format.formatCRValue
import com.cyrillrx.rpg.core.presentation.format.getColor
import com.cyrillrx.rpg.core.presentation.format.getIcon
import com.cyrillrx.rpg.core.presentation.format.joinNonNull
import com.cyrillrx.rpg.core.presentation.format.subtypeSuffix
import com.cyrillrx.rpg.core.presentation.theme.AppThemePreview
import com.cyrillrx.rpg.core.presentation.theme.spacingCommon
import com.cyrillrx.rpg.core.presentation.theme.spacingMedium
import com.cyrillrx.rpg.core.presentation.theme.spacingSmall
import com.cyrillrx.rpg.creature.data.SampleMonsterRepository
import com.cyrillrx.rpg.creature.domain.Monster
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rpg_companion.app.shared.ui.generated.resources.Res
import rpg_companion.app.shared.ui.generated.resources.value_armor_class
import rpg_companion.app.shared.ui.generated.resources.value_challenge_rating
import rpg_companion.app.shared.ui.generated.resources.value_hit_points

@Composable
fun MonsterListItem(
    monster: Monster,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val translation = monster.resolveTranslation(currentLocale())
    val monsterType = monster.getDisplayType()
    val accent = monsterType.getColor()

    AppCard(onClick = onClick, modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(spacingCommon),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacingSmall),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = translation.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                TintedSubtitle(
                    icon = monsterType.getIcon(),
                    type = monster.types.toFormattedString(),
                    color = accent,
                    subtitle = getSubtitle(monster, translation),
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacingCommon),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconLabel(
                        icon = Icons.Outlined.Shield,
                        text = stringResource(Res.string.value_armor_class, monster.armorClass),
                    )
                    IconLabel(
                        icon = Icons.Outlined.Favorite,
                        text = stringResource(Res.string.value_hit_points, monster.maxHitPoints),
                    )
                }
            }

            Spacer(modifier = Modifier.width(spacingMedium))

            Text(
                text = stringResource(Res.string.value_challenge_rating, formatCRValue(monster.challengeRating)),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun getSubtitle(monster: Monster, translation: Monster.Translation): String? {
    val subtype = subtypeSuffix(translation.subtype)
    val size = SUBTITLE_SEPARATOR + monster.size.toFormattedString()
    val alignment = SUBTITLE_SEPARATOR + monster.alignment.toFormattedString()

    return joinNonNull(subtype, size, alignment)
}

@Preview
@Composable
private fun PreviewMonsterListItemLight() {
    AppThemePreview(darkTheme = false) {
        Column(verticalArrangement = Arrangement.spacedBy(spacingSmall)) {
            SampleMonsterRepository.getAll().forEach {
                MonsterListItem(monster = it, onClick = {})
            }
        }
    }
}

@Preview
@Composable
private fun PreviewMonsterListItemDark() {
    AppThemePreview(darkTheme = true) {
        Column(verticalArrangement = Arrangement.spacedBy(spacingSmall)) {
            SampleMonsterRepository.getAll().forEach {
                MonsterListItem(monster = it, onClick = {})
            }
        }
    }
}
