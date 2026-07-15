package com.example.demo.repo;

import com.example.demo.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RecipeRepo extends JpaRepository<Recipe, Integer> {
    
    @Query("SELECT DISTINCT r FROM Recipe r " +
           "JOIN r.recipeIngredients ri " +
           "WHERE ri.ingredient.id IN :ingredientIds " +
           "ORDER BY r.id")
    List<Recipe> findRecipesContainingAnyIngredient(@Param("ingredientIds") List<Integer> ingredientIds);
}
