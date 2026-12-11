package com.example.rangolegal

import androidx.annotation.DrawableRes
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** O custo aproximado, em centavos, corresponde à receita inteira. */
@Serializable
data class Recipe(
    val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val timeMinutes: Int? = null,
    val costCents: Int,
    val servings: Int,
    val image: RecipeImage,
    val ingredients: List<String>,
    val steps: List<String>,
    val tip: String? = null
)

@Serializable
enum class RecipeImage(@get:DrawableRes val resourceId: Int) {
    @SerialName("omelet")
    Omelet(R.drawable.recipe_omelet),

    @SerialName("pasta")
    Pasta(R.drawable.recipe_pasta),

    @SerialName("pancakes")
    Pancakes(R.drawable.recipe_pancakes)
}
