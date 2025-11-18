package com.food.dto.request;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IngredientRequestDto {
    String ingredientName;
    BigDecimal caloriesPer100g;
    BigDecimal proteinPer100g;
    BigDecimal carbsPer100g;
    BigDecimal fatPer100g;
    String defaultUnit;
}
