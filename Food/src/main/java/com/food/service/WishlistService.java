package com.food.service;

import com.food.dto.RecipeDto;
import com.food.dto.WishlistDto;
import com.food.entity.Recipe;
import com.food.entity.User;
import com.food.entity.Wishlist;
import com.food.enums.ErrorCode;
import com.food.exception.ExceptionResponse;
import com.food.repository.RecipeRepository;
import com.food.repository.WishlistRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import static com.food.helper.getCurrentUser.getCurrentUser;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WishlistService {
    WishlistRepository wishlistRepository;
    RecipeRepository recipeRepository;
    ModelMapper modelMapper;

    public WishlistDto addToWishlist(Long recipeId){
        User user = getCurrentUser();
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.RECIPE_NOT_FOUND));

        if(wishlistRepository.existsByUserIdAndRecipeId(user.getUserId(), recipe.getRecipeId())){
            throw  new ExceptionResponse(ErrorCode.DUPLICATE_RECIPE);
        }
        Wishlist wishlist = Wishlist.builder()
                .recipe(recipe)
                .user(user)
                .build();
        wishlistRepository.save(wishlist);
        return modelMapper.map(wishlist, WishlistDto.class);

    }

    public void removeRecipe(Long wishlistId){
        User user = getCurrentUser();
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() ->  new ExceptionResponse(ErrorCode.RECIPE_NOT_FOUND));
        if (!wishlist.getUser().equals(user)) {
            throw new ExceptionResponse(ErrorCode.UNAUTHORIZED);
        }
        wishlistRepository.deleteById(wishlistId);
    }

    public RecipeDto getById(Long wishlistId){
        User user = getCurrentUser();
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() ->  new ExceptionResponse(ErrorCode.WISHLIST_NOT_FOUND));

        if (!wishlist.getUser().equals(user)) {
            throw new ExceptionResponse(ErrorCode.UNAUTHORIZED);
        }

        return modelMapper.map(wishlist.getRecipe(), RecipeDto.class);
    }

}
