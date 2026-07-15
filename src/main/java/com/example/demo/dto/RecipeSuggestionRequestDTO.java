package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeSuggestionRequestDTO {
    @NotEmpty(message = "Ingredients list cannot be empty")
    private List<String> ingredients;
}
