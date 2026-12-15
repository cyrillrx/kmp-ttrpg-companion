package com.cyrillrx.rpg.creature.presentation.component

import androidx.compose.runtime.Composable
import com.cyrillrx.rpg.app.currentLocale
import com.cyrillrx.rpg.core.presentation.component.dnd.getSubtitle
import com.cyrillrx.rpg.creature.domain.Monster
import com.cyrillrx.rpg.creature.domain.MonsterRepository
import com.cyrillrx.rpg.usercollection.domain.UserCollection
import com.cyrillrx.rpg.usercollection.domain.UserCollectionRepository
import com.cyrillrx.rpg.usercollection.presentation.component.AddToCollectionProvider
import com.cyrillrx.rpg.usercollection.presentation.component.AddToCollectionSheetHeader
import com.cyrillrx.rpg.usercollection.presentation.viewmodel.AddToCollectionViewModelFactory
import rpg_companion.app.shared.ui.generated.resources.Res
import rpg_companion.app.shared.ui.generated.resources.error_while_loading_monsters

class MonsterAddToCollectionProvider(
    repository: MonsterRepository,
    userCollectionRepository: UserCollectionRepository,
) : AddToCollectionProvider<Monster> {
    override val collectionType: UserCollection.ItemType = UserCollection.ItemType.MONSTER

    override val viewModelFactory = AddToCollectionViewModelFactory(
        collectionType = collectionType,
        userCollectionRepository = userCollectionRepository,
        entityRepository = repository,
        errorMessage = Res.string.error_while_loading_monsters,
    )

    @Composable
    override fun Header(entity: Monster) {
        val translation = entity.resolveTranslation(currentLocale())
        AddToCollectionSheetHeader(title = translation.name, subtitle = entity.getSubtitle(translation.subtype))
    }
}
