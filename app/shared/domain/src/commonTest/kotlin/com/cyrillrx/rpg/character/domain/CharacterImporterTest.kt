package com.cyrillrx.rpg.character.domain

import com.cyrillrx.core.domain.Imported
import com.cyrillrx.core.domain.Result
import com.cyrillrx.rpg.character.data.JsonCharacterFileFormat
import com.cyrillrx.rpg.character.data.RamCharacterRepository
import com.cyrillrx.rpg.character.data.SampleCharacterRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CharacterImporterTest {

    private val repository = RamCharacterRepository()
    private val fileFormat = JsonCharacterFileFormat(appVersion = "1.0.0")
    private val importer = CharacterImporter(fileFormat, repository)

    @Test
    fun `importAsNew saves the sheet under a new id`() = runTest {
        val imported = importer.importAsNew(exportedFighter()).success().value

        assertTrue(imported.id != SampleCharacterRepository.humanFighter().id)
        assertEquals(SampleCharacterRepository.humanFighter().copy(id = imported.id), imported)
        assertEquals(imported, repository.get(imported.id))
    }

    @Test
    fun `importing the same file twice creates two sheets`() = runTest {
        importer.importAsNew(exportedFighter())
        importer.importAsNew(exportedFighter())

        assertEquals(2, repository.getAll(null).map { it.value.id }.distinct().size)
    }

    @Test
    fun `importAsNew never touches an existing sheet`() = runTest {
        val existing = SampleCharacterRepository.humanFighter()
        repository.save(existing)

        importer.importAsNew(exportedFighter().replace(""""name": "Borin Pierrenoire"""", """"name": "Other""""))

        assertEquals(existing, repository.get(existing.id))
        assertEquals(2, repository.getAll(null).size)
    }

    @Test
    fun `importAsNew returns the values it had to adjust`() = runTest {
        val imported = importer.importAsNew(exportedFighter().replace(""""armorClass": 16""", """"armorClass": 5000"""))

        assertEquals(1, imported.success().warnings.size)
    }

    @Test
    fun `an invalid file is returned as an error and nothing is saved`() = runTest {
        val result = importer.importAsNew("not a character")

        assertEquals(Result.Failure(CharacterFileImportError.InvalidJson), result)
        assertTrue(repository.getAll(null).isEmpty())
    }

    private fun exportedFighter(): String = fileFormat.write(SampleCharacterRepository.humanFighter()).content

    private fun <T, W> Result<Imported<T, W>, *>.success(): Imported<T, W> {
        val success = assertIs<Result.Success<Imported<T, W>>>(this)
        return success.value
    }
}
