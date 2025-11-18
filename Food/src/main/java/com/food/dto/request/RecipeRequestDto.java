package com.food.dto.request;
import com.food.dto.RecipeIngredientDto;
import com.food.entity.RecipeIngredient;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RecipeRequestDto {
    String recipeName;
    String description;
    Integer servings;
    Integer cookTime;
    List<String> instructions;
    List<RecipeIngredientDto> ingredients;
}
