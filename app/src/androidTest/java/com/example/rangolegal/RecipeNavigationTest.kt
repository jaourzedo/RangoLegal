package com.example.rangolegal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun opensRecipeAndCompletesItsGuidedPreparation() {
        val recipeName = "Omelete com tomate"
        compose.waitUntil(5_000) {
            compose.onAllNodesWithTag("recipeCatalog").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("recipeCatalog").performScrollToNode(hasText(recipeName))
        compose.onNodeWithText(recipeName).performClick()
        compose.onNodeWithText("Começar preparo").performClick()

        compose.onNodeWithText("Passo 1 de 4").assertIsDisplayed()
        compose.onNodeWithText("Próximo passo").performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Passo 2 de 4").assertIsDisplayed()
        compose.onNodeWithText("Passo anterior").performClick()
        compose.onNodeWithText("Passo 1 de 4").assertIsDisplayed()
        repeat(3) { compose.onNodeWithText("Próximo passo").performClick() }
        compose.onNodeWithText("Concluir preparo").performClick()

        compose.onNodeWithText("Receita pronta!").assertIsDisplayed()
        compose.onNodeWithText("Voltar à receita").performClick()
        compose.onNodeWithText("Começar preparo").assertIsDisplayed()
        compose.onNodeWithText("Voltar").performClick()
        compose.onNodeWithText(recipeName).assertIsDisplayed()
    }
}
