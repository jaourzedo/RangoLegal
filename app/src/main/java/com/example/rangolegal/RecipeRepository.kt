package com.example.rangolegal

import android.content.res.AssetManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class RecipeRepository(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val readCatalog: () -> String
) {
    constructor(assets: AssetManager) : this(readCatalog = {
        assets.open("recipes.json").bufferedReader().use { it.readText() }
    })

    suspend fun loadRecipes(): List<Recipe> = withContext(ioDispatcher) {
        Json.decodeFromString<List<Recipe>>(readCatalog())
    }
}
