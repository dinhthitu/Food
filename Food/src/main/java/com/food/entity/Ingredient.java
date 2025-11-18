package com.food.entity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ingredients")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long ingredientId;
    String ingredientName;
    BigDecimal caloriesPer100g;
    BigDecimal proteinPer100g;
    BigDecimal carbsPer100g;
    BigDecimal fatPer100g;
    String defaultUnit;



}
