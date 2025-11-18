package com.food.repository;

import com.food.entity.Recipe;
import com.food.entity.User;
import com.food.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {


        @Query("SELECT CASE WHEN COUNT(w) > 0 THEN true ELSE false END " +
                "FROM Wishlist w " +
                "WHERE w.user.userId = :userId AND w.recipe.recipeId = :recipeId")
        boolean existsByUserIdAndRecipeId(@Param("userId") Long userId, @Param("recipeId") Long recipeId);

    }



