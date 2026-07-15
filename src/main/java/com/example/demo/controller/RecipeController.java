package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.model.Ingredient;
import com.example.demo.model.Recipe;
import com.example.demo.model.RecipeIngredient;
import com.example.demo.repo.IngredientRepo;
import com.example.demo.repo.RecipeRepo;
import com.example.demo.service.RecipeSuggestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/recipes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class RecipeController {
    private final RecipeSuggestionService recipeSuggestionService;
    private final RecipeRepo recipeRepo;
    private final IngredientRepo ingredientRepo;

    /**
     * POST /api/v1/recipes/suggest - Get recipe suggestions based on user ingredients
     */
    @PostMapping("/suggest")
    public ResponseEntity<List<RecipeSuggestionResponseDTO>> suggestRecipes(
            @Valid @RequestBody RecipeSuggestionRequestDTO request) {
        List<RecipeSuggestionResponseDTO> suggestions = recipeSuggestionService.suggestRecipes(request);
        return ResponseEntity.ok(suggestions);
    }

    /**
     * GET /api/v1/recipes - List all recipes
     */
    @GetMapping
    public ResponseEntity<List<RecipeDTO>> getAllRecipes() {
        List<Recipe> recipes = recipeRepo.findAll();
        List<RecipeDTO> recipeDTOs = recipes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(recipeDTOs);
    }

    /**
     * GET /api/v1/recipes/{id} - Get a specific recipe
     */
    @GetMapping("/{id}")
    public ResponseEntity<RecipeDTO> getRecipeById(@PathVariable Integer id) {
        Optional<Recipe> recipe = recipeRepo.findById(id);
        if (recipe.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(convertToDTO(recipe.get()));
    }

    /**
     * POST /api/v1/recipes - Create a new recipe
     */
    @PostMapping
    public ResponseEntity<RecipeDTO> createRecipe(@Valid @RequestBody RecipeDTO recipeDTO) {
        Recipe recipe = new Recipe();
        recipe.setName(recipeDTO.getName());
        recipe.setDescription(recipeDTO.getDescription());
        recipe.setSteps(recipeDTO.getSteps());
        recipe.setPrepTimeMinutes(recipeDTO.getPrepTimeMinutes());
        recipe.setServings(recipeDTO.getServings());

        // Link ingredients to recipe
        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
        for (String ingredientName : recipeDTO.getIngredientNames()) {
            Optional<Ingredient> ingredient = ingredientRepo.findByNameIgnoreCase(ingredientName.trim());
            if (ingredient.isPresent()) {
                RecipeIngredient ri = new RecipeIngredient();
                ri.setRecipe(recipe);
                ri.setIngredient(ingredient.get());
                ri.setIsOptional(false);
                recipeIngredients.add(ri);
            } else {
                // Create new ingredient if it doesn't exist
                Ingredient newIngredient = new Ingredient();
                newIngredient.setName(ingredientName.trim().toLowerCase());
                Ingredient savedIngredient = ingredientRepo.save(newIngredient);
                
                RecipeIngredient ri = new RecipeIngredient();
                ri.setRecipe(recipe);
                ri.setIngredient(savedIngredient);
                ri.setIsOptional(false);
                recipeIngredients.add(ri);
            }
        }
        recipe.setRecipeIngredients(recipeIngredients);

        Recipe savedRecipe = recipeRepo.save(recipe);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedRecipe));
    }

    /**
     * GET /api/v1/ingredients - List all known ingredients
     */
    @GetMapping("/ingredients/all")
    public ResponseEntity<List<IngredientDTO>> getAllIngredients() {
        List<Ingredient> ingredients = ingredientRepo.findAll();
        List<IngredientDTO> ingredientDTOs = ingredients.stream()
                .map(ing -> new IngredientDTO(ing.getId(), ing.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ingredientDTOs);
    }

    /**
     * POST /api/v1/ingredients - Add a new ingredient
     */
    @PostMapping("/ingredients")
    public ResponseEntity<IngredientDTO> createIngredient(@Valid @RequestBody IngredientDTO ingredientDTO) {
        Optional<Ingredient> existing = ingredientRepo.findByNameIgnoreCase(ingredientDTO.getName());
        if (existing.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Ingredient ingredient = new Ingredient();
        ingredient.setName(ingredientDTO.getName().toLowerCase());
        Ingredient saved = ingredientRepo.save(ingredient);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new IngredientDTO(saved.getId(), saved.getName()));
    }

    private RecipeDTO convertToDTO(Recipe recipe) {
        RecipeDTO dto = new RecipeDTO();
        dto.setId(recipe.getId());
        dto.setName(recipe.getName());
        dto.setDescription(recipe.getDescription());
        dto.setSteps(recipe.getSteps());
        dto.setPrepTimeMinutes(recipe.getPrepTimeMinutes());
        dto.setServings(recipe.getServings());
        
        List<String> ingredientNames = recipe.getRecipeIngredients().stream()
                .map(ri -> ri.getIngredient().getName())
                .collect(Collectors.toList());
        dto.setIngredientNames(ingredientNames);
        
        return dto;
    }
}
