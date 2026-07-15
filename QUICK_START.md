# 🚀 Quick Start Guide - AI Recipe Generator

## Prerequisites
- Docker (MySQL container: mysql-container, port 3306)
- Java 17+
- Node.js 18+

## Step-by-Step Setup

### 1️⃣ Prepare Database (One-time)
```bash
# Create FOOD database and seed sample recipes
docker exec -it mysql-container mysql -u root -p1234 < database/seed-data.sql
```

### 2️⃣ Start Backend
```bash
# From project root directory
./mvnw spring-boot:run
# Or
./mvnw clean install && ./mvnw spring-boot:run
```
✅ Backend running on: `http://localhost:8080`

### 3️⃣ Start Frontend (New Terminal)
```bash
cd frontend-new
npm install  # First time only
npm start
```
✅ Frontend running on: `http://localhost:3000`

### 4️⃣ Test Application
1. Open http://localhost:3000 in browser
2. Enter ingredients: "eggs", "rice", "butter"
3. Click "Suggest Recipes"
4. View results with:
   - ✅ Matched ingredients (green)
   - ⚠️ Missing ingredients (orange)
   - 📋 Step-by-step instructions

## File Structure Overview

```
Foodie/
├── src/main/java/com/example/demo/
│   ├── model/          → Entities
│   ├── dto/            → Data Transfer Objects
│   ├── repo/           → Repositories
│   ├── service/        → Business Logic
│   └── controller/     → REST API
├── frontend-new/src/
│   ├── RecipeGenerator.js
│   ├── RecipeGenerator.css
│   └── App.js
├── database/
│   └── seed-data.sql   → Sample recipes
├── pom.xml             → Backend dependencies
├── RECIPE_GENERATOR_SETUP.md  → Full documentation
└── CONVERSION_CHECKLIST.md    → What was created/modified
```

## API Quick Reference

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/recipes/suggest` | POST | Get recipe suggestions based on ingredients |
| `/api/v1/recipes` | GET | List all recipes |
| `/api/v1/recipes/{id}` | GET | Get specific recipe |
| `/api/v1/recipes` | POST | Create new recipe |
| `/api/v1/recipes/ingredients/all` | GET | List all ingredients |
| `/api/v1/recipes/ingredients` | POST | Add new ingredient |

## Example API Call

```bash
curl -X POST http://localhost:8080/api/v1/recipes/suggest \
  -H "Content-Type: application/json" \
  -d '{
    "ingredients": ["eggs", "rice", "onion"]
  }'
```

## Sample Response
```json
[
  {
    "recipeId": 1,
    "name": "Frittata",
    "matchPercentage": 67,
    "matchedIngredients": ["eggs", "onion"],
    "missingIngredients": ["garlic", "butter"],
    "steps": "1. Preheat oven... (full instructions)"
  }
]
```

## Troubleshooting

### MySQL Connection Error
```
docker start mysql-container
```

### Port Already in Use
- Frontend (3000): `lsof -i :3000` → kill process
- Backend (8080): `lsof -i :8080` → kill process

### No Recipes Found
- Check database seeded: `SELECT COUNT(*) FROM FOOD.recipe;`
- Should show 3 recipes

## Database Reset
```bash
# Drop and recreate FOOD database
docker exec -it mysql-container mysql -u root -p1234 << 'EOF'
DROP DATABASE IF EXISTS FOOD;
CREATE DATABASE FOOD;
EOF

# Reseed data
docker exec -it mysql-container mysql -u root -p1234 < database/seed-data.sql
```

## Documentation Files
- **RECIPE_GENERATOR_SETUP.md** - Complete setup & configuration guide
- **CONVERSION_CHECKLIST.md** - Detailed list of all created components

---
**Status:** ✅ Complete and Ready to Run  
**Backend Compilation:** ✅ Successful  
**Database:** ✅ Created and Seeded  
**Frontend:** ✅ React Component Ready
