-- Seed data for FOOD database
-- Run this script to populate initial recipes and ingredients

USE FOOD;

-- Clear existing data (if starting fresh)
-- DELETE FROM recipe_ingredient;
-- DELETE FROM recipe;
-- DELETE FROM ingredient;

-- Insert ingredients
INSERT IGNORE INTO ingredient (name) VALUES
('egg'),
('rice'),
('onion'),
('garlic'),
('butter'),
('salt'),
('pepper'),
('milk'),
('cheese'),
('flour'),
('olive oil'),
('tomato'),
('carrot'),
('chicken'),
('lemon'),
('ginger'),
('soy sauce'),
('vinegar'),
('sugar'),
('bread'),
('pasta'),
('basil'),
('oregano'),
('cumin'),
('paprika'),
('cilantro');

-- Insert recipes
INSERT INTO recipe (name, description, steps, prep_time_minutes, servings) VALUES
(
  'Frittata',
  'A delicious Italian egg dish that is perfect for breakfast, lunch, or even dinner. Packed with protein and can be customized with various ingredients.',
  '1. Preheat oven to 375°F (190°C)\n2. Heat 2 tablespoons butter in an oven-safe skillet over medium heat\n3. Sauté 1 diced onion and 2 minced garlic cloves until fragrant\n4. Whisk 8 eggs with salt and pepper\n5. Pour eggs into the skillet and cook until edges are set (2-3 minutes)\n6. Transfer to preheated oven and bake for 8-10 minutes until center is set\n7. Remove from oven and cut into wedges\n8. Serve hot and enjoy!',
  20,
  4
),
(
  'Garlic Butter Rice',
  'Simple yet flavorful rice dish infused with garlic and butter. A great side dish for any meal.',
  '1. Heat 2 tablespoons butter in a large pan over medium heat\n2. Add 4 minced garlic cloves and cook for 1 minute until fragrant\n3. Add 2 cups cooked rice and stir well to combine\n4. Season with salt and pepper to taste\n5. Cook for 3-5 minutes while stirring frequently\n6. Remove from heat and serve immediately',
  10,
  4
),
(
  'Tomato and Garlic Pasta',
  'A classic Italian pasta dish with fresh tomatoes and aromatic garlic. Simple, elegant, and full of flavor.',
  '1. Bring a large pot of salted water to boil\n2. Cook 1 pound of pasta according to package directions\n3. Heat 3 tablespoons olive oil in a separate pan\n4. Add 4 minced garlic cloves and sauté for 1 minute\n5. Add 4 diced tomatoes and cook for 8-10 minutes on medium heat\n6. Season with salt, pepper, and dried oregano\n7. Drain pasta and toss with sauce\n8. Top with fresh basil and grated cheese\n9. Serve hot',
  25,
  4
);

-- Link recipes to ingredients (recipe_ingredient table)
-- Frittata (recipe_id = 1)
INSERT INTO recipe_ingredient (recipe_id, ingredient_id, is_optional) VALUES
((SELECT id FROM recipe WHERE name = 'Frittata'), (SELECT id FROM ingredient WHERE name = 'egg'), FALSE),
((SELECT id FROM recipe WHERE name = 'Frittata'), (SELECT id FROM ingredient WHERE name = 'onion'), FALSE),
((SELECT id FROM recipe WHERE name = 'Frittata'), (SELECT id FROM ingredient WHERE name = 'garlic'), FALSE),
((SELECT id FROM recipe WHERE name = 'Frittata'), (SELECT id FROM ingredient WHERE name = 'butter'), FALSE),
((SELECT id FROM recipe WHERE name = 'Frittata'), (SELECT id FROM ingredient WHERE name = 'salt'), FALSE),
((SELECT id FROM recipe WHERE name = 'Frittata'), (SELECT id FROM ingredient WHERE name = 'pepper'), FALSE);

-- Garlic Butter Rice (recipe_id = 2)
INSERT INTO recipe_ingredient (recipe_id, ingredient_id, is_optional) VALUES
((SELECT id FROM recipe WHERE name = 'Garlic Butter Rice'), (SELECT id FROM ingredient WHERE name = 'rice'), FALSE),
((SELECT id FROM recipe WHERE name = 'Garlic Butter Rice'), (SELECT id FROM ingredient WHERE name = 'garlic'), FALSE),
((SELECT id FROM recipe WHERE name = 'Garlic Butter Rice'), (SELECT id FROM ingredient WHERE name = 'butter'), FALSE),
((SELECT id FROM recipe WHERE name = 'Garlic Butter Rice'), (SELECT id FROM ingredient WHERE name = 'salt'), FALSE),
((SELECT id FROM recipe WHERE name = 'Garlic Butter Rice'), (SELECT id FROM ingredient WHERE name = 'pepper'), FALSE);

-- Tomato and Garlic Pasta (recipe_id = 3)
INSERT INTO recipe_ingredient (recipe_id, ingredient_id, is_optional) VALUES
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'pasta'), FALSE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'tomato'), FALSE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'garlic'), FALSE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'olive oil'), FALSE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'salt'), FALSE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'pepper'), FALSE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'oregano'), FALSE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'basil'), TRUE),
((SELECT id FROM recipe WHERE name = 'Tomato and Garlic Pasta'), (SELECT id FROM ingredient WHERE name = 'cheese'), TRUE);
