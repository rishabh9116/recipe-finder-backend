package com.recipes.recipes_api.controller;

import com.recipes.recipes_api.model.Recipe;
import com.recipes.recipes_api.service.RecipeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "*")



public class RecipeController {

    private static final Logger log = LoggerFactory.getLogger(RecipeController.class);
    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    /**
     * Endpoint to load data from external dataset into H2 DB
     */
    @PostMapping("/load")
    public String loadRecipes() {
        log.info("loading recipes from external API...");
        recipeService.loadRecipesFromExternal();
        return "Recipes loaded successfully into in-memory Database!";
    }

    /**
     * Free-text search for recipes (by name or cuisine)
     */
    @GetMapping("/search")
    public List<Recipe> searchRecipes(@RequestParam String query) {
        log.info("search request received for query: {}",query);
        return recipeService.searchRecipes(query);
    }

    /**
     * Fetch details of a recipe by ID
     */
    @GetMapping("/{id}")
    public Recipe getRecipeById(@PathVariable Long id) {
        log.info("receiving a single recipe with the ID: ", id);
        return recipeService.getRecipeById(id);
    }
}
