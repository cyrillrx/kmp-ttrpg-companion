package com.cyrillrx.rpg.character.domain

import com.cyrillrx.core.domain.ExportFile
import com.cyrillrx.core.domain.Imported
import com.cyrillrx.core.domain.Result

interface CharacterFileFormat {
    fun read(content: String): Result<Imported<Character, CharacterImportWarning>, CharacterFileImportError>

    fun write(character: Character): ExportFile
}
