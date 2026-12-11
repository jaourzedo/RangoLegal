package com.example.rangolegal

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

private val ScreenWidth = 640.dp
private val ScreenPadding = 20.dp
private val CardShape = RoundedCornerShape(24.dp)

@Composable
internal fun CatalogContent(
    state: RecipeCatalogState,
    onRetry: () -> Unit,
    content: @Composable (List<Recipe>) -> Unit,
) {
    when (state) {
        RecipeCatalogState.Loading -> CatalogMessage(
            title = stringResource(R.string.catalog_loading),
            loading = true,
        )
        RecipeCatalogState.Error -> CatalogMessage(
            title = stringResource(R.string.catalog_error),
            description = stringResource(R.string.catalog_error_description),
            actionLabel = stringResource(R.string.retry),
            onAction = onRetry,
        )
        RecipeCatalogState.Empty -> CatalogMessage(
            title = stringResource(R.string.catalog_empty),
            description = stringResource(R.string.catalog_empty_description),
        )
        is RecipeCatalogState.Success -> content(state.recipes)
    }
}

@Composable
internal fun CatalogMessage(
    title: String,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    loading: Boolean = false,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = ScreenWidth).verticalScroll(rememberScrollState()).padding(28.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (loading) CircularProgressIndicator()
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            if (description != null) {
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
            if (actionLabel != null && onAction != null) {
                Button(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

@Composable
internal fun RecipeListScreen(
    query: String,
    recipes: List<Recipe>,
    onQueryChange: (String) -> Unit,
    onRecipeClick: (Int) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = ScreenWidth).fillMaxSize().imePadding().testTag("recipeCatalog"),
            contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.semantics { heading() },
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.home_description),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    label = { Text(stringResource(R.string.search_label)) },
                    trailingIcon = if (query.isEmpty()) null else {
                        { TextButton(onClick = { onQueryChange("") }) { Text(stringResource(R.string.clear_search)) } }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                )
            }
            if (recipes.isEmpty()) {
                item {
                    Surface(shape = CardShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(
                            Modifier.fillMaxWidth().padding(20.dp).semantics { liveRegion = LiveRegionMode.Polite },
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SectionHeading(stringResource(R.string.search_empty))
                            Text(stringResource(R.string.search_empty_description))
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionHeading(stringResource(R.string.recipes_heading), Modifier.weight(1f))
                        Text(
                            text = pluralStringResource(R.plurals.recipe_count, recipes.size, recipes.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(recipes, key = { it.id }) { recipe ->
                    RecipeCard(recipe) {
                        focusManager.clearFocus()
                        onRecipeClick(recipe.id)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeCard(recipe: Recipe, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = CardShape) {
        RecipePhoto(recipe, Modifier.heightIn(max = 192.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(recipe.name, style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = preparationTime(recipe.timeMinutes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = recipeCost(recipe.costCents),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            Icon(painterResource(R.drawable.ic_arrow), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
internal fun RecipeDetailsScreen(recipe: Recipe, onStartPreparation: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = ScreenWidth).fillMaxSize()) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    RecipePhoto(recipe, Modifier.heightIn(max = 232.dp).clip(CardShape))
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            recipe.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            recipe.name,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(recipe.description, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                item {
                    Surface(shape = CardShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RecipeFact(stringResource(R.string.time_label), preparationTime(recipe.timeMinutes), Modifier.weight(1f))
                            RecipeFact(stringResource(R.string.cost_label), recipeCost(recipe.costCents), Modifier.weight(1f))
                            RecipeFact(
                                stringResource(R.string.servings_label),
                                pluralStringResource(R.plurals.serving_count, recipe.servings, recipe.servings),
                                Modifier.weight(1f),
                            )
                        }
                    }
                }
                item {
                    Text(
                        stringResource(R.string.cost_note),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                item { SectionHeading(stringResource(R.string.ingredients_heading), Modifier.padding(top = 8.dp)) }
                items(recipe.ingredients) { ingredient ->
                    Text(stringResource(R.string.ingredient_bullet, ingredient), style = MaterialTheme.typography.bodyLarge)
                }
                item { SectionHeading(stringResource(R.string.preparation_heading), Modifier.padding(top = 8.dp)) }
                items(recipe.steps.size) { index ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            stringResource(R.string.step_number, index + 1),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(recipe.steps[index], style = MaterialTheme.typography.bodyLarge)
                    }
                }
                recipe.tip?.takeIf { it.isNotBlank() }?.let { tip ->
                    item {
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CardShape) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SectionHeading(stringResource(R.string.recipe_tip))
                                Text(tip, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            if (recipe.steps.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Button(
                        onClick = onStartPreparation,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 8.dp),
                    ) {
                        Text(stringResource(R.string.start_preparation))
                    }
                }
            }
        }
    }
}

@Composable
internal fun RecipePreparationScreen(recipe: Recipe, onFinish: () -> Unit) {
    var stepIndex by rememberSaveable(recipe.id) { mutableIntStateOf(0) }
    val instruction = recipe.steps.getOrNull(stepIndex)
    val total = recipe.steps.size
    val scroll = rememberScrollState()

    LaunchedEffect(stepIndex) { scroll.scrollTo(0) }

    if (instruction == null) {
        CatalogMessage(
            title = stringResource(if (total == 0) R.string.preparation_empty else R.string.preparation_done),
            description = recipe.name,
            actionLabel = stringResource(R.string.back_to_recipe),
            onAction = onFinish,
        )
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = ScreenWidth).fillMaxWidth().verticalScroll(scroll).padding(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    stringResource(R.string.step_progress, stepIndex + 1, total),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics {
                        heading()
                        liveRegion = LiveRegionMode.Polite
                    },
                )
                LinearProgressIndicator(progress = { (stepIndex + 1f) / total }, modifier = Modifier.fillMaxWidth())
                Surface(color = MaterialTheme.colorScheme.surface, shape = CardShape) {
                    Text(
                        instruction,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 124.dp).padding(20.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Button(onClick = { stepIndex++ }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(if (stepIndex == total - 1) R.string.finish_preparation else R.string.next_step))
                }
                if (stepIndex > 0) {
                    FilledTonalButton(onClick = { stepIndex-- }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.previous_step))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = modifier.semantics { heading() })
}

@Composable
private fun RecipePhoto(recipe: Recipe, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(recipe.image.resourceId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun RecipeFact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun preparationTime(minutes: Int?): String =
    if (minutes == null) stringResource(R.string.time_unknown) else stringResource(R.string.time_minutes, minutes)

@Composable
private fun recipeCost(cents: Int): String = remember(cents) {
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(cents / 100.0)
}
