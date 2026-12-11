package com.example.rangolegal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0x00000000, 0x66000000),
            navigationBarStyle = SystemBarStyle.light(0x00000000, 0x66000000),
        )
        setContent {
            RangoLegalTheme {
                RangoLegalApp()
            }
        }
    }
}

@Serializable
internal data object Catalog : NavKey

@Serializable
internal data class RecipeDetails(val recipeId: Int) : NavKey

@Serializable
internal data class RecipePreparation(val recipeId: Int) : NavKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RangoLegalApp() {
    val recipeViewModel = viewModel<RecipeViewModel>(factory = RecipeViewModel.Factory)
    val state by recipeViewModel.uiState.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(Catalog)
    val goBack: () -> Unit = {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                },
                navigationIcon = {
                    if (backStack.size > 1) {
                        TextButton(onClick = goBack) { Text(stringResource(R.string.back)) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = goBack,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            entryProvider = entryProvider {
                entry<Catalog> {
                    CatalogContent(state.catalog, recipeViewModel::retry) {
                        RecipeListScreen(
                            query = state.query,
                            recipes = state.visibleRecipes,
                            onQueryChange = recipeViewModel::updateQuery,
                            onRecipeClick = { id ->
                                if (backStack.lastOrNull() == Catalog) {
                                    backStack.add(RecipeDetails(id))
                                }
                            },
                        )
                    }
                }
                entry<RecipeDetails> { key ->
                    WithRecipe(state.catalog, key.recipeId, recipeViewModel::retry, goBack) { recipe ->
                        RecipeDetailsScreen(recipe, onStartPreparation = {
                            if (backStack.lastOrNull() == key) {
                                backStack.add(RecipePreparation(recipe.id))
                            }
                        })
                    }
                }
                entry<RecipePreparation> { key ->
                    WithRecipe(state.catalog, key.recipeId, recipeViewModel::retry, goBack) { recipe ->
                        RecipePreparationScreen(recipe, onFinish = goBack)
                    }
                }
            },
        )
    }
}

@Composable
private fun WithRecipe(
    state: RecipeCatalogState,
    recipeId: Int,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    content: @Composable (Recipe) -> Unit,
) {
    CatalogContent(state, onRetry) { recipes ->
        val recipe = recipes.find { it.id == recipeId }
        if (recipe != null) {
            content(recipe)
        } else {
            CatalogMessage(
                title = stringResource(R.string.recipe_missing),
                description = stringResource(R.string.recipe_missing_description),
                actionLabel = stringResource(R.string.back),
                onAction = onBack,
            )
        }
    }
}
