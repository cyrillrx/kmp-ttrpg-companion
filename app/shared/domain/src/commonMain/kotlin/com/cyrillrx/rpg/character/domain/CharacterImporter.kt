package com.cyrillrx.rpg.character.domain

import com.cyrillrx.core.domain.Imported
import com.cyrillrx.core.domain.Result
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class CharacterImporter(
    private val fileFormat: CharacterFileFormat,
    private val repository: CharacterRepository,
) {

    @OptIn(ExperimentalUuidApi::class)
    suspend fun importAsNew(
        content: String,
    ): Result<Imported<Character, CharacterImportWarning>, CharacterFileImportError> =
        when (val result = fileFormat.read(content)) {
            is Result.Failure -> result
            is Result.Success -> {
                val character = result.value.value.copy(id = Uuid.random().toString())
                repository.save(character)
                Result.Success(result.value.copy(value = character))
            }
        }
}
