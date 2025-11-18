package com.food.dto;
import com.food.entity.Ingredient;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RecipeIngredientDto {
    Long ingredientId;
    Ingredient ingredient;
    BigDecimal quantity;
    String unit;
    String note;
}
