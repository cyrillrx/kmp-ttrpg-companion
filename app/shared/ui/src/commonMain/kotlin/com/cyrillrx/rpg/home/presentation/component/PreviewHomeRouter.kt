package com.cyrillrx.rpg.home.presentation.component

import com.cyrillrx.rpg.character.domain.Character
import com.cyrillrx.rpg.home.presentation.navigation.HomeRouter

internal object PreviewHomeRouter : HomeRouter {
    override fun openCampaignList() {}
    override fun openCharacterSheetList() {}
    override fun openCharacterDetail(character: Character) {}
    override fun openCreateCharacter() {}
    override fun openPresetGallery() {}
    override fun openSpellCompendium() {}
    override fun openMagicalItemCompendium() {}
    override fun openMonsterCompendium() {}
    override fun openMySpellCollections() {}
    override fun openMyMagicalItemCollections() {}
    override fun openMyMonsterCollections() {}
    override fun openDiceRoller() {}
    override fun openSettings() {}
}
