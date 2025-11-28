package org.lasalle.recipeapp.models

import kotlinx.serialization.Serializable

@Serializable
data class SaveRecipeBody(
    val title: String,
    val category: String,
    val minutes: Int,
    val ingredients: List<String>,
    val instructions: List<String>,
    val stars: Double,
    val imageUrl: String,
    val userId: Int
)