package com.food.controller;

import com.food.dto.RecipeDto;
import com.food.dto.WishlistDto;
import com.food.dto.response.ApiResponse;
import com.food.entity.Recipe;
import com.food.service.WishlistService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WishlistController {

    WishlistService wishlistService;

    @PostMapping("/{recipeId}")
    public ApiResponse<WishlistDto> add(@PathVariable Long recipeId) {
        return ApiResponse.<WishlistDto>builder()
                .result(wishlistService.addToWishlist(recipeId))
                .build();
    }

    @DeleteMapping("/{wishlistId}")
    public ApiResponse<Void> remove(@PathVariable Long wishlistId) {
        wishlistService.removeRecipe(wishlistId);
        return ApiResponse.<Void>builder().build();
    }

    @GetMapping("/{wishlistId}")
    public ApiResponse<RecipeDto> getById(@PathVariable Long wishlistId) {
        return ApiResponse.<RecipeDto>builder()
                .result(wishlistService.getById(wishlistId))
                .build();
    }
}
