package com.food.service;

import com.food.entity.Recipe;
import com.food.repository.RecipeRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RecipeVectorService {
    RecipeRepository recipeRepository;
    VectorStore vectorStore;

    private Document convertToDocument (Recipe recipe){
        List<String> ingredients = recipe.getRecipeIngredients()
                .stream().map(
                        in -> in.getIngredient().getIngredientName()
                )
                .collect(Collectors.toList());

        String dietarySummary = String.format(
                "Cooking time: %d. Calories: %d. Protein: %.1f g. Carb: %.1f g. Fat: %.1f g.",
                recipe.getCookTime(), recipe.getCalories(), recipe.getProtein(), recipe.getCarbs(), recipe.getFat()
        );

        String content = String.format(
                "Recipe: %s. Description: %s. Category: %s. Main ingredient : %s",
                recipe.getRecipeName(), recipe.getDescription(), recipe.getCategory(),
                String.join(", ", ingredients.subList(0, Math.min(5, ingredients.size())))
        );

        Map<String, Object> metadata = Map.of(
                "recipeId", recipe.getRecipeId(),
                "recipeName", recipe.getRecipeName(),
                "categoryName", recipe.getCategory().getDisplayName(),
                "cookTime", recipe.getCookTime(),
                "calories", recipe.getCalories(),
                "description", recipe.getDescription(),
                "link", "http://localhost:8080/recipes/get/" + recipe.getRecipeId()
        );
        return new Document(content, metadata);
    }

    public void indexToVector(){
        List<Recipe> recipes = recipeRepository.findAll();
        List<Document> documents = recipes.stream()
                .map(this::convertToDocument)
                .collect(Collectors.toList());
        vectorStore.add(documents);
    }


}
