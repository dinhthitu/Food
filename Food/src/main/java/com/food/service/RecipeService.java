package com.food.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.dto.IngredientDto;
import com.food.dto.RecipeDto;
import com.food.dto.RecipeIngredientDto;
import com.food.dto.UserDto;
import com.food.dto.request.IngredientRequestDto;
import com.food.dto.request.RecipeRequestDto;
import com.food.entity.*;
import com.food.enums.ErrorCode;
import com.food.enums.Roles;
import com.food.exception.ExceptionResponse;
import com.food.repository.CategoryRepository;
import com.food.repository.IngredientRepository;
import com.food.repository.RecipeRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.measure.Quantity;
import javax.measure.quantity.Mass;

import org.springframework.web.multipart.MultipartFile;
import tech.units.indriya.quantity.Quantities;
import tech.units.indriya.unit.Units;


import static com.food.helper.getCurrentUser.getCurrentUser;

@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RecipeService {
    RecipeRepository recipeRepository;
    IngredientRepository ingredientRepository;
    CategoryRepository categoryRepository;
    ModelMapper modelMapper;
    ObjectMapper objectMapper;
    ChatService chatService;
    Cloudinary cloudinary;

    public List<Category> allCategory(){
        return categoryRepository.findAll();
    }


//    //them image đây
//    public RecipeDto createRecipe(RecipeRequestDto request, Long categoryId) throws JsonProcessingException {
//        Category category = categoryRepository.findById(categoryId)
//                .orElseThrow(() -> new RuntimeException("Category not found"));
//        User user = getCurrentUser();
//        Recipe recipe = modelMapper.map(request, Recipe.class);
//        recipe.setAuthor(user);
//        recipe.setCategory(category);
////        recipe.setImages(uploadFile(request.getImages()));
//
//        if(request.getInstructions() != null) {
//            recipe.setInstructions(objectMapper.writeValueAsString(request.getInstructions()));
//        }
//        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
//        for (RecipeIngredientDto riDto : request.getIngredients()) {
//            IngredientDto ingredientDto = createIngredient(modelMapper.map(riDto.getIngredient(), IngredientRequestDto.class));
//            RecipeIngredient recipeIngredient = RecipeIngredient.builder()
//                    .ingredient(modelMapper.map(ingredientDto, Ingredient.class))
//                    .recipe(recipe)
//                    .note(riDto.getNote())
//                    .unit(riDto.getUnit())
//                    .quantity(riDto.getQuantity())
//                    .build();
//            recipeIngredients.add(recipeIngredient);
//        }
//
//        recipe.setRecipeIngredients(recipeIngredients);
//        calculateNutrition(recipe);
//        recipeRepository.save(recipe);
//
////        chatService.saveRecipe(recipe);
//        return modelMapper.map(recipe, RecipeDto.class);
//
//
//    }

    public RecipeDto createRecipe(RecipeRequestDto request, Long categoryId) {
        try {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ExceptionResponse(ErrorCode.CATEGORY_NOT_FOUND));

            User user = getCurrentUser();

            Recipe recipe = modelMapper.map(request, Recipe.class);
            recipe.setCategory(category);
            recipe.setAuthor(user);

            if(request.getInstructions() != null) {
                recipe.setInstructions(objectMapper.writeValueAsString(request.getInstructions()));
            }

            List<RecipeIngredient> recipeIngredients = new ArrayList<>();
            if(request.getIngredients() != null) {
                for (RecipeIngredientDto riDto : request.getIngredients()) {
                    IngredientDto ingredientDto = createIngredient(
                            modelMapper.map(riDto.getIngredient(), IngredientRequestDto.class)
                    );
                    RecipeIngredient recipeIngredient = RecipeIngredient.builder()
                            .ingredient(modelMapper.map(ingredientDto, Ingredient.class))
                            .recipe(recipe)
                            .note(riDto.getNote())
                            .unit(riDto.getUnit())
                            .quantity(riDto.getQuantity())
                            .build();
                    recipeIngredients.add(recipeIngredient);
                }
            }
            recipe.setRecipeIngredients(recipeIngredients);

            calculateNutrition(recipe);

            recipeRepository.save(recipe);

            return mapRecipeToDto(recipe);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing instructions JSON", e);
        }

    }

    private RecipeDto mapRecipeToDto(Recipe recipe) throws JsonProcessingException {
        RecipeDto dto = modelMapper.map(recipe, RecipeDto.class);

        // Map instructions từ JSON string sang List<String>
        if(recipe.getInstructions() != null) {
            dto.setInstructions(objectMapper.readValue(recipe.getInstructions(), List.class));
        }

        if(recipe.getAuthor() != null) {
            User author = recipe.getAuthor();
            dto.setUser(UserDto.builder()
                    .username(author.getUsername())
                    .build());
        }

        return dto;
    }


    public IngredientDto createIngredient(IngredientRequestDto request){
        Ingredient existing = ingredientRepository.findByIngredientNameIgnoreCase(request.getIngredientName());
        if (existing != null) {
            return modelMapper.map(existing, IngredientDto.class);
        }

        Ingredient ingredient = modelMapper.map(request, Ingredient.class);
        ingredientRepository.save(ingredient);
        return modelMapper.map(ingredient, IngredientDto.class);
    }


    public void calculateNutrition(Recipe recipe){
        BigDecimal totalCal = BigDecimal.ZERO;
        BigDecimal totalPro = BigDecimal.ZERO;
        BigDecimal totalCarb = BigDecimal.ZERO;
        BigDecimal totalFat = BigDecimal.ZERO;

        for(RecipeIngredient recipeIngredient : recipe.getRecipeIngredients()){
            Ingredient ingredient = recipeIngredient.getIngredient();
            BigDecimal grams = convertToGrams(recipeIngredient.getQuantity(), recipeIngredient.getUnit());

            BigDecimal calPer100g = ingredient.getCaloriesPer100g() != null ? ingredient.getCaloriesPer100g() : BigDecimal.ZERO;
            BigDecimal proPer100g = ingredient.getProteinPer100g() != null ? ingredient.getProteinPer100g() : BigDecimal.ZERO;
            BigDecimal carbPer100g = ingredient.getCarbsPer100g() != null ? ingredient.getCarbsPer100g() : BigDecimal.ZERO;
            BigDecimal fatPer100g = ingredient.getFatPer100g() != null ? ingredient.getFatPer100g() : BigDecimal.ZERO;

            totalCal = totalCal.add(calPer100g.multiply(grams).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP));
            totalPro = totalPro.add(proPer100g.multiply(grams).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP));
            totalCarb = totalCarb.add(carbPer100g.multiply(grams).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP));
            totalFat = totalFat.add(fatPer100g.multiply(grams).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP));
        }

        int servings = (recipe.getServings() == null || recipe.getServings() <= 0) ? 1 : recipe.getServings();

        recipe.setCalories(totalCal.divide(BigDecimal.valueOf(servings), 0, BigDecimal.ROUND_HALF_UP).intValue());
        recipe.setProtein(totalPro.divide(BigDecimal.valueOf(servings), 1, BigDecimal.ROUND_HALF_UP).doubleValue());
        recipe.setCarbs(totalCarb.divide(BigDecimal.valueOf(servings), 1, BigDecimal.ROUND_HALF_UP).doubleValue());
        recipe.setFat(totalFat.divide(BigDecimal.valueOf(servings), 1, BigDecimal.ROUND_HALF_UP).doubleValue());
    }


    private BigDecimal convertToGrams(BigDecimal quantity, String unit) {
        if (quantity == null || unit == null) return BigDecimal.ZERO;
        Quantity<Mass> mass;

        switch (unit.toLowerCase()) {
            case "kg":
                mass = Quantities.getQuantity(quantity.doubleValue(), Units.KILOGRAM);
                break;
            case "mg":
                mass = Quantities.getQuantity(quantity.doubleValue(), Units.GRAM.multiply(0.001));
                break;
            default:
                mass = Quantities.getQuantity(quantity.doubleValue(), Units.GRAM);
                break;
        }

        double grams = mass.to(Units.GRAM).getValue().doubleValue();
        return BigDecimal.valueOf(grams);
    }

    //authenticated - home
    @Transactional
    public List<RecipeDto> getAll(Integer pageNo, Integer pageSize, String sortBy){
        Pageable paging = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));
        Page<Recipe> pagedResult = recipeRepository.findAll(paging);
//        return page.map(recipe -> modelMapper.map(recipe, RecipeDto.class));
        if (pagedResult.hasContent()) {
            return pagedResult.getContent()
                    .stream()
                    .map(content -> modelMapper.map(content, RecipeDto.class))
                    .collect(Collectors.toList());
        } else {
            return new ArrayList<>();
        }

    }

    @Transactional
    public RecipeDto getById(Long recipeId){
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.RECIPE_NOT_FOUND));
        return modelMapper.map(recipe, RecipeDto.class);

    }

    //authenticated
    public RecipeDto searchByName(String recipeName) {
        List<Recipe> recipes = recipeRepository.findByRecipeNameIgnoreCase(recipeName);
        if (recipes.isEmpty()) {
            throw new ExceptionResponse(ErrorCode.RECIPE_NOT_FOUND);
        }

        Recipe recipe = recipes.get(0);

        RecipeDto dto = modelMapper.map(recipe, RecipeDto.class);

        // Map author → user
        if (recipe.getAuthor() != null) {
            dto.setUser(modelMapper.map(recipe.getAuthor(), UserDto.class));
        }

        // Map instructions JSON → List<String>
        if (recipe.getInstructions() != null) {
            try {
                List<String> instr = objectMapper.readValue(recipe.getInstructions(), List.class);
                dto.setInstructions(instr);
            } catch (JsonProcessingException e) {
                dto.setInstructions(new ArrayList<>());
            }
        }

        // Map ingredients
        List<RecipeIngredientDto> ingredientDtos = recipe.getRecipeIngredients()
                .stream()
                .map(ri -> {
                    RecipeIngredientDto riDto = modelMapper.map(ri, RecipeIngredientDto.class);
                    riDto.setIngredient(modelMapper.map(ri.getIngredient(), Ingredient.class));
                    return riDto;
                })
                .collect(Collectors.toList());
        dto.setIngredients(ingredientDtos);

        // Map category
        dto.setCategory(recipe.getCategory());

        return dto;
    }

    //delete
    @Transactional
    public void deleteRecipe(Long recipeId) throws IOException {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.RECIPE_NOT_FOUND));
        User user = getCurrentUser();
        if(!user.equals(recipe.getAuthor()) && user.getRole() != Roles.ADMIN ){
            throw new RuntimeException("You are not allowed to access");
        }
        recipeRepository.deleteById(recipeId);
    }

    //update image here
    @Transactional
    public RecipeDto updateRecipe(Long recipeId, RecipeRequestDto request) throws IOException {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.RECIPE_NOT_FOUND));
        User user = getCurrentUser();
        if(!user.equals(recipe.getAuthor()) && user.getRole() != Roles.ADMIN ){
            throw new ExceptionResponse(ErrorCode.UNAUTHORIZED);
        }
        modelMapper.map(request, recipe);
        recipe.setInstructions(objectMapper.writeValueAsString(request.getInstructions()));
        recipe.getRecipeIngredients().clear();
        recipe.getRecipeIngredients().addAll(buildRecipeIngredients(request.getIngredients(), recipe));

        calculateNutrition(recipe);
//        if (request.getImages() != null && !request.getImages().isEmpty()) {
//            deleteFile(recipe.getImages());
//            recipe.setImages(uploadFile(request.getImages()));
//        }

        recipeRepository.save(recipe);
        return modelMapper.map(recipe, RecipeDto.class);
    }

    private List<RecipeIngredient> buildRecipeIngredients(List<RecipeIngredientDto> dtos, Recipe recipe) {
        return dtos.stream().map(dto -> {
            IngredientDto ingredientDto = createIngredient(modelMapper.map(dto.getIngredient(), IngredientRequestDto.class));
            return RecipeIngredient.builder()
                    .ingredient(modelMapper.map(ingredientDto, Ingredient.class))
                    .recipe(recipe)
                    .note(dto.getNote())
                    .unit(dto.getUnit())
                    .quantity(dto.getQuantity())
                    .build();
        }).collect(Collectors.toList());
    }

    public List<RecipeDto> getAllByCategory(Long categoryId){
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.CATEGORY_NOT_FOUND));
        List<Recipe> recipes = recipeRepository.findRecipeByCategory(categoryId);
        List<RecipeDto> recipeDtos = recipes.stream()
                .map(recipe -> {
                    try {
                        return mapRecipeToDto(recipe);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.toList());
        return recipeDtos;

    }

    public String uploadRecipeImage(Long recipeId, MultipartFile image) throws IOException {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.RECIPE_NOT_FOUND));

        User user = getCurrentUser();
        if (!user.equals(recipe.getAuthor()) && user.getRole() != Roles.ADMIN) {
            throw new ExceptionResponse(ErrorCode.UNAUTHORIZED);
        }

        if (recipe.getImages() != null) {
            deleteFile(recipe.getImages());
        }

        String newUrl = uploadFile(image);
        recipe.setImages(newUrl);
        recipeRepository.save(recipe);
        return newUrl;
    }


    public List<RecipeDto> getAllByUser(Long userId) {
        return recipeRepository.findByAuthorId(userId)
                .stream().map(r -> modelMapper.map(r, RecipeDto.class))
                .collect(Collectors.toList());
    }

    public String uploadFile(MultipartFile file) throws IOException{
        if(file.isEmpty()){
            throw new IllegalArgumentException("File is empty");
        }
        String contentType = file.getContentType();
        if(contentType == null || !contentType.startsWith("image/")){
            throw new IllegalArgumentException("Invalid file format");
        }

        Map<String, Object> upload = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "resource_type", "image",
                        "folder", "recipe-image",
                        "overwrite", true,
                        "public_id", UUID.randomUUID().toString()
                )
        );
        return (String) upload.get("secure_url");
    }

    public void deleteFile(String pathFile) throws IOException{
        if(pathFile == null || pathFile.isEmpty()){
            return ;
        }
        String[] parts = pathFile.split("/");
        String fileName = parts[parts.length - 1];
        String publicId = "recipe-image/" + fileName.substring(0, fileName.lastIndexOf("."));
        cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image"));

    }



}
