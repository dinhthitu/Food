package com.food.dto;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IngredientDto {
    Long ingredientId;
    String ingredientName;
    BigDecimal caloriesPer100g;
    BigDecimal proteinPer100g;
    BigDecimal carbsPer100g;
    BigDecimal fatPer100g;
    String defaultUnit;
    boolean isApproved = false;
}
