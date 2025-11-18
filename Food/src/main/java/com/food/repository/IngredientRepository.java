package com.food.repository;

import com.food.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    @Query("select i from Ingredient  i where i.ingredientName = :ingredientName")
    Ingredient findByIngredientNameIgnoreCase(@Param("ingredientName") String ingredientName);
}
