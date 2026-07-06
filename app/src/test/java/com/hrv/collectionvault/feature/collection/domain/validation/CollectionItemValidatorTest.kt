package com.hrv.collectionvault.feature.collection.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CollectionItemValidatorTest {

    private val validator = CollectionItemValidator()

    @Test
    fun `validate should return name error when name is blank`() {
        val result = validator.validate(
            name = "",
            category = "Console",
            description = "Meu console favorito"
        )

        assertTrue(result.hasErrors)
        assertEquals(
            "Informe o nome do item.",
            result.nameError
        )
    }

    @Test
    fun `validate should return name error when name has less than two characters`() {
        val result = validator.validate(
            name = "A",
            category = "Console",
            description = "Descrição válida"
        )

        assertTrue(result.hasErrors)
        assertEquals(
            "O nome precisa ter pelo menos 2 caracteres.",
            result.nameError
        )
    }

    @Test
    fun `validate should return category error when category is blank`() {
        val result = validator.validate(
            name = "PlayStation 5",
            category = "",
            description = "Console da Sony"
        )

        assertTrue(result.hasErrors)
        assertEquals(
            "Informe a categoria do item.",
            result.categoryError
        )
    }

    @Test
    fun `validate should return category error when category has less than two characters`() {
        val result = validator.validate(
            name = "PlayStation 5",
            category = "C",
            description = "Console da Sony"
        )

        assertTrue(result.hasErrors)
        assertEquals(
            "A categoria precisa ter pelo menos 2 caracteres.",
            result.categoryError
        )
    }

    @Test
    fun `validate should return description error when description has more than three hundred characters`() {
        val longDescription = "a".repeat(301)

        val result = validator.validate(
            name = "PlayStation 5",
            category = "Console",
            description = longDescription
        )

        assertTrue(result.hasErrors)
        assertEquals(
            "A descrição deve ter no máximo 300 caracteres.",
            result.descriptionError
        )
    }

    @Test
    fun `validate should return no errors when data is valid`() {
        val result = validator.validate(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony"
        )

        assertFalse(result.hasErrors)
        assertEquals(null, result.nameError)
        assertEquals(null, result.categoryError)
        assertEquals(null, result.descriptionError)
    }
}