package com.food.dto;

import java.util.List;

public record MetadataDto(
    Long recipeId,
    String recipeName,
    String description,
    String categoryName,
    List<String> ingredientsList,
    Integer cookTime,
    Integer calories,
    String dietarySummary ){}

