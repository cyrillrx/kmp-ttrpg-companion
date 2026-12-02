package com.cyrillrx.rpg.app

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.svg.SvgDecoder
import com.cyrillrx.rpg.campaign.data.SQLDelightCampaignRepository
import com.cyrillrx.rpg.campaign.navigation.handleCampaignRoutes
import com.cyrillrx.rpg.character.data.JsonCharacterFileFormat
import com.cyrillrx.rpg.character.data.JsonCharacterPresetRepository
import com.cyrillrx.rpg.character.data.SQLDelightCharacterRepository
import com.cyrillrx.rpg.character.presentation.navigation.handleCharacterRoutes
import com.cyrillrx.rpg.core.data.ComposeFileReader
import com.cyrillrx.rpg.core.data.cache.SharedDatabaseDriverFactory
import com.cyrillrx.rpg.core.navigation.navigateUp
import com.cyrillrx.rpg.core.presentation.LocalDistanceUnit
import com.cyrillrx.rpg.core.presentation.theme.AppTheme
import com.cyrillrx.rpg.creature.data.JsonMonsterRepository
import com.cyrillrx.rpg.creature.presentation.navigation.MonsterRouterImpl
import com.cyrillrx.rpg.creature.presentation.navigation.handleMonsterRoutes
import com.cyrillrx.rpg.dice.data.SQLDelightRollHistoryRepository
import com.cyrillrx.rpg.dice.presentation.navigation.handleDiceRoutes
import com.cyrillrx.rpg.home.presentation.HomeScreen
import com.cyrillrx.rpg.home.presentation.navigation.HomeRouterImpl
import com.cyrillrx.rpg.home.presentation.viewmodel.HomeViewModel
import com.cyrillrx.rpg.home.presentation.viewmodel.HomeViewModelFactory
import com.cyrillrx.rpg.magicalitem.data.JsonMagicalItemRepository
import com.cyrillrx.rpg.magicalitem.presentation.navigation.MagicalItemRouterImpl
import com.cyrillrx.rpg.magicalitem.presentation.navigation.handleMagicalItemRoutes
import com.cyrillrx.rpg.settings.data.SqlDelightUserPreferencesRepository
import com.cyrillrx.rpg.settings.domain.UserPreferencesRepository
import com.cyrillrx.rpg.settings.presentation.navigation.handleSettingsRoutes
import com.cyrillrx.rpg.spell.data.JsonSpellRepository
import com.cyrillrx.rpg.spell.presentation.navigation.SpellRouterImpl
import com.cyrillrx.rpg.spell.presentation.navigation.handleSpellRoutes
import com.cyrillrx.rpg.usercollection.data.SQLDelightUserCollectionRepository
import com.cyrillrx.rpg.usercollection.presentation.navigation.UserCollectionRouterImpl
import com.cyrillrx.rpg.usercollection.presentation.navigation.handleUserCollectionRoutes
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App(dbDriverFactory: SharedDatabaseDriverFactory) {
    setSingletonImageLoaderFactory { context ->
        ImageLoader
            .Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }

    // TODO(#280): held in the composition, so an Activity recreation builds a second instance while the
    // surviving view models keep reading the first one.
    val prefsRepository: UserPreferencesRepository = remember(dbDriverFactory) {
        SqlDelightUserPreferencesRepository(dbDriverFactory)
    }

    var prefsInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(prefsRepository) {
        prefsRepository.initialize()
        prefsInitialized = true
    }

    val prefs by prefsRepository.preferences.collectAsState()

    if (!prefsInitialized) return

    AppTheme(theme = prefs.theme, palette = prefs.palette) {
        CompositionLocalProvider(LocalDistanceUnit provides prefs.distanceUnit) {
            val backStack = rememberAppBackStack()

            val fileReader = remember { ComposeFileReader() }
            val userCollectionRepository =
                remember(dbDriverFactory) { SQLDelightUserCollectionRepository(dbDriverFactory) }
            val characterRepository = remember(dbDriverFactory) { SQLDelightCharacterRepository(dbDriverFactory) }
            val campaignRepository = remember(dbDriverFactory) { SQLDelightCampaignRepository(dbDriverFactory) }
            val rollHistoryRepository = remember(dbDriverFactory) { SQLDelightRollHistoryRepository(dbDriverFactory) }
            val pcPresetRepository = remember(fileReader) {
                JsonCharacterPresetRepository(fileReader, "files/pc-presets.json")
            }

            val npcPresetRepository = remember(fileReader) {
                JsonCharacterPresetRepository(fileReader, "files/npc-presets.json")
            }

            val spellRepository = remember(fileReader) { JsonSpellRepository(fileReader) }
            val magicalItemRepository = remember(fileReader) { JsonMagicalItemRepository(fileReader) }
            val monsterRepository = remember(fileReader) { JsonMonsterRepository(fileReader) }
            val characterFileFormat = remember { JsonCharacterFileFormat(APP_VERSION) }

            NavDisplay(
                backStack = backStack,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                onBack = backStack::navigateUp,
                transitionSpec = {
                    slideInHorizontally(initialOffsetX = { it }) + fadeIn() togetherWith
                        slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                },
                popTransitionSpec = {
                    slideInHorizontally(initialOffsetX = { -it }) + fadeIn() togetherWith
                        slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
                },
                entryProvider = entryProvider {
                    val homeRouter = HomeRouterImpl(backStack)
                    entry<MainRoute.Home> {
                        val viewModel = viewModel<HomeViewModel>(
                            factory = HomeViewModelFactory(characterRepository),
                        )
                        HomeScreen(viewModel, homeRouter)
                    }

                    handleCampaignRoutes(
                        backStack = backStack,
                        repository = campaignRepository,
                    )
                    handleCharacterRoutes(
                        backStack = backStack,
                        characterRepository = characterRepository,
                        characterFileFormat = characterFileFormat,
                        rollHistoryRepository = rollHistoryRepository,
                        pcPresetRepository = pcPresetRepository,
                        npcPresetRepository = npcPresetRepository,
                        prefsRepository = prefsRepository,
                    )
                    handleSpellRoutes(
                        router = SpellRouterImpl(backStack),
                        spellRepository = spellRepository,
                        userCollectionRepository = userCollectionRepository,
                        prefsRepository = prefsRepository,
                    )
                    handleMagicalItemRoutes(
                        router = MagicalItemRouterImpl(backStack),
                        repository = magicalItemRepository,
                        userCollectionRepository = userCollectionRepository,
                        prefsRepository = prefsRepository,
                    )
                    handleMonsterRoutes(
                        router = MonsterRouterImpl(backStack),
                        repository = monsterRepository,
                        userCollectionRepository = userCollectionRepository,
                        prefsRepository = prefsRepository,
                    )
                    handleUserCollectionRoutes(
                        router = UserCollectionRouterImpl(backStack),
                        userCollectionRepository = userCollectionRepository,
                        prefsRepository = prefsRepository,
                    )
                    handleDiceRoutes(backStack, rollHistoryRepository)
                    handleSettingsRoutes(backStack, prefsRepository)
                },
            )
        } // CompositionLocalProvider
    }
}
