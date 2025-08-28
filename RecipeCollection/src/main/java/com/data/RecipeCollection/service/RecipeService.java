package com.data.RecipeCollection.service;


import com.data.RecipeCollection.dtos.RecipeDTO;
import com.data.RecipeCollection.entity.Recipe;
import com.data.RecipeCollection.repository.RecipeRepository;
import com.data.RecipeCollection.specification.RecipeSpecification;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RecipeService {

    private final RecipeRepository repo;

    public Page<Recipe> getAll(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public List<RecipeDTO> search(
            Pageable pageable,
            String title, String cuisine,
            String ratingOp, Double ratingVal,
            String totalTimeOp, Integer totalTimeVal,
            String caloriesOp, Integer caloriesVal) {

        Specification<Recipe> spec = (root, query, cb) -> cb.conjunction();

        spec = spec.and(RecipeSpecification.hasTitleLike(title));
        spec = spec.and(RecipeSpecification.hasCuisine(cuisine));

        if (ratingOp != null && ratingVal != null) spec = spec.and(RecipeSpecification.ratingComparison(ratingOp, ratingVal));
        if (totalTimeOp != null && totalTimeVal != null) spec = spec.and(RecipeSpecification.totalTimeComparison(totalTimeOp, totalTimeVal));
        if (caloriesOp != null && caloriesVal != null) spec = spec.and(RecipeSpecification.caloriesComparison(caloriesOp, caloriesVal));

        Page<Recipe> list = repo.findAll(spec, pageable);

        return list.stream().map(this::toDto).collect(Collectors.toList());
    }

    public RecipeDTO toDto(Recipe r) {
        return RecipeDTO.builder()
                .id(r.getId())
                .title(r.getTitle())
                .cuisine(r.getCuisine())
                .rating(r.getRating())
                .prepTime(r.getPrepTime())
                .cookTime(r.getCookTime())
                .totalTime(r.getTotalTime())
                .description(r.getDescription())
                .nutrients(r.getNutrients())
                .calories(r.getCalories())
                .serves(r.getServes())
                .build();
    }
}

