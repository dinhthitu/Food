package com.food.repository;

import com.food.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    @Query("select r from Recipe r where lower(r.recipeName) like lower(concat('%', :recipeName, '%'))")
    List<Recipe> findByRecipeNameIgnoreCase(@Param("recipeName") String recipeName);

    @Query("select r from Recipe r where r.category.categoryId = :categoryId")
    List<Recipe> findRecipeByCategory(@Param("categoryId") Long categoryId);

    @Query("select r from Recipe r where r.author.userId = :userId")
    List<Recipe> findByAuthorId(@Param("userId") Long userId);
}
