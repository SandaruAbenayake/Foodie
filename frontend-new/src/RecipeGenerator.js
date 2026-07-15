import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './RecipeGenerator.css';

const RecipeGenerator = () => {
  const [ingredients, setIngredients] = useState([]);
  const [inputValue, setInputValue] = useState('');
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const API_BASE_URL = 'http://localhost:8080/api/v1/recipes';

  // Add ingredient to list
  const handleAddIngredient = () => {
    const trimmed = inputValue.trim().toLowerCase();
    if (trimmed && !ingredients.includes(trimmed)) {
      setIngredients([...ingredients, trimmed]);
      setInputValue('');
      setError('');
    } else if (ingredients.includes(trimmed)) {
      setError('This ingredient is already added');
    }
  };

  // Remove ingredient from list
  const handleRemoveIngredient = (index) => {
    setIngredients(ingredients.filter((_, i) => i !== index));
  };

  // Handle Enter key press
  const handleKeyPress = (e) => {
    if (e.key === 'Enter') {
      handleAddIngredient();
    }
  };

  // Fetch suggestions
  const handleSuggestRecipes = async () => {
    if (ingredients.length === 0) {
      setError('Please add at least one ingredient');
      return;
    }

    setLoading(true);
    setError('');
    setSuggestions([]);

    try {
      const response = await axios.post(`${API_BASE_URL}/suggest`, {
        ingredients: ingredients,
      });

      if (response.data.length === 0) {
        setError('No recipes found with your ingredients. Try adding more ingredients.');
      } else {
        setSuggestions(response.data);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to fetch recipes. Please try again.');
      console.error('Error fetching recipes:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="recipe-generator">
      <div className="container">
        <h1>🍳 AI Recipe Generator</h1>
        <p className="subtitle">Tell us what ingredients you have, and we'll suggest delicious recipes!</p>

        <div className="input-section">
          <div className="input-group">
            <input
              type="text"
              value={inputValue}
              onChange={(e) => setInputValue(e.target.value)}
              onKeyPress={handleKeyPress}
              placeholder="Enter an ingredient (e.g., eggs, rice, onion)"
              className="ingredient-input"
            />
            <button onClick={handleAddIngredient} className="btn-add">
              Add
            </button>
          </div>

          <div className="ingredients-list">
            {ingredients.length > 0 && (
              <>
                <p className="chips-label">Your ingredients:</p>
                <div className="chips-container">
                  {ingredients.map((ingredient, index) => (
                    <div key={index} className="chip">
                      <span>{ingredient}</span>
                      <button
                        className="chip-remove"
                        onClick={() => handleRemoveIngredient(index)}
                        aria-label={`Remove ${ingredient}`}
                      >
                        ✕
                      </button>
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>

          {error && <div className="error-message">{error}</div>}

          <button
            onClick={handleSuggestRecipes}
            disabled={ingredients.length === 0 || loading}
            className="btn-suggest"
          >
            {loading ? 'Finding Recipes...' : 'Suggest Recipes'}
          </button>
        </div>

        <div className="results-section">
          {suggestions.length > 0 && (
            <div className="suggestions-container">
              <h2>Recipe Suggestions</h2>
              <div className="recipes-grid">
                {suggestions.map((recipe, index) => (
                  <div key={index} className="recipe-card">
                    <div className="recipe-header">
                      <h3>{recipe.name}</h3>
                      <div className="match-badge">
                        {recipe.matchPercentage}% Match
                      </div>
                    </div>

                    {recipe.description && (
                      <p className="recipe-description">{recipe.description}</p>
                    )}

                    <div className="recipe-meta">
                      {recipe.prepTimeMinutes && (
                        <span className="meta-item">
                          ⏱️ {recipe.prepTimeMinutes} mins
                        </span>
                      )}
                      {recipe.servings && (
                        <span className="meta-item">
                          🍽️ {recipe.servings} servings
                        </span>
                      )}
                    </div>

                    <div className="ingredients-section">
                      {recipe.matchedIngredients.length > 0 && (
                        <div className="matched">
                          <p className="section-title">✅ You have:</p>
                          <ul className="ingredient-list">
                            {recipe.matchedIngredients.map((ing, i) => (
                              <li key={i} className="ingredient-item matched-item">
                                {ing}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}

                      {recipe.missingIngredients.length > 0 && (
                        <div className="missing">
                          <p className="section-title">⚠️ You'll also need:</p>
                          <ul className="ingredient-list">
                            {recipe.missingIngredients.map((ing, i) => (
                              <li key={i} className="ingredient-item missing-item">
                                {ing}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                    </div>

                    <div className="steps-section">
                      <p className="section-title">📋 Instructions:</p>
                      <div className="steps-content">
                        {formatSteps(recipe.steps)}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

// Helper function to format steps (handles both numbered and newline-separated)
const formatSteps = (stepsText) => {
  if (!stepsText) return null;

  const steps = stepsText.split(/\n+/).filter((step) => step.trim());

  return (
    <ol className="steps-list">
      {steps.map((step, index) => {
        // Remove existing numbering if present
        const cleanStep = step.replace(/^\d+\.\s*/, '').trim();
        return (
          <li key={index} className="step-item">
            {cleanStep}
          </li>
        );
      })}
    </ol>
  );
};

export default RecipeGenerator;
