# 🍳 AI Recipe Generator - Setup & Usage Guide

## Project Overview

This application has been successfully converted from a basic User CRUD demo to an **AI-powered Recipe Generator**. Users can input ingredients they have on hand, and the system suggests recipes that use their ingredients while highlighting what's missing.

## Technology Stack

- **Backend:** Java 17, Spring Boot 3.4.2, Spring Web, Spring Data JPA, Lombok, ModelMapper
- **Frontend:** React 19, Axios
- **Database:** MySQL (FOOD database)
- **Docker:** MySQL container (mysql-container, port 3306)

## Quick Start Guide

### 1. Prepare the Database

The FOOD database has already been created with the required schema. To seed it with sample recipes and ingredients:

```bash
docker exec -it mysql-container mysql -u root -p1234 < database/seed-data.sql
```

**Expected output:** No errors - script will create initial ingredients and 3 sample recipes.

### 2. Start the Backend (Spring Boot)

From the project root:

```bash
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

**Expected:** 
- Tables generated automatically via JPA Hibernate
- Backend ready to accept requests

### 3. Start the Frontend (React)

In a new terminal, navigate to the React app:

```bash
cd frontend-new
npm install  # if dependencies not installed
npm start
```

The frontend will open on `http://localhost:3000`

### 4. Test the Application

1. Open `http://localhost:3000` in your browser
2. Enter ingredients (e.g., "eggs", "rice", "butter")
3. Click "Add" to add each ingredient
4. Click "Suggest Recipes" to see matching recipes
5. Results show:
   - ✅ Ingredients you have (highlighted green)
   - ⚠️ Missing ingredients (highlighted orange)
   - Match percentage
   - Full cooking instructions

## Project Structure

### Backend

```
src/main/java/com/example/demo/
├── controller/
│   └── RecipeController.java          # REST API endpoints
├── service/
│   └── RecipeSuggestionService.java   # Recipe matching & ranking logic
├── model/
│   ├── Ingredient.java                # Ingredient entity
│   ├── Recipe.java                    # Recipe entity
│   └── RecipeIngredient.java          # Join entity
├── repo/
│   ├── IngredientRepo.java            # Ingredient repository
│   └── RecipeRepo.java                # Recipe repository with custom queries
├── dto/
│   ├── IngredientDTO.java
│   ├── RecipeDTO.java
│   ├── RecipeSuggestionRequestDTO.java
│   └── RecipeSuggestionResponseDTO.java
└── DemoApplication.java               # Main Spring Boot application
```

### Frontend

```
frontend-new/src/
├── RecipeGenerator.js                 # Main ingredient input & results UI
├── RecipeGenerator.css                # Comprehensive styling
├── App.js                             # Updated to use RecipeGenerator
├── index.js
├── index.css
└── public/
    └── index.html
```

## API Endpoints

### POST /api/v1/recipes/suggest
Suggest recipes based on user's ingredients

**Request:**
```json
{
  "ingredients": ["eggs", "rice", "onion"]
}
```

**Response:**
```json
[
  {
    "recipeId": 1,
    "name": "Frittata",
    "description": "A delicious Italian egg dish...",
    "steps": "1. Preheat oven... (full instructions)",
    "prepTimeMinutes": 20,
    "servings": 4,
    "matchedIngredients": ["eggs", "onion"],
    "missingIngredients": ["garlic", "butter"],
    "matchPercentage": 67
  }
]
```

### GET /api/v1/recipes
List all recipes

### GET /api/v1/recipes/{id}
Get a specific recipe

### POST /api/v1/recipes
Create a new recipe (requires name, steps, ingredientNames)

### GET /api/v1/recipes/ingredients/all
List all known ingredients (for autocomplete features)

### POST /api/v1/recipes/ingredients
Add a new ingredient

## Database Schema

### ingredient table
```sql
CREATE TABLE ingredient (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);
```

### recipe table
```sql
CREATE TABLE recipe (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    steps TEXT NOT NULL,
    prep_time_minutes INT,
    servings INT
);
```

### recipe_ingredient table
```sql
CREATE TABLE recipe_ingredient (
    id INT AUTO_INCREMENT PRIMARY KEY,
    recipe_id INT NOT NULL,
    ingredient_id INT NOT NULL,
    is_optional BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (recipe_id) REFERENCES recipe(id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredient(id) ON DELETE CASCADE
);
```

## Configuration

### application.properties

```properties
spring.application.name=foodie-recipe-generator
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/FOOD?useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=1234
spring.jpa.hibernate.ddl-auto=update
openai.api.key=${OPENAI_API_KEY:}
```

## Recipe Matching Algorithm

The RecipeSuggestionService implements a scoring system:

1. **User Input:** Convert ingredient strings to lowercase and match against database
2. **Recipe Scoring:** For each recipe:
   - Count matched ingredients (user has)
   - Count missing ingredients (user doesn't have)
   - Calculate match percentage: `(matched / total) × 100`
3. **Ranking:** Sort recipes by match percentage (highest first)
4. **Output:** Return top 5 suggestions with:
   - Recipe details (name, description, steps)
   - Matched ingredients
   - Missing ingredients needed
   - Match percentage

## Adding More Recipes

You can add recipes via the UI or API:

### Via API (POST /api/v1/recipes)
```json
{
  "name": "Fried Rice",
  "description": "Quick and delicious fried rice",
  "steps": "1. Heat oil... 2. Add rice...",
  "prepTimeMinutes": 15,
  "servings": 2,
  "ingredientNames": ["rice", "egg", "soy sauce", "onion", "garlic"]
}
```

## Future Enhancements

### AI Integration Hook
The `RecipeSuggestionService` includes a `generateRecipeWithAI()` method stub for future implementation:

```java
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
```

To implement:
1. Set `OPENAI_API_KEY` environment variable
2. Add OpenAI SDK dependency to `pom.xml`
3. Implement the method to call OpenAI API
4. Optionally generate recipes on-the-fly if no good DB match exists

## Frontend Features

- **Ingredient Input:** Text field with add button
- **Ingredient Chips:** Removable tags showing added ingredients
- **Suggest Button:** Disabled until at least 1 ingredient added
- **Results Display:**
  - Recipe cards with match percentage badge
  - Highlighted matched ingredients (✅ green)
  - Highlighted missing ingredients (⚠️ orange)
  - Numbered cooking instructions
  - Prep time and servings info
- **Responsive Design:** Works on mobile and desktop
- **Error Handling:** User-friendly error messages

## Troubleshooting

### MySQL Connection Error
```
Error connecting to MySQL with host '127.0.0.1:3306'
```
**Solution:** Ensure Docker container is running:
```bash
docker start mysql-container
# Or verify connection
docker exec -it mysql-container mysql -u root -p1234 -e "SHOW DATABASES;"
```

### FOOD Database Not Found
```
Unknown database 'FOOD'
```
**Solution:** Create the database manually:
```bash
docker exec -it mysql-container mysql -u root -p1234 << 'EOF'
CREATE DATABASE IF NOT EXISTS FOOD;
EOF
```

### CORS Error in Frontend
```
Access to XMLHttpRequest blocked by CORS policy
```
**Solution:** The controller already has `@CrossOrigin(origins = "http://localhost:3000")`. Ensure both servers are running on correct ports.

### Recipes Not Appearing
1. Check database was seeded: `docker exec -it mysql-container mysql -u root -p1234 -e "USE FOOD; SELECT * FROM recipe;"`
2. Check ingredients exist: `docker exec -it mysql-container mysql -u root -p1234 -e "USE FOOD; SELECT * FROM ingredient;"`
3. Check browser console for API errors

## Development Notes

- All entity classes follow PascalCase naming
- DTOs include Bean Validation annotations (@NotBlank, @NotEmpty)
- Controllers use ResponseEntity with proper HTTP status codes
- Service layer handles all business logic
- Repository layer uses custom queries for efficient data retrieval
- Frontend components are modular and reusable
- CSS includes responsive design and smooth animations

## Running Tests

```bash
mvn test
```

## Building for Production

```bash
# Build JAR file
mvn clean package

# Run JAR
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

---

**Version:** 1.0  
**Last Updated:** July 2026  
**Status:** Complete - Ready for Development/Testing
