package com.example.rangolegal

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun failedReadCanBeRetriedWithoutLosingSearch() = runTest {
        var available = false
        val viewModel = RecipeViewModel(RecipeRepository(dispatcher) {
            if (!available) throw IOException()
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
        })

        assertEquals(RecipeCatalogState.Loading, viewModel.uiState.value.catalog)
        viewModel.updateQuery("Arroz")
        advanceUntilIdle()
        assertEquals(RecipeCatalogState.Error, viewModel.uiState.value.catalog)

        available = true
        viewModel.retry()
        assertEquals(RecipeCatalogState.Loading, viewModel.uiState.value.catalog)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.catalog is RecipeCatalogState.Success)
        assertEquals("Arroz", state.query)
        assertEquals(listOf(1), state.visibleRecipes.map { it.id })
    }

    @Test
    fun validCatalogWithNoRecipesShowsEmptyState() = runTest {
        val viewModel = RecipeViewModel(RecipeRepository(dispatcher) { "[]" })
        advanceUntilIdle()

        assertEquals(RecipeCatalogState.Empty, viewModel.uiState.value.catalog)
    }
}
