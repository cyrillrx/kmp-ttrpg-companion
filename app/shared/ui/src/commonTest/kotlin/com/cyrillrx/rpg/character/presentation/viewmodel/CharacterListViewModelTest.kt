package com.cyrillrx.rpg.character.presentation.viewmodel

import androidx.lifecycle.ViewModelStore
import com.cyrillrx.rpg.character.data.JsonCharacterFileFormat
import com.cyrillrx.rpg.character.data.RamCharacterRepository
import com.cyrillrx.rpg.character.data.SampleCharacterRepository
import com.cyrillrx.rpg.character.data.toExportFile
import com.cyrillrx.rpg.character.domain.Character
import com.cyrillrx.rpg.character.domain.CharacterFileImportError
import com.cyrillrx.rpg.character.domain.CharacterFilter
import com.cyrillrx.rpg.character.domain.CharacterName
import com.cyrillrx.rpg.character.domain.CharacterRepository
import com.cyrillrx.rpg.character.presentation.CharacterImportFailure
import com.cyrillrx.rpg.character.presentation.CharacterListState
import com.cyrillrx.rpg.character.presentation.toImportFailure
import com.cyrillrx.rpg.core.domain.Stored
import com.cyrillrx.rpg.core.domain.StoredSortOrder
import com.cyrillrx.rpg.core.presentation.viewmodel.hold
import com.cyrillrx.rpg.settings.FakeUserPreferencesRepository
import com.cyrillrx.rpg.settings.domain.UserPreferences
import com.cyrillrx.rpg.settings.domain.UserPreferencesRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository = RamCharacterRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(
        repo: CharacterRepository = repository,
        prefsRepository: UserPreferencesRepository = FakeUserPreferencesRepository(),
    ) = CharacterListViewModel(repo, JsonCharacterFileFormat, prefsRepository, testDispatcher)

    private fun CharacterListViewModel.firstStored(): Stored<Character> =
        (state.value.body as CharacterListState.Body.WithData).searchResults.first()

    private fun CharacterListViewModel.renderedNames(): List<String> =
        (state.value.body as CharacterListState.Body.WithData).searchResults.map { it.value.name.value }

    @Test
    fun `initial state is Loading before coroutines run`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()

        assertIs<CharacterListState.Body.Loading>(viewModel.state.value.body)
    }

    @Test
    fun `state is Error when repository throws`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(FailingCharacterRepository())

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        assertIs<CharacterListState.Body.Error>(viewModel.state.value.body)
    }

    @Test
    fun `initial state is Empty when no characters exist`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        assertIs<CharacterListState.Body.Empty>(viewModel.state.value.body)
    }

    @Test
    fun `initial state is WithData when characters exist`() = runTest(testDispatcher) {
        val character = SampleCharacterRepository.getAllValues().first()
        repository.save(character)

        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val body = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
        assertEquals(expected = 1, actual = body.searchResults.size)
    }

    @Test
    fun `state is NoSearchResult when the query matches no character`() = runTest(testDispatcher) {
        repository.save(SampleCharacterRepository.getAllValues().first())
        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        viewModel.filterByQuery("zzz-no-such-character")
        advanceUntilIdle()

        val body = assertIs<CharacterListState.Body.NoSearchResult>(viewModel.state.value.body)
        assertEquals(expected = "zzz-no-such-character", actual = body.query)
    }

    @Test
    fun `state is Empty again when the query is cleared and no characters exist`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        viewModel.filterByQuery("Borin")
        advanceUntilIdle()
        assertIs<CharacterListState.Body.NoSearchResult>(viewModel.state.value.body)

        viewModel.filterByQuery("")
        advanceUntilIdle()

        assertIs<CharacterListState.Body.Empty>(viewModel.state.value.body)
    }

    @Test
    fun `silentRefresh updates state with fresh data without showing Loading`() = runTest(testDispatcher) {
        val character = SampleCharacterRepository.getAllValues().first()
        repository.save(character)

        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val newCharacter = SampleCharacterRepository.getAllValues().last()
        repository.save(newCharacter)

        val emittedBodies = mutableListOf<CharacterListState.Body>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { emittedBodies.add(it.body) }
        }

        viewModel.silentRefresh()
        advanceUntilIdle()

        assertTrue(emittedBodies.none { it is CharacterListState.Body.Loading })
        val body = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
        assertEquals(expected = 2, actual = body.searchResults.size)
    }

    @Test
    fun `silentRefresh does nothing when state is already Loading`() = runTest(testDispatcher) {
        val loadGate = CompletableDeferred<Unit>()
        val repository = ScrambledCharacterRepository().apply { gate = loadGate }
        val viewModel = buildViewModel(repository)
        runCurrent()

        assertIs<CharacterListState.Body.Loading>(viewModel.state.value.body)

        viewModel.silentRefresh()
        loadGate.complete(Unit)
        advanceUntilIdle()

        assertEquals(expected = 1, actual = repository.reads)
    }

    @Test
    fun `silentRefresh keeps existing state when repository throws`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(FailsOnSecondCallCharacterRepository())

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        assertIs<CharacterListState.Body.Empty>(viewModel.state.value.body)

        viewModel.silentRefresh()
        advanceUntilIdle()

        assertIs<CharacterListState.Body.Empty>(viewModel.state.value.body)
    }

    @Test
    fun `quick successive queries read the repository once after the debounce`() = runTest(testDispatcher) {
        val repository = ScrambledCharacterRepository()
        val viewModel = buildViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()
        val readsAfterLoad = repository.reads

        viewModel.filterByQuery("M")
        viewModel.filterByQuery("Mi")
        viewModel.filterByQuery("Mid")

        assertEquals(expected = "Mid", actual = viewModel.state.value.searchQuery)
        assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)

        advanceUntilIdle()

        assertEquals(expected = readsAfterLoad + 1, actual = repository.reads)
    }

    @Test
    fun `a silent refresh during a pending search does not cancel it`() = runTest(testDispatcher) {
        repository.save(SampleCharacterRepository.getAllValues().first())
        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()
        var scrollsToTop = 0
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.scrollToTopEvents.collect { scrollsToTop++ }
        }

        viewModel.filterByQuery("zzz-no-such-character")
        viewModel.silentRefresh()
        advanceUntilIdle()

        assertEquals(expected = 1, actual = scrollsToTop)
        assertIs<CharacterListState.Body.NoSearchResult>(viewModel.state.value.body)
    }

    @Test
    fun `a silent refresh restarts a pending one so the latest data wins`() = runTest(testDispatcher) {
        val gatedRepository = GatedCharacterRepository()
        val viewModel = buildViewModel(gatedRepository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val staleGate = CompletableDeferred<Unit>()
        gatedRepository.gate = staleGate
        viewModel.silentRefresh()
        advanceUntilIdle()

        gatedRepository.gate = null
        gatedRepository.save(SampleCharacterRepository.getAllValues().first())
        viewModel.silentRefresh()
        advanceUntilIdle()

        assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
    }

    @Test
    fun `a silent refresh during a pending search runs once the search lands`() = runTest(testDispatcher) {
        val gatedRepository = GatedCharacterRepository()
        val viewModel = buildViewModel(gatedRepository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val searchGate = CompletableDeferred<Unit>()
        gatedRepository.gate = searchGate
        viewModel.filterByQuery("Borin")
        advanceUntilIdle()

        gatedRepository.save(SampleCharacterRepository.getAllValues().first().copy(name = CharacterName("Borin")))
        viewModel.silentRefresh()
        gatedRepository.gate = null
        searchGate.complete(Unit)
        advanceUntilIdle()

        assertEquals(expected = listOf("Borin"), actual = viewModel.renderedNames())
    }

    @Test
    fun `a query differing only by surrounding spaces does not search again`() = runTest(testDispatcher) {
        val repository = ScrambledCharacterRepository()
        val viewModel = buildViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        viewModel.filterByQuery("Middle")
        advanceUntilIdle()
        val readsAfterSearch = repository.reads

        viewModel.filterByQuery("Middle  ")
        advanceUntilIdle()

        assertEquals(expected = "Middle  ", actual = viewModel.state.value.searchQuery)
        assertEquals(expected = readsAfterSearch, actual = repository.reads)
    }

    @Test
    fun `typing the same query again retries a search that failed`() = runTest(testDispatcher) {
        val repository = SwitchableCharacterRepository()
        val viewModel = buildViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        repository.failing = true
        viewModel.filterByQuery("Borin")
        advanceUntilIdle()
        assertIs<CharacterListState.Body.Error>(viewModel.state.value.body)

        repository.failing = false
        viewModel.filterByQuery("Borin ")
        advanceUntilIdle()

        assertIs<CharacterListState.Body.NoSearchResult>(viewModel.state.value.body)
    }

    @Test
    fun `filterByQuery updates searchQuery in state`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        viewModel.filterByQuery("fire")
        advanceUntilIdle()

        assertEquals(expected = "fire", actual = viewModel.state.value.searchQuery)
    }

    @Test
    fun `deleteCharacterOptimistically removes the character from UI`() = runTest(testDispatcher) {
        val character = SampleCharacterRepository.getAllValues().first()
        repository.save(character)

        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        viewModel.deleteCharacterOptimistically(viewModel.firstStored())

        assertIs<CharacterListState.Body.Empty>(viewModel.state.value.body)
    }

    @Test
    fun `undoDeletion restores the character`() = runTest(testDispatcher) {
        val character = SampleCharacterRepository.getAllValues().first()
        repository.save(character)

        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val pending = requireNotNull(viewModel.deleteCharacterOptimistically(viewModel.firstStored()))
        viewModel.undoDeletion(pending)

        val restoredBody = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
        assertEquals(character, restoredBody.searchResults.first().value)
    }

    @Test
    fun `a refresh inside the undo window keeps the character hidden and undo restores one entry`() =
        runTest(testDispatcher) {
            val character = SampleCharacterRepository.getAllValues().first()
            repository.save(character)

            val viewModel = buildViewModel()

            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect {}
            }

            advanceUntilIdle()

            val pending = requireNotNull(viewModel.deleteCharacterOptimistically(viewModel.firstStored()))
            viewModel.silentRefresh()
            advanceUntilIdle()

            assertIs<CharacterListState.Body.Empty>(viewModel.state.value.body)

            viewModel.undoDeletion(pending)

            val restoredBody = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
            assertEquals(expected = 1, actual = restoredBody.searchResults.size)
            assertEquals(expected = character.id, actual = restoredBody.searchResults.first().value.id)
        }

    @Test
    fun `a commit failing after a refresh restores one entry and emits an error`() = runTest(testDispatcher) {
        val failingRepo = FailsOnDeleteCharacterRepository()
        val character = SampleCharacterRepository.getAllValues().first()
        failingRepo.save(character)

        val viewModel = buildViewModel(repo = failingRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val receivedEvents = mutableListOf<CharacterListViewModel.Event>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { receivedEvents.add(it) }
        }

        val pending = requireNotNull(viewModel.deleteCharacterOptimistically(viewModel.firstStored()))
        viewModel.silentRefresh()
        advanceUntilIdle()
        viewModel.commitDeletion(pending)
        advanceUntilIdle()

        val body = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
        assertEquals(expected = 1, actual = body.searchResults.size)
        assertEquals(1, receivedEvents.size)
        assertIs<CharacterListViewModel.Event.DeletionError>(receivedEvents.first())
    }

    @Test
    fun `commitDeletion removes the character from repository`() = runTest(testDispatcher) {
        val character = SampleCharacterRepository.getAllValues().first()
        repository.save(character)

        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val pending = requireNotNull(viewModel.deleteCharacterOptimistically(viewModel.firstStored()))
        viewModel.commitDeletion(pending)
        advanceUntilIdle()

        assertTrue(repository.getAll(null).isEmpty())
    }

    @Test
    fun `commitDeletion restores character and emits error when repository throws`() = runTest(testDispatcher) {
        val failingRepo = FailsOnDeleteCharacterRepository()
        val character = SampleCharacterRepository.getAllValues().first()
        failingRepo.save(character)

        val viewModel = buildViewModel(repo = failingRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val receivedEvents = mutableListOf<CharacterListViewModel.Event>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { receivedEvents.add(it) }
        }

        val pending = requireNotNull(viewModel.deleteCharacterOptimistically(viewModel.firstStored()))
        viewModel.commitDeletion(pending)
        advanceUntilIdle()

        val body = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
        assertEquals(character, body.searchResults.first().value)
        assertEquals(1, receivedEvents.size)
        assertIs<CharacterListViewModel.Event.DeletionError>(receivedEvents.first())
    }

    @Test
    fun `commitAllPendingDeletions commits pending deletions that were never confirmed`() = runTest(testDispatcher) {
        val character = SampleCharacterRepository.getAllValues().first()
        repository.save(character)

        val viewModel = buildViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        viewModel.deleteCharacterOptimistically(viewModel.firstStored()) // no commit
        viewModel.commitAllPendingDeletions()
        advanceUntilIdle()

        assertTrue(repository.getAll(null).isEmpty())
    }

    @Test
    fun `a render after commitAllPendingDeletions does not bring the committed character back`() =
        runTest(testDispatcher) {
            SampleCharacterRepository.getAllValues().take(2).forEach { repository.save(it) }

            val viewModel = buildViewModel()

            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect {}
            }

            advanceUntilIdle()

            val loaded = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body).searchResults
            assertEquals(expected = 2, actual = loaded.size)
            val committed = loaded.first()
            val kept = loaded.last()

            viewModel.deleteCharacterOptimistically(committed) // no commit
            viewModel.commitAllPendingDeletions()
            advanceUntilIdle()

            val pending = requireNotNull(viewModel.deleteCharacterOptimistically(kept))
            viewModel.undoDeletion(pending)

            val body = assertIs<CharacterListState.Body.WithData>(viewModel.state.value.body)
            assertEquals(expected = listOf(kept.value.id), actual = body.searchResults.map { it.value.id })
        }

    @Test
    fun `a commit landing during a search does not overwrite the search result`() = runTest(testDispatcher) {
        val gatedRepository = GatedCharacterRepository()
        gatedRepository.save(SampleCharacterRepository.getAllValues().first())

        val viewModel = buildViewModel(gatedRepository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val pending = requireNotNull(viewModel.deleteCharacterOptimistically(viewModel.firstStored()))

        val gate = CompletableDeferred<Unit>()
        gatedRepository.gate = gate
        viewModel.filterByQuery("Borin")
        advanceUntilIdle()

        viewModel.commitDeletion(pending)
        advanceUntilIdle()

        assertIs<CharacterListState.Body.Empty>(viewModel.state.value.body)

        gate.complete(Unit)
        advanceUntilIdle()

        assertIs<CharacterListState.Body.NoSearchResult>(viewModel.state.value.body)
    }

    @Test
    fun `characters are ordered by updatedAt descending by default`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(ScrambledCharacterRepository())

        advanceUntilIdle()

        assertEquals(expected = listOf("Newest", "Middle", "Oldest"), actual = viewModel.renderedNames())
    }

    @Test
    fun `the order survives a deletion and its undo`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(ScrambledCharacterRepository())

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val pending = requireNotNull(viewModel.deleteCharacterOptimistically(viewModel.firstStored()))
        assertEquals(expected = listOf("Middle", "Oldest"), actual = viewModel.renderedNames())

        viewModel.undoDeletion(pending)

        assertEquals(expected = listOf("Newest", "Middle", "Oldest"), actual = viewModel.renderedNames())
    }

    @Test
    fun `setSortOrder reorders the rendered list without reading the repository again`() =
        runTest(testDispatcher) {
            val repository = ScrambledCharacterRepository()
            val viewModel = buildViewModel(repository)

            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect {}
            }

            advanceUntilIdle()

            viewModel.setSortOrder(StoredSortOrder.NAME)

            assertEquals(expected = listOf("Middle", "Newest", "Oldest"), actual = viewModel.renderedNames())
            assertEquals(expected = 1, actual = repository.reads)
        }

    @Test
    fun `the list opens on the stored order`() = runTest(testDispatcher) {
        val prefs = FakeUserPreferencesRepository(UserPreferences(characterSortOrder = StoredSortOrder.NAME))
        val viewModel = buildViewModel(ScrambledCharacterRepository(), prefs)

        advanceUntilIdle()

        assertEquals(expected = StoredSortOrder.NAME, actual = viewModel.state.value.sortOrder)
        assertEquals(expected = listOf("Middle", "Newest", "Oldest"), actual = viewModel.renderedNames())
    }

    @Test
    fun `setSortOrder stores the chosen order`() = runTest(testDispatcher) {
        val prefs = FakeUserPreferencesRepository()
        val viewModel = buildViewModel(ScrambledCharacterRepository(), prefs)

        advanceUntilIdle()

        viewModel.setSortOrder(StoredSortOrder.NAME)
        advanceUntilIdle()

        assertEquals(expected = StoredSortOrder.NAME, actual = prefs.preferences.value.characterSortOrder)
    }

    @Test
    fun `setSortOrder stores the chosen order even when the view model is cleared`() = runTest(testDispatcher) {
        val prefs = FakeUserPreferencesRepository()
        val store = ViewModelStore()
        val viewModel = store.hold(CharacterListViewModel::class) {
            buildViewModel(ScrambledCharacterRepository(), prefs)
        }

        advanceUntilIdle()

        viewModel.setSortOrder(StoredSortOrder.NAME)
        store.clear()
        advanceUntilIdle()

        assertEquals(expected = StoredSortOrder.NAME, actual = prefs.preferences.value.characterSortOrder)
    }

    @Test
    fun `a failing preference write leaves the chosen order applied`() = runTest(testDispatcher) {
        val prefs = FakeUserPreferencesRepository().apply { writeError = IllegalStateException("write failed") }
        val viewModel = buildViewModel(ScrambledCharacterRepository(), prefs)

        advanceUntilIdle()

        viewModel.setSortOrder(StoredSortOrder.NAME)
        advanceUntilIdle()

        assertEquals(expected = StoredSortOrder.NAME, actual = viewModel.state.value.sortOrder)
    }

    @Test
    fun `setSortOrder emits a single state`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(ScrambledCharacterRepository())
        val states = mutableListOf<CharacterListState>()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { states.add(it) }
        }

        advanceUntilIdle()
        states.clear()

        viewModel.setSortOrder(StoredSortOrder.NAME)

        assertEquals(expected = 1, actual = states.size)
    }

    @Test
    fun `a sort order set while loading applies to the fetch that lands after`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(ScrambledCharacterRepository())

        assertIs<CharacterListState.Body.Loading>(viewModel.state.value.body)
        viewModel.setSortOrder(StoredSortOrder.NAME)

        advanceUntilIdle()

        assertEquals(expected = listOf("Middle", "Newest", "Oldest"), actual = viewModel.renderedNames())
    }

    @Test
    fun `a sort order set during a pending search applies when it lands`() = runTest(testDispatcher) {
        val repository = ScrambledCharacterRepository()
        val viewModel = buildViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        val gate = CompletableDeferred<Unit>()
        repository.gate = gate
        viewModel.filterByQuery("e")
        advanceUntilIdle()

        viewModel.setSortOrder(StoredSortOrder.NAME)
        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(expected = listOf("Middle", "Newest", "Oldest"), actual = viewModel.renderedNames())
    }

    @Test
    fun `filterByQuery keeps the sort order`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(ScrambledCharacterRepository())

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        viewModel.setSortOrder(StoredSortOrder.NAME)
        viewModel.filterByQuery("e")
        advanceUntilIdle()

        assertEquals(expected = StoredSortOrder.NAME, actual = viewModel.state.value.sortOrder)
        assertEquals(expected = listOf("Middle", "Newest", "Oldest"), actual = viewModel.renderedNames())
    }

    @Test
    fun `a pending deletion stays hidden when the sort order changes`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(ScrambledCharacterRepository())

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }

        advanceUntilIdle()

        viewModel.deleteCharacterOptimistically(viewModel.firstStored())
        viewModel.setSortOrder(StoredSortOrder.NAME)

        assertEquals(expected = listOf("Middle", "Oldest"), actual = viewModel.renderedNames())
    }

    @Test
    fun `importCharacter saves the sheet under a new id and reports it`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        val receivedEvents = collectEvents(viewModel)

        viewModel.importCharacter(exportedFighter())
        advanceUntilIdle()

        val event = assertIs<CharacterListViewModel.Event.ImportSucceeded>(receivedEvents.single())
        val imported = event.character
        assertTrue(imported.id != SampleCharacterRepository.humanFighter().id)
        assertEquals(SampleCharacterRepository.humanFighter().copy(id = imported.id), imported)
        assertEquals(imported, repository.get(imported.id))
        assertEquals(0, event.adjustmentCount)
    }

    @Test
    fun `importing the same file twice creates two sheets`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()

        viewModel.importCharacter(exportedFighter())
        viewModel.importCharacter(exportedFighter())
        advanceUntilIdle()

        assertEquals(2, repository.getAll(null).map { it.value.id }.distinct().size)
    }

    @Test
    fun `importCharacter never touches an existing sheet`() = runTest(testDispatcher) {
        val existing = SampleCharacterRepository.humanFighter()
        repository.save(existing)
        val viewModel = buildViewModel()

        viewModel.importCharacter(exportedFighter().replace(""""name": "Borin Pierrenoire"""", """"name": "Other""""))
        advanceUntilIdle()

        assertEquals(existing, repository.get(existing.id))
        assertEquals(2, repository.getAll(null).size)
    }

    @Test
    fun `importCharacter counts the values it had to adjust`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        val receivedEvents = collectEvents(viewModel)

        viewModel.importCharacter(exportedFighter().replace(""""armorClass": 16""", """"armorClass": 5000"""))
        advanceUntilIdle()

        val event = assertIs<CharacterListViewModel.Event.ImportSucceeded>(receivedEvents.single())
        assertEquals(1, event.adjustmentCount)
    }

    @Test
    fun `an invalid file is reported and nothing is saved`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        val receivedEvents = collectEvents(viewModel)

        viewModel.importCharacter("not a character")
        advanceUntilIdle()

        val event = assertIs<CharacterListViewModel.Event.ImportFailed>(receivedEvents.single())
        assertEquals(CharacterFileImportError.InvalidJson.toImportFailure(), event.failure)
        assertTrue(repository.getAll(null).isEmpty())
    }

    @Test
    fun `a sheet that cannot be saved is reported as a failed import`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(FailingCharacterRepository())
        val receivedEvents = collectEvents(viewModel)

        viewModel.importCharacter(exportedFighter())
        advanceUntilIdle()

        val event = assertIs<CharacterListViewModel.Event.ImportFailed>(receivedEvents.single())
        assertEquals(CharacterImportFailure.Unexpected, event.failure)
    }

    @Test
    fun `an unreadable file is reported as a failed import`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        val receivedEvents = collectEvents(viewModel)

        viewModel.reportUnreadableImport()
        advanceUntilIdle()

        val event = assertIs<CharacterListViewModel.Event.ImportFailed>(receivedEvents.single())
        assertEquals(CharacterImportFailure.Unexpected, event.failure)
    }

    private fun TestScope.collectEvents(viewModel: CharacterListViewModel): List<CharacterListViewModel.Event> {
        val receivedEvents = mutableListOf<CharacterListViewModel.Event>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { receivedEvents.add(it) }
        }

        return receivedEvents
    }

    private fun exportedFighter(): String = SampleCharacterRepository.humanFighter()
        .toExportFile("1.0.0", Instant.parse("2026-10-04T10:00:00Z"), TimeZone.UTC)
        .content
}

/** Returns characters whose timestamps deliberately disagree with their position, so only the caller's ordering shows. */
private class ScrambledCharacterRepository : CharacterRepository {
    var reads = 0
        private set

    var gate: CompletableDeferred<Unit>? = null

    override suspend fun getAll(filter: CharacterFilter?): List<Stored<Character>> {
        reads++
        gate?.await()
        return listOf(
            stored("Middle", 2_000L),
            stored("Oldest", 1_000L),
            stored("Newest", 3_000L),
        )
    }

    override suspend fun get(id: String): Character? = null
    override suspend fun getByIds(ids: List<String>): List<Character> = emptyList()
    override suspend fun save(character: Character) = Unit
    override suspend fun delete(id: String) = Unit

    private fun stored(name: String, epochMillis: Long) = Stored(
        value = SampleCharacterRepository.humanFighter().copy(id = name, name = CharacterName(name)),
        updatedAt = Instant.fromEpochMilliseconds(epochMillis),
    )
}

private class FailingCharacterRepository : CharacterRepository {
    override suspend fun getAll(filter: CharacterFilter?): List<Stored<Character>> = error("Repository error")
    override suspend fun get(id: String): Character? = error("Repository error")
    override suspend fun getByIds(ids: List<String>): List<Character> = error("Repository error")
    override suspend fun save(character: Character) = error("Repository error")
    override suspend fun delete(id: String) = error("Repository error")
}

private class FailsOnDeleteCharacterRepository : CharacterRepository {
    private val delegate = RamCharacterRepository()
    override suspend fun getAll(filter: CharacterFilter?): List<Stored<Character>> = delegate.getAll(filter)
    override suspend fun get(id: String): Character? = delegate.get(id)
    override suspend fun getByIds(ids: List<String>): List<Character> = delegate.getByIds(ids)
    override suspend fun save(character: Character) = delegate.save(character)
    override suspend fun delete(id: String) = error("Delete failed")
}

private class FailsOnSecondCallCharacterRepository : CharacterRepository {
    private var callCount = 0

    override suspend fun getAll(filter: CharacterFilter?): List<Stored<Character>> {
        if (callCount++ == 0) return emptyList()

        error("Repository error")
    }

    override suspend fun get(id: String): Character? = null
    override suspend fun getByIds(ids: List<String>): List<Character> = emptyList()
    override suspend fun save(character: Character) = Unit
    override suspend fun delete(id: String) = Unit
}

private class SwitchableCharacterRepository : CharacterRepository {
    private val delegate = RamCharacterRepository()

    var failing = false

    override suspend fun getAll(filter: CharacterFilter?): List<Stored<Character>> {
        if (failing) error("Repository error")

        return delegate.getAll(filter)
    }

    override suspend fun get(id: String): Character? = delegate.get(id)
    override suspend fun getByIds(ids: List<String>): List<Character> = delegate.getByIds(ids)
    override suspend fun save(character: Character) = delegate.save(character)
    override suspend fun delete(id: String) = delegate.delete(id)
}

/** Suspends [getAll] until [gate] completes, so a commit can be observed while a load is still in flight. */
private class GatedCharacterRepository : CharacterRepository {
    private val delegate = RamCharacterRepository()

    var gate: CompletableDeferred<Unit>? = null

    override suspend fun getAll(filter: CharacterFilter?): List<Stored<Character>> {
        val characters = delegate.getAll(filter)
        gate?.await()
        return characters
    }

    override suspend fun get(id: String): Character? = delegate.get(id)
    override suspend fun getByIds(ids: List<String>): List<Character> = delegate.getByIds(ids)
    override suspend fun save(character: Character) = delegate.save(character)
    override suspend fun delete(id: String) = delegate.delete(id)
}
