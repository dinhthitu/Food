package com.food.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.food.dto.RecipeDto;
import com.food.dto.request.RecipeRequestDto;
import com.food.dto.response.ApiResponse;
import com.food.entity.Category;
import com.food.service.RecipeService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/recipes")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RecipeController {

    RecipeService recipeService;

    @GetMapping("/categories")
    public ApiResponse<List<Category>> getAllCategories() {
        return ApiResponse.<List<Category>>builder()
                .result(recipeService.allCategory())
                .build();
    }


    @PostMapping("/create/{categoryId}")
    public ApiResponse<RecipeDto> create(
            @RequestBody RecipeRequestDto request,
            @PathVariable Long categoryId
            ) throws JsonProcessingException {
        return ApiResponse.<RecipeDto>builder()
                .result(recipeService.createRecipe(request, categoryId))
                .build();
    }

    @PutMapping(value = "/{recipeId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<String> uploadImage(
            @PathVariable Long recipeId,
            @RequestParam("image") MultipartFile image) throws IOException {
        return ApiResponse.<String>builder()
                .result(recipeService.uploadRecipeImage(recipeId, image))
                .build();
    }

    @GetMapping
    public ApiResponse<List<RecipeDto>> getAll(
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "recipeId") String sortBy
    ) {
        return ApiResponse.<List<RecipeDto>>builder()
                .result(recipeService.getAll(pageNo, pageSize, sortBy))
                .build();
    }

    @PutMapping(value = "/{recipeId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<RecipeDto> update(
            @PathVariable Long recipeId,
            @Valid @RequestBody RecipeRequestDto request) throws IOException {
        return ApiResponse.<RecipeDto>builder()
                .result(recipeService.updateRecipe(recipeId, request))
                .build();
    }

    @GetMapping("/get/{recipeId}")
    public ApiResponse<RecipeDto> getById(@PathVariable Long recipeId) {
        return ApiResponse.<RecipeDto>builder()
                .result(recipeService.getById(recipeId))
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<RecipeDto> searchByName(@RequestParam String name) {
        return ApiResponse.<RecipeDto>builder()
                .result(recipeService.searchByName(name))
                .build();
    }

    @PutMapping("/{recipeId}")
    public ApiResponse<RecipeDto> updateRecipe(
            @PathVariable Long recipeId,
            @Valid @RequestBody RecipeRequestDto request
    ) throws IOException {
        return ApiResponse.<RecipeDto>builder()
                .result(recipeService.updateRecipe(recipeId, request))
                .build();
    }

    @DeleteMapping("/{recipeId}")
    public ApiResponse<String> deleteRecipe(@PathVariable Long recipeId) throws IOException {
        recipeService.deleteRecipe(recipeId);
        return ApiResponse.<String>builder()
                .result("Recipe deleted successfully")
                .build();
    }

    @GetMapping("/category/{categoryId}")
    public ApiResponse<List<RecipeDto>> getAllByCategory(@PathVariable Long categoryId) {
        return ApiResponse.<List<RecipeDto>>builder()
                .result(recipeService.getAllByCategory(categoryId))
                .build();
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<RecipeDto>> getAllByUser(@PathVariable Long userId) {
        return ApiResponse.<List<RecipeDto>>builder()
                .result(recipeService.getAllByUser(userId))
                .build();
    }
}
