package com.cyrillrx.rpg.spell.presentation.component

import androidx.compose.runtime.Composable
import com.cyrillrx.rpg.app.currentLocale
import com.cyrillrx.rpg.core.presentation.component.dnd.getFormattedSchoolAndLevel
import com.cyrillrx.rpg.spell.domain.Spell
import com.cyrillrx.rpg.spell.domain.SpellRepository
import com.cyrillrx.rpg.usercollection.domain.UserCollection
import com.cyrillrx.rpg.usercollection.domain.UserCollectionRepository
import com.cyrillrx.rpg.usercollection.presentation.component.AddToCollectionProvider
import com.cyrillrx.rpg.usercollection.presentation.component.AddToCollectionSheetHeader
import com.cyrillrx.rpg.usercollection.presentation.viewmodel.AddToCollectionViewModelFactory
import rpg_companion.app.shared.ui.generated.resources.Res
import rpg_companion.app.shared.ui.generated.resources.error_while_loading_spells

class SpellAddToCollectionProvider(
    spellRepository: SpellRepository,
    userCollectionRepository: UserCollectionRepository,
) : AddToCollectionProvider<Spell> {
    override val collectionType: UserCollection.ItemType = UserCollection.ItemType.SPELL

    override val viewModelFactory = AddToCollectionViewModelFactory(
        collectionType = collectionType,
        userCollectionRepository = userCollectionRepository,
        entityRepository = spellRepository,
        errorMessage = Res.string.error_while_loading_spells,
    )

    @Composable
    override fun Header(entity: Spell) {
        val translation = entity.resolveTranslation(currentLocale())
        AddToCollectionSheetHeader(title = translation.name, subtitle = entity.getFormattedSchoolAndLevel())
    }
}
