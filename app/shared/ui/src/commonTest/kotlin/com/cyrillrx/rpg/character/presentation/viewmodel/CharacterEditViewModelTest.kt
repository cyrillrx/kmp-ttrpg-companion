package com.cyrillrx.rpg.character.presentation.viewmodel

import androidx.lifecycle.ViewModelStore
import com.cyrillrx.core.domain.ExportFile
import com.cyrillrx.rpg.app.currentLocale
import com.cyrillrx.rpg.character.data.JsonCharacterFileFormat
import com.cyrillrx.rpg.character.data.RamCharacterRepository
import com.cyrillrx.rpg.character.data.SampleCharacterRepository
import com.cyrillrx.rpg.character.data.characterExportFileName
import com.cyrillrx.rpg.character.domain.Background
import com.cyrillrx.rpg.character.domain.Character
import com.cyrillrx.rpg.character.domain.CharacterRepository
import com.cyrillrx.rpg.character.domain.D20Check
import com.cyrillrx.rpg.character.domain.HitPointAdjustment
import com.cyrillrx.rpg.character.domain.Language
import com.cyrillrx.rpg.character.domain.Race
import com.cyrillrx.rpg.character.domain.hitPoints
import com.cyrillrx.rpg.character.presentation.CharacterEditState
import com.cyrillrx.rpg.character.presentation.CharacterEditState.Loaded.EditingField
import com.cyrillrx.rpg.character.presentation.CoercedValue
import com.cyrillrx.rpg.character.presentation.HitPointsEditorState
import com.cyrillrx.rpg.character.presentation.SheetRoll
import com.cyrillrx.rpg.core.presentation.viewmodel.hold
import com.cyrillrx.rpg.creature.domain.Ability
import com.cyrillrx.rpg.creature.domain.AbilityScore
import com.cyrillrx.rpg.creature.domain.Creature
import com.cyrillrx.rpg.creature.domain.Proficiency
import com.cyrillrx.rpg.creature.domain.Skills
import com.cyrillrx.rpg.dice.FixedRandom
import com.cyrillrx.rpg.dice.data.RamRollHistoryRepository
import com.cyrillrx.rpg.dice.domain.Die
import com.cyrillrx.rpg.dice.domain.DoubleRoll
import com.cyrillrx.rpg.dice.domain.KeepRule
import com.cyrillrx.rpg.dice.domain.RollContext
import com.cyrillrx.rpg.dice.domain.RollHistoryRepository
import com.cyrillrx.rpg.dice.domain.RollPool
import com.cyrillrx.rpg.dice.domain.SimpleRoll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterEditViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fighter = SampleCharacterRepository.humanFighter()
    private val strengthSave = D20Check.SavingThrow(Ability.STRENGTH)
    private val wounded = fighter.copy(maxHitPoints = 24, currentHitPoints = 22, temporaryHitPoints = 5)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun repoWithFighter(): RamCharacterRepository = repoWith(fighter)

    private suspend fun repoWith(character: Character): RamCharacterRepository {
        val repo = RamCharacterRepository()
        repo.save(character)
        return repo
    }

    private fun buildViewModel(
        characterId: String = fighter.id,
        repo: CharacterRepository,
        adjustmentCount: Int = 0,
        history: RollHistoryRepository = RamRollHistoryRepository(),
        random: Random = Random.Default,
    ) = CharacterEditViewModel(
        characterId = characterId,
        characterRepository = repo,
        historyRepository = history,
        fileFormat = JsonCharacterFileFormat,
        appVersion = APP_VERSION,
        clock = fixedClock,
        timeZone = TimeZone.UTC,
        random = random,
        adjustmentCount = adjustmentCount,
    )

    private fun loadedCharacter(viewModel: CharacterEditViewModel): Character =
        assertIs<CharacterEditState.Loaded>(viewModel.state.value).character

    private class SaveCountingRepository(private val delegate: CharacterRepository) : CharacterRepository by delegate {
        var saveCount = 0
            private set

        override suspend fun save(character: Character) {
            saveCount++
            delegate.save(character)
        }
    }

    // ─── Rolling from the sheet ────────────────────────────────────────────────

    @Test
    fun `rolling a check shows a d20 with the check modifier`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter(), random = FixedRandom(12))
        advanceUntilIdle()

        viewModel.rollCheck(strengthSave)

        val sheetRoll = assertIs<CharacterEditState.Loaded>(viewModel.state.value).sheetRoll
        val expectedPool = RollPool(listOf(SimpleRoll(Die.D20, value = 12)), modifier = 5)
        assertEquals(SheetRoll(strengthSave, expectedPool, rollCount = 1), sheetRoll)
    }

    @Test
    fun `a check rolled from the sheet is recorded with the character and the check`() = runTest(testDispatcher) {
        val history = RamRollHistoryRepository()
        val viewModel = buildViewModel(repo = repoWithFighter(), history = history, random = FixedRandom(12))
        advanceUntilIdle()

        viewModel.rollCheck(D20Check.Initiative)
        advanceUntilIdle()

        val recorded = history.rolls.value.single()
        assertEquals(RollContext(fighter.id, fighter.name.value, D20Check.Initiative), recorded.context)
        assertEquals(RollPool(listOf(SimpleRoll(Die.D20, value = 12)), modifier = 1), recorded.pool)
    }

    @Test
    fun `rolling with advantage keeps the higher of two d20 for the same check`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter(), random = FixedRandom(3, 8, 15))
        advanceUntilIdle()
        viewModel.rollCheck(strengthSave)

        viewModel.rollCheckWithAdvantage()

        val sheetRoll = assertIs<CharacterEditState.Loaded>(viewModel.state.value).sheetRoll
        val advantage = DoubleRoll(SimpleRoll(Die.D20, value = 15), SimpleRoll(Die.D20, value = 8), KeepRule.HIGHER)
        assertEquals(SheetRoll(strengthSave, RollPool(listOf(advantage), modifier = 5), rollCount = 2), sheetRoll)
    }

    @Test
    fun `rolling with disadvantage keeps the lower of two d20 for the same check`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter(), random = FixedRandom(3, 8, 15))
        advanceUntilIdle()
        viewModel.rollCheck(strengthSave)

        viewModel.rollCheckWithDisadvantage()

        val sheetRoll = assertIs<CharacterEditState.Loaded>(viewModel.state.value).sheetRoll
        val disadvantage = DoubleRoll(SimpleRoll(Die.D20, value = 8), SimpleRoll(Die.D20, value = 15), KeepRule.LOWER)
        assertEquals(RollPool(listOf(disadvantage), modifier = 5), sheetRoll?.lastRoll)
    }

    @Test
    fun `rerolling the same result still counts as a new roll`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter(), random = FixedRandom(12, 12))
        advanceUntilIdle()
        viewModel.rollCheck(strengthSave)

        viewModel.rerollCheck()

        val sheetRoll = assertIs<CharacterEditState.Loaded>(viewModel.state.value).sheetRoll
        assertEquals(expected = 2, actual = sheetRoll?.rollCount)
    }

    @Test
    fun `every roll again is recorded with the same check`() = runTest(testDispatcher) {
        val history = RamRollHistoryRepository()
        val viewModel =
            buildViewModel(repo = repoWithFighter(), history = history, random = FixedRandom(1, 2, 3, 4, 5, 6))
        advanceUntilIdle()
        viewModel.rollCheck(strengthSave)

        viewModel.rerollCheck()
        viewModel.rollCheckWithAdvantage()
        viewModel.rollCheckWithDisadvantage()
        advanceUntilIdle()

        val expectedContext = RollContext(fighter.id, fighter.name.value, strengthSave)
        assertEquals(List(4) { expectedContext }, history.rolls.value.map { it.context })
    }

    @Test
    fun `a roll made as the sheet closes is still recorded`() = runTest(testDispatcher) {
        val history = RamRollHistoryRepository()
        val repo = repoWithFighter()
        val store = ViewModelStore()
        val viewModel = store.hold(CharacterEditViewModel::class) {
            buildViewModel(repo = repo, history = history, random = FixedRandom(12))
        }

        advanceUntilIdle()

        viewModel.rollCheck(strengthSave)
        store.clear()
        advanceUntilIdle()

        assertEquals(
            listOf(RollContext(fighter.id, fighter.name.value, strengthSave)),
            history.rolls.value.map { it.context },
        )
    }

    @Test
    fun `dismissing the roll closes it`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter(), random = FixedRandom(12))
        advanceUntilIdle()
        viewModel.rollCheck(strengthSave)

        viewModel.dismissRoll()

        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).sheetRoll)
    }

    @Test
    fun `rolling again without an open roll does nothing`() = runTest(testDispatcher) {
        val history = RamRollHistoryRepository()
        val viewModel = buildViewModel(repo = repoWithFighter(), history = history)
        advanceUntilIdle()

        viewModel.rerollCheck()
        viewModel.rollCheckWithAdvantage()
        viewModel.rollCheckWithDisadvantage()
        advanceUntilIdle()

        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).sheetRoll)
        assertEquals(emptyList(), history.rolls.value)
    }

    // ─── Init ──────────────────────────────────────────────────────────────────

    @Test
    fun `state is Loading before repository load completes`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        assertIs<CharacterEditState.Loading>(viewModel.state.value)
    }

    @Test
    fun `state is Loaded after load`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(fighter.name, loaded.character.name)
    }

    @Test
    fun `state is NotFound when character is not found`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(characterId = "unknown-id", repo = repoWithFighter())
        advanceUntilIdle()
        val notFound = assertIs<CharacterEditState.NotFound>(viewModel.state.value)
        assertEquals("unknown-id", notFound.characterId)
    }

    // ─── Editing field ─────────────────────────────────────────────────────────

    @Test
    fun `editField sets editingField`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.editField(EditingField.Race)
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(EditingField.Race, loaded.editingField)
    }

    @Test
    fun `cancelEditing clears editingField`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.editField(EditingField.Race)
        viewModel.cancelEditing()
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertNull(loaded.editingField)
    }

    // ─── saveName ──────────────────────────────────────────────────────────────

    @Test
    fun `saveName with blank input does not update name`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveName("   ")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(fighter.name, loaded.character.name)
    }

    @Test
    fun `saveName keeps an open dialog open`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.editField(EditingField.Race)

        viewModel.saveName("   ")
        viewModel.saveName("Aria")

        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(EditingField.Race, loaded.editingField)
    }

    @Test
    fun `saveName trims whitespace`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveName("  Aria  ")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals("Aria", loaded.character.name.value)
    }

    @Test
    fun `saveName with an unchanged name does not persist`() = runTest(testDispatcher) {
        val repo = SaveCountingRepository(repoWithFighter())
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()

        viewModel.saveName(" ${fighter.name.value} ")
        advanceUntilIdle()

        assertEquals(expected = 0, actual = repo.saveCount)
    }

    // ─── saveBackground ────────────────────────────────────────────────────────

    @Test
    fun `saveBackground sets background value`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveBackground(Background.SOLDIER)
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(Background.SOLDIER, loaded.character.background)
    }

    @Test
    fun `saveBackground with null clears background`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveBackground(null)
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertNull(loaded.character.background)
    }

    // ─── Numeric field coercion ─────────────────────────────────────────────────

    @Test
    fun `saveClasses persists the classes and the primary class`() = runTest(testDispatcher) {
        val repo = repoWithFighter()
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()

        val classes = mapOf(Character.Class.FIGHTER to 3, Character.Class.WIZARD to 2)
        viewModel.saveClasses(classes, Character.Class.FIGHTER)
        advanceUntilIdle()

        val saved = repo.get(fighter.id)
        assertEquals(classes, saved?.classes)
        assertEquals(Character.Class.FIGHTER, saved?.primaryClass)
    }

    @Test
    fun `saveClasses closes the editor`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.editField(EditingField.Classes)

        viewModel.saveClasses(mapOf(Character.Class.WIZARD to 5), Character.Class.WIZARD)
        advanceUntilIdle()

        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).editingField)
    }

    @Test
    fun `saveClasses with unchanged value closes dialog without persisting`() = runTest(testDispatcher) {
        val repo = SaveCountingRepository(repoWithFighter())
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.editField(EditingField.Classes)

        viewModel.saveClasses(fighter.classes, fighter.primaryClass)
        advanceUntilIdle()

        assertEquals(0, repo.saveCount)
        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).editingField)
    }

    @Test
    fun `saveArmorClass with unchanged value closes dialog without persisting`() = runTest(testDispatcher) {
        val repo = SaveCountingRepository(repoWithFighter())
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.editField(EditingField.ArmorClass)
        viewModel.saveArmorClass(fighter.armorClass)
        advanceUntilIdle()
        assertEquals(0, repo.saveCount)
        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).editingField)
    }

    @Test
    fun `saveStrength coerces to range 1-30`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveStrength(AbilityScore(0))
        assertEquals(1, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.strength.value)
        viewModel.saveStrength(AbilityScore(31))
        assertEquals(30, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.strength.value)
    }

    @Test
    fun `saveStrength persists saving throw proficiency`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveStrength(AbilityScore(16, Proficiency.PROFICIENT))
        val strength = assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.strength
        assertEquals(16, strength.value)
        assertEquals(Proficiency.PROFICIENT, strength.savingThrowProficiency)
    }

    @Test
    fun `saveStrength with unchanged ability closes dialog without persisting`() = runTest(testDispatcher) {
        val repo = SaveCountingRepository(repoWithFighter())
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.editField(EditingField.Strength)
        viewModel.saveStrength(fighter.abilities.strength)
        advanceUntilIdle()
        assertEquals(0, repo.saveCount)
        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).editingField)
    }

    @Test
    fun `saveDexterity coerces to range 1-30`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveDexterity(AbilityScore(0))
        assertEquals(1, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.dexterity.value)
        viewModel.saveDexterity(AbilityScore(31))
        assertEquals(30, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.dexterity.value)
    }

    @Test
    fun `saveConstitution coerces to range 1-30`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveConstitution(AbilityScore(0))
        assertEquals(
            expected = 1,
            actual = assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.constitution.value,
        )
        viewModel.saveConstitution(AbilityScore(31))
        assertEquals(
            expected = 30,
            actual = assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.constitution.value,
        )
    }

    @Test
    fun `saveIntelligence coerces to range 1-30`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveIntelligence(AbilityScore(0))
        assertEquals(
            expected = 1,
            actual = assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.intelligence.value,
        )
        viewModel.saveIntelligence(AbilityScore(31))
        assertEquals(
            expected = 30,
            actual = assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.intelligence.value,
        )
    }

    @Test
    fun `saveWisdom coerces to range 1-30`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveWisdom(AbilityScore(0))
        assertEquals(1, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.wisdom.value)
        viewModel.saveWisdom(AbilityScore(31))
        assertEquals(30, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.wisdom.value)
    }

    @Test
    fun `saveCharisma coerces to range 1-30`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveCharisma(AbilityScore(0))
        assertEquals(1, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.charisma.value)
        viewModel.saveCharisma(AbilityScore(31))
        assertEquals(30, assertIs<CharacterEditState.Loaded>(viewModel.state.value).character.abilities.charisma.value)
    }

    @Test
    fun `saveArmorClass coerces to minimum 1`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveArmorClass(-1)
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(1, loaded.character.armorClass)
    }

    // ─── Hit points ───────────────────────────────────────────────────────────

    @Test
    fun `saveHitPoints applies damage to the temporary pool first`() = runTest(testDispatcher) {
        val repo = repoWith(wounded)
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()

        viewModel.saveHitPoints(HitPointAdjustment.DAMAGE, 8)
        advanceUntilIdle()

        val saved = repo.get(wounded.id)
        assertEquals(19, saved?.currentHitPoints)
        assertEquals(0, saved?.temporaryHitPoints)
    }

    @Test
    fun `saveHitPoints floors the current hit points at zero`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWith(wounded))
        advanceUntilIdle()

        viewModel.saveHitPoints(HitPointAdjustment.DAMAGE, 100)
        advanceUntilIdle()

        assertEquals(0, loadedCharacter(viewModel).currentHitPoints)
    }

    @Test
    fun `saveHitPoints caps healing at the maximum hit points`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWith(wounded))
        advanceUntilIdle()

        viewModel.saveHitPoints(HitPointAdjustment.HEALING, 20)
        advanceUntilIdle()

        assertEquals(24, loadedCharacter(viewModel).currentHitPoints)
    }

    @Test
    fun `saveHitPoints replaces the temporary hit points`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWith(wounded))
        advanceUntilIdle()

        viewModel.saveHitPoints(HitPointAdjustment.TEMPORARY, 3)
        advanceUntilIdle()

        assertEquals(3, loadedCharacter(viewModel).temporaryHitPoints)
    }

    @Test
    fun `saveHitPoints closes the editor`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWith(wounded))
        advanceUntilIdle()
        viewModel.editField(EditingField.Health(HitPointAdjustment.DAMAGE))

        viewModel.saveHitPoints(HitPointAdjustment.DAMAGE, 5)
        advanceUntilIdle()

        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).editingField)
    }

    @Test
    fun `saveHitPoints with a zero amount closes the editor without persisting`() = runTest(testDispatcher) {
        val repo = SaveCountingRepository(repoWith(wounded))
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.editField(EditingField.Health(HitPointAdjustment.DAMAGE))

        viewModel.saveHitPoints(HitPointAdjustment.DAMAGE, 0)
        advanceUntilIdle()

        assertEquals(0, repo.saveCount)
        assertNull(assertIs<CharacterEditState.Loaded>(viewModel.state.value).editingField)
    }

    /** Guards the promise that what the dialog previews is exactly what the view model writes. */
    @Test
    fun `saveHitPoints persists the value previewed by the editor state`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWith(wounded))
        advanceUntilIdle()
        val editor = HitPointsEditorState(wounded.hitPoints, HitPointAdjustment.DAMAGE, input = "35")

        viewModel.saveHitPoints(editor.adjustment, editor.amount)
        advanceUntilIdle()

        assertEquals(editor.preview, loadedCharacter(viewModel).hitPoints)
    }

    @Test
    fun `saveHitPoints coerces the maximum to 999`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()

        viewModel.saveHitPoints(HitPointAdjustment.MAXIMUM, 1_000)

        assertEquals(999, loadedCharacter(viewModel).maxHitPoints)
    }

    @Test
    fun `saveHitPoints caps the current hit points when the maximum drops`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWith(wounded))
        advanceUntilIdle()

        viewModel.saveHitPoints(HitPointAdjustment.MAXIMUM, 10)
        advanceUntilIdle()

        val character = loadedCharacter(viewModel)
        assertEquals(10, character.maxHitPoints)
        assertEquals(10, character.currentHitPoints)
    }

    @Test
    fun `saveHitPoints does not heal when the maximum rises`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWith(wounded))
        advanceUntilIdle()

        viewModel.saveHitPoints(HitPointAdjustment.MAXIMUM, 40)
        advanceUntilIdle()

        assertEquals(22, loadedCharacter(viewModel).currentHitPoints)
    }

    // ─── coercedValueEvent ────────────────────────────────────────────────────

    @Test
    fun `coercedValueEvent emits Numeric when an ability is out of range`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        val events = mutableListOf<CoercedValue>()
        val job = launch { viewModel.coercedValueEvent.collect { events.add(it) } }
        advanceUntilIdle()
        viewModel.saveStrength(AbilityScore(35)) // max is 30, coerced to 30
        advanceUntilIdle()
        assertEquals(listOf<CoercedValue>(CoercedValue.Numeric(35, 30)), events)
        job.cancel()
    }

    @Test
    fun `coercedValueEvent does not emit when input is already valid`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        val events = mutableListOf<CoercedValue>()
        val job = launch { viewModel.coercedValueEvent.collect { events.add(it) } }
        advanceUntilIdle()
        viewModel.saveStrength(AbilityScore(15)) // valid, no coercion
        advanceUntilIdle()
        assertTrue(events.isEmpty())
        job.cancel()
    }

    @Test
    fun `coercedValueEvent emits Distance when walk speed is invalid`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        val events = mutableListOf<CoercedValue>()
        val job = launch { viewModel.coercedValueEvent.collect { events.add(it) } }
        advanceUntilIdle()
        viewModel.saveWalkSpeed(27) // not a multiple of 5, coerced to 25
        advanceUntilIdle()
        assertEquals(listOf<CoercedValue>(CoercedValue.Distance(27, 25)), events)
        job.cancel()
    }

    // ─── saveRace ─────────────────────────────────────────────────────────────

    @Test
    fun `saveRace resets walk speed to race default`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveRace(Race.DWARF)
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(25, loaded.character.speeds.walk)
    }

    // ─── saveSkills ───────────────────────────────────────────────────────────

    @Test
    fun `saveSkills updates skills on character state`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        val newSkills = Skills(acrobatics = Proficiency.PROFICIENT, perception = Proficiency.EXPERT)
        viewModel.saveSkills(newSkills)
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals(Proficiency.PROFICIENT, loaded.character.skills.acrobatics)
        assertEquals(Proficiency.EXPERT, loaded.character.skills.perception)
    }

    // ─── Persistence ───────────────────────────────────────────────────────────

    @Test
    fun `saveName persists to repository`() = runTest(testDispatcher) {
        val repo = repoWithFighter()
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveName("Thorin")
        advanceUntilIdle()
        assertEquals("Thorin", repo.get(fighter.id)?.name?.value)
    }

    @Test
    fun `saveRace persists to repository`() = runTest(testDispatcher) {
        val repo = repoWithFighter()
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveRace(Race.ELF)
        advanceUntilIdle()
        assertEquals(Race.ELF, repo.get(fighter.id)?.race)
    }

    @Test
    fun `saveAlignment persists to repository`() = runTest(testDispatcher) {
        val repo = repoWithFighter()
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveAlignment(Creature.Alignment.CHAOTIC_EVIL)
        advanceUntilIdle()
        assertEquals(Creature.Alignment.CHAOTIC_EVIL, repo.get(fighter.id)?.alignment)
    }

    @Test
    fun `saveLanguages persists to repository`() = runTest(testDispatcher) {
        val repo = repoWithFighter()
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveLanguages(listOf(Language.ELVISH, Language.DRACONIC))
        advanceUntilIdle()
        assertEquals(listOf(Language.ELVISH, Language.DRACONIC), repo.get(fighter.id)?.languages)
    }

    @Test
    fun `saveSkills persists to repository`() = runTest(testDispatcher) {
        val repo = repoWithFighter()
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        val newSkills = Skills(acrobatics = Proficiency.PROFICIENT, perception = Proficiency.EXPERT)
        viewModel.saveSkills(newSkills)
        advanceUntilIdle()
        val saved = repo.get(fighter.id)
        assertEquals(Proficiency.PROFICIENT, saved?.skills?.acrobatics)
        assertEquals(Proficiency.EXPERT, saved?.skills?.perception)
    }

    // ─── saveShortDescription ─────────────────────────────────────────────────

    private val otherLocale get() = if (currentLocale() == "fr") "en" else "fr"

    @Test
    fun `saveShortDescription saves description to current locale`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveShortDescription("Hero of the realm")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals("Hero of the realm", loaded.character.resolveTranslation(currentLocale())?.shortDescription)
    }

    @Test
    fun `saveShortDescription trims whitespace`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.saveShortDescription("  Hero  ")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals("Hero", loaded.character.resolveTranslation(currentLocale())?.shortDescription)
    }

    @Test
    fun `saveShortDescription clears editingField`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        viewModel.editField(EditingField.ShortDescription)
        viewModel.saveShortDescription("Hero")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertNull(loaded.editingField)
    }

    @Test
    fun `saveShortDescription with blank input results in empty translations`() = runTest(testDispatcher) {
        val repo = RamCharacterRepository()
        repo.save(fighter.copy(translations = mapOf(otherLocale to Character.Translation(shortDescription = "Hero"))))
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveShortDescription("  ")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertTrue(loaded.character.translations.isEmpty())
    }

    @Test
    fun `saveShortDescription removes other locale translation when it becomes empty`() = runTest(testDispatcher) {
        val repo = RamCharacterRepository()
        repo.save(fighter.copy(translations = mapOf(otherLocale to Character.Translation(shortDescription = "Hero"))))
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveShortDescription("Hero")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertFalse(loaded.character.translations.containsKey(otherLocale))
    }

    @Test
    fun `saveShortDescription preserves other translation fields when clearing short description`() = runTest(
        testDispatcher,
    ) {
        val repo = RamCharacterRepository()
        repo.save(
            fighter.copy(
                translations = mapOf(
                    otherLocale to Character.Translation(shortDescription = "Hero", description = "A brave warrior"),
                ),
            ),
        )
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveShortDescription("Hero")
        val loaded = assertIs<CharacterEditState.Loaded>(viewModel.state.value)
        assertEquals("", loaded.character.translations[otherLocale]?.shortDescription)
        assertEquals("A brave warrior", loaded.character.translations[otherLocale]?.description)
    }

    @Test
    fun `saveShortDescription persists to repository`() = runTest(testDispatcher) {
        val repo = repoWithFighter()
        val viewModel = buildViewModel(repo = repo)
        advanceUntilIdle()
        viewModel.saveShortDescription("Thorin the Brave")
        advanceUntilIdle()
        assertEquals("Thorin the Brave", repo.get(fighter.id)?.resolveTranslation(currentLocale())?.shortDescription)
    }

    // ─── pendingAdjustmentCount ───────────────────────────────────────────────

    @Test
    fun `pendingAdjustmentCount is zero when the sheet was not imported`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        assertEquals(0, viewModel.pendingAdjustmentCount.value)
    }

    @Test
    fun `pendingAdjustmentCount holds the import adjustments until reported`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter(), adjustmentCount = 3)
        advanceUntilIdle()
        assertEquals(3, viewModel.pendingAdjustmentCount.value)
    }

    @Test
    fun `onAdjustmentsReported clears the pending adjustments`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter(), adjustmentCount = 3)
        viewModel.onAdjustmentsReported()
        assertEquals(0, viewModel.pendingAdjustmentCount.value)
    }

    // ─── exportCharacter ──────────────────────────────────────────────────────

    @Test
    fun `exportCharacter emits a file named after the character and the export date`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        val events = mutableListOf<ExportFile>()
        val job = launch { viewModel.exportEvent.collect { events.add(it) } }
        advanceUntilIdle()

        viewModel.exportCharacter()
        advanceUntilIdle()

        val file = events.single()
        assertEquals(characterExportFileName(fighter.name.value, fighter.totalLevel, LocalDate(2026, 10, 2)), file.name)
        assertEquals("application/json", file.mimeType)
        assertTrue(""""appVersion": "$APP_VERSION"""" in file.content)
        assertTrue(""""exportedAt": "2026-10-02T23:30:00Z"""" in file.content)
        assertTrue(""""sourceId": "${fighter.id}"""" in file.content)
        job.cancel()
    }

    @Test
    fun `exportCharacter exports the sheet as last edited`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        advanceUntilIdle()
        val events = mutableListOf<ExportFile>()
        val job = launch { viewModel.exportEvent.collect { events.add(it) } }
        advanceUntilIdle()

        viewModel.saveName("Thorin")
        viewModel.exportCharacter()
        advanceUntilIdle()

        assertTrue(""""name": "Thorin"""" in events.single().content)
        job.cancel()
    }

    @Test
    fun `exportCharacter emits nothing while the sheet is loading`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(repo = repoWithFighter())
        val events = mutableListOf<ExportFile>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.exportEvent.collect { events.add(it) } }
        assertIs<CharacterEditState.Loading>(viewModel.state.value)

        viewModel.exportCharacter()
        advanceUntilIdle()

        assertTrue(events.isEmpty())
        job.cancel()
    }

    @Test
    fun `exportCharacter emits nothing when the sheet is not found`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(characterId = "missing", repo = RamCharacterRepository())
        advanceUntilIdle()
        val events = mutableListOf<ExportFile>()
        val job = launch { viewModel.exportEvent.collect { events.add(it) } }
        advanceUntilIdle()

        viewModel.exportCharacter()
        advanceUntilIdle()

        assertTrue(events.isEmpty())
        job.cancel()
    }

    private companion object {
        const val APP_VERSION = "9.9.9"

        val fixedClock = object : Clock {
            override fun now(): Instant = Instant.parse("2026-10-02T23:30:00Z")
        }
    }
}
