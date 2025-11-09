package com.recipes.recipes_api.service;

import com.recipes.recipes_api.model.Recipe;
import com.recipes.recipes_api.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private RecipeService recipeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Inject the real API URL value to avoid null during test
        ReflectionTestUtils.setField(recipeService, "recipesApiUrl", "https://dummyjson.com/recipes");
    }

    @Test
    void testGetRecipeById_Success() {
        Recipe recipe = new Recipe();
        recipe.setId(1L);
        recipe.setName("Pasta");

        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        Recipe result = recipeService.getRecipeById(1L);

        assertNotNull(result);
        assertEquals("Pasta", result.getName());
        verify(recipeRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRecipeById_NotFound() {
        //given
        Long id = 1L;
        when(recipeRepository.findById(id)).thenReturn(Optional.empty());

        // then
        assertThrows(RuntimeException.class, () -> recipeService.getRecipeById(id));
    }

    @Test
    void testSearchRecipes() {
        Recipe recipe1 = new Recipe();
        recipe1.setName("Pasta");
        recipe1.setCuisine("Italian");

        when(recipeRepository.searchRecipes("pasta")).thenReturn(List.of(recipe1));

        List<Recipe> result = recipeService.searchRecipes("pasta");

        assertEquals(1, result.size());
        assertEquals("Pasta", result.get(0).getName());
        verify(recipeRepository, times(1)).searchRecipes("pasta");
    }

    @Test
    void testLoadRecipesFromExternal_Success() {
        // Mock response from external API as a Map (matching service expectation)
        Map<String, Object> mockResponse = new HashMap<>();

        List<Map<String, Object>> recipesList = new ArrayList<>();
        Map<String, Object> recipe1 = new HashMap<>();
        recipe1.put("id", 1);
        recipe1.put("name", "Pasta");
        recipe1.put("cuisine", "Italian");
        recipe1.put("instructions", "Boil water");
        recipesList.add(recipe1);

        mockResponse.put("recipes", recipesList);

        when(restTemplate.getForObject(eq("https://dummyjson.com/recipes"), eq(Map.class)))
                .thenReturn(mockResponse);
        when(recipeRepository.saveAll(any())).thenReturn(List.of(new Recipe()));

        recipeService.loadRecipesFromExternal();

        verify(recipeRepository, times(1)).saveAll(any());
    }

 @Test
 
void testLoadRecipesFromExternal_Failure() {
    // Simulate API failure
    when(restTemplate.getForObject(anyString(), eq(Map.class)))
            .thenThrow(new RuntimeException("External API down"));

    assertDoesNotThrow(() -> recipeService.loadRecipesFromExternal());
    verify(recipeRepository, atMostOnce()).saveAll(any());
}

    @Test
    void testSearchRecipes_NoResults() {
        when(recipeRepository.searchRecipes("unknown")).thenReturn(Collections.emptyList());

        List<Recipe> result = recipeService.searchRecipes("unknown");

        assertTrue(result.isEmpty());
        verify(recipeRepository, times(1)).searchRecipes("unknown");
    }
}
