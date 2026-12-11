package com.example.rangolegal

import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeRepositoryTest {
    @Test
    fun bundledCatalogPreservesTheThreeRecipes() = runBlocking {
        val asset = File("src/main/assets/recipes.json")
        val recipes = RecipeRepository { asset.readText() }.loadRecipes()

        assertEquals(listOf(1, 2, 3), recipes.map { it.id })
        assertEquals(listOf(15, 25, 20), recipes.map { it.timeMinutes })
        assertEquals(listOf(800, 1200, 700), recipes.map { it.costCents })
        assertEquals(listOf(6, 6, 7), recipes.map { it.ingredients.size })
        assertTrue(recipes.all { it.steps.size == 4 })
    }

    @Test
    fun missingOptionalFieldsDecodeAsNull() = runBlocking {
        val recipe = RecipeRepository {
            """
            [{
                "id": 1,
                "name": "Arroz",
                "description": "Arroz para o almoço.",
                "category": "Almoço",
                "costCents": 500,
                "servings": 2,
                "image": "omelet",
                "ingredients": ["Arroz"],
                "steps": ["Cozinhe o arroz."]
            }]
            """.trimIndent()
        }.loadRecipes().single()

        assertNull(recipe.timeMinutes)
        assertNull(recipe.tip)
    }

    @Test
    fun searchIgnoresCaseSpacesAndAccents() = runBlocking {
        val recipes = RecipeRepository {
            File("src/main/assets/recipes.json").readText()
        }.loadRecipes()
        val state = RecipeUiState(RecipeCatalogState.Success(recipes), query = "  MACARRAO  ")

        assertEquals(listOf(2), state.visibleRecipes.map { it.id })
        assertTrue(state.copy(query = "Feijoada").visibleRecipes.isEmpty())
    }

    @Test
    fun emptyCatalogDecodesToAnEmptyList() = runBlocking {
        assertTrue(RecipeRepository { "[]" }.loadRecipes().isEmpty())
    }

    @Test(expected = SerializationException::class)
    fun malformedCatalogThrowsSerializationError() {
        runBlocking { RecipeRepository { "[}" }.loadRecipes() }
    }
}
