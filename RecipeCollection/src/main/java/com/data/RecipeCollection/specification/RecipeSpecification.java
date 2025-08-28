package com.data.RecipeCollection.specification;

import com.data.RecipeCollection.entity.Recipe;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class RecipeSpecification {

    public static Specification<Recipe> hasTitleLike(String title) {
        return (root, query, cb) -> {
            if (title == null || title.isBlank()) return null;
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase(Locale.ROOT) + "%");
        };
    }

    public static Specification<Recipe> hasCuisine(String cuisine) {
        return (root, query, cb) -> {
            if (cuisine == null || cuisine.isBlank()) return null;
            return cb.equal(cb.lower(root.get("cuisine")), cuisine.toLowerCase(Locale.ROOT));
        };
    }

    public static Specification<Recipe> ratingComparison(String operator, Double value) {
        return (root, query, cb) -> {
            if (value == null || operator == null) return null;
            Path<Double> path = root.get("rating");
            return switch (operator) {
                case "=" -> cb.equal(path, value);
                case "<" -> cb.lt(path, value);
                case ">" -> cb.gt(path, value);
                case "<=" -> cb.le(path, value);
                case ">=" -> cb.ge(path, value);
                default -> null;
            };
        };
    }

    public static Specification<Recipe> totalTimeComparison(String operator, Integer value) {
        return (root, query, cb) -> {
            if (value == null || operator == null) return null;
            Path<Integer> path = root.get("totalTime");
            return switch (operator) {
                case "=" -> cb.equal(path, value);
                case "<" -> cb.lt(path, value);
                case ">" -> cb.gt(path, value);
                case "<=" -> cb.le(path, value);
                case ">=" -> cb.ge(path, value);
                default -> null;
            };
        };
    }

    public static Specification<Recipe> caloriesComparison(String operator, Integer value) {
        return (root, query, cb) -> {
            if (value == null || operator == null) return null;
            Path<Integer> path = root.get("calories");
            return switch (operator) {
                case "=" -> cb.equal(path, value);
                case "<" -> cb.lt(path, value);
                case ">" -> cb.gt(path, value);
                case "<=" -> cb.le(path, value);
                case ">=" -> cb.ge(path, value);
                default -> null;
            };
        };
    }
}

