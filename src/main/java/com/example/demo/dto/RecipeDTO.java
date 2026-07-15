package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeDTO {
    private Integer id;

    @NotBlank(message = "Recipe name cannot be blank")
    private String name;

    private String description;

    @NotBlank(message = "Recipe steps cannot be blank")
    private String steps;

    private Integer prepTimeMinutes;

    private Integer servings;

    @NotEmpty(message = "Recipe must have at least one ingredient")
    private List<String> ingredientNames;
}
