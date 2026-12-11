package com.example.rangolegal

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.io.IOException
import java.text.Normalizer
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

sealed interface RecipeCatalogState {
    data object Loading : RecipeCatalogState
    data object Empty : RecipeCatalogState
    data object Error : RecipeCatalogState
    data class Success(val recipes: List<Recipe>) : RecipeCatalogState
}

data class RecipeUiState(
    val catalog: RecipeCatalogState = RecipeCatalogState.Loading,
    val query: String = ""
) {
    val visibleRecipes: List<Recipe>
        get() {
            val recipes = (catalog as? RecipeCatalogState.Success)?.recipes.orEmpty()
            val search = query.trim().normalizedForSearch()
            return recipes.filter { it.name.normalizedForSearch().contains(search) }
        }
}

private val diacritics = Regex("\\p{M}+")

private fun String.normalizedForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(diacritics, "")
        .lowercase(Locale.ROOT)

class RecipeViewModel(private val repository: RecipeRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState = _uiState.asStateFlow()
    private var catalogLoad: Job? = null

    init {
        retry()
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    @MainThread
    fun retry() {
        if (catalogLoad?.isActive == true) return

        _uiState.update { it.copy(catalog = RecipeCatalogState.Loading) }
        catalogLoad = viewModelScope.launch {
            val catalog = try {
                val recipes = repository.loadRecipes()
                if (recipes.isEmpty()) RecipeCatalogState.Empty else RecipeCatalogState.Success(recipes)
            } catch (_: IOException) {
                RecipeCatalogState.Error
            } catch (_: SerializationException) {
                RecipeCatalogState.Error
            }
            _uiState.update { it.copy(catalog = catalog) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                RecipeViewModel(RecipeRepository(application.assets))
            }
        }
    }
}
