package com.recipes.recipes_api.service;

import com.recipes.recipes_api.controller.RecipeController;
import com.recipes.recipes_api.model.Recipe;
import com.recipes.recipes_api.repository.RecipeRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Map;

@Service
public class RecipeService {
    @Value("${external.recipes-api}")
    private String recipesApiUrl;
    private final RecipeRepository recipeRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private static final Logger log = LoggerFactory.getLogger(RecipeController.class);

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    /**
     * Loads recipes from the external API into the in-memory H2 DB.
     */
    @SuppressWarnings("unchecked")
    @Retry(name = "recipeService", fallbackMethod = "fallbackRecipes")
    @CircuitBreaker(name = "recipeService", fallbackMethod = "fallbackRecipes")

    public void loadRecipesFromExternal() {
        log.info("Loading recipes from external API...");
        try{
            String url = recipesApiUrl;
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            if (response == null || !response.containsKey("recipes")) {
                throw new RuntimeException("No recipes found in the external dataset");
            }
            
            List<Map<String, Object>> recipes = (List<Map<String, Object>>) response.get("recipes");
            
            List<Recipe> recipeEntities = recipes.stream().map(r -> {
                Recipe recipe = new Recipe();
                recipe.setId(Long.valueOf(r.get("id").toString()));
                recipe.setName((String) r.get("name"));
                recipe.setCuisine((String) r.get("cuisine"));
                recipe.setImage((String) r.get("image"));
                recipe.setCalories((Integer) r.get("calories"));
                recipe.setPrepTimeMinutes((Integer) r.get("prepTimeMinutes"));
                recipe.setCookTimeMinutes((Integer) r.get("cookTimeMinutes"));
                recipe.setServings((Integer) r.get("servings"));
                return recipe;
            }).toList();
            
            recipeRepository.saveAll(recipeEntities);

        } catch(Exception e) {
             log.error("Failed to load recipes", e);
             throw e;
        }
    }

    /**
     * Performs free-text search by recipe name or cuisine.
     */
    public List<Recipe> searchRecipes(String query) {
         log.debug("Searching recipes with query: {}", query);
        return recipeRepository.searchRecipes(query);
        // return recipeRepository.findByNameContainingIgnoreCaseOrCuisineContainingIgnoreCase(query, query);
    }

    /**
     * Finds a single recipe by ID.
     */
    public Recipe getRecipeById(Long id) {
        return recipeRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Recipe not found with id: "+ id));
    }
}
