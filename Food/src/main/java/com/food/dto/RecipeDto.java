package com.food.dto;
import com.food.entity.Category;
import com.food.entity.RecipeIngredient;
import com.food.entity.User;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RecipeDto {
    String recipeName;
    String description;
    Integer servings;
    Integer cookTime;
    String images;
    Integer calories;
    Double protein;
    Double carbs;
    Double fat;
    List<String> instructions;
    List<RecipeIngredientDto> ingredients;
    UserDto user;
    Category category;


}
