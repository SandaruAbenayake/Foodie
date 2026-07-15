package com.example.demo.service;

import com.example.demo.dto.RecipeSuggestionRequestDTO;
import com.example.demo.dto.RecipeSuggestionResponseDTO;
import com.example.demo.model.Ingredient;
import com.example.demo.model.Recipe;
import com.example.demo.model.RecipeIngredient;
import com.example.demo.repo.IngredientRepo;
import com.example.demo.repo.RecipeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipeSuggestionService {
    private final RecipeRepo recipeRepo;
    private final IngredientRepo ingredientRepo;

    public List<RecipeSuggestionResponseDTO> suggestRecipes(RecipeSuggestionRequestDTO request) {
        // Normalize and match user's ingredients to database
        List<String> normalizedUserIngredients = request.getIngredients().stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());

        List<Ingredient> matchedIngredients = new ArrayList<>();
        for (String ingredient : normalizedUserIngredients) {
            ingredientRepo.findByNameIgnoreCase(ingredient).ifPresent(matchedIngredients::add);
        }

        if (matchedIngredients.isEmpty()) {
            return Collections.emptyList();
        }

        // Get all recipes containing any of the matched ingredients
        List<Integer> ingredientIds = matchedIngredients.stream()
                .map(Ingredient::getId)
                .collect(Collectors.toList());

        List<Recipe> candidateRecipes = recipeRepo.findRecipesContainingAnyIngredient(ingredientIds);

        // Score and rank recipes
        List<RecipeSuggestionResponseDTO> suggestions = candidateRecipes.stream()
                .map(recipe -> scoreRecipe(recipe, matchedIngredients, normalizedUserIngredients))
                .filter(suggestion -> suggestion.getMatchPercentage() > 0)
                .sorted(Comparator.comparingInt(RecipeSuggestionResponseDTO::getMatchPercentage).reversed())
                .limit(5)
                .collect(Collectors.toList());

        return suggestions;
    }

    private RecipeSuggestionResponseDTO scoreRecipe(Recipe recipe, List<Ingredient> userIngredients, 
                                                    List<String> normalizedUserIngredients) {
        List<RecipeIngredient> recipeIngredients = recipe.getRecipeIngredients();
        
        if (recipeIngredients == null || recipeIngredients.isEmpty()) {
            return null;
        }

        Set<Integer> userIngredientIds = userIngredients.stream()
                .map(Ingredient::getId)
                .collect(Collectors.toSet());

        List<String> matchedIngredients = new ArrayList<>();
        List<String> missingIngredients = new ArrayList<>();

        for (RecipeIngredient ri : recipeIngredients) {
            if (!ri.getIsOptional()) {
                if (userIngredientIds.contains(ri.getIngredient().getId())) {
                    matchedIngredients.add(ri.getIngredient().getName());
                } else {
                    missingIngredients.add(ri.getIngredient().getName());
                }
            }
        }

        int totalRequired = matchedIngredients.size() + missingIngredients.size();
        int matchPercentage = totalRequired > 0 ? (int) ((matchedIngredients.size() / (double) totalRequired) * 100) : 0;

        RecipeSuggestionResponseDTO response = new RecipeSuggestionResponseDTO();
        response.setRecipeId(recipe.getId());
        response.setName(recipe.getName());
        response.setDescription(recipe.getDescription());
        response.setSteps(recipe.getSteps());
        response.setPrepTimeMinutes(recipe.getPrepTimeMinutes());
        response.setServings(recipe.getServings());
        response.setMatchedIngredients(matchedIngredients);
        response.setMissingIngredients(missingIngredients);
        response.setMatchPercentage(matchPercentage);

        return response;
    }

    /**
     * Future AI integration point: Generate recipe using LLM
     * This method will be implemented to call OpenAI API
     * Store API key in application.properties as openai.api.key
     */
    public RecipeSuggestionResponseDTO generateRecipeWithAI(List<String> ingredients) {
        // TODO: Implement OpenAI API call
        // Use RestTemplate or WebClient to call LLM endpoint
        // Return enriched recipe suggestion
        return null;
    }
}
