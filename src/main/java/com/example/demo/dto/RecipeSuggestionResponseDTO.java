package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeSuggestionResponseDTO {
    private Integer recipeId;
    private String name;
    private String description;
    private String steps;
    private Integer prepTimeMinutes;
    private Integer servings;
    private List<String> matchedIngredients;
    private List<String> missingIngredients;
    private Integer matchPercentage;
}
