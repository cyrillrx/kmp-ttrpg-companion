package com.cyrillrx.rpg.magicalitem.presentation.component

import androidx.compose.runtime.Composable
import com.cyrillrx.rpg.app.currentLocale
import com.cyrillrx.rpg.core.presentation.component.dnd.getSubtitle
import com.cyrillrx.rpg.magicalitem.domain.MagicalItem
import com.cyrillrx.rpg.magicalitem.domain.MagicalItemRepository
import com.cyrillrx.rpg.usercollection.domain.UserCollection
import com.cyrillrx.rpg.usercollection.domain.UserCollectionRepository
import com.cyrillrx.rpg.usercollection.presentation.component.AddToCollectionProvider
import com.cyrillrx.rpg.usercollection.presentation.component.AddToCollectionSheetHeader
import com.cyrillrx.rpg.usercollection.presentation.viewmodel.AddToCollectionViewModelFactory
import rpg_companion.app.shared.ui.generated.resources.Res
import rpg_companion.app.shared.ui.generated.resources.error_while_loading_magical_items

class MagicalItemAddToCollectionProvider(
    repository: MagicalItemRepository,
    userCollectionRepository: UserCollectionRepository,
) : AddToCollectionProvider<MagicalItem> {
    override val collectionType: UserCollection.ItemType = UserCollection.ItemType.MAGICAL_ITEM

    override val viewModelFactory = AddToCollectionViewModelFactory(
        collectionType = collectionType,
        userCollectionRepository = userCollectionRepository,
        entityRepository = repository,
        errorMessage = Res.string.error_while_loading_magical_items,
    )

    @Composable
    override fun Header(entity: MagicalItem) {
        val translation = entity.resolveTranslation(currentLocale())
        AddToCollectionSheetHeader(title = translation.name, subtitle = entity.getSubtitle(translation.subtype))
    }
}
