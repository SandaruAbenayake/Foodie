package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IngredientDTO {
    private Integer id;

    @NotBlank(message = "Ingredient name cannot be blank")
    private String name;
}
