package org.lasalle.recipeapp.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.jensklingenberg.ktorfit.ktorfit
import kotlinx.coroutines.launch
import org.lasalle.recipeapp.data.services.KtorfitFactory
import org.lasalle.recipeapp.models.Prompt
import org.lasalle.recipeapp.models.Recipe
import org.lasalle.recipeapp.models.RecipePreview
import org.lasalle.recipeapp.models.SaveRecipeBody

class HomeViewModel : ViewModel(){
    private val recipeService = KtorfitFactory.getRecipeService()
    var ingredients by mutableStateOf("")
    var generatedRecipe by mutableStateOf<RecipePreview?>(null)

    var recentRecipes by mutableStateOf<List<Recipe>>(listOf())
    var recipes by mutableStateOf<List<Recipe>>(listOf())
    var showSheet by mutableStateOf(false)
    val userId = 2
    var isLoading by mutableStateOf(false)

    init {
        loadRecipes()
    }

    fun loadRecipes(){
        viewModelScope.launch {
            try {
                isLoading = true
                val result = recipeService.getRecipeByUserId(userId)
                recipes = result
                recentRecipes = recipes.takeLast(5).reversed()
                println(result.toString())
            }
            catch (e: Exception) {
                println(e.toString())
            }
            finally {
                isLoading = false
            }
        }
    }

    fun generateRecipe(onShowSheet:()-> Unit){
        viewModelScope.launch {
            try {
                isLoading = true
                if (ingredients.isBlank()) return@launch
                val prompt = Prompt(
                    ingredients = ingredients

                )
                val result = recipeService.generateRecipe(prompt)
                generatedRecipe = result
                showSheet = true
                onShowSheet()
                println(result.toString())
            }
            catch (e : Exception){
                println(e.toString())
            }
            finally {
                isLoading = false
            }
        }
    }

    fun saveRecipe(onRecipeSaved: () -> Unit) {
        viewModelScope.launch {
            try {
                isLoading = true
                val recipeToSave = generatedRecipe ?: return@launch
                val body = SaveRecipeBody(
                    title = recipeToSave.title,
                    category = recipeToSave.category,
                    minutes = recipeToSave.minutes,
                    ingredients = recipeToSave.ingredients,
                    instructions = recipeToSave.instructions,
                    stars = recipeToSave.stars.toDouble(),
                    imageUrl = recipeToSave.imageUrl.toString(),
                    userId = userId
                )
                recipeService.saveRecipe(body)
                loadRecipes() 
                onRecipeSaved()
            } catch (e: Exception) {
                println(e.toString())
            } finally {
                isLoading = false
            }
        }
    }

    fun showModalFromList(recipe : RecipePreview){
        showSheet = true
        generatedRecipe = recipe
    }

    fun hideModal(){
        showSheet = false
        generatedRecipe = null
    }
}