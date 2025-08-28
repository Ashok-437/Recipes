package com.data.RecipeCollection.lodder;

import com.data.RecipeCollection.entity.Recipe;
import com.data.RecipeCollection.repository.RecipeRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class RecipeLoader implements CommandLineRunner {

    private final RecipeRepository recipeRepository;

    public RecipeLoader(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        File jsonFile = new File("src/main/resources/US_recipes.json"); // put your JSON here

        if (!jsonFile.exists()) {
            System.out.println("File not Found: " + jsonFile.getAbsolutePath());
            return;
        }

        if (recipeRepository.count() > 0) {
            System.out.println("Recipes already loaded in DB.");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        // Enable NaN parsing
        mapper.enable(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_NON_NUMERIC_NUMBERS.mappedFeature());

        // JSON root is a map: {"0": {...}, "1": {...}}
        Map<String, Map<String, Object>> recipesData = mapper.readValue(
                jsonFile,
                new TypeReference<Map<String, Map<String, Object>>>() {}
        );

        List<Recipe> recipes = new ArrayList<>();

        for (Map<String, Object> data : recipesData.values()) {
            Recipe recipe = new Recipe();

            recipe.setCuisine(safeToString(data.get("cuisine")));
            recipe.setTitle(safeToString(data.get("title")));
            recipe.setDescription(safeToString(data.get("description")));
            recipe.setServes(safeToString(data.get("serves")));

            // Numeric fields
            recipe.setRating(parseFloatSafe(data.get("rating")));
            recipe.setPrepTime(parseIntSafe(data.get("prep_time")));
            recipe.setCookTime(parseIntSafe(data.get("cook_time")));
            recipe.setTotalTime(parseIntSafe(data.get("total_time")));

            // Nutrients JSON
            if (data.get("nutrients") != null) {
                JsonNode nutrientsNode = mapper.valueToTree(data.get("nutrients"));
                recipe.setNutrients(mapper.writeValueAsString(nutrientsNode));
                recipe.setCalories(extractCaloriesFromNutrients(nutrientsNode));
            }

            recipes.add(recipe);
        }


        recipeRepository.saveAll(recipes);
        System.out.println("Loaded " + recipes.size() + " recipes into MySQL database successfully!");
    }

    // Helper to parse Float and convert NaN to null
    private Float parseFloatSafe(Object obj) {
        if (obj == null) return null;
        try {
            Float f = Float.parseFloat(obj.toString());
            return f.isNaN() ? null : f;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Helper to parse Integer and convert NaN to null
    private Integer parseIntSafe(Object obj) {
        if (obj == null) return null;
        try {
            Double d = Double.parseDouble(obj.toString());
            return d.isNaN() ? null : d.intValue();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String safeToString(Object obj) {
        return obj == null ? null : String.valueOf(obj);
    }

    public static Integer extractCaloriesFromNutrients(JsonNode nutrientsNode) {
        if (nutrientsNode == null) return null;
        JsonNode cal = nutrientsNode.get("calories");
        if (cal == null || cal.isNull()) return null;
        String text = cal.asText(); // e.g. "389 kcal"
        if (text == null) return null;
        // extract digits
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isBlank()) return null;
        try { return Integer.valueOf(digits); } catch (Exception e) { return null; }
    }


}
